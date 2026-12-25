package com.hemanth.shelfwise.dto;

import com.hemanth.shelfwise.entity.Role;

public record AuthResponse(
        String token,
        String username,
        Role role) {
}