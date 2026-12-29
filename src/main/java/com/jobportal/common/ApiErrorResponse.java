package com.jobportal.common;

import java.time.LocalDateTime;
import java.util.Map;

public record ApiErrorResponse(
        boolean success,
        String message,
        Map<String, String> errors,
        LocalDateTime timestamp
) {
    public static ApiErrorResponse of(String message, Map<String, String> errors) {
        return new ApiErrorResponse(false, message, errors, LocalDateTime.now());
    }
}