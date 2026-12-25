package com.hemanth.shelfwise.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AuthorRequestCreate(
        @NotBlank @Size(max = 150) String penName,
        @NotBlank @Size(max = 500) String proofUrl,
        String bio) {
}