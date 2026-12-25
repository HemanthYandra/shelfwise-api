package com.hemanth.shelfwise.repository;

import com.hemanth.shelfwise.entity.Book;
import com.hemanth.shelfwise.entity.BookStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long> {

    Optional<Book> findByIsbn(String isbn);

    Optional<Book> findByIdAndStatusAndDeletedAtIsNull(Long id, BookStatus status);

    List<Book> findByAddedByIdAndDeletedAtIsNull(Long authorUserId);

    Page<Book> findByStatusAndDeletedAtIsNull(BookStatus status, Pageable pageable);

    @Query("""
            SELECT b FROM Book b
            WHERE b.status = :status
              AND b.deletedAt IS NULL
              AND (:genre IS NULL OR LOWER(b.genre) = LOWER(:genre))
              AND (:keyword IS NULL OR LOWER(b.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(b.author) LIKE LOWER(CONCAT('%', :keyword, '%')))
            """)
    Page<Book> searchCatalog(
            @Param("status") BookStatus status,
            @Param("genre") String genre,
            @Param("keyword") String keyword,
            Pageable pageable);
}