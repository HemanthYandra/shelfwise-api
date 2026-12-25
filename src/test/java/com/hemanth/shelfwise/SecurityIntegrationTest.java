package com.hemanth.shelfwise;

import com.hemanth.shelfwise.config.JwtService;
import com.hemanth.shelfwise.entity.*;
import com.hemanth.shelfwise.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class SecurityIntegrationTest {

    private static final String SECRET = "the butler did it";
    private static final String BOOK_JSON = """
            {"title":"New Title","author":"Someone"}""";
    private static final String REVIEW_JSON = """
            {"rating":1,"rawNotes":"hijacked","hasSpoilers":false}""";

    @Autowired MockMvc mvc;
    @Autowired JwtService jwt;
    @Autowired UserRepository users;
    @Autowired BookRepository books;
    @Autowired ReviewRepository reviews;
    @Autowired UserBookRepository shelf;

    User owner, other, author;
    Book book;
    Review review;

    @BeforeEach
    void setUp() {
        owner = newUser("owner", Role.USER);
        other = newUser("other", Role.USER);
        author = newUser("writer", Role.AUTHOR);

        book = new Book();
        book.setTitle("Mystery");
        book.setAuthor("Writer");
        book.setStatus(BookStatus.APPROVED);
        book.setAddedBy(author);
        books.save(book);

        review = new Review();
        review.setUser(owner);
        review.setBook(book);
        review.setRating(5);
        review.setRawNotes(SECRET);
        review.setHasSpoilers(true);
        reviews.save(review);
    }

    private User newUser(String name, Role role) {
        User u = new User();
        u.setUsername(name);
        u.setEmail(name + "@test.local");
        u.setPasswordHash("unused");
        u.setRole(role);
        return users.save(u);
    }

    private String bearer(User u) {
        return "Bearer " + jwt.generateToken(u.getUsername(), u.getRole().name());
    }

    // Anonymous callers

    @Test
    void anonymousCannotCreateBookThroughApi() throws Exception {
        mvc.perform(post("/api/books").contentType(MediaType.APPLICATION_JSON).content(BOOK_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    void anonymousIsRedirectedFromBookForm() throws Exception {
        mvc.perform(get("/books/new"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    // Roles and ownership

    @Test
    void readerCannotCreateBook() throws Exception {
        mvc.perform(post("/api/books").header(HttpHeaders.AUTHORIZATION, bearer(other))
                        .contentType(MediaType.APPLICATION_JSON).content(BOOK_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    void authorCannotEditAnotherAuthorsBook() throws Exception {
        User rival = newUser("rival", Role.AUTHOR);
        mvc.perform(put("/api/books/{id}", book.getId()).header(HttpHeaders.AUTHORIZATION, bearer(rival))
                        .contentType(MediaType.APPLICATION_JSON).content(BOOK_JSON))
                .andExpect(status().isForbidden());
        assertEquals("Mystery", book.getTitle());
    }

    @Test
    void authorEditSendsBookBackToPending() throws Exception {
        mvc.perform(put("/api/books/{id}", book.getId()).header(HttpHeaders.AUTHORIZATION, bearer(author))
                        .contentType(MediaType.APPLICATION_JSON).content(BOOK_JSON))
                .andExpect(status().isOk());
        assertEquals(BookStatus.PENDING, book.getStatus());
    }

    @Test
    void userCannotEditAnotherUsersReview() throws Exception {
        mvc.perform(put("/api/reviews/{id}", review.getId()).header(HttpHeaders.AUTHORIZATION, bearer(other))
                        .contentType(MediaType.APPLICATION_JSON).content(REVIEW_JSON))
                .andExpect(status().isForbidden());
        assertEquals(SECRET, review.getRawNotes());
    }

    @Test
    void userCannotDeleteAnotherUsersShelfEntry() throws Exception {
        mvc.perform(post("/api/shelf").header(HttpHeaders.AUTHORIZATION, bearer(owner))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"bookId\":" + book.getId() + ",\"status\":\"READING\"}"))
                .andExpect(status().isCreated());

        mvc.perform(delete("/api/shelf/{bookId}", book.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearer(other)))
                .andExpect(status().isNotFound());

        assertEquals(1, shelf.findByUserId(owner.getId()).size());
    }

    // Spoiler masking

    @Test
    void spoofedViewerIdDoesNotUnmaskSpoilers() throws Exception {
        mvc.perform(get("/api/books/{id}/reviews", book.getId())
                        .param("viewerUserId", owner.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString(SECRET))));
    }

    @Test
    void webPageMasksSpoilersForAnotherReader() throws Exception {
        mvc.perform(get("/books/{id}", book.getId()).with(user("other").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString(SECRET))));
    }

    @Test
    void writerSeesOwnSpoiler() throws Exception {
        mvc.perform(get("/api/books/{id}/reviews", book.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearer(owner)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(SECRET)));
    }
}
