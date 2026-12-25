package com.hemanth.shelfwise.dto;

import com.hemanth.shelfwise.entity.ReadingStatus;
import jakarta.validation.constraints.NotNull;

public record ShelfRequest(
        @NotNull(message = "bookId is required") Long bookId,

        @NotNull(message = "status is required") ReadingStatus status) {
}