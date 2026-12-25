package com.hemanth.shelfwise.controller;

import com.hemanth.shelfwise.dto.ShelfItemResponse;
import com.hemanth.shelfwise.dto.ShelfRequest;
import com.hemanth.shelfwise.entity.ReadingStatus;
import com.hemanth.shelfwise.service.ShelfService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
            @RequestParam(defaultValue = "1") Long userId,
            @RequestParam(required = false) ReadingStatus status) {
        return shelfService.getShelf(userId, status);
    }

    @PostMapping
    public ResponseEntity<ShelfItemResponse> addToShelf(
            @RequestParam(defaultValue = "1") Long userId,
            @Valid @RequestBody ShelfRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(shelfService.addToShelf(userId, request));
    }

    @PatchMapping("/{bookId}")
    public ShelfItemResponse updateStatus(
            @RequestParam(defaultValue = "1") Long userId,
            @PathVariable Long bookId,
            @RequestParam ReadingStatus status) {
        return shelfService.updateStatus(userId, bookId, status);
    }

    @DeleteMapping("/{bookId}")
    public ResponseEntity<Void> removeFromShelf(
            @RequestParam(defaultValue = "1") Long userId,
            @PathVariable Long bookId) {
        shelfService.removeFromShelf(userId, bookId);
        return ResponseEntity.noContent().build();
    }
}