package com.deltek.aura.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Enhanced Mock implementation of PrometheusService for development and demo
 * Provides realistic, service-specific responses with intelligent routing
 */
@Slf4j
@Service
@ConditionalOnProperty(
        name = "apollo.prometheus.mock-enabled",
        havingValue = "true",
        matchIfMissing = true
)
public class MockPrometheusService implements PrometheusService {

    // Pattern to extract service name from PromQL
    private static final Pattern SERVICE_NAME_PATTERN = Pattern.compile("service_name=\"([^\"]+)\"");

    // Known high-load COBRA services
    private static final String[] HIGH_LOAD_SERVICES = {
            "ppm-cobra-data-service",
            "ppm-cobra-process-service",
            "ppm-cobra-excel-reporting"
    };

    @Override
    public String executeQuery(String promql) {
        log.info("Mock Prometheus - executing query: {}", promql);

        String mockFile = determineMockFile(promql);
        return loadMockData(mockFile);
    }

    /**
     * Intelligent routing to appropriate mock data file
     */
    private String determineMockFile(String promql) {
        String lowerPromql = promql.toLowerCase();
        String serviceName = extractServiceName(promql);

        log.debug("Extracted service name: {}", serviceName);

        // ============================================
        // Cross-Service Queries (Aggregations)
        // ============================================

        if (lowerPromql.contains("topk")) {
            if (lowerPromql.contains("container_cpu_usage")) {
                log.debug("Detected TOP CPU services query");
                return "mock-data/top-cpu-high-load.json";
            }
            if (lowerPromql.contains("container_memory")) {
                log.debug("Detected TOP memory services query");
                return "mock-data/top-memory-services.json";
            }
            return "mock-data/top-cpu-high-load.json";
        }

        if (lowerPromql.contains("up") && lowerPromql.contains("== 0")) {
            log.debug("Detected UNHEALTHY services query");
            return "mock-data/unhealthy-services.json";
        }

        if (lowerPromql.contains("group(up)") || (lowerPromql.contains("group") && lowerPromql.contains("up") && lowerPromql.contains("by"))) {
            log.debug("Detected LIST ALL services query");
            return "mock-data/all-services.json";
        }

        // ============================================
        // Service-Specific Queries
        // ============================================

        if (serviceName != null) {
            // CPU Queries
            if (lowerPromql.contains("container_cpu_usage")) {
                return getServiceCpuMockFile(serviceName);
            }

            // Memory Queries
            if (lowerPromql.contains("container_memory")) {
                return getServiceMemoryMockFile(serviceName);
            }

            // HTTP Request Rate
            if (lowerPromql.contains("http_requests_total") && !lowerPromql.contains("5..")) {
                log.debug("Detected HTTP request rate query for {}", serviceName);
                return "mock-data/request-rate.json";
            }

            // Memory Utilization Percentage
            if (lowerPromql.contains("memory_usage") && lowerPromql.contains("memory_limit")) {
                log.debug("Detected memory utilization % query for {}", serviceName);
                return "mock-data/memory-utilization-percent.json";
            }

            // 24h Uptime
            if (lowerPromql.contains("avg_over_time") && lowerPromql.contains("24h")) {
                log.debug("Detected 24h uptime query for {}", serviceName);
                return "mock-data/uptime-24h.json";
            }

            // Error Rate (5xx responses)
            if (lowerPromql.contains("http_requests_total") && lowerPromql.contains("5..")) {
                log.debug("Detected error rate query for {}", serviceName);
                return "mock-data/error-rate-low.json";
            }

            // Latency (histogram quantile)
            if (lowerPromql.contains("histogram_quantile") || lowerPromql.contains("http_request_duration")) {
                log.debug("Detected latency query for {}", serviceName);
                return "mock-data/latency-p95.json";
            }

            // Service Health
            if (lowerPromql.contains("up")) {
                log.debug("Detected health check query for {}", serviceName);
                return "mock-data/service-health-response.json";
            }
        }

        // ============================================
        // Generic Fallbacks
        // ============================================

        if (lowerPromql.contains("container_cpu_usage")) {
            return "mock-data/cpu-usage-response.json";
        }

        if (lowerPromql.contains("container_memory")) {
            return "mock-data/memory-usage-response.json";
        }

        if (lowerPromql.contains("http_requests_total")) {
            return "mock-data/request-rate.json";
        }

        if (lowerPromql.contains("histogram_quantile")) {
            return "mock-data/latency-p95.json";
        }

        if (lowerPromql.contains("up")) {
            return "mock-data/service-health-response.json";
        }

        // Default: return generic healthy response
        log.warn("No pattern match for query: {}, returning generic response", promql);
        return "mock-data/service-health-response.json";
    }

    /**
     * Get service-specific CPU mock file
     */
    private String getServiceCpuMockFile(String serviceName) {
        // High-load COBRA services
        if (isHighLoadService(serviceName)) {
            log.debug("Service {} is in high-load state", serviceName);
            return "mock-data/" + serviceName + "-cpu-high.json";
        }

        // Python services (lower CPU usage)
        if (serviceName.contains("agent") || serviceName.contains("mcp")) {
            log.debug("Service {} is Python-based", serviceName);
            return "mock-data/" + serviceName + "-cpu.json";
        }

        // Check if service-specific file exists
        String serviceSpecificFile = "mock-data/" + serviceName + "-cpu.json";
        if (resourceExists(serviceSpecificFile)) {
            log.debug("Using service-specific CPU file: {}", serviceSpecificFile);
            return serviceSpecificFile;
        }

        // Default CPU response
        return "mock-data/cpu-usage-response.json";
    }

    /**
     * Get service-specific memory mock file
     */
    private String getServiceMemoryMockFile(String serviceName) {
        // Check if service-specific file exists
        String serviceSpecificFile = "mock-data/" + serviceName + "-memory.json";
        if (resourceExists(serviceSpecificFile)) {
            log.debug("Using service-specific memory file: {}", serviceSpecificFile);
            return serviceSpecificFile;
        }

        // Default memory response
        return "mock-data/memory-usage-response.json";
    }

    /**
     * Extract service name from PromQL query
     */
    private String extractServiceName(String promql) {
        Matcher matcher = SERVICE_NAME_PATTERN.matcher(promql);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }

    /**
     * Check if service is in high-load state
     */
    private boolean isHighLoadService(String serviceName) {
        if (serviceName == null) return false;
        for (String highLoadService : HIGH_LOAD_SERVICES) {
            if (serviceName.equals(highLoadService)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Check if a classpath resource exists
     */
    private boolean resourceExists(String resourcePath) {
        try {
            ClassPathResource resource = new ClassPathResource(resourcePath);
            return resource.exists();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Load mock data from classpath resource
     */
    private String loadMockData(String resourcePath) {
        try {
            ClassPathResource resource = new ClassPathResource(resourcePath);
            if (!resource.exists()) {
                log.warn("Mock data file not found: {}, using fallback", resourcePath);
                return getFallbackResponse();
            }

            byte[] bytes = resource.getInputStream().readAllBytes();
            String json = new String(bytes, StandardCharsets.UTF_8);
            log.debug("Loaded mock data from {}", resourcePath);
            return json;

        } catch (IOException e) {
            log.error("Failed to load mock data from {}", resourcePath, e);
            return getFallbackResponse();
        }
    }

    /**
     * Get fallback response when mock data is not found
     */
    private String getFallbackResponse() {
        return """
                {
                  "status": "success",
                  "data": {
                    "resultType": "vector",
                    "result": [
                      {
                        "metric": {
                          "service_name": "generic-service"
                        },
                        "value": [1707734400, "1.0"]
                      }
                    ]
                  }
                }
                """;
    }
}
