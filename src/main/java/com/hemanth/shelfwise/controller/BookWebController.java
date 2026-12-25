package com.hemanth.shelfwise.controller;

import com.hemanth.shelfwise.dto.BookResponse;
import com.hemanth.shelfwise.service.BookService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class BookWebController {

    private final BookService bookService;

    public BookWebController(BookService bookService) {
        this.bookService = bookService;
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
    public String bookDetail(@PathVariable Long id, Model model) {
        BookResponse book = bookService.getBookById(id);
        model.addAttribute("book", book);
        return "books/detail";
    }
}