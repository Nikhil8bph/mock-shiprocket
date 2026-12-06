package com.woodmistri.shiprocketmock.exception;

import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Map;

public class ValidationApiException extends ShiprocketApiException {

    public ValidationApiException(String message, Map<String, List<String>> errors) {
        super(HttpStatus.UNPROCESSABLE_ENTITY, 422, message, errors);
    }

    public ValidationApiException(String field, String fieldError) {
        super(HttpStatus.UNPROCESSABLE_ENTITY, 422, "Oops! Invalid Data.", Map.of(field, List.of(fieldError)));
    }
}
