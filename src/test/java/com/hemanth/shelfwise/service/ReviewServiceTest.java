package com.hemanth.shelfwise.service;

import com.hemanth.shelfwise.dto.ReviewResponse;
import com.hemanth.shelfwise.entity.Book;
import com.hemanth.shelfwise.entity.ReadingStatus;
import com.hemanth.shelfwise.entity.Review;
import com.hemanth.shelfwise.entity.User;
import com.hemanth.shelfwise.repository.BookRepository;
import com.hemanth.shelfwise.repository.ReviewRepository;
import com.hemanth.shelfwise.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    @Mock
    private ReviewRepository reviewRepository;
    @Mock
    private BookRepository bookRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private ShelfService shelfService;

    @InjectMocks
    private ReviewService reviewService;

    private Review spoilerReview(User author, Book book) {
        Review r = new Review();
        ReflectionTestUtils.setField(r, "id", 10L);
        r.setUser(author);
        r.setBook(book);
        r.setRating(5);
        r.setRawNotes("Big ending twist!");
        r.setHasSpoilers(true);
        return r;
    }

    @Test
    void masksSpoilerForViewerWhoHasNotFinished() {
        User alice = new User();
        ReflectionTestUtils.setField(alice, "id", 1L);
        alice.setUsername("alice");

        Book book = new Book();
        ReflectionTestUtils.setField(book, "id", 1L);

        when(shelfService.getUserReadingStatus(2L, 1L)).thenReturn(ReadingStatus.READING);
        when(reviewRepository.findByBookIdOrderByCreatedAtDesc(1L))
                .thenReturn(List.of(spoilerReview(alice, book)));

        List<ReviewResponse> result = reviewService.getReviewsForBook(1L, 2L);

        assertEquals(1, result.size());
        assertTrue(result.get(0).masked());
        assertNull(result.get(0).rawNotes());
    }

    @Test
    void revealsSpoilerForViewerWhoFinished() {
        User alice = new User();
        ReflectionTestUtils.setField(alice, "id", 1L);
        alice.setUsername("alice");

        Book book = new Book();
        ReflectionTestUtils.setField(book, "id", 1L);

        when(shelfService.getUserReadingStatus(2L, 1L)).thenReturn(ReadingStatus.FINISHED);
        when(reviewRepository.findByBookIdOrderByCreatedAtDesc(1L))
                .thenReturn(List.of(spoilerReview(alice, book)));

        List<ReviewResponse> result = reviewService.getReviewsForBook(1L, 2L);

        assertFalse(result.get(0).masked());
        assertEquals("Big ending twist!", result.get(0).rawNotes());
    }
}