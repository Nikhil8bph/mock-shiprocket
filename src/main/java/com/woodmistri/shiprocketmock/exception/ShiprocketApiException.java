package com.woodmistri.shiprocketmock.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

import java.util.Collections;
import java.util.Map;

@Getter
public class ShiprocketApiException extends RuntimeException {

    private final HttpStatus httpStatus;
    private final int statusCode;
    private final Map<String, ?> errors;

    public ShiprocketApiException(HttpStatus httpStatus, String message) {
        this(httpStatus, httpStatus.value(), message, Collections.emptyMap());
    }

    public ShiprocketApiException(HttpStatus httpStatus, int statusCode, String message, Map<String, ?> errors) {
        super(message);
        this.httpStatus = httpStatus;
        this.statusCode = statusCode;
        this.errors = errors == null ? Collections.emptyMap() : errors;
    }
}
