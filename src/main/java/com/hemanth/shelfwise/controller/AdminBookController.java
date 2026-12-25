package com.hemanth.shelfwise.controller;

import com.hemanth.shelfwise.dto.BookResponse;
import com.hemanth.shelfwise.entity.BookStatus;
import com.hemanth.shelfwise.service.BookService;
import com.hemanth.shelfwise.service.OpenLibraryService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/books")
@PreAuthorize("hasRole('ADMIN')")
public class AdminBookController {

    private final OpenLibraryService openLibraryService;
    private final BookService bookService;

    public AdminBookController(OpenLibraryService openLibraryService, BookService bookService) {
        this.openLibraryService = openLibraryService;
        this.bookService = bookService;
    }

    @GetMapping
    public Page<BookResponse> listBooksByStatus(
            @RequestParam(defaultValue = "PENDING") BookStatus status,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return bookService.listBooksByStatus(status, pageable);
    }

    @PostMapping("/{id}/approve")
    public BookResponse approveBook(@PathVariable Long id) {
        return bookService.approveBook(id);
    }

    @PostMapping("/{id}/reject")
    public BookResponse rejectBook(@PathVariable Long id) {
        return bookService.rejectBook(id);
    }

    @PostMapping("/import")
    public ResponseEntity<BookResponse> importBookByIsbn(@RequestParam String isbn) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(openLibraryService.importByIsbn(isbn));
    }
}