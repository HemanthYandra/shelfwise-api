package com.hemanth.shelfwise.controller;

import com.hemanth.shelfwise.dto.AiRecommendationResponse;
import com.hemanth.shelfwise.dto.ReviewResponse;
import com.hemanth.shelfwise.dto.SpoilerCheckResponse;
import com.hemanth.shelfwise.entity.User;
import com.hemanth.shelfwise.service.AiService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class AiController {

    private final AiService aiService;

    public AiController(AiService aiService) {
        this.aiService = aiService;
    }

    @PostMapping("/reviews/{id}/polish")
    public ReviewResponse polishReview(
            @PathVariable Long id,
            @AuthenticationPrincipal User currentUser) {
        return aiService.polishReview(id, currentUser);
    }

    @PostMapping("/reviews/{id}/detect-spoilers")
    public SpoilerCheckResponse detectSpoilers(
            @PathVariable Long id,
            @AuthenticationPrincipal User currentUser) {
        return aiService.detectSpoilers(id, currentUser);
    }

    @GetMapping("/books/recommendations")
    public AiRecommendationResponse recommend(@RequestParam(defaultValue = "cozy") String mood) {
        return aiService.recommendByMood(mood);
    }
}