package com.bara.peertutoring.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ReviewRequest(
        @NotNull(message = "Choose a rating.")
        @Min(value = 1, message = "Rating must be from 1 to 5.")
        @Max(value = 5, message = "Rating must be from 1 to 5.")
        Integer rating,

        @Size(max = 1000, message = "Comment is too long (1000 characters max).")
        String comment) {
}
