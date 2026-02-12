package com.deltek.aura.service;

import com.deltek.aura.client.PrometheusApiClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

/**
 * Real implementation of PrometheusService that calls Apollo Prometheus
 */
@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(
        name = "apollo.prometheus.mock-enabled",
        havingValue = "false"
)
public class PrometheusServiceImpl implements PrometheusService {

    private final PrometheusApiClient prometheusApiClient;

    @Override
    public String executeQuery(String promql) {
        log.info("Executing real Prometheus query: {}", promql);
        return prometheusApiClient.executeQuery(promql);
    }
}
