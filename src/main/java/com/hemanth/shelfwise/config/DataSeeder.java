package com.hemanth.shelfwise.config;

import com.hemanth.shelfwise.entity.Book;
import com.hemanth.shelfwise.entity.BookStatus;
import com.hemanth.shelfwise.entity.Role;
import com.hemanth.shelfwise.entity.User;
import com.hemanth.shelfwise.repository.BookRepository;
import com.hemanth.shelfwise.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Profile("!test")
public class DataSeeder implements CommandLineRunner {

        private final BookRepository bookRepository;
        private final UserRepository userRepository;

        public DataSeeder(BookRepository bookRepository, UserRepository userRepository) {
                this.bookRepository = bookRepository;
                this.userRepository = userRepository;
        }

        @Override
        public void run(String... args) {
                if (userRepository.count() == 0) {
                        User alice = new User();
                        alice.setUsername("alice");
                        alice.setEmail("alice@shelfwise.local");
                        alice.setPasswordHash("demo-not-hashed-yet"); // Replaced with BCrypt in Milestone 4
                        alice.setRole(Role.USER);

                        User bob = new User();
                        bob.setUsername("bob");
                        bob.setEmail("bob@shelfwise.local");
                        bob.setPasswordHash("demo-not-hashed-yet"); // Replaced with BCrypt in Milestone 4
                        bob.setRole(Role.USER);

                        userRepository.saveAll(List.of(alice, bob));
                }

                if (bookRepository.count() > 0) {
                        return;
                }

                List<Book> starterBooks = List.of(
                                book("The Martian", "Andy Weir", "Sci-Fi", "9780553418026",
                                                "An astronaut stranded on Mars fights to survive using science."),
                                book("Project Hail Mary", "Andy Weir", "Sci-Fi", "9780593135204",
                                                "A lone astronaut must save Earth from an extinction-level threat."),
                                book("Days at the Morisaki Bookshop", "Satoshi Yagisawa", "Cozy Fiction",
                                                "9780063278677",
                                                "A young woman heals and finds joy living above her uncle's secondhand bookshop in Tokyo."),
                                book("The Metamorphosis", "Franz Kafka", "Classic", "9780553213690",
                                                "A traveling salesman wakes up transformed into a giant insect."),
                                book("The Perks of Being a Wallflower", "Stephen Chbosky", "Coming of Age",
                                                "9781451696196",
                                                "A shy freshman navigates friendship, love, and growing up through letters."),
                                book("The Housemaid", "Freida McFadden", "Thriller", "9781538742570",
                                                "A housekeeper takes a job with a wealthy couple whose secrets turn deadly."),
                                book("Dune", "Frank Herbert", "Sci-Fi", "9780441172719",
                                                "Political intrigue and survival on the desert planet Arrakis."),
                                book("1984", "George Orwell", "Classic", "9780451524935",
                                                "A chilling tale of surveillance, control, and rebellion."),
                                book("The Hobbit", "J.R.R. Tolkien", "Fantasy", "9780547928227",
                                                "Bilbo Baggins embarks on an unexpected quest with dwarves and a wizard."),
                                book("Atomic Habits", "James Clear", "Self-Help", "9780735211292",
                                                "Tiny daily changes that lead to remarkable long-term results."),
                                book("The Silent Patient", "Alex Michaelides", "Thriller", "9781250301697",
                                                "A woman shoots her husband and never speaks another word."),
                                book("Normal People", "Sally Rooney", "Fiction", "9781984822178",
                                                "The evolving bond between two teenagers from a small Irish town."),
                                book("Clean Code", "Robert C. Martin", "Tech", "9780132350884",
                                                "A handbook of agile software craftsmanship."),
                                book("Designing Data-Intensive Applications", "Martin Kleppmann", "Tech",
                                                "9781449373320",
                                                "The big ideas behind reliable, scalable, and maintainable systems."),
                                book("To Kill a Mockingbird", "Harper Lee", "Classic", "9780060935467",
                                                "A lawyer defends an innocent man in the racially divided American South."),
                                book("The Alchemist", "Paulo Coelho", "Fiction", "9780062315007",
                                                "A young shepherd travels across the desert in search of his personal legend."),
                                book("The Midnight Library", "Matt Haig", "Fiction", "9780525559474",
                                                "A library between life and death lets Nora try out the lives she might have lived."),
                                book("Piranesi", "Susanna Clarke", "Fantasy", "9781635575637",
                                                "A man explores an infinite house of statues and rising tides."),
                                book("Sapiens", "Yuval Noah Harari", "Non-Fiction", "9780062316097",
                                                "A brief history of humankind from the Stone Age to today."),
                                book("Gone Girl", "Gillian Flynn", "Thriller", "9780307588371",
                                                "A wife disappears on her fifth anniversary, leaving behind cryptic clues."));

                bookRepository.saveAll(starterBooks);
        }

        private Book book(String title, String author, String genre, String isbn, String description) {
                Book b = new Book();
                b.setTitle(title);
                b.setAuthor(author);
                b.setGenre(genre);
                b.setIsbn(isbn);
                b.setDescription(description);
                b.setStatus(BookStatus.APPROVED);
                return b;
        }
}