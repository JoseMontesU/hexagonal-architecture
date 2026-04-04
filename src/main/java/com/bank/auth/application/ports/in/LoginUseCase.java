package com.bank.auth.application.ports.in;

import com.bank.auth.domain.model.AuthToken;
import reactor.core.publisher.Mono;

public interface LoginUseCase {
    Mono<AuthToken> login(String username, String password);
}
