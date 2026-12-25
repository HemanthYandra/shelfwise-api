package com.hemanth.shelfwise.controller;

import com.hemanth.shelfwise.entity.User;
import com.hemanth.shelfwise.repository.BookRepository;
import com.hemanth.shelfwise.repository.UserRepository;
import com.hemanth.shelfwise.service.AuthorAnalyticsService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.security.Principal;

@Controller
@RequestMapping("/author")
public class AuthorWebController {

    private final AuthorAnalyticsService analyticsService;
    private final UserRepository userRepository;
    private final BookRepository bookRepository;

    public AuthorWebController(
            AuthorAnalyticsService analyticsService,
            UserRepository userRepository,
            BookRepository bookRepository) {
        this.analyticsService = analyticsService;
        this.userRepository = userRepository;
        this.bookRepository = bookRepository;
    }

    @GetMapping("/dashboard")
    public String dashboard(Principal principal, Model model) {
        User user = userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found"));
        model.addAttribute("analytics", analyticsService.getOverallAnalytics(user));
        model.addAttribute("books", bookRepository.findByAddedByIdAndDeletedAtIsNull(user.getId()));
        return "author/dashboard";
    }
}