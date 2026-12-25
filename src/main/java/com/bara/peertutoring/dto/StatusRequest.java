package com.bara.peertutoring.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record StatusRequest(
        @NotBlank(message = "Choose an action.")
        @Pattern(regexp = "accept|decline|complete|cancel",
                message = "Action must be accept, decline, complete or cancel.")
        String action) {
}
