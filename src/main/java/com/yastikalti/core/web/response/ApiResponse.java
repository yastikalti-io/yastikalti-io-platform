package com.yastikalti.core.web.response;

import java.time.Instant;
import java.util.List;

public record ApiResponse<T>(
        boolean success,
        T data,
        ErrorDetails error,
        String correlationId,
        Instant timestamp
) {

    public static <T> ApiResponse<T> success(T data, String correlationId) {
        return new ApiResponse<>(true, data, null, correlationId, Instant.now());
    }

    public static <T> ApiResponse<T> error(ErrorDetails error, String correlationId) {
        return new ApiResponse<>(false, null, error, correlationId, Instant.now());
    }

    public record ErrorDetails(
            String code,
            String message,
            List<FieldViolation> fieldErrors
    ) {
        public static ErrorDetails of(String code, String message) {
            return new ErrorDetails(code, message, List.of());
        }

        public static ErrorDetails withFieldErrors(String code, String message, List<FieldViolation> fieldErrors) {
            return new ErrorDetails(code, message, fieldErrors);
        }
    }

    public record FieldViolation(
            String field,
            String message
    ) {
    }
}
