package com.bank.auth.infrastructure.output.persistence;

import com.bank.auth.application.ports.out.UserRepositoryPort;
import com.bank.auth.domain.model.User;
import com.bank.auth.infrastructure.output.persistence.r2dbc.UserR2dbcRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class UserPersistenceAdapter implements UserRepositoryPort {

    private final UserR2dbcRepository repository;

    @Override
    public Mono<User> findByUsername(String username) {
        return repository.findByUsername(username)
                .map(entity -> User.builder()
                        .id(entity.getId())
                        .username(entity.getUsername())
                        .password(entity.getPassword())
                        .status(entity.getStatus())
                        .build());
    }
}
