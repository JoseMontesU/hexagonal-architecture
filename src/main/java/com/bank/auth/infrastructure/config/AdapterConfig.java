package com.bank.auth.infrastructure.config;

import com.bank.auth.application.ports.out.FakeApiPort;
import com.bank.auth.application.ports.out.JwtTokenPort;
import com.bank.auth.application.ports.out.UserRepositoryPort;
import com.bank.auth.infrastructure.output.fake_api.FakeApiAdapter;
import com.bank.auth.infrastructure.output.persistence.UserPersistenceAdapter;
import com.bank.auth.infrastructure.output.persistence.r2dbc.UserR2dbcRepository;
import com.bank.auth.infrastructure.output.security.JwtSecurityAdapter;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.RetryRegistry;
import io.github.resilience4j.timelimiter.TimeLimiterRegistry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class AdapterConfig {

    @Bean
    public UserRepositoryPort userRepositoryPort(UserR2dbcRepository userR2dbcRepository) {
        return new UserPersistenceAdapter(userR2dbcRepository);
    }

    @Bean
    public JwtTokenPort jwtTokenPort(@Value("${jwt.secret:defaultSecretKeyWithAtLeast32CharactersLong0123456789}") String secretKey) {
        return new JwtSecurityAdapter(secretKey);
    }

    @Bean
    public FakeApiPort fakeApiPort(WebClient webClient,
                                   CircuitBreakerRegistry cbRegistry,
                                   RetryRegistry retryRegistry,
                                   TimeLimiterRegistry tlRegistry) {
        return new FakeApiAdapter(webClient, cbRegistry, retryRegistry, tlRegistry);
    }
}
