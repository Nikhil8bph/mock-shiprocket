package com.woodmistri.shiprocketmock.exception;

import org.springframework.http.HttpStatus;

public class ForbiddenApiException extends ShiprocketApiException {

    public ForbiddenApiException(String message) {
        super(HttpStatus.FORBIDDEN, message);
    }
}
