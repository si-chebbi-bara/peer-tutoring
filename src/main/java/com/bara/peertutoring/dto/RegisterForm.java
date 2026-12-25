package com.bara.peertutoring.dto;

import com.bara.peertutoring.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegisterForm(
        @NotBlank(message = "Enter your full name.")
        @Size(max = 100, message = "Name is too long (100 characters max).")
        String fullName,

        @NotBlank(message = "Enter your email.")
        @Email(message = "Enter a valid email, like name@example.com.")
        @Size(max = 120, message = "Email is too long (120 characters max).")
        String email,

        @NotBlank(message = "Enter a password.")
        @Size(min = 8, max = 72, message = "Password must have 8 to 72 characters.")
        String password,

        @NotNull(message = "Choose student or tutor.")
        Role role) {
}
