package com.bara.peertutoring.service;

public class NotFoundException extends ValidationException {

    public NotFoundException(String message) {
        super(message);
    }
}
