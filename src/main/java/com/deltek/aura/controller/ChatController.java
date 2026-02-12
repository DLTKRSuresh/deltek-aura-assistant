package com.deltek.aura.controller;

import com.deltek.aura.model.dto.ChatRequest;
import com.deltek.aura.model.dto.ChatResponse;
import com.deltek.aura.service.AuraService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for AURA chat API
 */
@Slf4j
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class ChatController {

    private final AuraService auraService;

    /**
     * Process a natural language query about service health/metrics
     *
     * @param request The user's plain English query
     * @return ChatResponse with intent, PromQL, summary, and recommended action
     */
    @PostMapping("/chat")
    public ResponseEntity<ChatResponse> chat(@Valid @RequestBody ChatRequest request) {
        log.info("Received chat request: {}", request.message());

        ChatResponse response = auraService.processQuery(request);

        log.info("Returning response for intent: {}", response.intent());
        return ResponseEntity.ok(response);
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("AURA is operational");
    }
}
