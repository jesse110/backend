package com.example.library.api.dto;

import java.time.Instant;

public record CartItemResponse(
        Long id,
        Long bookId,
        String title,
        Long priceCents,
        Integer quantity,
        Integer stock,
        String coverImageUrl,
        Instant createdAt,
        Instant updatedAt
) {
}

