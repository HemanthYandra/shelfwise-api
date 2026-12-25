package com.hemanth.shelfwise.dto;

import java.util.Map;

public record BookAnalyticsResponse(
        Long bookId,
        String bookTitle,
        long totalShelved,
        Map<String, Long> statusBreakdown,
        long totalReviews,
        Double averageRating,
        Map<Integer, Long> ratingDistribution) {
}