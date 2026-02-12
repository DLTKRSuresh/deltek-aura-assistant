package com.deltek.aura.service;

import com.deltek.aura.model.dto.ChatRequest;
import com.deltek.aura.model.dto.ChatResponse;
import com.deltek.aura.model.dto.IntentResult;
import com.deltek.aura.model.dto.SummaryResult;
import com.deltek.aura.model.enums.Intent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Orchestrator service that coordinates the full AURA flow:
 * 1. Detect intent from user message
 * 2. Execute PromQL query against Prometheus
 * 3. Summarize metrics with Claude
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuraService {

    private final ClaudeService claudeService;
    private final PrometheusService prometheusService;
    private final PlatformKnowledgeService platformKnowledgeService;

    /**
     * Process a user query through the complete AURA pipeline
     *
     * @param request The user's chat request
     * @return ChatResponse with intent, PromQL, summary, and recommended action
     */
    public ChatResponse processQuery(ChatRequest request) {
        log.info("Processing query: {} (with {} previous messages)",
                request.message(),
                request.conversationHistory() != null ? request.conversationHistory().size() : 0);

        try {
            // Step 1: Build conversation history for context-aware detection
            java.util.List<java.util.Map<String, String>> claudeHistory = new java.util.ArrayList<>();
            if (request.conversationHistory() != null) {
                for (ChatRequest.ConversationMessage msg : request.conversationHistory()) {
                    claudeHistory.add(java.util.Map.of("role", msg.role(), "content", msg.content()));
                }
            }

            // Step 2: Detect intent with conversation context
            IntentResult intentResult;
            if (!claudeHistory.isEmpty()) {
                log.info("Using context-aware intent detection");
                intentResult = claudeService.detectIntentWithContext(request.message(), claudeHistory);
            } else {
                intentResult = claudeService.detectIntent(request.message());
            }
            log.info("Intent detected: {}", intentResult.intent());

            // Step 3: GENERIC FALLBACK - Handle UNKNOWN intent with smart analysis
            // This is Phase-2 Hybrid: Specific intents for common queries (fast path),
            // Smart fallback for everything else (flexible path)
            if (intentResult.intent() == com.deltek.aura.model.enums.Intent.UNKNOWN) {
                log.info("UNKNOWN intent detected - using smart fallback (Phase-2 Hybrid)");

                // Check if it's a configuration/platform question
                String platformKnowledge = "";
                if (platformKnowledgeService.isConfigurationQuery(request.message())) {
                    log.info("Configuration query detected - loading platform knowledge");
                    platformKnowledge = platformKnowledgeService.getRelevantKnowledge(request.message());
                }

                // Use Claude to intelligently analyze the unknown query
                SummaryResult intelligentResponse = claudeService.analyzeUnknownQuery(
                        request.message(),
                        claudeHistory,
                        platformKnowledge
                );

                return new ChatResponse(
                        "UNKNOWN",
                        null,
                        intelligentResponse.summary(),
                        intelligentResponse.recommendedAction()
                );
            }

            // Step 4: Execute PromQL query against Prometheus
            String rawMetrics = prometheusService.executeQuery(intentResult.promqlQuery());
            log.info("PromQL executed, response length: {} chars", rawMetrics.length());

            // Step 5: Summarize metrics with Claude (with conversation context and intent)
            SummaryResult summaryResult = claudeService.summarizeMetricsWithHistory(
                    rawMetrics, claudeHistory, intentResult.intent());
            log.info("Metrics summarized with conversation context");

            // Step 6: Build and return response
            return new ChatResponse(
                    intentResult.intent().name(),
                    intentResult.promqlQuery(),
                    summaryResult.summary(),
                    summaryResult.recommendedAction()
            );

        } catch (Exception e) {
            log.error("Error processing query", e);
            throw e;
        }
    }
}
