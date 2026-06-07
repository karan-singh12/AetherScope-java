package com.observability.backend.sdk.providers;

import com.observability.backend.sdk.LLMProvider;
import com.observability.backend.sdk.ProviderOptions;
import com.observability.backend.sdk.ProviderResponse;
import java.util.Collections;
import java.util.List;

public class ClaudeProvider implements LLMProvider {

    @Override
    public String getProviderName() {
        return "claude";
    }

    @Override
    public String getDefaultModel() {
        return "claude-v1";
    }

    @Override
    public List<String> getSupportedModels() {
        return Collections.singletonList("claude-v1");
    }

    @Override
    public ProviderResponse generate(String prompt, ProviderOptions opts) throws Exception {
        throw new UnsupportedOperationException("Claude provider is not implemented yet");
    }
}
