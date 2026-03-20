package com.example.library.api.dto;

public record OrderItemResponse(
        Long id,
        Long bookId,
        String title,
        Long unitPriceCents,
        Integer quantity,
        String coverImageUrl
) {
}

