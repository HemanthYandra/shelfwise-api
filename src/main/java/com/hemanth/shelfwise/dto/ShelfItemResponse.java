package com.hemanth.shelfwise.dto;

import com.hemanth.shelfwise.entity.ReadingStatus;
import com.hemanth.shelfwise.entity.UserBook;

import java.time.Instant;

public record ShelfItemResponse(
        Long id,
        Long bookId,
        String title,
        String author,
        String genre,
        ReadingStatus status,
        Instant addedAt) {
    public static ShelfItemResponse from(UserBook ub) {
        return new ShelfItemResponse(
                ub.getId(),
                ub.getBook().getId(),
                ub.getBook().getTitle(),
                ub.getBook().getAuthor(),
                ub.getBook().getGenre(),
                ub.getStatus(),
                ub.getAddedAt());
    }
}