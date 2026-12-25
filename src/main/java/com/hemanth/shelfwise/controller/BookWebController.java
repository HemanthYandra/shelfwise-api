package com.hemanth.shelfwise.controller;

import com.hemanth.shelfwise.dto.BookResponse;
import com.hemanth.shelfwise.dto.ReviewRequest;
import com.hemanth.shelfwise.service.BookService;
import com.hemanth.shelfwise.service.ReviewService;
import com.hemanth.shelfwise.service.ShelfService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class BookWebController {

    private final BookService bookService;
    private final ShelfService shelfService;
    private final ReviewService reviewService;

    public BookWebController(BookService bookService, ShelfService shelfService, ReviewService reviewService) {
        this.bookService = bookService;
        this.shelfService = shelfService;
        this.reviewService = reviewService;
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

    @GetMapping("/books/{id}")
    public String bookDetail(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") Long viewerUserId,
            Model model) {
        model.addAttribute("book", bookService.getBookById(id));
        model.addAttribute("viewerUserId", viewerUserId);
        model.addAttribute("readingStatus", shelfService.getUserReadingStatus(viewerUserId, id));
        model.addAttribute("averageRating", reviewService.getAverageRating(id));
        model.addAttribute("reviews", reviewService.getReviewsForBook(id, viewerUserId));
        return "books/detail";
    }

    @PostMapping("/books/{id}/reviews")
    public String submitReview(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") Long viewerUserId,
            @RequestParam int rating,
            @RequestParam String rawNotes,
            @RequestParam(defaultValue = "false") boolean hasSpoilers) {
        reviewService.createReview(viewerUserId, id, new ReviewRequest(rating, rawNotes, hasSpoilers));
        return "redirect:/books/" + id + "?viewerUserId=" + viewerUserId;
    }
}