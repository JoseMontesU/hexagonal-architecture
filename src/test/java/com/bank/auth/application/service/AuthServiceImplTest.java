package com.bank.auth.application.service;

import com.bank.auth.application.ports.out.JwtTokenPort;
import com.bank.auth.application.ports.out.UserRepositoryPort;
import com.bank.auth.domain.exception.AuthException;
import com.bank.auth.domain.model.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepositoryPort userRepositoryPort;

    @Mock
    private JwtTokenPort jwtTokenPort;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthServiceImpl authService;

    @Test
    @DisplayName("Login successful - valid credentials")
    void loginSuccess() {
        // Arrange
        User mockUser = User.builder()
                .id("1")
                .username("john_doe")
                .password("encoded_pass")
                .status("ACTIVE")
                .build();

        when(userRepositoryPort.findByUsername("john_doe")).thenReturn(Mono.just(mockUser));
        when(passwordEncoder.matches("password123", "encoded_pass")).thenReturn(true);
        when(jwtTokenPort.generateToken(mockUser)).thenReturn(Mono.just("mock_jwt_token"));

        // Act & Assert
        StepVerifier.create(authService.login("john_doe", "password123"))
                .expectNextMatches(authToken -> "mock_jwt_token".equals(authToken.getToken())
                        && authToken.getExpiresIn() == 3600L)
                .verifyComplete();
    }

    @Test
    @DisplayName("Login failed - user not found")
    void loginFailedUserNotFound() {
        // Arrange
        when(userRepositoryPort.findByUsername("unknown")).thenReturn(Mono.empty());

        // Act & Assert
        StepVerifier.create(authService.login("unknown", "pass"))
                .expectErrorMatches(throwable -> throwable instanceof AuthException &&
                        throwable.getMessage().equals("Invalid credentials"))
                .verify();
    }

    @Test
    @DisplayName("Login failed - user not active")
    void loginFailedUserNotActive() {
        // Arrange
        User mockUser = User.builder()
                .id("1")
                .username("john_doe")
                .password("encoded_pass")
                .status("INACTIVE")
                .build();

        when(userRepositoryPort.findByUsername("john_doe")).thenReturn(Mono.just(mockUser));

        // Act & Assert
        StepVerifier.create(authService.login("john_doe", "pass"))
                .expectErrorMatches(throwable -> throwable instanceof AuthException &&
                        throwable.getMessage().equals("User is not active"))
                .verify();
    }

    @Test
    @DisplayName("Login failed - wrong password")
    void loginFailedWrongPassword() {
        // Arrange
        User mockUser = User.builder()
                .id("1")
                .username("john_doe")
                .password("encoded_pass")
                .status("ACTIVE")
                .build();

        when(userRepositoryPort.findByUsername("john_doe")).thenReturn(Mono.just(mockUser));
        when(passwordEncoder.matches("wrong_pass", "encoded_pass")).thenReturn(false);

        // Act & Assert
        StepVerifier.create(authService.login("john_doe", "wrong_pass"))
                .expectErrorMatches(throwable -> throwable instanceof AuthException &&
                        throwable.getMessage().equals("Invalid credentials"))
                .verify();
    }
}
