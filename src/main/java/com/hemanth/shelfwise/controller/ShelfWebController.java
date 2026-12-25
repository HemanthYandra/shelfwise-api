package com.hemanth.shelfwise.controller;

import com.hemanth.shelfwise.dto.ShelfRequest;
import com.hemanth.shelfwise.entity.ReadingStatus;
import com.hemanth.shelfwise.entity.User;
import com.hemanth.shelfwise.repository.UserRepository;
import com.hemanth.shelfwise.service.ShelfService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@Controller
@RequestMapping("/shelf")
public class ShelfWebController {

    private final ShelfService shelfService;
    private final UserRepository userRepository;

    public ShelfWebController(ShelfService shelfService, UserRepository userRepository) {
        this.shelfService = shelfService;
        this.userRepository = userRepository;
    }

    private User currentUser(Principal principal) {
        if (principal == null || principal.getName() == null || principal.getName().isBlank()) {
            throw new AccessDeniedException("Authentication required");
        }
        return userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found: " + principal.getName()));
    }

    @GetMapping
    public String viewShelf(
            Principal principal,
            @RequestParam(required = false) ReadingStatus status,
            Model model) {
        User user = currentUser(principal);
        model.addAttribute("items", shelfService.getShelf(user.getId(), status));
        model.addAttribute("selectedStatus", status);
        return "shelf/list";
    }

    @PostMapping("/add")
    public String addOrUpdate(
            Principal principal,
            @RequestParam Long bookId,
            @RequestParam ReadingStatus status) {
        User user = currentUser(principal);
        ReadingStatus existing = shelfService.getUserReadingStatus(user.getId(), bookId);
        if (existing == null) {
            shelfService.addToShelf(user.getId(), new ShelfRequest(bookId, status));
        } else {
            shelfService.updateStatus(user.getId(), bookId, status);
        }
        return "redirect:/books/" + bookId;
    }

    @PostMapping("/{bookId}/status")
    public String updateStatus(
            Principal principal,
            @PathVariable Long bookId,
            @RequestParam ReadingStatus status) {
        shelfService.updateStatus(currentUser(principal).getId(), bookId, status);
        return "redirect:/shelf";
    }

    @PostMapping("/{bookId}/remove")
    public String remove(Principal principal, @PathVariable Long bookId) {
        shelfService.removeFromShelf(currentUser(principal).getId(), bookId);
        return "redirect:/shelf";
    }
}