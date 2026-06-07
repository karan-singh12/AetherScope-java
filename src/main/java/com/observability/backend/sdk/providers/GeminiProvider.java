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

public class GeminiProvider implements LLMProvider {
    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String getProviderName() {
        return "gemini";
    }

    @Override
    public String getDefaultModel() {
        return "gemini-flash-latest";
    }

    @Override
    public List<String> getSupportedModels() {
        return Arrays.asList("gemini-flash-latest", "gemini-pro-latest", "gemini-2.5-flash", "gemini-2.0-flash");
    }

    @Override
    public ProviderResponse generate(String prompt, ProviderOptions opts) throws Exception {
        String model = (opts != null && opts.getModel() != null) ? opts.getModel() : getDefaultModel();
        String apiKey = System.getProperty("GEMINI_API_KEY");
        if (apiKey == null || apiKey.isEmpty()) {
            apiKey = System.getenv("GEMINI_API_KEY");
        }
        
        String apiBaseUrl = System.getProperty("GEMINI_API_BASE_URL");
        if (apiBaseUrl == null || apiBaseUrl.isEmpty()) {
            apiBaseUrl = System.getenv("GEMINI_API_BASE_URL");
        }
        if (apiBaseUrl == null || apiBaseUrl.isEmpty()) {
            apiBaseUrl = "https://generativelanguage.googleapis.com";
        }

        if (apiKey == null || apiKey.isEmpty()) {
            return generateMock(prompt, model, "Gemini API key is not configured in environment.");
        }

        try {
            String url = apiBaseUrl + "/v1beta/models/" + model + ":generateContent?key=" + apiKey;
            
            Map<String, Object> partsMap = new HashMap<>();
            partsMap.put("text", prompt);
            
            Map<String, Object> contentMap = new HashMap<>();
            contentMap.put("parts", Collections.singletonList(partsMap));
            
            Map<String, Object> genConfig = new HashMap<>();
            genConfig.put("maxOutputTokens", (opts != null && opts.getMaxTokens() != null) ? opts.getMaxTokens() : 1024);
            genConfig.put("temperature", (opts != null && opts.getTemperature() != null) ? opts.getTemperature() : 0.7);
            
            Map<String, Object> bodyMap = new HashMap<>();
            bodyMap.put("contents", Collections.singletonList(contentMap));
            bodyMap.put("generationConfig", genConfig);
            
            String requestBody = objectMapper.writeValueAsString(bodyMap);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/json")
                    .timeout(Duration.ofSeconds(10))
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                throw new RuntimeException("HTTP error! status: " + response.statusCode() + ", body: " + response.body());
            }

            JsonNode root = objectMapper.readTree(response.body());
            String text = root.path("candidates").path(0).path("content").path("parts").path(0).path("text").asText("");
            
            int promptTokens = (int) Math.ceil(prompt.length() / 4.0);
            int completionTokens = (int) Math.ceil(text.length() / 4.0);

            return ProviderResponse.builder()
                    .text(text)
                    .usage(ProviderResponse.Usage.builder()
                            .promptTokens(promptTokens)
                            .completionTokens(completionTokens)
                            .totalTokens(promptTokens + completionTokens)
                            .build())
                    .provider(getProviderName())
                    .model(model)
                    .build();

        } catch (Exception e) {
            System.err.println("Gemini API error. Falling back to mock response. Error: " + e.getMessage());
            return generateMock(prompt, model, e.getMessage());
        }
    }

    private ProviderResponse generateMock(String prompt, String model, String reason) throws InterruptedException {
        long sleepTime = 800 + (long) (Math.random() * 1200);
        Thread.sleep(sleepTime);

        String mockResponseText = "[Simulated Gemini Response] I received your prompt: \"" + prompt + 
                "\". Currently, the Gemini API is unavailable or unconfigured (" + reason + 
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
