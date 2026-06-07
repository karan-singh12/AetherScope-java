package com.observability.backend.dto;

import lombok.Data;

@Data
public class ConversationRequest {
    private String provider;
    private String model;
}
