package com.hemanth.shelfwise.dto;

public record SpoilerCheckResponse(
        Long reviewId,
        boolean likelySpoiler,
        String reason) {
}