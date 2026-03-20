package com.example.library.api.dto;

import com.example.library.domain.MemberStatus;

import java.time.Instant;

public record MemberResponse(
        Long id,
        String memberNo,
        String name,
        String phone,
        String email,
        MemberStatus status,
        Instant createdAt,
        Instant updatedAt
) {
}

