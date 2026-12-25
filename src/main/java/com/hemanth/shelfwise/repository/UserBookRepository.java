package com.hemanth.shelfwise.repository;

import com.hemanth.shelfwise.entity.ReadingStatus;
import com.hemanth.shelfwise.entity.UserBook;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserBookRepository extends JpaRepository<UserBook, Long> {

    Optional<UserBook> findByUserIdAndBookId(Long userId, Long bookId);

    List<UserBook> findByUserId(Long userId);

    List<UserBook> findByUserIdAndStatus(Long userId, ReadingStatus status);

    @Query("SELECT ub.status, COUNT(ub) FROM UserBook ub WHERE ub.book.id = :bookId GROUP BY ub.status")
    List<Object[]> countByStatusForBook(@Param("bookId") Long bookId);

    @Query("SELECT ub.status, COUNT(ub) FROM UserBook ub WHERE ub.book.addedBy.id = :authorId AND ub.book.deletedAt IS NULL GROUP BY ub.status")
    List<Object[]> countByStatusForAuthor(@Param("authorId") Long authorId);

    @Query("SELECT COUNT(ub) FROM UserBook ub WHERE ub.book.id = :bookId")
    long countByBookId(@Param("bookId") Long bookId);
}