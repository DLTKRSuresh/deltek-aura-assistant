package com.deltek.aura.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Data
@Component
@ConfigurationProperties(prefix = "claude.api")
public class ClaudeProperties {

    /**
     * Claude API key (from environment variable CLAUDE_API_KEY)
     */
    private String key;

    /**
     * Claude API endpoint URL
     */
    private String url;

    /**
     * Claude model to use (e.g., claude-3-5-sonnet-20241022)
     */
    private String model;

    /**
     * Maximum tokens in Claude response
     */
    private int maxTokens = 2048;

    /**
     * Timeout for Claude API calls
     */
    private Duration timeout = Duration.ofSeconds(30);
}
