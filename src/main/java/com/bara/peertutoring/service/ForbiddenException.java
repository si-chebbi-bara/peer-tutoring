package com.bara.peertutoring.service;

public class ForbiddenException extends ValidationException {

    public ForbiddenException(String message) {
        super(message);
    }
}
