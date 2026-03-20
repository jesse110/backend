package com.example.library.api.dto;

import com.example.library.domain.LoanStatus;

import java.time.Instant;
import java.time.LocalDate;

public record LoanResponse(
        Long id,
        Long bookId,
        String bookTitle,
        Long memberId,
        String memberName,
        LocalDate loanDate,
        LocalDate dueDate,
        LocalDate returnDate,
        LoanStatus status,
        Instant createdAt,
        Instant updatedAt
) {
}

