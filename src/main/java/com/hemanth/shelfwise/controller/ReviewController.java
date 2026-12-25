package com.hemanth.shelfwise.controller;

import com.hemanth.shelfwise.dto.ReviewRequest;
import com.hemanth.shelfwise.dto.ReviewResponse;
import com.hemanth.shelfwise.entity.User;
import com.hemanth.shelfwise.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping("/books/{bookId}/reviews")
    public List<ReviewResponse> getReviews(
            @PathVariable Long bookId,
            @AuthenticationPrincipal User currentUser) {
        Long viewerId = currentUser == null ? null : currentUser.getId();
        return reviewService.getReviewsForBook(bookId, viewerId);
    }

    @PostMapping("/books/{bookId}/reviews")
    public ResponseEntity<ReviewResponse> createReview(
            @PathVariable Long bookId,
            @AuthenticationPrincipal User currentUser,
            @Valid @RequestBody ReviewRequest request) {
        User actor = requireAuthenticatedUser(currentUser);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reviewService.createReview(actor.getId(), bookId, request));
    }

    @PutMapping("/reviews/{id}")
    public ReviewResponse updateReview(
            @PathVariable Long id,
            @AuthenticationPrincipal User currentUser,
            @Valid @RequestBody ReviewRequest request) {
        User actor = requireAuthenticatedUser(currentUser);
        return reviewService.updateReview(actor.getId(), id, request);
    }

    @DeleteMapping("/reviews/{id}")
    public ResponseEntity<Void> deleteReview(
            @PathVariable Long id,
            @AuthenticationPrincipal User currentUser) {
        User actor = requireAuthenticatedUser(currentUser);
        reviewService.deleteReview(actor.getId(), id);
        return ResponseEntity.noContent().build();
    }

    private User requireAuthenticatedUser(User currentUser) {
        if (currentUser == null) {
            throw new AccessDeniedException("Authentication required");
        }
        return currentUser;
    }
}