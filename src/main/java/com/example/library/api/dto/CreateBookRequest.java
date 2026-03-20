package com.example.library.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record CreateBookRequest(
        @NotBlank String isbn,
        @NotBlank String title,
        @NotBlank String author,
        String publisher,
        LocalDate publishDate,
        @NotNull @Min(1) Integer totalCopies,
        @NotNull @Min(0) Long priceCents,
        @NotNull @Min(0) Integer stock,
        String coverImageUrl
) {
}

