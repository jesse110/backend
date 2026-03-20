package com.example.library.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record BorrowRequest(
        @NotNull Long bookId,
        @NotNull Long memberId,
        @Min(1) Integer days
) {
}

