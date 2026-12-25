package com.hemanth.shelfwise.config;

import com.hemanth.shelfwise.entity.Book;
import com.hemanth.shelfwise.entity.BookStatus;
import com.hemanth.shelfwise.entity.Role;
import com.hemanth.shelfwise.entity.User;
import com.hemanth.shelfwise.repository.BookRepository;
import com.hemanth.shelfwise.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Component
@Profile("!test")
public class DataSeeder implements CommandLineRunner {

        private final BookRepository bookRepository;
        private final UserRepository userRepository;
        private final PasswordEncoder passwordEncoder;
        private final Environment environment;
        private final String adminUsername;
        private final String adminEmail;
        private final String adminPassword;

        public DataSeeder(
                        BookRepository bookRepository,
                        UserRepository userRepository,
                        PasswordEncoder passwordEncoder,
                        Environment environment,
                        @Value("${shelfwise.admin.username:}") String adminUsername,
                        @Value("${shelfwise.admin.email:}") String adminEmail,
                        @Value("${shelfwise.admin.password:}") String adminPassword) {
                this.bookRepository = bookRepository;
                this.userRepository = userRepository;
                this.passwordEncoder = passwordEncoder;
                this.environment = environment;
                this.adminUsername = adminUsername == null ? "" : adminUsername.trim();
                this.adminEmail = adminEmail == null ? "" : adminEmail.trim();
                this.adminPassword = adminPassword == null ? "" : adminPassword;
        }

        @Override
        public void run(String... args) {
                User adminUser = bootstrapAdminIfConfigured();

                boolean isDevProfile = Arrays.asList(environment.getActiveProfiles()).contains("dev");
                if (isDevProfile && userRepository.count() == 0) {
                        User alice = new User();
                        alice.setUsername("alice");
                        alice.setEmail("alice@shelfwise.local");
                        alice.setPasswordHash(passwordEncoder.encode("password123"));
                        alice.setRole(Role.USER);

                        User bob = new User();
                        bob.setUsername("bob");
                        bob.setEmail("bob@shelfwise.local");
                        bob.setPasswordHash(passwordEncoder.encode("password123"));
                        bob.setRole(Role.USER);

                        userRepository.saveAll(List.of(alice, bob));
                }

                if (bookRepository.count() > 0) {
                        return;
                }

                User catalogOwner = adminUser != null
                                ? adminUser
                                : userRepository.findByUsername("alice").orElse(null);

                List<Book> starterBooks = List.of(
                                book("The Martian", "Andy Weir", "Sci-Fi", "9780553418026",
                                                "An astronaut stranded on Mars fights to survive using science.",
                                                catalogOwner),
                                book("Project Hail Mary", "Andy Weir", "Sci-Fi", "9780593135204",
                                                "A lone astronaut must save Earth from an extinction-level threat.",
                                                catalogOwner),
                                book("Days at the Morisaki Bookshop", "Satoshi Yagisawa", "Cozy Fiction",
                                                "9780063278677",
                                                "A young woman heals and finds joy living above her uncle's secondhand bookshop in Tokyo.",
                                                catalogOwner),
                                book("The Metamorphosis", "Franz Kafka", "Classic", "9780553213690",
                                                "A traveling salesman wakes up transformed into a giant insect.",
                                                catalogOwner),
                                book("The Perks of Being a Wallflower", "Stephen Chbosky", "Coming of Age",
                                                "9781451696196",
                                                "A shy freshman navigates friendship, love, and growing up through letters.",
                                                catalogOwner),
                                book("The Housemaid", "Freida McFadden", "Thriller", "9781538742570",
                                                "A housekeeper takes a job with a wealthy couple whose secrets turn deadly.",
                                                catalogOwner),
                                book("Dune", "Frank Herbert", "Sci-Fi", "9780441172719",
                                                "Political intrigue and survival on the desert planet Arrakis.",
                                                catalogOwner),
                                book("1984", "George Orwell", "Classic", "9780451524935",
                                                "A chilling tale of surveillance, control, and rebellion.",
                                                catalogOwner),
                                book("The Hobbit", "J.R.R. Tolkien", "Fantasy", "9780547928227",
                                                "Bilbo Baggins embarks on an unexpected quest with dwarves and a wizard.",
                                                catalogOwner),
                                book("Atomic Habits", "James Clear", "Self-Help", "9780735211292",
                                                "Tiny daily changes that lead to remarkable long-term results.",
                                                catalogOwner),
                                book("The Silent Patient", "Alex Michaelides", "Thriller", "9781250301697",
                                                "A woman shoots her husband and never speaks another word.",
                                                catalogOwner),
                                book("Normal People", "Sally Rooney", "Fiction", "9781984822178",
                                                "The evolving bond between two teenagers from a small Irish town.",
                                                catalogOwner),
                                book("Clean Code", "Robert C. Martin", "Tech", "9780132350884",
                                                "A handbook of agile software craftsmanship.", catalogOwner),
                                book("Designing Data-Intensive Applications", "Martin Kleppmann", "Tech",
                                                "9781449373320",
                                                "The big ideas behind reliable, scalable, and maintainable systems.",
                                                catalogOwner),
                                book("To Kill a Mockingbird", "Harper Lee", "Classic", "9780060935467",
                                                "A lawyer defends an innocent man in the racially divided American South.",
                                                catalogOwner),
                                book("The Alchemist", "Paulo Coelho", "Fiction", "9780062315007",
                                                "A young shepherd travels across the desert in search of his personal legend.",
                                                catalogOwner),
                                book("The Midnight Library", "Matt Haig", "Fiction", "9780525559474",
                                                "A library between life and death lets Nora try out the lives she might have lived.",
                                                catalogOwner),
                                book("Piranesi", "Susanna Clarke", "Fantasy", "9781635575637",
                                                "A man explores an infinite house of statues and rising tides.",
                                                catalogOwner),
                                book("Sapiens", "Yuval Noah Harari", "Non-Fiction", "9780062316097",
                                                "A brief history of humankind from the Stone Age to today.",
                                                catalogOwner),
                                book("Gone Girl", "Gillian Flynn", "Thriller", "9780307588371",
                                                "A wife disappears on her fifth anniversary, leaving behind cryptic clues.",
                                                catalogOwner));

                bookRepository.saveAll(starterBooks);
        }

        private User bootstrapAdminIfConfigured() {
                if (adminUsername.isEmpty() || adminPassword.isBlank()) {
                        return userRepository.findByRole(Role.ADMIN).stream().findFirst().orElse(null);
                }

                return userRepository.findByUsername(adminUsername)
                                .map(existing -> {
                                        if (existing.getRole() != Role.ADMIN) {
                                                throw new IllegalStateException(
                                                                "Refusing to start: username '" + adminUsername
                                                                                + "' is already registered with role "
                                                                                + existing.getRole());
                                        }
                                        return existing;
                                })
                                .orElseGet(() -> {
                                        User admin = new User();
                                        admin.setUsername(adminUsername);
                                        admin.setEmail(adminEmail.isEmpty() ? adminUsername + "@shelfwise.local"
                                                        : adminEmail);
                                        admin.setPasswordHash(passwordEncoder.encode(adminPassword));
                                        admin.setRole(Role.ADMIN);
                                        return userRepository.save(admin);
                                });
        }

        private Book book(String title, String author, String genre, String isbn, String description, User owner) {
                Book b = new Book();
                b.setTitle(title);
                b.setAuthor(author);
                b.setGenre(genre);
                b.setIsbn(isbn);
                b.setDescription(description);
                b.setStatus(BookStatus.APPROVED);
                b.setAddedBy(owner);
                return b;
        }
}