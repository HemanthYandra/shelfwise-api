package com.hemanth.shelfwise.service;

import com.hemanth.shelfwise.dto.ReviewRequest;
import com.hemanth.shelfwise.dto.ReviewResponse;
import com.hemanth.shelfwise.entity.Book;
import com.hemanth.shelfwise.entity.BookStatus;
import com.hemanth.shelfwise.entity.ReadingStatus;
import com.hemanth.shelfwise.entity.Review;
import com.hemanth.shelfwise.entity.User;
import com.hemanth.shelfwise.exception.DuplicateResourceException;
import com.hemanth.shelfwise.exception.ResourceNotFoundException;
import com.hemanth.shelfwise.repository.BookRepository;
import com.hemanth.shelfwise.repository.ReviewRepository;
import com.hemanth.shelfwise.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final ShelfService shelfService;

    public ReviewService(
            ReviewRepository reviewRepository,
            BookRepository bookRepository,
            UserRepository userRepository,
            ShelfService shelfService) {
        this.reviewRepository = reviewRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
        this.shelfService = shelfService;
    }

    public List<ReviewResponse> getReviewsForBook(Long bookId, Long viewerUserId) {
        // Look up viewer's shelf status ONCE per request
        boolean viewerFinished = viewerUserId != null
                && shelfService.getUserReadingStatus(viewerUserId, bookId) == ReadingStatus.FINISHED;

        return reviewRepository.findByBookIdOrderByCreatedAtDesc(bookId).stream()
                .map(r -> toResponse(r, viewerUserId, viewerFinished))
                .toList();
    }

    public Double getAverageRating(Long bookId) {
        return reviewRepository.findAverageRatingByBookId(bookId);
    }

    @Transactional
    public ReviewResponse createReview(Long userId, Long bookId, ReviewRequest request) {
        if (reviewRepository.findByUserIdAndBookId(userId, bookId).isPresent()) {
            throw new DuplicateResourceException("You have already reviewed this book");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        Book book = bookRepository.findByIdAndStatusAndDeletedAtIsNull(bookId, BookStatus.APPROVED)
                .orElseThrow(() -> new ResourceNotFoundException("Approved book not found with id: " + bookId));

        Review review = new Review();
        review.setUser(user);
        review.setBook(book);
        review.setRating(request.rating());
        review.setRawNotes(request.rawNotes().trim());
        review.setHasSpoilers(request.hasSpoilers());
        return ReviewResponse.full(reviewRepository.save(review));
    }

    @Transactional
    public ReviewResponse updateReview(Long userId, Long reviewId, ReviewRequest request) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found with id: " + reviewId));

        if (!review.getUser().getId().equals(userId)) {
            throw new IllegalStateException("You can only edit your own reviews");
        }

        review.setRating(request.rating());
        review.setRawNotes(request.rawNotes().trim());
        review.setHasSpoilers(request.hasSpoilers());
        // Editing raw_notes clears stale AI fields per data rule
        review.setPolishedReview(null);
        review.setTagline(null);
        review.getMoodTags().clear();
        return ReviewResponse.full(reviewRepository.save(review));
    }

    @Transactional
    public void deleteReview(Long userId, Long reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found with id: " + reviewId));

        if (!review.getUser().getId().equals(userId)) {
            throw new IllegalStateException("You can only delete your own reviews");
        }

        reviewRepository.delete(review);
    }

    private ReviewResponse toResponse(Review review, Long viewerUserId, boolean viewerFinished) {
        boolean isOwner = viewerUserId != null && review.getUser().getId().equals(viewerUserId);
        if (review.isHasSpoilers() && !viewerFinished && !isOwner) {
            return ReviewResponse.masked(review);
        }
        return ReviewResponse.full(review);
    }
}