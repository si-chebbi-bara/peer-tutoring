package com.bara.peertutoring.dto;

import java.util.Map;

public record ErrorDto(String message, Map<String, String> errors) {

    public ErrorDto(String message) {
        this(message, null);
    }
}
