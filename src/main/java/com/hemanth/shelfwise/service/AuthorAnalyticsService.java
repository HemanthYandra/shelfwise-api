package com.hemanth.shelfwise.service;

import com.hemanth.shelfwise.dto.AuthorAnalyticsResponse;
import com.hemanth.shelfwise.dto.BookAnalyticsResponse;
import com.hemanth.shelfwise.entity.Book;
import com.hemanth.shelfwise.entity.ReadingStatus;
import com.hemanth.shelfwise.entity.Role;
import com.hemanth.shelfwise.entity.User;
import com.hemanth.shelfwise.exception.ResourceNotFoundException;
import com.hemanth.shelfwise.repository.BookRepository;
import com.hemanth.shelfwise.repository.ReviewRepository;
import com.hemanth.shelfwise.repository.UserBookRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class AuthorAnalyticsService {

    private final BookRepository bookRepository;
    private final UserBookRepository userBookRepository;
    private final ReviewRepository reviewRepository;

    public AuthorAnalyticsService(
            BookRepository bookRepository,
            UserBookRepository userBookRepository,
            ReviewRepository reviewRepository) {
        this.bookRepository = bookRepository;
        this.userBookRepository = userBookRepository;
        this.reviewRepository = reviewRepository;
    }

    public AuthorAnalyticsResponse getOverallAnalytics(User currentUser) {
        Long authorId = currentUser.getId();
        List<Book> books = bookRepository.findByAddedByIdAndDeletedAtIsNull(authorId);

        Map<String, Long> statusMap = emptyStatusMap();
        long totalReaders = 0;
        for (Object[] row : userBookRepository.countByStatusForAuthor(authorId)) {
            ReadingStatus status = (ReadingStatus) row[0];
            long count = ((Number) row[1]).longValue();
            statusMap.put(status.name(), count);
            totalReaders += count;
        }

        long totalReviews = reviewRepository.countByAuthorId(authorId);
        Double avgRating = reviewRepository.findAverageRatingByAuthorId(authorId);

        String topRatedBook = null;
        double bestAvg = -1;
        String mostShelvedBook = null;
        long maxShelved = -1;

        for (Book b : books) {
            Double bAvg = reviewRepository.findAverageRatingByBookId(b.getId());
            if (bAvg != null && bAvg > bestAvg) {
                bestAvg = bAvg;
                topRatedBook = b.getTitle();
            }
            long shelved = userBookRepository.countByBookId(b.getId());
            if (shelved > maxShelved && shelved > 0) {
                maxShelved = shelved;
                mostShelvedBook = b.getTitle();
            }
        }

        return new AuthorAnalyticsResponse(
                books.size(), totalReaders, statusMap, totalReviews, avgRating, topRatedBook, mostShelvedBook);
    }

    public BookAnalyticsResponse getBookAnalytics(Long bookId, User currentUser) {
        Book book = bookRepository.findById(bookId)
                .filter(b -> b.getDeletedAt() == null)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found: " + bookId));

        boolean isOwner = book.getAddedBy() != null && book.getAddedBy().getId().equals(currentUser.getId());
        if (!isOwner && currentUser.getRole() != Role.ADMIN) {
            throw new AccessDeniedException("You can only view analytics for your own books");
        }

        Map<String, Long> statusMap = emptyStatusMap();
        long totalShelved = 0;
        for (Object[] row : userBookRepository.countByStatusForBook(bookId)) {
            ReadingStatus status = (ReadingStatus) row[0];
            long count = ((Number) row[1]).longValue();
            statusMap.put(status.name(), count);
            totalShelved += count;
        }

        Map<Integer, Long> ratingDist = new LinkedHashMap<>();
        for (int star = 1; star <= 5; star++) {
            ratingDist.put(star, 0L);
        }
        for (Object[] row : reviewRepository.countRatingDistributionForBook(bookId)) {
            int star = ((Number) row[0]).intValue();
            long count = ((Number) row[1]).longValue();
            ratingDist.put(star, count);
        }

        long totalReviews = reviewRepository.countByBookId(bookId);
        Double avgRating = reviewRepository.findAverageRatingByBookId(bookId);

        return new BookAnalyticsResponse(
                book.getId(), book.getTitle(), totalShelved, statusMap, totalReviews, avgRating, ratingDist);
    }

    private Map<String, Long> emptyStatusMap() {
        Map<String, Long> map = new LinkedHashMap<>();
        map.put("TO_READ", 0L);
        map.put("READING", 0L);
        map.put("FINISHED", 0L);
        return map;
    }
}