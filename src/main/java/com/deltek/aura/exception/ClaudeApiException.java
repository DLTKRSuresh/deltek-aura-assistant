package com.deltek.aura.exception;

/**
 * Exception thrown when Claude API returns an error or is unreachable
 */
public class ClaudeApiException extends RuntimeException {

    public ClaudeApiException(String message) {
        super(message);
    }

    public ClaudeApiException(String message, Throwable cause) {
        super(message, cause);
    }
}
