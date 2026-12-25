package com.hemanth.shelfwise.controller;

import com.hemanth.shelfwise.dto.BookRequest;
import com.hemanth.shelfwise.dto.BookResponse;
import com.hemanth.shelfwise.entity.User;
import com.hemanth.shelfwise.service.BookService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    public Page<BookResponse> listBooks(
            @RequestParam(required = false) String genre,
            @RequestParam(required = false) String keyword,
            @PageableDefault(size = 10, sort = "title") Pageable pageable) {
        return bookService.listApprovedBooks(genre, keyword, pageable);
    }

    @GetMapping("/{id}")
    public BookResponse getBook(@PathVariable Long id) {
        return bookService.getBookById(id);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('AUTHOR','ADMIN')")
    public ResponseEntity<BookResponse> createBook(
            @AuthenticationPrincipal User currentUser,
            @Valid @RequestBody BookRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(bookService.createBook(request, currentUser));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('AUTHOR','ADMIN')")
    public BookResponse updateBook(
            @PathVariable Long id,
            @AuthenticationPrincipal User currentUser,
            @Valid @RequestBody BookRequest request) {
        return bookService.updateBook(id, request, currentUser);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteBook(@PathVariable Long id) {
        bookService.softDeleteBook(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public BookResponse approveBook(@PathVariable Long id) {
        return bookService.approveBook(id);
    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    public BookResponse rejectBook(@PathVariable Long id) {
        return bookService.rejectBook(id);
    }
}