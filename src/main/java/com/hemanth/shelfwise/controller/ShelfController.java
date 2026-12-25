package com.hemanth.shelfwise.controller;

import com.hemanth.shelfwise.dto.ShelfItemResponse;
import com.hemanth.shelfwise.dto.ShelfRequest;
import com.hemanth.shelfwise.entity.ReadingStatus;
import com.hemanth.shelfwise.entity.User;
import com.hemanth.shelfwise.service.ShelfService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/shelf")
public class ShelfController {

    private final ShelfService shelfService;

    public ShelfController(ShelfService shelfService) {
        this.shelfService = shelfService;
    }

    @GetMapping
    public List<ShelfItemResponse> getShelf(
            @AuthenticationPrincipal User currentUser,
            @RequestParam(required = false) ReadingStatus status) {
        User actor = requireAuthenticatedUser(currentUser);
        return shelfService.getShelf(actor.getId(), status);
    }

    @PostMapping
    public ResponseEntity<ShelfItemResponse> addToShelf(
            @AuthenticationPrincipal User currentUser,
            @Valid @RequestBody ShelfRequest request) {
        User actor = requireAuthenticatedUser(currentUser);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(shelfService.addToShelf(actor.getId(), request));
    }

    @PatchMapping("/{bookId}")
    public ShelfItemResponse updateStatus(
            @AuthenticationPrincipal User currentUser,
            @PathVariable Long bookId,
            @RequestParam ReadingStatus status) {
        User actor = requireAuthenticatedUser(currentUser);
        return shelfService.updateStatus(actor.getId(), bookId, status);
    }

    @DeleteMapping("/{bookId}")
    public ResponseEntity<Void> removeFromShelf(
            @AuthenticationPrincipal User currentUser,
            @PathVariable Long bookId) {
        User actor = requireAuthenticatedUser(currentUser);
        shelfService.removeFromShelf(actor.getId(), bookId);
        return ResponseEntity.noContent().build();
    }

    private User requireAuthenticatedUser(User currentUser) {
        if (currentUser == null) {
            throw new AccessDeniedException("Authentication required");
        }
        return currentUser;
    }
}