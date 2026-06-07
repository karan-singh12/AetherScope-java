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

public class GroqProvider implements LLMProvider {
    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String getProviderName() {
        return "groq";
    }

    @Override
    public String getDefaultModel() {
        return "llama-3.1-8b-instant";
    }

    @Override
    public List<String> getSupportedModels() {
        return Arrays.asList("llama-3.1-8b-instant", "llama-3.3-70b-versatile");
    }

    @Override
    public ProviderResponse generate(String prompt, ProviderOptions opts) throws Exception {
        String model = (opts != null && opts.getModel() != null) ? opts.getModel() : getDefaultModel();
        String apiKey = System.getProperty("GROQ_API_KEY");
        if (apiKey == null || apiKey.isEmpty()) {
            apiKey = System.getenv("GROQ_API_KEY");
        }
        
        String apiBaseUrl = System.getProperty("GROQ_API_BASE_URL");
        if (apiBaseUrl == null || apiBaseUrl.isEmpty()) {
            apiBaseUrl = System.getenv("GROQ_API_BASE_URL");
        }
        if (apiBaseUrl == null || apiBaseUrl.isEmpty()) {
            apiBaseUrl = "https://api.groq.com";
        }

        if (apiKey == null || apiKey.isEmpty()) {
            return generateMock(prompt, model, "Groq API key is not configured in environment.");
        }

        try {
            String url = apiBaseUrl + "/openai/v1/chat/completions";
            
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

            if (response.statusCode() != 200) {
                throw new RuntimeException("HTTP error! status: " + response.statusCode());
            }

            JsonNode root = objectMapper.readTree(response.body());
            String text = root.path("choices").path(0).path("message").path("content").asText("");
            
            JsonNode usageNode = root.path("usage");
            int promptTokens = usageNode.path("prompt_tokens").asInt(0);
            int completionTokens = usageNode.path("completion_tokens").asInt(0);
            int totalTokens = usageNode.path("total_tokens").asInt(promptTokens + completionTokens);

            if (promptTokens == 0 && completionTokens == 0) {
                promptTokens = (int) Math.ceil(prompt.length() / 4.0);
                completionTokens = (int) Math.ceil(text.length() / 4.0);
                totalTokens = promptTokens + completionTokens;
            }

            return ProviderResponse.builder()
                    .text(text)
                    .usage(ProviderResponse.Usage.builder()
                            .promptTokens(promptTokens)
                            .completionTokens(completionTokens)
                            .totalTokens(totalTokens)
                            .build())
                    .provider(getProviderName())
                    .model(model)
                    .build();

        } catch (Exception e) {
            System.err.println("Groq API error. Falling back to mock response. Error: " + e.getMessage());
            return generateMock(prompt, model, e.getMessage());
        }
    }

    private ProviderResponse generateMock(String prompt, String model, String reason) throws InterruptedException {
        long sleepTime = 800 + (long) (Math.random() * 1200);
        Thread.sleep(sleepTime);

        String mockResponseText = "[Simulated Groq Response] I received your prompt: \"" + prompt + 
                "\". Currently, the Groq API is unavailable or unconfigured (" + reason + 
                "), so this response was generated in mock fallback mode.";
                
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
