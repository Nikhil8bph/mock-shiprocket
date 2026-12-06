package com.woodmistri.shiprocketmock.exception;

import org.springframework.http.HttpStatus;

public class ResourceNotFoundException extends ShiprocketApiException {

    public ResourceNotFoundException(String message) {
        super(HttpStatus.NOT_FOUND, message);
    }
}
