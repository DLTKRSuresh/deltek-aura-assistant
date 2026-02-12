package com.deltek.aura.client;

import com.deltek.aura.config.ClaudeProperties;
import com.deltek.aura.exception.ClaudeApiException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

/**
 * Client for interacting with Claude API (Anthropic Messages API)
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ClaudeApiClient {

    @Qualifier("claudeWebClient")
    private final WebClient claudeWebClient;

    private final ClaudeProperties claudeProperties;
    private final ObjectMapper objectMapper;

    /**
     * Send a message to Claude API with conversation history
     *
     * @param messages List of conversation messages (role + content)
     * @return The text content from Claude's response
     * @throws ClaudeApiException if the API call fails
     */
    public String sendMessageWithHistory(List<Map<String, String>> messages) {
        log.debug("Sending message to Claude API with {} messages in history", messages.size());

        try {
            Map<String, Object> requestBody = Map.of(
                    "model", claudeProperties.getModel(),
                    "max_tokens", claudeProperties.getMaxTokens(),
                    "messages", messages
            );

            String responseJson = claudeWebClient.post()
                    .bodyValue(requestBody)
                    .retrieve()
                    .onStatus(
                            status -> status.is4xxClientError() || status.is5xxServerError(),
                            response -> response.bodyToMono(String.class)
                                    .flatMap(errorBody -> {
                                        log.error("Claude API error response: {}", errorBody);
                                        return Mono.error(new ClaudeApiException(
                                                "Claude API returned error: " + response.statusCode()));
                                    })
                    )
                    .bodyToMono(String.class)
                    .block();

            if (responseJson == null) {
                throw new ClaudeApiException("Received null response from Claude API");
            }

            log.debug("Claude API response: {}", responseJson);

            // Parse the response to extract the text content
            JsonNode root = objectMapper.readTree(responseJson);
            JsonNode contentArray = root.get("content");

            if (contentArray == null || !contentArray.isArray() || contentArray.isEmpty()) {
                throw new ClaudeApiException("Invalid response format from Claude API");
            }

            JsonNode firstContent = contentArray.get(0);
            String textContent = firstContent.get("text").asText();

            log.debug("Extracted text content from Claude API");
            return textContent;

        } catch (ClaudeApiException e) {
            throw e;
        } catch (Exception e) {
            log.error("Failed to call Claude API", e);
            throw new ClaudeApiException("Failed to call Claude API: " + e.getMessage(), e);
        }
    }

    /**
     * Send a message to Claude API and get a response (single message, no history)
     *
     * @param prompt The prompt to send to Claude
     * @return The text content from Claude's response
     * @throws ClaudeApiException if the API call fails
     */
    public String sendMessage(String prompt) {
        log.debug("Sending single message to Claude API");

        try {
            Map<String, Object> requestBody = Map.of(
                    "model", claudeProperties.getModel(),
                    "max_tokens", claudeProperties.getMaxTokens(),
                    "messages", List.of(
                            Map.of("role", "user", "content", prompt)
                    )
            );

            String responseJson = claudeWebClient.post()
                    .bodyValue(requestBody)
                    .retrieve()
                    .onStatus(
                            status -> status.is4xxClientError() || status.is5xxServerError(),
                            response -> response.bodyToMono(String.class)
                                    .flatMap(errorBody -> {
                                        log.error("Claude API error response: {}", errorBody);
                                        return Mono.error(new ClaudeApiException(
                                                "Claude API returned error: " + response.statusCode()));
                                    })
                    )
                    .bodyToMono(String.class)
                    .block();

            if (responseJson == null) {
                throw new ClaudeApiException("Received null response from Claude API");
            }

            log.debug("Claude API response: {}", responseJson);

            // Parse the response to extract the text content
            JsonNode root = objectMapper.readTree(responseJson);
            JsonNode contentArray = root.get("content");

            if (contentArray == null || !contentArray.isArray() || contentArray.isEmpty()) {
                throw new ClaudeApiException("Invalid response format from Claude API");
            }

            JsonNode firstContent = contentArray.get(0);
            JsonNode textNode = firstContent.get("text");

            if (textNode == null) {
                throw new ClaudeApiException("No text content in Claude API response");
            }

            String responseText = textNode.asText();
            log.debug("Extracted text from Claude response: {}", responseText);

            return responseText;

        } catch (ClaudeApiException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error calling Claude API", e);
            throw new ClaudeApiException("Failed to call Claude API: " + e.getMessage(), e);
        }
    }
}
