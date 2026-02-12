package com.deltek.aura;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * AURA - Apollo Unified Reliability Assistant
 * AI-Powered SRE Copilot for Prometheus
 *
 * Converts plain English queries into PromQL, executes them against Apollo Prometheus,
 * and returns intelligent summaries with recommended actions.
 *
 * @author Deltek AI Hackathon Team
 * @version 0.1.0
 */
@SpringBootApplication
public class AuraApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuraApplication.class, args);
    }
}
