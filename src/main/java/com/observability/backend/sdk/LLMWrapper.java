package com.observability.backend.sdk;

import com.observability.backend.entity.InferenceLog;
import com.observability.backend.repository.InferenceLogRepository;
import com.observability.backend.utils.RedactPII;
import org.springframework.stereotype.Service;

@Service
public class LLMWrapper {
    private final InferenceLogRepository inferenceLogRepository;

    public LLMWrapper(InferenceLogRepository inferenceLogRepository) {
        this.inferenceLogRepository = inferenceLogRepository;
    }

    public String generate(LLMProvider provider, String conversationId, String prompt, ProviderOptions opts) throws Exception {
        long start = System.currentTimeMillis();
        try {
            ProviderResponse response = provider.generate(prompt, opts);
            long end = System.currentTimeMillis();
            long latency = Math.max(0, end - start);

            Integer promptTokens = (response.getUsage() != null && response.getUsage().getPromptTokens() != null) ? response.getUsage().getPromptTokens() : 0;
            Integer completionTokens = (response.getUsage() != null && response.getUsage().getCompletionTokens() != null) ? response.getUsage().getCompletionTokens() : 0;
            Integer totalTokens = (response.getUsage() != null && response.getUsage().getTotalTokens() != null) ? response.getUsage().getTotalTokens() : promptTokens + completionTokens;

            String providerName = provider.getProviderName();
            String model = (opts != null && opts.getModel() != null) ? opts.getModel() : provider.getDefaultModel();

            InferenceLog log = new InferenceLog();
            log.setConversationId(conversationId);
            log.setProvider(providerName);
            log.setModel(model);
            log.setLatency((int) latency);
            log.setPromptTokens(promptTokens);
            log.setCompletionTokens(completionTokens);
            log.setTotalTokens(totalTokens);
            log.setStatus("success");
            
            String inputPreview = RedactPII.redact(prompt);
            if (inputPreview != null && inputPreview.length() > 1000) {
                inputPreview = inputPreview.substring(0, 1000);
            }
            log.setInputPreview(inputPreview);

            String outputPreview = RedactPII.redact(response.getText());
            if (outputPreview != null && outputPreview.length() > 1000) {
                outputPreview = outputPreview.substring(0, 1000);
            }
            log.setOutputPreview(outputPreview);

            inferenceLogRepository.save(log);

            return response.getText();

        } catch (Exception err) {
            long end = System.currentTimeMillis();
            long latency = Math.max(0, end - start);
            String providerName = provider.getProviderName();
            String model = (opts != null && opts.getModel() != null) ? opts.getModel() : provider.getDefaultModel();

            InferenceLog log = new InferenceLog();
            log.setConversationId(conversationId);
            log.setProvider(providerName);
            log.setModel(model);
            log.setLatency((int) latency);
            log.setPromptTokens(0);
            log.setCompletionTokens(0);
            log.setTotalTokens(0);
            log.setStatus("error");
            
            String inputPreview = RedactPII.redact(prompt);
            if (inputPreview != null && inputPreview.length() > 1000) {
                inputPreview = inputPreview.substring(0, 1000);
            }
            log.setInputPreview(inputPreview);
            
            String errMsg = err.getMessage() != null ? err.getMessage() : "Unknown error";
            if (errMsg.length() > 1000) {
                errMsg = errMsg.substring(0, 1000);
            }
            log.setErrorMessage(errMsg);

            inferenceLogRepository.save(log);
            throw err;
        }
    }
}
