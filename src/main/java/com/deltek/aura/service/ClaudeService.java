package com.deltek.aura.service;

import com.deltek.aura.client.ClaudeApiClient;
import com.deltek.aura.model.dto.IntentResult;
import com.deltek.aura.model.dto.SummaryResult;
import com.deltek.aura.model.enums.Intent;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * Service for Claude AI integration - intent detection and metric summarization
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ClaudeService {

    private final ClaudeApiClient claudeApiClient;
    private final ObjectMapper objectMapper;

    private static final String INTENT_DETECTION_PROMPT = """
            You are an SRE assistant for analyzing user queries about service health and metrics.

            Analyze this user query: "%s"

            CRITICAL DISTINCTIONS:
            1. ASKING FOR HELP/DOCS → UNKNOWN
               - "do you have", "how to", "how do I", "help me", "cheat sheet", "documentation", "guide", "tutorial", "learn"
               - Example: "Do you have a PromQL cheat sheet?" → UNKNOWN (not PROMQL_DIRECT!)

            2. REQUESTING METRICS → Match appropriate intent
               - "Show me CPU", "Get memory usage", "Check health"

            3. EXECUTING PROMQL → PROMQL_DIRECT
               - User provides raw PromQL to execute (no question words)
               - Example: "rate(http_requests_total[5m])" → PROMQL_DIRECT

            Supported intents (ONLY these):
            - SERVICE_HEALTH: "Is [service] healthy?" "Is [service] up?" "Check health of [service]"
            - CPU_USAGE: "CPU usage of [service]" "How much CPU is [service] using?"
            - MEMORY_USAGE: "Memory usage of [service]" "How much memory is [service] using?"
            - ERROR_RATE: "Error rate of [service]" "How many errors in [service]?"
            - TOP_CPU_SERVICES: "Top CPU services" "Which services use MOST CPU?" "Highest CPU consumers"
            - TOP_MEMORY_SERVICES: "Top memory services" "Which services use MOST memory?" "Highest memory consumers"
            - UNHEALTHY_SERVICES: "Show unhealthy services" "Which services are down?"
            - LIST_ALL_SERVICES: "List all services" "What services are monitored?" "Show all services" "List of services"
            - REQUEST_RATE: "Request rate" "Show me request rate"
            - LATENCY: "Latency" "P95 latency" "P99 latency"
            - MEMORY_UTILIZATION: "Memory utilization" "Memory %%" "memory percentage"
            - UPTIME_24H: "24h uptime" "uptime percentage"
            - PROMQL_DIRECT: ONLY when user provides raw PromQL to execute (no question words like "how", "what", "do you")
            - UNKNOWN: Help requests, documentation questions, configuration, deployment, architecture, etc.

            PromQL Rules (only generate if intent is NOT UNKNOWN):
            - CPU_USAGE: sum(rate(container_cpu_usage_seconds_total{service_name="<service>"}[5m]))
            - MEMORY_USAGE: sum(container_memory_usage_bytes{service_name="<service>"})
            - SERVICE_HEALTH: up{service_name="<service>"}
            - ERROR_RATE: rate(http_requests_total{status=~"5..",service_name="<service>"}[5m])
            - TOP_CPU_SERVICES: topk(3, sum(rate(container_cpu_usage_seconds_total[5m])) by (service_name))
            - TOP_MEMORY_SERVICES: topk(3, sum(container_memory_usage_bytes) by (service_name))
            - UNHEALTHY_SERVICES: up == 0
            - LIST_ALL_SERVICES: group(up) by (service_name)
            - REQUEST_RATE: rate(http_requests_total[5m])
            - LATENCY: histogram_quantile(0.95, rate(http_request_duration_seconds_bucket[5m]))
            - MEMORY_UTILIZATION: (container_memory_usage_bytes / container_spec_memory_limit_bytes) * 100
            - UPTIME_24H: avg_over_time(up[24h])
            - PROMQL_DIRECT: Use the exact PromQL formula from the query
            - UNKNOWN: up

            Respond ONLY with valid JSON in this exact format (no markdown, no code blocks):
            {
              "intent": "CPU_USAGE",
              "promqlQuery": "sum(rate(container_cpu_usage_seconds_total{service_name=\\"ppm-erm-data-service\\"}[5m]))",
              "serviceName": "ppm-erm-data-service"
            }

            Example UNKNOWN response:
            {
              "intent": "UNKNOWN",
              "promqlQuery": "up",
              "serviceName": null
            }
            """;

    private static final String SUMMARIZATION_PROMPT = """
            You are an expert SRE architect for Deltek Cloud Platform (OCI + Crossplane + Knative).

            Analyze these Prometheus metrics and provide actionable insights:

            Raw metrics from Prometheus:
            %s

            Context - Deltek Cloud Platform capabilities:
            - Crossplane: Infrastructure-as-code via Kubernetes CRDs (DeltekOracleDb, DeltekPostgresDb, etc.)
            - HPA: Kubernetes Horizontal Pod Autoscaler for automatic scaling
            - Resource Claims: Product teams request resources via Crossplane claims
            - Knative: Serverless workloads with scale-to-zero
            - OCI + AWS: Multi-cloud infrastructure

            Service types and baseline expectations:
            - Java/Spring Boot: Baseline 1-2 cores, 3-4GB memory, <300ms p95 latency
            - Python/FastAPI: Baseline 0.5-1 cores, 1-2GB memory, <150ms p95 latency
            - COBRA services: High-throughput data processing, 2-4 cores, 4-8GB memory

            Thresholds for action:
            - CPU: >80%% sustained (15+ min) = scale up needed
            - Memory: >85%% = increase limits, investigate memory leaks
            - P95 Latency: >500ms = performance degradation, investigate
            - Error Rate: >1%% = incident, investigate immediately
            - Error Rate: >0.5%% = warning, monitor closely

            IMPORTANT - Response Format:
            1. Provide 3-5 SHORT sentences for the summary (each sentence will be displayed as a bullet point)
            2. Provide 3-5 SHORT sentences for the recommended action (each sentence will be displayed as a bullet point)
            3. ALWAYS explain the aggregation level in the first sentence of the summary:
               - If PromQL uses sum() → "Total across all pods: ..."
               - If PromQL uses avg() → "Average per pod: ..."
               - If PromQL has specific pod selector → "Per pod: ..."
            4. Each sentence should be clear and standalone
            5. Be concise and actionable

            For scaling recommendations, specify:
            - HPA configuration (if horizontal scaling appropriate)
            - Resource limit increases (if vertical scaling needed)
            - Crossplane claim updates (if infrastructure changes needed)

            For performance issues, suggest:
            - Code profiling tools
            - Database query optimization
            - Cache implementation
            - Architecture changes

            For high-load COBRA services, acknowledge:
            - Expected higher resource usage during batch processing
            - Recommend monitoring trends vs immediate action

            Respond ONLY with valid JSON in this exact format (no markdown, no code blocks):
            {
              "summary": "Total across all pods: Service ppm-erm-data-service is consuming 4GB memory (3 pods running). Per pod average is 1.33GB, which is 66.7%% of the 2GB per-pod limit. JVM heap usage at 2.8GB total across all pods. Memory pressure is evident from high utilization.",
              "recommendedAction": "Scale horizontally via HPA if pod count is low (currently 3 pods). Update Crossplane claim to increase per-pod memory limit from 2GB to 2.5GB. Monitor memory growth rate over next 24 hours. Investigate if memory usage continues to climb - check for memory leaks or optimize caching."
            }
            """;

    /**
     * Detect intent from user message and generate PromQL query
     *
     * @param userMessage The user's plain English query
     * @return IntentResult containing intent, PromQL, and service name
     */
    public IntentResult detectIntent(String userMessage) {
        log.info("Detecting intent for message: {}", userMessage);

        String prompt = String.format(INTENT_DETECTION_PROMPT, userMessage);
        String response = claudeApiClient.sendMessage(prompt);

        return parseIntentResult(response);
    }

    /**
     * Context-aware intent detection using conversation history
     *
     * @param userMessage The user's plain English query
     * @param conversationHistory Previous conversation messages
     * @return IntentResult containing intent, PromQL, and service name
     */
    public IntentResult detectIntentWithContext(String userMessage, List<Map<String, String>> conversationHistory) {
        log.info("Detecting intent with conversation context ({} messages)", conversationHistory.size());

        // Build context-aware prompt
        String contextPrompt = String.format("""
                Previous conversation:
                %s

                Current query: "%s"

                Based on the conversation context, understand what the user is asking.
                If they refer to "it" or "that service", use the service from previous context.

                Then follow these rules:
                %s
                """, buildConversationSummary(conversationHistory), userMessage, INTENT_DETECTION_PROMPT);

        List<Map<String, String>> messages = new java.util.ArrayList<>();
        messages.add(Map.of("role", "user", "content", contextPrompt));

        String response = claudeApiClient.sendMessageWithHistory(messages);

        return parseIntentResult(response);
    }

    /**
     * Build a summary of conversation for context
     */
    private String buildConversationSummary(List<Map<String, String>> history) {
        if (history == null || history.isEmpty()) {
            return "(No previous conversation)";
        }

        StringBuilder summary = new StringBuilder();
        int count = 0;
        for (Map<String, String> msg : history) {
            if (count++ >= 3) break; // Only last 3 messages for context
            summary.append(msg.get("role")).append(": ")
                   .append(msg.get("content").substring(0, Math.min(msg.get("content").length(), 150)))
                   .append("\n");
        }
        return summary.toString();
    }

    /**
     * Parse intent result from Claude response
     */
    private IntentResult parseIntentResult(String response) {

        try {
            // Claude might wrap JSON in markdown code blocks, so clean it
            String cleanedResponse = cleanJsonResponse(response);

            JsonNode jsonNode = objectMapper.readTree(cleanedResponse);

            Intent intent = Intent.valueOf(jsonNode.get("intent").asText());
            String promqlQuery = jsonNode.get("promqlQuery").asText();
            String serviceName = jsonNode.has("serviceName") && !jsonNode.get("serviceName").isNull()
                    ? jsonNode.get("serviceName").asText()
                    : null;

            log.info("Detected intent: {}, PromQL: {}, Service: {}", intent, promqlQuery, serviceName);

            return new IntentResult(intent, promqlQuery, serviceName);

        } catch (Exception e) {
            log.error("Failed to parse intent response: {}", response, e);
            // Fallback to UNKNOWN intent
            return new IntentResult(Intent.UNKNOWN, "up", null);
        }
    }

    /**
     * Summarize Prometheus metrics using Claude with conversation history
     *
     * @param rawMetrics The raw JSON response from Prometheus
     * @param conversationHistory Previous conversation messages
     * @param intent The detected intent type
     * @return SummaryResult containing summary and recommended action
     */
    public SummaryResult summarizeMetricsWithHistory(String rawMetrics, List<Map<String, String>> conversationHistory, Intent intent) {
        log.info("Summarizing metrics for intent {} with conversation history ({} previous messages)",
                intent, conversationHistory.size());

        // Use intent-specific prompt for special cases
        String prompt;
        if (intent == Intent.LIST_ALL_SERVICES) {
            prompt = String.format("""
                    You are an expert SRE assistant for Deltek Cloud Platform.

                    The user asked to LIST ALL SERVICES being monitored.

                    Raw metrics from Prometheus:
                    %s

                    IMPORTANT: Extract ALL service names from the metrics and list them clearly.
                    Do NOT analyze CPU, memory, or health - just list the services.

                    Respond with valid JSON (single line strings, no newlines):
                    {
                      "summary": "Currently monitoring 15 services: ppm-erm-data-service, ppm-cobra-data-service, harmony-ui, ...",
                      "recommendedAction": "You can check metrics for any service using: 'CPU usage of [service]' or 'Memory usage of [service]'"
                    }
                    """, rawMetrics);
        } else {
            prompt = String.format(SUMMARIZATION_PROMPT, rawMetrics);
        }

        // Build full conversation history including current prompt
        List<Map<String, String>> messages = new java.util.ArrayList<>(conversationHistory);
        messages.add(Map.of("role", "user", "content", prompt));

        String response = claudeApiClient.sendMessageWithHistory(messages);

        try {
            // Clean potential markdown wrapping
            String cleanedResponse = cleanJsonResponse(response);

            JsonNode jsonNode = objectMapper.readTree(cleanedResponse);

            String summary = jsonNode.get("summary").asText();
            String recommendedAction = jsonNode.get("recommendedAction").asText();

            log.info("Generated summary with context: {}", summary);

            return new SummaryResult(summary, recommendedAction);

        } catch (Exception e) {
            log.error("Failed to parse summary response: {}", response, e);
            // Fallback summary
            return new SummaryResult(
                    "Metrics retrieved successfully. Unable to generate detailed summary.",
                    "Review the raw metrics and consult with your team."
            );
        }
    }

    /**
     * Summarize Prometheus metrics using Claude (without conversation history)
     *
     * @param rawMetrics The raw JSON response from Prometheus
     * @return SummaryResult containing summary and recommended action
     */
    public SummaryResult summarizeMetrics(String rawMetrics) {
        return summarizeMetricsWithHistory(rawMetrics, List.of(), Intent.UNKNOWN);
    }

    /**
     * Clean JSON response by removing markdown code blocks if present
     */
    private String cleanJsonResponse(String response) {
        // Remove markdown code blocks (```json ... ```)
        String cleaned = response.trim();
        if (cleaned.startsWith("```json")) {
            cleaned = cleaned.substring(7);
        } else if (cleaned.startsWith("```")) {
            cleaned = cleaned.substring(3);
        }
        if (cleaned.endsWith("```")) {
            cleaned = cleaned.substring(0, cleaned.length() - 3);
        }
        return cleaned.trim();
    }

    /**
     * Smart fallback analyzer - handles ANY query type that didn't match specific intents
     * This is the generic fallback that makes the system production-grade
     */
    public SummaryResult analyzeUnknownQuery(String userQuery, List<Map<String, String>> conversationHistory, String platformKnowledge) {
        log.info("Smart fallback: analyzing query with full context: {}", userQuery);

        // Self-awareness: User asking about AURA itself (the AI assistant)
        String queryLower = userQuery.toLowerCase();
        if (queryLower.contains("what is aura") || queryLower.contains("what are you") ||
            queryLower.contains("who are you") || queryLower.equals("aura") ||
            queryLower.contains("tell me about aura") || queryLower.contains("what's aura")) {
            log.info("Self-awareness: User asking about AURA (the AI assistant)");
            return new SummaryResult(
                "I'm AURA (Apollo Unified Reliability Assistant), your AI-powered SRE copilot for Deltek Cloud Platform. I help you monitor services, analyze metrics, and understand platform architecture using natural language - no PromQL expertise needed!",
                "Try asking: 'Show me CPU usage of ppm-erm-data-service' or 'What is Crossplane?' or check the PromQL cheat sheet in the sidebar!"
            );
        }

        String prompt;

        if (platformKnowledge != null && !platformKnowledge.isEmpty()) {
            // Platform/configuration question - use knowledge base
            prompt = String.format("""
                    You are AURA's smart fallback analyzer with full platform knowledge.

                    User Query: "%s"

                    Platform Context:
                    %s

                    Your job: Provide the BEST possible response for this query.

                    Key points to emphasize:
                    - Deltek Cloud Platform = IaC platform using Crossplane compositions
                    - Infrastructure provisioned across OCI/AWS as multi-tenant shards
                    - Each service has its own GitHub repo, deployed via GitOps
                    - Services: ppm-erm-data-service, ppm-cobra-*, harmony-ui, etc.

                    Response style: Conversational colleague, not documentation bot.

                    CRITICAL: Format as valid JSON with NO newlines. Single line strings only.
                    {
                      "summary": "Direct, helpful answer...",
                      "recommendedAction": "What they can do next"
                    }
                    """, userQuery, platformKnowledge.substring(0, Math.min(platformKnowledge.length(), 3000)));
        } else {
            // Not a configuration question - suggest alternatives conversationally
            String lowerQuery = userQuery.toLowerCase();

            // Check if asking for PromQL/Grafana help
            if (lowerQuery.contains("promql") || lowerQuery.contains("grafana") ||
                lowerQuery.contains("cheat sheet") || lowerQuery.contains("cheatsheet")) {
                prompt = String.format("""
                    You are AURA, a helpful SRE assistant with a PromQL cheat sheet in the UI.

                    User Query: "%s"

                    They're asking for PromQL/Grafana help. Be super helpful:

                    IMPORTANT FACTS:
                    - There's a PromQL Cheat Sheet in the LEFT SIDEBAR of the AURA UI
                    - It has 15+ pre-built queries (CPU, memory, latency, error rates, etc.)
                    - They can click any query in the cheat sheet to execute it
                    - I can execute PromQL queries and explain results

                    Response should:
                    1. Point them to the cheat sheet in the sidebar
                    2. Mention they can click queries to execute them
                    3. Offer to run example queries for them
                    4. Be encouraging and helpful

                    CRITICAL: Format as valid JSON with NO newlines. Single line strings.
                    {
                      "summary": "Great question! Check the PromQL Cheat Sheet in the left sidebar - it has 15+ pre-built queries...",
                      "recommendedAction": "Click any query in the cheat sheet to execute it, or try: 'Show me CPU usage of ppm-erm-data-service'"
                    }
                    """, userQuery);
            } else {
                prompt = String.format("""
                    You are AURA, a helpful SRE assistant for Deltek Cloud Platform.

                    User Query: "%s"

                    This doesn't match my supported metrics queries. Be conversational and helpful:

                    1. Acknowledge what they're asking about
                    2. If a service name is mentioned, offer to check its metrics immediately
                    3. Gently suggest what I CAN help with (metrics, platform questions)
                    4. Give 2-3 specific examples they can try

                    Tone: Friendly colleague, not a rigid bot. Make them feel heard.

                    My capabilities:
                    - Real-time metrics: CPU, memory, health, errors, latency, request rate
                    - Service discovery: List all services, top consumers, unhealthy services
                    - Platform knowledge: Deltek Cloud architecture, Crossplane, deployments, shards

                    CRITICAL: Format as valid JSON with NO newlines. Single line strings.
                    {
                      "summary": "I hear you asking about X. While I don't handle Y directly, I can help with...",
                      "recommendedAction": "Try asking: 'CPU usage of [service]' or 'What is Crossplane?'"
                    }
                    """, userQuery);
            }
        }

        List<Map<String, String>> messages = new java.util.ArrayList<>(conversationHistory);
        messages.add(Map.of("role", "user", "content", prompt));

        String response = claudeApiClient.sendMessageWithHistory(messages);

        try {
            String cleanedResponse = cleanJsonResponse(response);
            JsonNode jsonNode = objectMapper.readTree(cleanedResponse);

            String summary = jsonNode.get("summary").asText();
            String recommendedAction = jsonNode.get("recommendedAction").asText();

            log.info("Generated intelligent unknown query response");
            return new SummaryResult(summary, recommendedAction);

        } catch (Exception e) {
            log.error("Failed to parse unknown query response: {}", response, e);
            // Fallback
            return new SummaryResult(
                    "I'm AURA, your SRE assistant. I can help with metrics queries like CPU usage, memory usage, and service health checks.",
                    "Try asking about CPU usage, memory usage, or service health for a specific service."
            );
        }
    }
}
