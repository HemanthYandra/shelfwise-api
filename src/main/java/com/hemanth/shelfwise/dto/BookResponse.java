package com.hemanth.shelfwise.dto;

import com.hemanth.shelfwise.entity.Book;
import com.hemanth.shelfwise.entity.BookStatus;
import java.time.Instant;

public record BookResponse(
        Long id,
        String title,
        String author,
        String genre,
        String isbn,
        String description,
        BookStatus status,
        Instant createdAt) {
    public static BookResponse from(Book book) {
        return new BookResponse(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getGenre(),
                book.getIsbn(),
                book.getDescription(),
                book.getStatus(),
                book.getCreatedAt());
    }
}