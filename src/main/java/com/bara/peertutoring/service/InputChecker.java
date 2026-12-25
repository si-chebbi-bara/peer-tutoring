package com.bara.peertutoring.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

@ApplicationScoped
public class InputChecker {

    @Inject
    private Validator validator;

    public void check(Object input) {
        if (input == null) {
            throw new ValidationException("Request body is required.");
        }
        Set<ConstraintViolation<Object>> violations = validator.validate(input);
        if (violations.isEmpty()) {
            return;
        }
        Map<String, String> errors = new TreeMap<>();
        for (ConstraintViolation<Object> v : violations) {
            errors.putIfAbsent(v.getPropertyPath().toString(), v.getMessage());
        }
        throw new FieldErrorsException(errors);
    }
}
