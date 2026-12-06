package com.woodmistri.shiprocketmock.exception;

import org.springframework.http.HttpStatus;

public class UnauthorizedApiException extends ShiprocketApiException {

    public UnauthorizedApiException(String message) {
        super(HttpStatus.UNAUTHORIZED, message);
    }
}
