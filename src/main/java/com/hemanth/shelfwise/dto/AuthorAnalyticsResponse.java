package com.hemanth.shelfwise.dto;

import java.util.Map;

public record AuthorAnalyticsResponse(
        int totalBooksPublished,
        long totalReaders,
        Map<String, Long> readersByStatus,
        long totalReviews,
        Double overallAverageRating,
        String topRatedBook,
        String mostShelvedBook) {
}