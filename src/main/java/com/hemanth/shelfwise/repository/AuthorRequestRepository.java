package com.hemanth.shelfwise.repository;

import com.hemanth.shelfwise.entity.AuthorRequest;
import com.hemanth.shelfwise.entity.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuthorRequestRepository extends JpaRepository<AuthorRequest, Long> {

    List<AuthorRequest> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<AuthorRequest> findByStatusOrderByCreatedAtAsc(RequestStatus status);

    boolean existsByUserIdAndStatus(Long userId, RequestStatus status);
}