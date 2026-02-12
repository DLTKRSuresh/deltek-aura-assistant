package com.deltek.aura.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

/**
 * Service to load and provide Deltek Cloud Platform knowledge for intelligent query responses
 */
@Slf4j
@Service
public class PlatformKnowledgeService {

    private final Map<String, String> knowledgeBase = new HashMap<>();
    private static final String MEMORY_PATH = System.getProperty("user.home") +
            "/.claude/projects/-Users-rsuresh-Documents-GitHub-OnMac-deltek-cloud/memory/";

    public PlatformKnowledgeService() {
        loadKnowledgeBase();
    }

    /**
     * Load platform knowledge from memory files
     */
    private void loadKnowledgeBase() {
        try {
            // Load core platform knowledge
            knowledgeBase.put("architecture", loadFile("architecture.md"));
            knowledgeBase.put("deployment", loadFile("deployment-patterns.md"));
            knowledgeBase.put("crossplane", loadFile("crossplane-compositions.md"));
            knowledgeBase.put("security", loadFile("security-patterns.md"));
            knowledgeBase.put("apollo-stack", loadFile("apollo-stack.md"));
            knowledgeBase.put("overview", loadFile("MEMORY.md"));

            log.info("Loaded {} platform knowledge documents", knowledgeBase.size());
        } catch (Exception e) {
            log.warn("Could not load all platform knowledge: {}", e.getMessage());
        }
    }

    /**
     * Load a knowledge file
     */
    private String loadFile(String filename) {
        try {
            Path path = Paths.get(MEMORY_PATH + filename);
            if (Files.exists(path)) {
                String content = Files.readString(path);
                log.debug("Loaded knowledge file: {}", filename);
                return content;
            }
        } catch (IOException e) {
            log.warn("Failed to load {}: {}", filename, e.getMessage());
        }
        return "";
    }

    /**
     * Get relevant knowledge for a query
     */
    public String getRelevantKnowledge(String query) {
        String lowerQuery = query.toLowerCase();

        StringBuilder context = new StringBuilder();
        context.append("# Deltek Cloud Platform Context\n\n");

        // Match query to specific knowledge domain
        if (lowerQuery.contains("deploy") || lowerQuery.contains("argo") ||
            lowerQuery.contains("gitops") || lowerQuery.contains("workflow")) {
            context.append(knowledgeBase.getOrDefault("deployment", ""));
        } else if (lowerQuery.contains("crossplane") || lowerQuery.contains("database") ||
                   lowerQuery.contains("claim") || lowerQuery.contains("iac") ||
                   lowerQuery.contains("provision")) {
            context.append(knowledgeBase.getOrDefault("crossplane", ""));
        } else if (lowerQuery.contains("architecture") || lowerQuery.contains("structure") ||
                   lowerQuery.contains("shard") || lowerQuery.contains("tenancy") ||
                   lowerQuery.contains("oke") || lowerQuery.contains("kubernetes")) {
            context.append(knowledgeBase.getOrDefault("architecture", ""));
        } else if (lowerQuery.contains("security") || lowerQuery.contains("access")) {
            context.append(knowledgeBase.getOrDefault("security", ""));
        } else if (lowerQuery.contains("apollo") || lowerQuery.contains("mimir") ||
                   lowerQuery.contains("prometheus") || lowerQuery.contains("metrics")) {
            context.append(knowledgeBase.getOrDefault("apollo-stack", ""));
        } else {
            // General platform overview for broad questions like:
            // "What is Deltek Cloud Platform?"
            // "Tell me about the platform"
            // "Do you know about Deltek Cloud?"
            context.append(knowledgeBase.getOrDefault("overview", ""));
        }

        return context.toString();
    }

    /**
     * Check if query is about platform configuration/architecture
     */
    public boolean isConfigurationQuery(String query) {
        String lowerQuery = query.toLowerCase();
        return lowerQuery.contains("config") ||
               lowerQuery.contains("setup") ||
               lowerQuery.contains("architecture") ||
               lowerQuery.contains("deploy") ||
               lowerQuery.contains("how to") ||
               lowerQuery.contains("what is") ||
               lowerQuery.contains("crossplane") ||
               lowerQuery.contains("terraform") ||
               lowerQuery.contains("claim") ||
               lowerQuery.contains("deltek cloud platform") ||
               lowerQuery.contains("deltek cloud") ||
               lowerQuery.contains("platform") ||
               lowerQuery.contains("about") ||
               lowerQuery.contains("tell me") ||
               lowerQuery.contains("explain") ||
               lowerQuery.contains("shard") ||
               lowerQuery.contains("oke") ||
               lowerQuery.contains("kubernetes") ||
               lowerQuery.contains("k8s") ||
               lowerQuery.contains("iac") ||
               lowerQuery.contains("infrastructure") ||
               lowerQuery.contains("provision") ||
               lowerQuery.contains("argo") ||
               lowerQuery.contains("gitops") ||
               lowerQuery.contains("tenancy") ||
               lowerQuery.contains("oci");
    }
}
