package com.deltek.aura.model.enums;

/**
 * Supported intent types for AURA queries
 */
public enum Intent {
    /**
     * Check if a specific service is up and healthy
     */
    SERVICE_HEALTH,

    /**
     * Get CPU usage for a specific service
     */
    CPU_USAGE,

    /**
     * Get memory usage for a specific service
     */
    MEMORY_USAGE,

    /**
     * Get error rate for a specific service
     */
    ERROR_RATE,

    /**
     * Get top 3 CPU consuming services across the platform
     */
    TOP_CPU_SERVICES,

    /**
     * Get top 3 memory consuming services across the platform
     */
    TOP_MEMORY_SERVICES,

    /**
     * List all unhealthy services (down or degraded)
     */
    UNHEALTHY_SERVICES,

    /**
     * List all services being monitored
     */
    LIST_ALL_SERVICES,

    /**
     * Get HTTP request rate
     */
    REQUEST_RATE,

    /**
     * Get latency percentiles (p50, p95, p99)
     */
    LATENCY,

    /**
     * Get memory utilization percentage
     */
    MEMORY_UTILIZATION,

    /**
     * Get 24-hour uptime percentage
     */
    UPTIME_24H,

    /**
     * Direct PromQL query execution
     */
    PROMQL_DIRECT,

    /**
     * Unknown or unsupported intent
     */
    UNKNOWN
}
