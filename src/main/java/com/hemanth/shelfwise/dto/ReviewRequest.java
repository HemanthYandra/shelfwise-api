package com.hemanth.shelfwise.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record ReviewRequest(
        @Min(value = 1, message = "Rating must be between 1 and 5") @Max(value = 5, message = "Rating must be between 1 and 5") int rating,

        @NotBlank(message = "Review notes cannot be blank") String rawNotes,

        boolean hasSpoilers) {
}