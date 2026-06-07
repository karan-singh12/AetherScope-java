package com.observability.backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ChatRequest {
    private String conversationId;

    @NotBlank(message = "Prompt is required")
    private String prompt;
}
