package com.observability.backend.sdk;

import java.util.List;

public interface LLMProvider {
    String getProviderName();
    String getDefaultModel();
    List<String> getSupportedModels();
    ProviderResponse generate(String prompt, ProviderOptions opts) throws Exception;
}
