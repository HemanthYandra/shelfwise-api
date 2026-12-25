package com.hemanth.shelfwise.controller;

import com.hemanth.shelfwise.dto.BookRequest;
import com.hemanth.shelfwise.dto.BookResponse;
import com.hemanth.shelfwise.dto.ReviewRequest;
import com.hemanth.shelfwise.entity.User;
import com.hemanth.shelfwise.repository.UserRepository;
import com.hemanth.shelfwise.service.BookService;
import com.hemanth.shelfwise.service.ReviewService;
import com.hemanth.shelfwise.service.ShelfService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
public class BookWebController {

    private final BookService bookService;
    private final ShelfService shelfService;
    private final ReviewService reviewService;
    private final UserRepository userRepository;

    public BookWebController(
            BookService bookService,
            ShelfService shelfService,
            ReviewService reviewService,
            UserRepository userRepository) {
        this.bookService = bookService;
        this.shelfService = shelfService;
        this.reviewService = reviewService;
        this.userRepository = userRepository;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/books";
    }

    @GetMapping("/books")
    public String listBooks(
            @RequestParam(required = false) String genre,
            @RequestParam(required = false) String keyword,
            @PageableDefault(size = 9, sort = "title") Pageable pageable,
            Model model) {
        Page<BookResponse> books = bookService.listApprovedBooks(genre, keyword, pageable);
        model.addAttribute("books", books);
        model.addAttribute("genre", genre == null ? "" : genre);
        model.addAttribute("keyword", keyword == null ? "" : keyword);
        return "books/list";
    }

    @GetMapping("/books/new")
    @PreAuthorize("hasAnyRole('AUTHOR','ADMIN')")
    public String showCreateBookForm(Model model) {
        if (!model.containsAttribute("bookRequest")) {
            model.addAttribute("bookRequest", new BookRequest("", "", "", "", ""));
        }
        model.addAttribute("formAction", "/books");
        model.addAttribute("pageTitle", "Submit a Book");
        return "books/form";
    }

    @PostMapping("/books")
    @PreAuthorize("hasAnyRole('AUTHOR','ADMIN')")
    public String createBook(
            @Valid @ModelAttribute("bookRequest") BookRequest request,
            BindingResult bindingResult,
            Principal principal,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("formAction", "/books");
            model.addAttribute("pageTitle", "Submit a Book");
            return "books/form";
        }

        User actor = requireUser(principal);
        BookResponse created = bookService.createBook(request, actor);
        redirectAttributes.addFlashAttribute(
                "toastMessage",
                "Submitted \"" + created.title() + "\" (" + created.status() + ").");
        return "redirect:/books";
    }

    @GetMapping("/books/{id}")
    public String bookDetail(
            @PathVariable Long id,
            Principal principal,
            Model model) {
        User currentUser = findUserOrNull(principal);
        Long viewerId = currentUser == null ? null : currentUser.getId();

        model.addAttribute("book", bookService.getBookById(id));
        model.addAttribute("currentUsername", currentUser == null ? null : currentUser.getUsername());
        model.addAttribute("readingStatus",
                viewerId == null ? null : shelfService.getUserReadingStatus(viewerId, id));
        model.addAttribute("averageRating", reviewService.getAverageRating(id));
        model.addAttribute("reviews", reviewService.getReviewsForBook(id, viewerId));
        return "books/detail";
    }

    @PostMapping("/books/{id}/reviews")
    public String submitReview(
            @PathVariable Long id,
            Principal principal,
            @RequestParam int rating,
            @RequestParam String rawNotes,
            @RequestParam(defaultValue = "false") boolean hasSpoilers) {
        User actor = requireUser(principal);
        reviewService.createReview(actor.getId(), id, new ReviewRequest(rating, rawNotes, hasSpoilers));
        return "redirect:/books/" + id;
    }

    private User findUserOrNull(Principal principal) {
        if (principal == null) {
            return null;
        }
        return userRepository.findByUsername(principal.getName()).orElse(null);
    }

    private User requireUser(Principal principal) {
        if (principal == null || principal.getName() == null || principal.getName().isBlank()) {
            throw new AccessDeniedException("Authenticated user not found");
        }
        return userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new AccessDeniedException("User not found: " + principal.getName()));
    }
}