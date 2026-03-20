package com.example.library.api.dto;

import com.example.library.domain.MemberStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UpdateMemberRequest(
        @NotBlank String name,
        String phone,
        String email,
        @NotNull MemberStatus status
) {
}

