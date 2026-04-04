package com.bank.auth.infrastructure.config;

import com.bank.auth.application.ports.out.JwtTokenPort;
import com.bank.auth.application.ports.out.UserRepositoryPort;
import com.bank.auth.infrastructure.output.persistence.UserPersistenceAdapter;
import com.bank.auth.infrastructure.output.persistence.r2dbc.UserR2dbcRepository;
import com.bank.auth.infrastructure.output.security.JwtSecurityAdapter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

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
}
