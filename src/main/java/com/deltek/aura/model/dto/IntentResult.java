package com.deltek.aura.model.dto;

import com.deltek.aura.model.enums.Intent;

/**
 * Result from Claude intent detection
 *
 * @param intent The detected intent type
 * @param promqlQuery The generated PromQL query
 * @param serviceName The service name extracted from the query (if applicable)
 */
public record IntentResult(
        Intent intent,
        String promqlQuery,
        String serviceName
) {
}
