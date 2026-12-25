package com.bara.peertutoring.service;

import java.util.Map;

public class FieldErrorsException extends ValidationException {

    private final Map<String, String> errors;

    public FieldErrorsException(Map<String, String> errors) {
        super("Please fix the fields below.");
        this.errors = errors;
    }

    public Map<String, String> getErrors() {
        return errors;
    }
}
