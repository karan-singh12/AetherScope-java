package com.observability.backend.sdk.providers;

import com.observability.backend.sdk.LLMProvider;
import com.observability.backend.sdk.ProviderOptions;
import com.observability.backend.sdk.ProviderResponse;
import java.util.Arrays;
import java.util.List;

public class MockProvider implements LLMProvider {

    @Override
    public String getProviderName() {
        return "mock";
    }

    @Override
    public String getDefaultModel() {
        return "mock-model";
    }

    @Override
    public List<String> getSupportedModels() {
        return Arrays.asList("mock-model");
    }

    @Override
    public ProviderResponse generate(String prompt, ProviderOptions opts) throws Exception {
        long sleepTime = 300 + (long) (Math.random() * 500);
        Thread.sleep(sleepTime);

        String mockResponseText = "[Mock Response] I received your prompt: \"" + prompt + 
                "\". This is a mock response generated entirely locally.";
                
        int promptTokens = (int) Math.ceil(prompt.length() / 4.0);
        int completionTokens = (int) Math.ceil(mockResponseText.length() / 4.0);
        String model = (opts != null && opts.getModel() != null) ? opts.getModel() : getDefaultModel();

        return ProviderResponse.builder()
                .text(mockResponseText)
                .usage(ProviderResponse.Usage.builder()
                        .promptTokens(promptTokens)
                        .completionTokens(completionTokens)
                        .totalTokens(promptTokens + completionTokens)
                        .build())
                .provider(getProviderName())
                .model(model)
                .build();
    }
}
