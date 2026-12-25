package com.hemanth.shelfwise.repository;

import com.hemanth.shelfwise.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByBookIdOrderByCreatedAtDesc(Long bookId);

    Optional<Review> findByUserIdAndBookId(Long userId, Long bookId);

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.book.id = :bookId")
    Double findAverageRatingByBookId(@Param("bookId") Long bookId);

    @Query("SELECT r.rating, COUNT(r) FROM Review r WHERE r.book.id = :bookId GROUP BY r.rating")
    List<Object[]> countRatingDistributionForBook(@Param("bookId") Long bookId);

    @Query("SELECT COUNT(r) FROM Review r WHERE r.book.id = :bookId")
    long countByBookId(@Param("bookId") Long bookId);

    @Query("SELECT COUNT(r) FROM Review r WHERE r.book.addedBy.id = :authorId AND r.book.deletedAt IS NULL")
    long countByAuthorId(@Param("authorId") Long authorId);

    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.book.addedBy.id = :authorId AND r.book.deletedAt IS NULL")
    Double findAverageRatingByAuthorId(@Param("authorId") Long authorId);
}