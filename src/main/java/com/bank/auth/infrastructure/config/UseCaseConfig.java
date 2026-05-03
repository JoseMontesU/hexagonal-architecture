package com.bank.auth.infrastructure.config;

import com.bank.auth.application.ports.in.LoginUseCase;
import com.bank.auth.application.ports.out.FakeApiPort;
import com.bank.auth.application.ports.out.JwtTokenPort;
import com.bank.auth.application.ports.out.UserRepositoryPort;
import com.bank.auth.application.service.AuthServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class UseCaseConfig {

    @Bean
    public LoginUseCase loginUseCase(
            UserRepositoryPort userRepositoryPort,
            JwtTokenPort jwtTokenPort,
            PasswordEncoder passwordEncoder,
            FakeApiPort fakeApiPort
    ) {
        return new AuthServiceImpl(userRepositoryPort, jwtTokenPort, passwordEncoder, fakeApiPort);
    }
}
