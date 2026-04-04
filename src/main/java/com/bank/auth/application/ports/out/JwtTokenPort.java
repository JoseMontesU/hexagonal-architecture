package com.bank.auth.application.ports.out;

import com.bank.auth.domain.model.User;
import reactor.core.publisher.Mono;

public interface JwtTokenPort {
    Mono<String> generateToken(User user);
}
