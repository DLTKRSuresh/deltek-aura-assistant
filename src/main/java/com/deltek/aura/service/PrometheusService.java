package com.deltek.aura.service;

/**
 * Service interface for executing PromQL queries against Prometheus
 */
public interface PrometheusService {

    /**
     * Execute a PromQL query and return raw JSON response
     *
     * @param promql The PromQL query to execute
     * @return Raw JSON response from Prometheus
     */
    String executeQuery(String promql);
}
