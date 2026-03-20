package com.example.library.api.dto;

import java.time.Instant;
import java.time.LocalDate;

public record BookResponse(
        Long id,
        String isbn,
        String title,
        String author,
        String publisher,
        LocalDate publishDate,
        Integer totalCopies,
        Integer availableCopies,
        Long priceCents,
        Integer stock,
        String coverImageUrl,
        Instant createdAt,
        Instant updatedAt
) {
}

