package com.hemanth.shelfwise.service;

import com.hemanth.shelfwise.dto.AiRecommendationResponse;
import com.hemanth.shelfwise.dto.ReviewResponse;
import com.hemanth.shelfwise.dto.SpoilerCheckResponse;
import com.hemanth.shelfwise.entity.Book;
import com.hemanth.shelfwise.entity.BookStatus;
import com.hemanth.shelfwise.entity.Review;
import com.hemanth.shelfwise.entity.User;
import com.hemanth.shelfwise.exception.AiUnavailableException;
import com.hemanth.shelfwise.exception.ResourceNotFoundException;
import com.hemanth.shelfwise.repository.BookRepository;
import com.hemanth.shelfwise.repository.ReviewRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class AiService {

    private final ReviewRepository reviewRepository;
    private final BookRepository bookRepository;
    private final String apiKey;
    private final String model;
    private final RestClient restClient;

    public AiService(
            ReviewRepository reviewRepository,
            BookRepository bookRepository,
            @Value("${shelfwise.ai.api-key:}") String apiKey,
            @Value("${shelfwise.ai.base-url:https://integrate.api.nvidia.com/v1}") String baseUrl,
            @Value("${shelfwise.ai.model:meta/llama-3.1-8b-instruct}") String model) {
        this.reviewRepository = reviewRepository;
        this.bookRepository = bookRepository;
        this.apiKey = apiKey == null ? "" : apiKey.trim();
        this.model = model;
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    @Transactional
    public ReviewResponse polishReview(Long reviewId, User currentUser) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found: " + reviewId));

        if (!review.getUser().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("You can only polish your own reviews");
        }

        String prompt = "Polish this short book review into 2-3 crisp sentences with no extra commentary:\n"
                + review.getRawNotes();
        String polished = callChatCompletion(prompt).trim();

        review.setPolishedReview(polished);
        review.setTagline("AI-polished review");
        review.setMoodTags(Set.of("polished"));
        return ReviewResponse.full(reviewRepository.save(review));
    }

    public SpoilerCheckResponse detectSpoilers(Long reviewId, User currentUser) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found: " + reviewId));

        if (!review.getUser().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("You can only check your own reviews");
        }

        String prompt = "Does this book review contain plot spoilers? Reply with YES or NO on the first line, "
                + "then a one-sentence reason.\nReview: " + review.getRawNotes();
        String answer = callChatCompletion(prompt).trim();
        boolean isSpoiler = answer.toUpperCase().startsWith("YES");
        return new SpoilerCheckResponse(reviewId, isSpoiler, answer);
    }

    public AiRecommendationResponse recommendByMood(String mood) {
        List<Book> catalog = bookRepository.searchCatalog(BookStatus.APPROVED, null, null, PageRequest.of(0, 20))
                .getContent();
        StringBuilder titles = new StringBuilder();
        for (Book b : catalog) {
            titles.append("- ").append(b.getTitle()).append(" by ").append(b.getAuthor()).append("\n");
        }

        String prompt = "From this catalog, recommend 2 books for a reader feeling '" + mood
                + "' and explain briefly why:\n" + titles;
        String reply = callChatCompletion(prompt).trim();
        return new AiRecommendationResponse(mood, reply);
    }

    @SuppressWarnings("unchecked")
    private String callChatCompletion(String userPrompt) {
        if (apiKey.isEmpty()) {
            throw new AiUnavailableException(
                    "AI features are unavailable because AI_API_KEY is not configured.");
        }

        Map<String, Object> body = Map.of(
                "model", model,
                "messages", List.of(Map.of("role", "user", "content", userPrompt)),
                "temperature", 0.5);

        Map<String, Object> response = restClient.post()
                .uri("/chat/completions")
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .body(body)
                .retrieve()
                .body(Map.class);

        if (response == null || !(response.get("choices") instanceof List<?> choices) || choices.isEmpty()) {
            throw new AiUnavailableException("AI provider returned an empty response.");
        }

        Map<String, Object> first = (Map<String, Object>) choices.get(0);
        Map<String, Object> message = (Map<String, Object>) first.get("message");
        return String.valueOf(message.get("content"));
    }
}