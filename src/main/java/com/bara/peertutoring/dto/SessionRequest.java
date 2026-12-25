package com.bara.peertutoring.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record SessionRequest(
        @NotNull(message = "Choose a tutor.")
        Long tutorId,

        @NotNull(message = "Choose a subject.")
        Long subjectId,

        @NotBlank(message = "Choose a date.")
        @Pattern(regexp = "\\d{4}-\\d{2}-\\d{2}", message = "Date must look like 2027-01-10.")
        String date,

        @NotBlank(message = "Choose a start time.")
        @Pattern(regexp = "\\d{2}:\\d{2}", message = "Time must look like 14:00.")
        String start,

        @NotBlank(message = "Choose an end time.")
        @Pattern(regexp = "\\d{2}:\\d{2}", message = "Time must look like 15:00.")
        String end) {
}
