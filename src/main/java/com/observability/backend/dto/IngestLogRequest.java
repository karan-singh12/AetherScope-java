package com.observability.backend.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class IngestLogRequest {
    @NotBlank(message = "conversationId is required")
    private String conversationId;

    @NotBlank(message = "provider is required")
    private String provider;

    @NotBlank(message = "model is required")
    private String model;

    @NotNull(message = "latency is required")
    @Min(value = 0, message = "latency must be non-negative")
    private Integer latency;

    @NotNull(message = "promptTokens is required")
    @Min(value = 0, message = "promptTokens must be non-negative")
    private Integer promptTokens;

    @NotNull(message = "completionTokens is required")
    @Min(value = 0, message = "completionTokens must be non-negative")
    private Integer completionTokens;

    @NotNull(message = "totalTokens is required")
    @Min(value = 0, message = "totalTokens must be non-negative")
    private Integer totalTokens;

    @NotBlank(message = "status is required")
    @Pattern(regexp = "^(success|error)$", message = "status must be success or error")
    private String status;

    private String inputPreview;
    private String outputPreview;
    private String errorMessage;
}
