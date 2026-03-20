package com.example.library.api.dto;

import java.time.Instant;

public record PaymentResponse(
        Long id,
        Long orderId,
        String channel,
        String status,
        String qrPayload,
        String qrCodeDataUrl,
        Instant createdAt,
        Instant paidAt
) {
}

