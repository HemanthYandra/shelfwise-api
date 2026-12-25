package com.hemanth.shelfwise.service;

import com.hemanth.shelfwise.dto.ReviewRequest;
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
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReviewOwnershipTest {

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

    @Test
    void updateReview_throwsAccessDenied_whenUserIsNotOwner() {
        User owner = userWithId(1L);
        Review review = reviewWithIdAndOwner(10L, owner);
        when(reviewRepository.findById(10L)).thenReturn(Optional.of(review));

        ReviewRequest request = new ReviewRequest(4, "Updated notes", false);

        assertThrows(AccessDeniedException.class,
                () -> reviewService.updateReview(2L, 10L, request));

        verify(reviewRepository, never()).save(any());
    }

    @Test
    void deleteReview_throwsAccessDenied_whenUserIsNotOwner() {
        User owner = userWithId(1L);
        Review review = reviewWithIdAndOwner(10L, owner);
        when(reviewRepository.findById(10L)).thenReturn(Optional.of(review));

        assertThrows(AccessDeniedException.class,
                () -> reviewService.deleteReview(2L, 10L));

        verify(reviewRepository, never()).delete(any());
    }

    private User userWithId(Long id) {
        User user = new User();
        ReflectionTestUtils.setField(user, "id", id);
        user.setUsername("user" + id);
        return user;
    }

    private Review reviewWithIdAndOwner(Long id, User owner) {
        Review review = new Review();
        ReflectionTestUtils.setField(review, "id", id);
        review.setUser(owner);
        review.setRating(5);
        review.setRawNotes("Original notes");
        review.setHasSpoilers(false);
        review.setMoodTags(Set.copyOf(List.of()));
        return review;
    }
}