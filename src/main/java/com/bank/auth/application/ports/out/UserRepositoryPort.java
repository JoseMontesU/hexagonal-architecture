package com.bank.auth.application.ports.out;

import com.bank.auth.domain.model.User;
import reactor.core.publisher.Mono;

public interface UserRepositoryPort {
    Mono<User> findByUsername(String username);
}
