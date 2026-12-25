package com.hemanth.shelfwise.controller;

import com.hemanth.shelfwise.dto.ReviewRequest;
import com.hemanth.shelfwise.dto.ReviewResponse;
import com.hemanth.shelfwise.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
            @RequestParam(required = false) Long viewerUserId) {
        return reviewService.getReviewsForBook(bookId, viewerUserId);
    }

    @PostMapping("/books/{bookId}/reviews")
    public ResponseEntity<ReviewResponse> createReview(
            @PathVariable Long bookId,
            @RequestParam(defaultValue = "1") Long userId,
            @Valid @RequestBody ReviewRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reviewService.createReview(userId, bookId, request));
    }

    @PutMapping("/reviews/{id}")
    public ReviewResponse updateReview(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") Long userId,
            @Valid @RequestBody ReviewRequest request) {
        return reviewService.updateReview(userId, id, request);
    }

    @DeleteMapping("/reviews/{id}")
    public ResponseEntity<Void> deleteReview(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") Long userId) {
        reviewService.deleteReview(userId, id);
        return ResponseEntity.noContent().build();
    }
}