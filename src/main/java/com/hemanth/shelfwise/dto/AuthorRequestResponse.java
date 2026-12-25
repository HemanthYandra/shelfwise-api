package com.hemanth.shelfwise.dto;

import com.hemanth.shelfwise.entity.AuthorRequest;
import com.hemanth.shelfwise.entity.RequestStatus;

import java.time.Instant;

public record AuthorRequestResponse(
        Long id,
        String username,
        String penName,
        String proofUrl,
        String bio,
        RequestStatus status,
        String adminNote,
        Instant createdAt,
        Instant reviewedAt) {
    public static AuthorRequestResponse from(AuthorRequest ar) {
        return new AuthorRequestResponse(
                ar.getId(),
                ar.getUser().getUsername(),
                ar.getPenName(),
                ar.getProofUrl(),
                ar.getBio(),
                ar.getStatus(),
                ar.getAdminNote(),
                ar.getCreatedAt(),
                ar.getReviewedAt());
    }
}