package com.aichat.backend.service;

import com.aichat.backend.exception.AIServiceException;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class AIProviderService {

    private final RestClient.Builder restClientBuilder;

    @Value("${app.ai.provider:auto}")
    private String provider;

    @Value("${app.ai.openai.api-key:${spring.ai.openai.api-key:}}")
    private String openAiApiKey;

    @Value("${app.ai.openai.base-url:${spring.ai.openai.base-url:https://api.openai.com/v1}}")
    private String openAiBaseUrl;

    @Value("${app.ai.openai.model:${spring.ai.openai.chat.options.model:gpt-4o-mini}}")
    private String openAiModel;

    @Value("${app.ai.groq.api-key:${GROQ_API_KEY:}}")
    private String groqApiKey;

    @Value("${app.ai.groq.base-url:${GROQ_BASE_URL:${OPENAI_BASE_URL:https://api.groq.com/openai/v1}}}")
    private String groqBaseUrl;

    @Value("${app.ai.groq.model:${GROQ_MODEL:${OPENAI_MODEL:llama-3.3-70b-versatile}}}")
    private String groqModel;

    @Value("${app.ai.gemini.api-key:${spring.ai.google.genai.api-key:}}")
    private String geminiApiKey;

    @Value("${app.ai.temperature:0.7}")
    private Double temperature;

    @PostConstruct
    void logProviderConfiguration() {
        try {
            String selectedProvider = resolveProviderName();
            ProviderSettings settings = resolveSettings(selectedProvider);
            log.info("Configured {} AI provider. apiKeyConfigured={}, model={}, baseUrl={}",
                    selectedProvider,
                    StringUtils.hasText(settings.apiKey()),
                    settings.model(),
                    settings.baseUrl());
        } catch (AIServiceException ex) {
            log.warn("AI provider is not fully configured yet: {}", ex.getMessage());
        }
    }

    public String generateText(String promptText) {
        return generateText(List.of(new UserMessage(promptText)));
    }

    public String generateText(List<Message> messages) {
        String selectedProvider = resolveProviderName();
        if ("gemini".equals(selectedProvider)) {
            throw new AIServiceException("Gemini is not enabled in the direct RAG provider client. Set AI_PROVIDER=groq or AI_PROVIDER=openai.", HttpStatus.SERVICE_UNAVAILABLE);
        }

        ProviderSettings settings = resolveSettings(selectedProvider);
        Map<String, Object> requestBody = new LinkedHashMap<>();
        requestBody.put("model", settings.model());
        requestBody.put("temperature", temperature);
        requestBody.put("messages", toOpenAiMessages(messages));

        try {
            JsonNode response = restClientBuilder
                    .baseUrl(settings.baseUrl())
                    .build()
                    .post()
                    .uri("/chat/completions")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", "Bearer " + settings.apiKey())
                    .body(requestBody)
                    .retrieve()
                    .body(JsonNode.class);

            String content = extractContent(response);
            if (!StringUtils.hasText(content)) {
                throw new AIServiceException("AI provider returned an empty response", HttpStatus.BAD_GATEWAY);
            }
            return content.trim();
        } catch (AIServiceException ex) {
            throw ex;
        } catch (HttpStatusCodeException ex) {
            String message = sanitizeProviderMessage(ex.getStatusCode().value() + ": " + providerErrorMessage(ex.getResponseBodyAsString()));
            log.error("{} provider request failed: {}", selectedProvider, message);
            throw new AIServiceException("AI provider request failed: " + message, HttpStatus.valueOf(ex.getStatusCode().value()));
        } catch (RestClientException ex) {
            String message = sanitizeProviderMessage(rootCauseMessage(ex));
            log.error("{} provider request failed: {}", selectedProvider, message, ex);
            throw new AIServiceException("AI provider request failed: " + message, resolveProviderStatus(message));
        }
    }

    public String resolveProviderName() {
        String configured = configuredProvider();
        if ("auto".equals(configured)) {
            if (StringUtils.hasText(groqApiKey)) {
                return "groq";
            }
            if (StringUtils.hasText(openAiApiKey)) {
                return "openai";
            }
            if (StringUtils.hasText(geminiApiKey)) {
                return "gemini";
            }
            throw new AIServiceException("No AI API key configured. Set GROQ_API_KEY, OPENAI_API_KEY, or GOOGLE_AI_API_KEY.", HttpStatus.SERVICE_UNAVAILABLE);
        }

        if ("openai".equals(configured) && !StringUtils.hasText(openAiApiKey)) {
            throw new AIServiceException("OPENAI_API_KEY is required when app.ai.provider=openai", HttpStatus.SERVICE_UNAVAILABLE);
        }
        if ("groq".equals(configured) && !StringUtils.hasText(groqApiKey) && !StringUtils.hasText(openAiApiKey)) {
            throw new AIServiceException("GROQ_API_KEY is required when app.ai.provider=groq", HttpStatus.SERVICE_UNAVAILABLE);
        }
        if ("gemini".equals(configured) && !StringUtils.hasText(geminiApiKey)) {
            throw new AIServiceException("GOOGLE_AI_API_KEY is required when app.ai.provider=gemini", HttpStatus.SERVICE_UNAVAILABLE);
        }
        return configured;
    }

    private ProviderSettings resolveSettings(String selectedProvider) {
        if ("groq".equals(selectedProvider)) {
            String apiKey = StringUtils.hasText(groqApiKey) ? groqApiKey : openAiApiKey;
            return new ProviderSettings(apiKey, normalizeBaseUrl(groqBaseUrl, "https://api.groq.com/openai/v1"), groqModel);
        }
        return new ProviderSettings(openAiApiKey, normalizeBaseUrl(openAiBaseUrl, "https://api.openai.com/v1"), openAiModel);
    }

    private List<Map<String, String>> toOpenAiMessages(List<Message> messages) {
        List<Map<String, String>> requestMessages = new ArrayList<>();
        for (Message message : messages) {
            requestMessages.add(Map.of(
                    "role", roleFor(message),
                    "content", message.getText()
            ));
        }
        return requestMessages;
    }

    private String roleFor(Message message) {
        if (message instanceof SystemMessage) {
            return "system";
        }
        if (message instanceof AssistantMessage) {
            return "assistant";
        }
        if (message instanceof UserMessage) {
            return "user";
        }
        return "user";
    }

    private String extractContent(JsonNode response) {
        if (response == null) {
            return null;
        }
        JsonNode content = response.at("/choices/0/message/content");
        return content.isMissingNode() || content.isNull() ? null : content.asText();
    }

    private String providerErrorMessage(String responseBody) {
        if (!StringUtils.hasText(responseBody)) {
            return "Provider returned an error without a response body";
        }
        return responseBody;
    }

    private String rootCauseMessage(Throwable ex) {
        Throwable root = ex;
        while (root.getCause() != null) {
            root = root.getCause();
        }
        return StringUtils.hasText(root.getMessage()) ? root.getMessage() : root.getClass().getSimpleName();
    }

    private String sanitizeProviderMessage(String message) {
        if (!StringUtils.hasText(message)) {
            return "Unknown provider error";
        }
        return message
                .replaceAll("sk-[A-Za-z0-9_\\-]+", "sk-***")
                .replaceAll("gsk_[A-Za-z0-9_\\-]+", "gsk_***");
    }

    private HttpStatus resolveProviderStatus(String message) {
        String normalized = message == null ? "" : message.toLowerCase();
        if (normalized.contains("429") || normalized.contains("quota") || normalized.contains("rate limit")
                || normalized.contains("rate_limit")) {
            return HttpStatus.TOO_MANY_REQUESTS;
        }
        if (normalized.contains("401") || normalized.contains("unauthorized") || normalized.contains("invalid api key")) {
            return HttpStatus.UNAUTHORIZED;
        }
        if (normalized.contains("403") || normalized.contains("permission")) {
            return HttpStatus.FORBIDDEN;
        }
        if (normalized.contains("400") || normalized.contains("404") || normalized.contains("model")
                || normalized.contains("base url")) {
            return HttpStatus.BAD_REQUEST;
        }
        return HttpStatus.BAD_GATEWAY;
    }

    private String normalizeBaseUrl(String baseUrl, String defaultBaseUrl) {
        String normalized = StringUtils.hasText(baseUrl) ? baseUrl.trim() : defaultBaseUrl;
        while (normalized.endsWith("/")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        if ("https://api.groq.com/openai".equalsIgnoreCase(normalized)) {
            return normalized + "/v1";
        }
        return normalized;
    }

    private String configuredProvider() {
        return provider == null ? "auto" : provider.trim().toLowerCase();
    }

    private record ProviderSettings(String apiKey, String baseUrl, String model) {
    }
}
