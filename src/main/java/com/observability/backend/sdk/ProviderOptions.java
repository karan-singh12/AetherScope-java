package com.observability.backend.sdk;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProviderOptions {
    private String model;
    private Double temperature;
    private Integer maxTokens;
    private String systemPrompt;
}
