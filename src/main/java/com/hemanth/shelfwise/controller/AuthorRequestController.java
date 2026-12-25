package com.hemanth.shelfwise.controller;

import com.hemanth.shelfwise.dto.AuthorRequestCreate;
import com.hemanth.shelfwise.dto.AuthorRequestResponse;
import com.hemanth.shelfwise.entity.User;
import com.hemanth.shelfwise.service.AuthorRequestService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/author-requests")
public class AuthorRequestController {

    private final AuthorRequestService authorRequestService;

    public AuthorRequestController(AuthorRequestService authorRequestService) {
        this.authorRequestService = authorRequestService;
    }

    @PostMapping
    public ResponseEntity<AuthorRequestResponse> submit(
            @AuthenticationPrincipal User currentUser,
            @Valid @RequestBody AuthorRequestCreate dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(authorRequestService.submit(currentUser, dto));
    }

    @GetMapping("/me")
    public List<AuthorRequestResponse> myRequests(@AuthenticationPrincipal User currentUser) {
        return authorRequestService.getMyRequests(currentUser.getId());
    }
}