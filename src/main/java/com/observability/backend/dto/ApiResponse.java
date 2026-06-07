package com.observability.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.ResponseEntity;
import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {
    private boolean success;
    private int statusCode;
    private String message;
    private T data;
    private Object errors;
    private Meta meta;
    private String timestamp;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Meta {
        private String requestId;
        private String version;
    }

    public static <T> ResponseEntity<ApiResponse<T>> success(String message, T data) {
        return create(true, 200, message, data, null);
    }

    public static <T> ResponseEntity<ApiResponse<T>> created(String message, T data) {
        return create(true, 201, message, data, null);
    }

    public static ResponseEntity<ApiResponse<Void>> noContent(String message) {
        return create(true, 204, message, null, null);
    }

    public static <T> ResponseEntity<ApiResponse<T>> error(String message, int statusCode, Object errors) {
        return create(false, statusCode, message, null, errors);
    }

    public static <T> ResponseEntity<ApiResponse<T>> validationError(String message, Object errors) {
        return create(false, 422, message, null, errors);
    }

    public static <T> ResponseEntity<ApiResponse<T>> unauthorized(String message) {
        return create(false, 401, message, null, null);
    }

    public static <T> ResponseEntity<ApiResponse<T>> forbidden(String message) {
        return create(false, 403, message, null, null);
    }

    public static <T> ResponseEntity<ApiResponse<T>> notFound(String message) {
        return create(false, 404, message, null, null);
    }

    private static <T> ResponseEntity<ApiResponse<T>> create(boolean success, int statusCode, String message, T data, Object errors) {
        ApiResponse<T> response = ApiResponse.<T>builder()
                .success(success)
                .statusCode(statusCode)
                .message(message)
                .data(data)
                .errors(errors)
                .meta(Meta.builder()
                        .requestId(UUID.randomUUID().toString())
                        .version("1.0.0")
                        .build())
                .timestamp(Instant.now().toString())
                .build();
        return ResponseEntity.status(statusCode).body(response);
    }
}
