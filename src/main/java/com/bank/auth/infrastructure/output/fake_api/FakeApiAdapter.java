package com.bank.auth.infrastructure.output.fake_api;

import com.bank.auth.application.ports.out.FakeApiPort;
import com.bank.auth.infrastructure.output.fake_api.dto.ProductResponse;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.reactor.circuitbreaker.operator.CircuitBreakerOperator;
import io.github.resilience4j.reactor.retry.RetryOperator;
import io.github.resilience4j.reactor.timelimiter.TimeLimiterOperator;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryRegistry;
import io.github.resilience4j.timelimiter.TimeLimiter;
import io.github.resilience4j.timelimiter.TimeLimiterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;

public class FakeApiAdapter implements FakeApiPort {
    private static final Logger logger = LoggerFactory.getLogger(FakeApiAdapter.class);
    private final WebClient webClient;
    private final CircuitBreaker cb;
    private final Retry retry;
    private final TimeLimiter tl;


    public FakeApiAdapter(WebClient webClient, CircuitBreakerRegistry cb, RetryRegistry retry, TimeLimiterRegistry tl) {
        this.webClient = webClient;
        this.cb = cb.circuitBreaker("fake-api");
        this.retry = retry.retry("fake-api");
        this.tl = tl.timeLimiter("fake-api");
    }

    @Override
    public Flux<ProductResponse> getProducts() {

        return webClient.get()
                .uri("https://fakestoreapi.com/products")
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .onStatus(status -> status.is4xxClientError() || status.is5xxServerError(),
                        response -> response.bodyToMono(String.class)
                                .flatMap(b -> Mono.error(new RuntimeException(b))))
                .bodyToFlux(ProductResponse.class)
                .collectList()
                .doOnNext(products -> logger.info("Fetched {} products from Fake API", products.size()))
                .flatMapMany(Flux::fromIterable)
                .transformDeferred(CircuitBreakerOperator.of(cb))
                .transformDeferred(RetryOperator.of(retry))
                .transformDeferred(TimeLimiterOperator.of(tl))
                .timeout(Duration.ofSeconds(5));
    }
}
