package com.hemanth.shelfwise.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.hemanth.shelfwise.entity.Review;

import java.util.Set;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ReviewResponse(
        Long id,
        String username,
        int rating,
        boolean hasSpoilers,
        boolean masked,
        String tagline,
        Set<String> moodTags,
        String rawNotes,
        String polishedReview) {
    public static ReviewResponse full(Review r) {
        return new ReviewResponse(
                r.getId(),
                r.getUser().getUsername(),
                r.getRating(),
                r.isHasSpoilers(),
                false,
                r.getTagline(),
                r.getMoodTags(),
                r.getRawNotes(),
                r.getPolishedReview());
    }

    public static ReviewResponse masked(Review r) {
        return new ReviewResponse(
                r.getId(),
                r.getUser().getUsername(),
                r.getRating(),
                true,
                true,
                null,
                null,
                null,
                null);
    }
}