package com.example.library.api.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateMemberRequest(
        @NotBlank String memberNo,
        @NotBlank String name,
        String phone,
        String email
) {
}

