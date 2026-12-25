package com.hemanth.shelfwise.service;

import com.hemanth.shelfwise.dto.BookResponse;
import com.hemanth.shelfwise.entity.Book;
import com.hemanth.shelfwise.entity.BookStatus;
import com.hemanth.shelfwise.exception.DuplicateResourceException;
import com.hemanth.shelfwise.exception.ResourceNotFoundException;
import com.hemanth.shelfwise.repository.BookRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class OpenLibraryService {

    private final BookRepository bookRepository;
    private final RestClient restClient;

    public OpenLibraryService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
        this.restClient = RestClient.builder()
                .baseUrl("https://openlibrary.org")
                .build();
    }

    @Transactional
    @SuppressWarnings("unchecked")
    public BookResponse importByIsbn(String rawIsbn) {
        String isbn = rawIsbn == null ? "" : rawIsbn.replace("-", "").trim();
        if (isbn.isEmpty()) {
            throw new IllegalArgumentException("ISBN is required");
        }

        Optional<Book> existing = bookRepository.findByIsbn(isbn);
        if (existing.isPresent()) {
            Book book = existing.get();
            if (book.getDeletedAt() == null) {
                throw new DuplicateResourceException("A book with ISBN " + isbn + " already exists");
            }
            book.setDeletedAt(null);
            book.setStatus(BookStatus.APPROVED);
            return BookResponse.from(bookRepository.save(book));
        }

        String bibKey = "ISBN:" + isbn;
        Map<String, Object> response = restClient.get()
                .uri("/api/books?bibkeys={key}&format=json&jscmd=data", bibKey)
                .retrieve()
                .body(Map.class);

        if (response == null || !response.containsKey(bibKey)) {
            throw new ResourceNotFoundException("No book found on Open Library for ISBN: " + isbn);
        }

        Map<String, Object> data = (Map<String, Object>) response.get(bibKey);
        String title = (String) data.getOrDefault("title", "Untitled");

        String author = "Unknown Author";
        Object authorsObj = data.get("authors");
        if (authorsObj instanceof List<?> authors && !authors.isEmpty() && authors.get(0) instanceof Map<?, ?> first) {
            Object name = first.get("name");
            if (name != null) {
                author = name.toString();
            }
        }

        String description = null;
        Object notesObj = data.get("notes");
        if (notesObj instanceof String notes) {
            description = notes;
        }

        Book book = new Book();
        book.setTitle(title);
        book.setAuthor(author);
        book.setIsbn(isbn);
        book.setDescription(description);
        book.setStatus(BookStatus.APPROVED);
        return BookResponse.from(bookRepository.save(book));
    }
}