package com.hemanth.shelfwise.controller;

import com.hemanth.shelfwise.dto.AuthorRequestResponse;
import com.hemanth.shelfwise.entity.RequestStatus;
import com.hemanth.shelfwise.service.AuthorRequestService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AuthorRequestService authorRequestService;

    public AdminController(AuthorRequestService authorRequestService) {
        this.authorRequestService = authorRequestService;
    }

    @GetMapping("/author-requests")
    public List<AuthorRequestResponse> listRequests(
            @RequestParam(defaultValue = "PENDING") RequestStatus status) {
        return authorRequestService.getByStatus(status);
    }

    @PatchMapping("/author-requests/{id}")
    public AuthorRequestResponse reviewRequest(
            @PathVariable Long id,
            @RequestParam RequestStatus decision,
            @RequestParam(required = false) String adminNote) {
        return authorRequestService.reviewRequest(id, decision, adminNote);
    }
}