package com.hemanth.shelfwise.service;

import com.hemanth.shelfwise.dto.ShelfItemResponse;
import com.hemanth.shelfwise.dto.ShelfRequest;
import com.hemanth.shelfwise.entity.Book;
import com.hemanth.shelfwise.entity.BookStatus;
import com.hemanth.shelfwise.entity.ReadingStatus;
import com.hemanth.shelfwise.entity.User;
import com.hemanth.shelfwise.entity.UserBook;
import com.hemanth.shelfwise.exception.DuplicateResourceException;
import com.hemanth.shelfwise.exception.ResourceNotFoundException;
import com.hemanth.shelfwise.repository.BookRepository;
import com.hemanth.shelfwise.repository.UserBookRepository;
import com.hemanth.shelfwise.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ShelfService {

    private final UserBookRepository userBookRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    public ShelfService(UserBookRepository userBookRepository, BookRepository bookRepository,
            UserRepository userRepository) {
        this.userBookRepository = userBookRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
    }

    public List<ShelfItemResponse> getShelf(Long userId, ReadingStatus status) {
        List<UserBook> items = (status == null)
                ? userBookRepository.findByUserId(userId)
                : userBookRepository.findByUserIdAndStatus(userId, status);
        return items.stream().map(ShelfItemResponse::from).toList();
    }

    @Transactional
    public ShelfItemResponse addToShelf(Long userId, ShelfRequest request) {
        if (userBookRepository.findByUserIdAndBookId(userId, request.bookId()).isPresent()) {
            throw new DuplicateResourceException("Book is already on your shelf");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        Book book = bookRepository.findByIdAndStatusAndDeletedAtIsNull(request.bookId(), BookStatus.APPROVED)
                .orElseThrow(
                        () -> new ResourceNotFoundException("Approved book not found with id: " + request.bookId()));

        UserBook ub = new UserBook();
        ub.setUser(user);
        ub.setBook(book);
        ub.setStatus(request.status());
        return ShelfItemResponse.from(userBookRepository.save(ub));
    }

    @Transactional
    public ShelfItemResponse updateStatus(Long userId, Long bookId, ReadingStatus status) {
        UserBook ub = userBookRepository.findByUserIdAndBookId(userId, bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found on your shelf: " + bookId));
        ub.setStatus(status);
        return ShelfItemResponse.from(userBookRepository.save(ub));
    }

    @Transactional
    public void removeFromShelf(Long userId, Long bookId) {
        UserBook ub = userBookRepository.findByUserIdAndBookId(userId, bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found on your shelf: " + bookId));
        userBookRepository.delete(ub);
    }

    public ReadingStatus getUserReadingStatus(Long userId, Long bookId) {
        return userBookRepository.findByUserIdAndBookId(userId, bookId)
                .map(ub -> ub.getStatus())
                .orElse(null);
    }
}