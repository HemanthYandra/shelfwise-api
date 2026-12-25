package com.hemanth.shelfwise.controller;

import com.hemanth.shelfwise.dto.AuthorAnalyticsResponse;
import com.hemanth.shelfwise.dto.BookAnalyticsResponse;
import com.hemanth.shelfwise.entity.User;
import com.hemanth.shelfwise.service.AuthorAnalyticsService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/author")
public class AuthorAnalyticsController {

    private final AuthorAnalyticsService analyticsService;

    public AuthorAnalyticsController(AuthorAnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/analytics")
    public AuthorAnalyticsResponse overall(@AuthenticationPrincipal User currentUser) {
        return analyticsService.getOverallAnalytics(currentUser);
    }

    @GetMapping("/books/{bookId}/analytics")
    public BookAnalyticsResponse perBook(
            @PathVariable Long bookId,
            @AuthenticationPrincipal User currentUser) {
        return analyticsService.getBookAnalytics(bookId, currentUser);
    }
}