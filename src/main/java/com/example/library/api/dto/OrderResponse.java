package com.example.library.api.dto;

import java.time.Instant;
import java.util.List;

public record OrderResponse(
        Long id,
        String status,
        Long totalCents,
        List<OrderItemResponse> items,
        Instant createdAt,
        Instant updatedAt
) {
}

