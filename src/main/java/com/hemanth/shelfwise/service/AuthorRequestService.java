package com.hemanth.shelfwise.service;

import com.hemanth.shelfwise.dto.AuthorRequestCreate;
import com.hemanth.shelfwise.dto.AuthorRequestResponse;
import com.hemanth.shelfwise.entity.AuthorRequest;
import com.hemanth.shelfwise.entity.RequestStatus;
import com.hemanth.shelfwise.entity.Role;
import com.hemanth.shelfwise.entity.User;
import com.hemanth.shelfwise.exception.DuplicateResourceException;
import com.hemanth.shelfwise.exception.ResourceNotFoundException;
import com.hemanth.shelfwise.repository.AuthorRequestRepository;
import com.hemanth.shelfwise.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class AuthorRequestService {

    private final AuthorRequestRepository authorRequestRepository;
    private final UserRepository userRepository;

    public AuthorRequestService(AuthorRequestRepository authorRequestRepository, UserRepository userRepository) {
        this.authorRequestRepository = authorRequestRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public AuthorRequestResponse submit(User user, AuthorRequestCreate dto) {
        if (user.getRole() != Role.USER) {
            throw new DuplicateResourceException("You are already an " + user.getRole().name());
        }
        if (authorRequestRepository.existsByUserIdAndStatus(user.getId(), RequestStatus.PENDING)) {
            throw new DuplicateResourceException("You already have a pending author request");
        }

        AuthorRequest ar = new AuthorRequest();
        ar.setUser(user);
        ar.setPenName(dto.penName().trim());
        ar.setProofUrl(dto.proofUrl().trim());
        ar.setBio(dto.bio());
        ar.setStatus(RequestStatus.PENDING);
        return AuthorRequestResponse.from(authorRequestRepository.save(ar));
    }

    public List<AuthorRequestResponse> getMyRequests(Long userId) {
        return authorRequestRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(AuthorRequestResponse::from)
                .toList();
    }

    public List<AuthorRequestResponse> getByStatus(RequestStatus status) {
        return authorRequestRepository.findByStatusOrderByCreatedAtAsc(status).stream()
                .map(AuthorRequestResponse::from)
                .toList();
    }

    @Transactional
    public AuthorRequestResponse reviewRequest(Long requestId, RequestStatus decision, String adminNote) {
        if (decision != RequestStatus.APPROVED && decision != RequestStatus.REJECTED) {
            throw new IllegalArgumentException("Decision must be APPROVED or REJECTED");
        }

        AuthorRequest ar = authorRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Author request not found: " + requestId));

        if (ar.getStatus() != RequestStatus.PENDING) {
            throw new DuplicateResourceException("Request has already been reviewed");
        }

        ar.setStatus(decision);
        ar.setAdminNote(adminNote);
        ar.setReviewedAt(Instant.now());

        if (decision == RequestStatus.APPROVED) {
            User applicant = ar.getUser();
            applicant.setRole(Role.AUTHOR);
            userRepository.save(applicant);
        }

        return AuthorRequestResponse.from(authorRequestRepository.save(ar));
    }
}