package com.example.library.api.dto;

import com.example.library.domain.PaymentChannel;
import jakarta.validation.constraints.NotNull;

public record CreatePaymentRequest(
        @NotNull PaymentChannel channel
) {
}

