package com.deltek.aura.client;

import com.deltek.aura.exception.PrometheusApiException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.core.publisher.Mono;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Client for interacting with Prometheus Query API
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PrometheusApiClient {

    @Qualifier("prometheusWebClient")
    private final WebClient prometheusWebClient;

    /**
     * Execute a PromQL query against Prometheus
     *
     * @param promql The PromQL query to execute
     * @return The raw JSON response from Prometheus
     * @throws PrometheusApiException if the API call fails
     */
    public String executeQuery(String promql) {
        log.debug("Executing PromQL query: {}", promql);

        try {
            String encodedQuery = URLEncoder.encode(promql, StandardCharsets.UTF_8);

            String response = prometheusWebClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/query")
                            .queryParam("query", promql)
                            .build())
                    .retrieve()
                    .onStatus(
                            status -> status.is4xxClientError() || status.is5xxServerError(),
                            clientResponse -> clientResponse.bodyToMono(String.class)
                                    .flatMap(errorBody -> {
                                        log.error("Prometheus API error: {}", errorBody);
                                        return Mono.error(new PrometheusApiException(
                                                "Prometheus API returned error: " + clientResponse.statusCode()));
                                    })
                    )
                    .bodyToMono(String.class)
                    .block();

            if (response == null) {
                throw new PrometheusApiException("Received null response from Prometheus API");
            }

            log.debug("Prometheus API response: {}", response);
            return response;

        } catch (PrometheusApiException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error calling Prometheus API", e);
            throw new PrometheusApiException("Failed to call Prometheus API: " + e.getMessage(), e);
        }
    }
}
