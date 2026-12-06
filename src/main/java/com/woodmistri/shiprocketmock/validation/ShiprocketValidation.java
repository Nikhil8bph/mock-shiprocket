package com.woodmistri.shiprocketmock.validation;

import com.woodmistri.shiprocketmock.exception.ValidationApiException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ShiprocketValidation {

    private ShiprocketValidation() {
    }

    public static void requireNonBlank(String value, String fieldName, Map<String, List<String>> errors) {
        if (value == null || value.trim().isEmpty()) {
            errors.put(fieldName, List.of("The " + fieldName.replace('_', ' ') + " field is required."));
        }
    }

    public static void requireNonNull(Object value, String fieldName, Map<String, List<String>> errors) {
        if (value == null || (value instanceof String s && s.trim().isEmpty())) {
            errors.put(fieldName, List.of("The " + fieldName.replace('_', ' ') + " field is required."));
        }
    }

    public static void requireNonEmptyList(List<?> value, String fieldName, Map<String, List<String>> errors) {
        if (value == null || value.isEmpty()) {
            errors.put(fieldName, List.of("The " + fieldName.replace('_', ' ') + " field is required."));
        }
    }

    public static Map<String, List<String>> newErrors() {
        return new LinkedHashMap<>();
    }

    public static void throwIfAny(Map<String, List<String>> errors) {
        if (!errors.isEmpty()) {
            throw new ValidationApiException("Oops! Invalid Data.", errors);
        }
    }

    public static void throwIfAny(String message, Map<String, List<String>> errors) {
        if (!errors.isEmpty()) {
            throw new ValidationApiException(message, errors);
        }
    }
}
