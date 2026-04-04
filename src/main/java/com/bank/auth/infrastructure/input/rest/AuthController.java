package com.bank.auth.infrastructure.input.rest;

import com.bank.auth.application.ports.in.LoginUseCase;
import com.bank.auth.domain.exception.AuthException;
import com.bank.auth.infrastructure.input.rest.dto.LoginRequest;
import com.bank.auth.infrastructure.input.rest.dto.LoginResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {
    private final Logger logger = LoggerFactory.getLogger(AuthController.class);

    private final LoginUseCase loginUseCase;

    @PostMapping("/login")
    public Mono<ResponseEntity<LoginResponse>> login(@RequestBody Mono<LoginRequest> loginRequestMono) {
        return loginRequestMono
                .doOnNext(request -> logger.info("Received login request: {}", request))
                .flatMap(request -> loginUseCase.login(request.getUsername(), request.getPassword()))
                .map(token -> ResponseEntity.ok(LoginResponse.builder()
                        .token(token.getToken())
                        .expiresIn(token.getExpiresIn())
                        .build()))
                .onErrorResume(AuthException.class, e -> Mono.just(ResponseEntity.status(HttpStatus.UNAUTHORIZED).build()));
    }
}
