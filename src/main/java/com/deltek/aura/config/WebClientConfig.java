package com.deltek.aura.config;

import io.netty.channel.ChannelOption;
import io.netty.handler.timeout.ReadTimeoutHandler;
import io.netty.handler.timeout.WriteTimeoutHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

@Configuration
@RequiredArgsConstructor
public class WebClientConfig {

    private final ClaudeProperties claudeProperties;
    private final ApolloProperties apolloProperties;

    @Bean(name = "claudeWebClient")
    public WebClient claudeWebClient() {
        HttpClient httpClient = HttpClient.create()
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS,
                        (int) claudeProperties.getTimeout().toMillis())
                .responseTimeout(claudeProperties.getTimeout())
                .doOnConnected(conn -> conn
                        .addHandlerLast(new ReadTimeoutHandler(
                                claudeProperties.getTimeout().getSeconds(), TimeUnit.SECONDS))
                        .addHandlerLast(new WriteTimeoutHandler(
                                claudeProperties.getTimeout().getSeconds(), TimeUnit.SECONDS)));

        return WebClient.builder()
                .baseUrl(claudeProperties.getUrl())
                .defaultHeader("x-api-key", claudeProperties.getKey())
                .defaultHeader("anthropic-version", "2023-06-01")
                .defaultHeader("Content-Type", "application/json")
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .build();
    }

    @Bean(name = "prometheusWebClient")
    public WebClient prometheusWebClient() {
        HttpClient httpClient = HttpClient.create()
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS,
                        (int) apolloProperties.getTimeout().toMillis())
                .responseTimeout(apolloProperties.getTimeout())
                .doOnConnected(conn -> conn
                        .addHandlerLast(new ReadTimeoutHandler(
                                apolloProperties.getTimeout().getSeconds(), TimeUnit.SECONDS))
                        .addHandlerLast(new WriteTimeoutHandler(
                                apolloProperties.getTimeout().getSeconds(), TimeUnit.SECONDS)));

        return WebClient.builder()
                .baseUrl(apolloProperties.getUrl())
                .defaultHeader("Content-Type", "application/json")
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .build();
    }
}
