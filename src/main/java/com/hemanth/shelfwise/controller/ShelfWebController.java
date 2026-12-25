package com.hemanth.shelfwise.controller;

import com.hemanth.shelfwise.dto.ShelfRequest;
import com.hemanth.shelfwise.entity.ReadingStatus;
import com.hemanth.shelfwise.service.ShelfService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/shelf")
public class ShelfWebController {

    private final ShelfService shelfService;

    public ShelfWebController(ShelfService shelfService) {
        this.shelfService = shelfService;
    }

    @GetMapping
    public String viewShelf(
            @RequestParam(defaultValue = "1") Long viewerUserId,
            @RequestParam(required = false) ReadingStatus status,
            Model model) {
        model.addAttribute("items", shelfService.getShelf(viewerUserId, status));
        model.addAttribute("selectedStatus", status);
        model.addAttribute("viewerUserId", viewerUserId);
        return "shelf/list";
    }

    @PostMapping("/add")
    public String addOrUpdate(
            @RequestParam(defaultValue = "1") Long viewerUserId,
            @RequestParam Long bookId,
            @RequestParam ReadingStatus status) {
        ReadingStatus existing = shelfService.getUserReadingStatus(viewerUserId, bookId);
        if (existing == null) {
            shelfService.addToShelf(viewerUserId, new ShelfRequest(bookId, status));
        } else {
            shelfService.updateStatus(viewerUserId, bookId, status);
        }
        return "redirect:/books/" + bookId + "?viewerUserId=" + viewerUserId;
    }

    @PostMapping("/{bookId}/status")
    public String updateStatus(
            @RequestParam(defaultValue = "1") Long viewerUserId,
            @PathVariable Long bookId,
            @RequestParam ReadingStatus status) {
        shelfService.updateStatus(viewerUserId, bookId, status);
        return "redirect:/shelf?viewerUserId=" + viewerUserId;
    }

    @PostMapping("/{bookId}/remove")
    public String remove(
            @RequestParam(defaultValue = "1") Long viewerUserId,
            @PathVariable Long bookId) {
        shelfService.removeFromShelf(viewerUserId, bookId);
        return "redirect:/shelf?viewerUserId=" + viewerUserId;
    }
}