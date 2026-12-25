package com.hemanth.shelfwise.controller;

import com.hemanth.shelfwise.dto.BookResponse;
import com.hemanth.shelfwise.service.OpenLibraryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/books")
public class AdminBookController {

    private final OpenLibraryService openLibraryService;

    public AdminBookController(OpenLibraryService openLibraryService) {
        this.openLibraryService = openLibraryService;
    }

    @PostMapping("/import")
    public ResponseEntity<BookResponse> importBookByIsbn(@RequestParam String isbn) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(openLibraryService.importByIsbn(isbn));
    }
}