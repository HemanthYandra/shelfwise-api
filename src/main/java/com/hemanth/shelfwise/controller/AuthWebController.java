package com.hemanth.shelfwise.controller;

import com.hemanth.shelfwise.dto.RegisterRequest;
import com.hemanth.shelfwise.exception.DuplicateResourceException;
import com.hemanth.shelfwise.service.AuthService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthWebController {

    private final AuthService authService;

    public AuthWebController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(
            @RequestParam String username,
            @RequestParam String email,
            @RequestParam String password,
            Model model) {
        try {
            authService.register(new RegisterRequest(username, email, password));
            return "redirect:/login?registered";
        } catch (DuplicateResourceException ex) {
            model.addAttribute("error", ex.getMessage());
            return "auth/register";
        }
    }
}