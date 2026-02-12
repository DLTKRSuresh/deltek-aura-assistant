package com.deltek.aura.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Data
@Component
@ConfigurationProperties(prefix = "apollo.prometheus")
public class ApolloProperties {

    /**
     * Apollo Prometheus server URL
     */
    private String url;

    /**
     * Enable mock mode for development/demo without real Prometheus
     */
    private boolean mockEnabled = true;

    /**
     * Timeout for Prometheus API calls
     */
    private Duration timeout = Duration.ofSeconds(10);
}
