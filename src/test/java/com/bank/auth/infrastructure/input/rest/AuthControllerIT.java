package com.bank.auth.infrastructure.input.rest;

import com.bank.auth.application.ports.out.UserRepositoryPort;
import com.bank.auth.domain.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.util.Map;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AuthControllerIT {

    private WebTestClient webTestClient;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Burlamos la base de datos para no depender de SQL Server en la fase de pruebas
    @MockitoBean
    private UserRepositoryPort userRepositoryPort;

    @BeforeEach
    void setUp(ApplicationContext context) {
        // Configuramos el cliente manualmente apuntando al contexto de la aplicación
        this.webTestClient = WebTestClient.bindToApplicationContext(context)
                .configureClient()
                .build();
    }

    @Test
    @DisplayName("IT: Debería autenticar al usuario y retornar un JWT válido")
    void shouldLoginSuccessfullyAndReturnJwt() {
        // Arrange: Preparamos los datos de la petición y el mock de la BD
        String rawPassword = "mi_password123";
        String encodedPassword = passwordEncoder.encode(rawPassword);

        User activeUser = User.builder()
                .id("12345")
                .username("mi_usuario")
                .password(encodedPassword)
                .status("ACTIVE")
                .build();

        when(userRepositoryPort.findByUsername("mi_usuario"))
                .thenReturn(Mono.just(activeUser));

        Map<String, String> loginRequest = Map.of(
                "username", "mi_usuario",
                "password", rawPassword
        );

        // Act & Assert: Hacemos la llamada HTTP completa y verificamos la respuesta
        webTestClient.post()
                .uri("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(loginRequest)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.token").isNotEmpty()
                .jsonPath("$.expiresIn").exists();
    }

    @Test
    @DisplayName("IT: Debería fallar con 401 Unauthorized si las credenciales son incorrectas")
    void shouldFailWhenCredentialsAreInvalid() {
        // Arrange
        when(userRepositoryPort.findByUsername(anyString()))
                .thenReturn(Mono.empty()); // Simulamos que el usuario no existe

        Map<String, String> loginRequest = Map.of(
                "username", "usuario_inexistente",
                "password", "clave_falsa"
        );

        // Act & Assert
        webTestClient.post()
                .uri("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(loginRequest)
                .exchange()
                // Dependiendo de tu GlobalExceptionHandler, esto podría ser 400, 401 o 403.
                // Asumiendo que manejas AuthException retornando un 401 Unauthorized:
                .expectStatus().isUnauthorized();
    }
}