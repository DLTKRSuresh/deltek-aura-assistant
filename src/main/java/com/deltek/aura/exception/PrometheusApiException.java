package com.deltek.aura.exception;

/**
 * Exception thrown when Prometheus API returns an error or is unreachable
 */
public class PrometheusApiException extends RuntimeException {

    public PrometheusApiException(String message) {
        super(message);
    }

    public PrometheusApiException(String message, Throwable cause) {
        super(message, cause);
    }
}
