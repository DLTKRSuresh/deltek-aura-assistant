package com.deltek.aura.model.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.List;

/**
 * Request for AURA chat endpoint
 *
 * @param message The user's plain English query about service health/metrics
 * @param conversationHistory Optional list of previous messages for context (role + content pairs)
 */
public record ChatRequest(
        @NotBlank(message = "Message cannot be empty")
        String message,
        List<ConversationMessage> conversationHistory
) {
    public record ConversationMessage(String role, String content) {}
}
