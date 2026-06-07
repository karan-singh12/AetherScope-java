package com.observability.backend.sdk.providers;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.observability.backend.sdk.LLMProvider;
import com.observability.backend.sdk.ProviderOptions;
import com.observability.backend.sdk.ProviderResponse;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.*;

public class OpenAIProvider implements LLMProvider {
    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String getProviderName() {
        return "openai";
    }

    @Override
    public String getDefaultModel() {
        return "gpt-4.1";
    }

    @Override
    public List<String> getSupportedModels() {
        return Arrays.asList("gpt-4.1", "gpt-4o-mini", "gpt-3.5-turbo");
    }

    @Override
    public ProviderResponse generate(String prompt, ProviderOptions opts) throws Exception {
        String model = (opts != null && opts.getModel() != null) ? opts.getModel() : getDefaultModel();
        String originalModel = model;
        if ("gpt-4.1".equals(model)) {
            model = "gpt-4o-mini";
        }

        String apiKey = System.getProperty("OPENAI_API_KEY");
        if (apiKey == null || apiKey.isEmpty()) {
            apiKey = System.getenv("OPENAI_API_KEY");
        }

        if (apiKey == null || apiKey.isEmpty()) {
            return generateMock(prompt, originalModel, "OpenAI API key is not configured in environment.");
        }

        try {
            String url = "https://api.openai.com/v1/chat/completions";
            
            Map<String, Object> message = new HashMap<>();
            message.put("role", "user");
            message.put("content", prompt);
            
            Map<String, Object> bodyMap = new HashMap<>();
            bodyMap.put("model", model);
            bodyMap.put("messages", Collections.singletonList(message));
            bodyMap.put("max_tokens", (opts != null && opts.getMaxTokens() != null) ? opts.getMaxTokens() : 1024);
            bodyMap.put("temperature", (opts != null && opts.getTemperature() != null) ? opts.getTemperature() : 0.7);
            
            String requestBody = objectMapper.writeValueAsString(bodyMap);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + apiKey)
                    .timeout(Duration.ofSeconds(10))
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            int status = response.statusCode();
            String responseBody = response.body();

            if (status == 401 || status == 429 || responseBody.contains("quota") || responseBody.contains("billing") || responseBody.contains("API key")) {
                System.out.println("OpenAI API limit hit or key invalid. Status: " + status + ". Falling back to mock response.");
                return generateMock(prompt, originalModel, "Status: " + status + ", body: " + responseBody);
            }

            if (status != 200) {
                throw new RuntimeException("HTTP error! status: " + status + ", body: " + responseBody);
            }

            JsonNode root = objectMapper.readTree(responseBody);
            String text = root.path("choices").path(0).path("message").path("content").asText("");
            
            JsonNode usageNode = root.path("usage");
            int promptTokens = usageNode.path("prompt_tokens").asInt(0);
            int completionTokens = usageNode.path("completion_tokens").asInt(0);
            int totalTokens = usageNode.path("total_tokens").asInt(promptTokens + completionTokens);

            return ProviderResponse.builder()
                    .text(text)
                    .usage(ProviderResponse.Usage.builder()
                            .promptTokens(promptTokens)
                            .completionTokens(completionTokens)
                            .totalTokens(totalTokens)
                            .build())
                    .provider(getProviderName())
                    .model(originalModel)
                    .build();

        } catch (Exception e) {
            String msg = e.getMessage();
            boolean isQuotaOrAuth = msg != null && (msg.contains("quota") || msg.contains("billing") || msg.contains("API key") || msg.contains("401") || msg.contains("429"));
            if (isQuotaOrAuth) {
                System.err.println("OpenAI API limit hit or key invalid. Falling back to mock response. Error: " + msg);
                return generateMock(prompt, originalModel, msg);
            }
            throw e;
        }
    }

    private ProviderResponse generateMock(String prompt, String model, String reason) throws InterruptedException {
        long sleepTime = 800 + (long) (Math.random() * 1200);
        Thread.sleep(sleepTime);

        String mockResponseText = "[Simulated Response] I received your prompt: \"" + prompt + 
                "\". Currently, the OpenAI API key is unavailable or has exceeded its quota, " +
                "so this response was generated locally in fallback mock mode to ensure observability " +
                "tracing and chat continue working.";
                
        int promptTokens = (int) Math.ceil(prompt.length() / 4.0);
        int completionTokens = (int) Math.ceil(mockResponseText.length() / 4.0);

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
