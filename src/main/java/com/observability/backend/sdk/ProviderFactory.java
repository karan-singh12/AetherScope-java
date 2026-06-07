package com.observability.backend.sdk;

import com.observability.backend.sdk.providers.*;

public class ProviderFactory {
    public static LLMProvider createProvider(String providerKey) {
        if (providerKey == null) {
            return new GeminiProvider();
        }
        switch (providerKey.toLowerCase()) {
            case "openai":
                return new OpenAIProvider();
            case "gemini":
                return new GeminiProvider();
            case "claude":
                return new ClaudeProvider();
            case "groq":
                return new GroqProvider();
            case "mock":
                return new MockProvider();
            default:
                throw new IllegalArgumentException("Unsupported provider: " + providerKey);
        }
    }
}
