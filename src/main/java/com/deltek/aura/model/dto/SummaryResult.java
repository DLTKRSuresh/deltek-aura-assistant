package com.deltek.aura.model.dto;

/**
 * Result from Claude metric summarization
 *
 * @param summary A human-readable summary of the Prometheus metrics
 * @param recommendedAction SRE recommended action based on the metrics
 */
public record SummaryResult(
        String summary,
        String recommendedAction
) {
}
