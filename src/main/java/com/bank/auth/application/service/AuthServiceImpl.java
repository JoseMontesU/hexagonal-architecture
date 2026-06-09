package com.bank.auth.application.service;

import com.bank.auth.application.ports.in.LoginUseCase;
import com.bank.auth.application.ports.out.FakeApiPort;
import com.bank.auth.application.ports.out.JwtTokenPort;
import com.bank.auth.application.ports.out.UserRepositoryPort;
import com.bank.auth.domain.exception.AuthException;
import com.bank.auth.domain.model.AuthToken;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class AuthServiceImpl implements LoginUseCase {
    private final Logger logger = LoggerFactory.getLogger(AuthServiceImpl.class);

    private final UserRepositoryPort userRepositoryPort;
    private final JwtTokenPort jwtTokenPort;
    private final PasswordEncoder passwordEncoder;
    private final FakeApiPort fakeApiPort;

    @Override
    public Mono<AuthToken> login(String username, String password) {
        return userRepositoryPort.findByUsername(username)
                .doOnNext(user -> logger.info("User retrieved from DB: {}", user))
                .switchIfEmpty(Mono.error(new AuthException("Invalid credentials")))
                .filter(user -> "ACTIVE".equalsIgnoreCase(user.getStatus()))
                .switchIfEmpty(Mono.error(new AuthException("User is not active")))
                .filter(user -> passwordEncoder.matches(password, user.getPassword()))
                .doOnNext(user -> logger.info("Password matches for user: {}", user.getUsername()))
                .switchIfEmpty(Mono.error(new AuthException("Invalid credentials")))
                .flatMap(user -> fakeApiPort.getProducts()
                        .collectList()
                        .flatMap(products -> {
                            if (products.size() < 100) {
                                logger.error("Not enough products available to complete login");
                                return Mono.error(new AuthException("No products available to complete login"));
                            }
                            return Mono.just(user);
                        }))
                .flatMap(user -> jwtTokenPort.generateToken(user)
                        .map(token -> AuthToken.builder()
                                .token(token)
                                .expiresIn(3600L) // 1 hora
                                .build()));
    }
}
