package com.hemanth.shelfwise.service;

import com.hemanth.shelfwise.dto.BookRequest;
import com.hemanth.shelfwise.dto.BookResponse;
import com.hemanth.shelfwise.entity.Book;
import com.hemanth.shelfwise.entity.BookStatus;
import com.hemanth.shelfwise.entity.Role;
import com.hemanth.shelfwise.entity.User;
import com.hemanth.shelfwise.exception.DuplicateResourceException;
import com.hemanth.shelfwise.exception.ResourceNotFoundException;
import com.hemanth.shelfwise.repository.BookRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@Transactional(readOnly = true)
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public Page<BookResponse> listApprovedBooks(String genre, String keyword, Pageable pageable) {
        String cleanGenre = (genre == null || genre.isBlank()) ? null : genre.trim();
        String cleanKeyword = (keyword == null || keyword.isBlank()) ? null : keyword.trim();
        return bookRepository.searchCatalog(BookStatus.APPROVED, cleanGenre, cleanKeyword, pageable)
                .map(BookResponse::from);
    }

    public Page<BookResponse> listBooksByStatus(BookStatus status, Pageable pageable) {
        return bookRepository.findByStatusAndDeletedAtIsNull(status, pageable)
                .map(BookResponse::from);
    }

    public BookResponse getBookById(Long id) {
        Book book = bookRepository.findByIdAndStatusAndDeletedAtIsNull(id, BookStatus.APPROVED)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));
        return BookResponse.from(book);
    }

    @Transactional
    public BookResponse createBook(BookRequest request, User creator) {
        if (creator == null) {
            throw new AccessDeniedException("Authentication required");
        }

        String isbn = normalizeIsbn(request.isbn());
        if (isbn != null && bookRepository.findByIsbn(isbn).isPresent()) {
            throw new DuplicateResourceException("A book with ISBN " + isbn + " already exists");
        }

        Book book = new Book();
        book.setTitle(request.title().trim());
        book.setAuthor(request.author().trim());
        book.setGenre(request.genre() == null ? null : request.genre().trim());
        book.setIsbn(isbn);
        book.setDescription(request.description());
        book.setAddedBy(creator);
        book.setStatus(creator.getRole() == Role.ADMIN ? BookStatus.APPROVED : BookStatus.PENDING);
        return BookResponse.from(bookRepository.save(book));
    }

    @Transactional
    public BookResponse updateBook(Long id, BookRequest request, User actor) {
        if (actor == null) {
            throw new AccessDeniedException("Authentication required");
        }

        Book book = bookRepository.findById(id)
                .filter(b -> b.getDeletedAt() == null)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));

        boolean isAdmin = actor.getRole() == Role.ADMIN;
        boolean isOwner = book.getAddedBy() != null && book.getAddedBy().getId().equals(actor.getId());
        if (!isAdmin && !isOwner) {
            throw new AccessDeniedException("You can only update your own submitted books");
        }

        String isbn = normalizeIsbn(request.isbn());
        if (isbn != null && !isbn.equals(book.getIsbn()) && bookRepository.findByIsbn(isbn).isPresent()) {
            throw new DuplicateResourceException("A book with ISBN " + isbn + " already exists");
        }

        book.setTitle(request.title().trim());
        book.setAuthor(request.author().trim());
        book.setGenre(request.genre() == null ? null : request.genre().trim());
        book.setIsbn(isbn);
        book.setDescription(request.description());

        if (!isAdmin) {
            book.setStatus(BookStatus.PENDING);
        }

        return BookResponse.from(bookRepository.save(book));
    }

    @Transactional
    public void softDeleteBook(Long id) {
        Book book = bookRepository.findById(id)
                .filter(b -> b.getDeletedAt() == null)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));
        book.setDeletedAt(Instant.now());
        bookRepository.save(book);
    }

    @Transactional
    public BookResponse approveBook(Long id) {
        Book book = bookRepository.findById(id)
                .filter(b -> b.getDeletedAt() == null)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));
        book.setStatus(BookStatus.APPROVED);
        return BookResponse.from(bookRepository.save(book));
    }

    @Transactional
    public BookResponse rejectBook(Long id) {
        Book book = bookRepository.findById(id)
                .filter(b -> b.getDeletedAt() == null)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));
        book.setStatus(BookStatus.REJECTED);
        return BookResponse.from(bookRepository.save(book));
    }

    private String normalizeIsbn(String isbn) {
        if (isbn == null || isbn.isBlank()) {
            return null;
        }
        return isbn.trim();
    }
}