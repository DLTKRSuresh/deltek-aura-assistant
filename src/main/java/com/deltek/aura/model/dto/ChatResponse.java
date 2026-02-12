package com.deltek.aura.model.dto;

/**
 * Response from AURA chat endpoint
 *
 * @param intent The detected intent type (e.g., CPU_USAGE, SERVICE_HEALTH)
 * @param promqlQuery The generated PromQL query executed against Prometheus
 * @param summary A human-readable summary of the metrics
 * @param recommendedAction SRE recommended action based on the metrics
 */
public record ChatResponse(
        String intent,
        String promqlQuery,
        String summary,
        String recommendedAction
) {
}
