package com.bank.auth.infrastructure.output.persistence;

import com.bank.auth.infrastructure.output.persistence.r2dbc.UserEntity;
import com.bank.auth.infrastructure.output.persistence.r2dbc.UserR2dbcRepository;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.r2dbc.test.autoconfigure.DataR2dbcTest;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import reactor.test.StepVerifier;

@DataR2dbcTest
@Testcontainers
class UserR2dbcRepositoryIT {
    private static final Logger logger = org.slf4j.LoggerFactory.getLogger(UserR2dbcRepositoryIT.class);
    // Levantamos un contenedor real de postgress Server
    @Container
    @SuppressWarnings("resource")
    static PostgreSQLContainer<?> postgresContainer =
            new PostgreSQLContainer<>("postgres:16-alpine")
                    .withDatabaseName("testcontainers_demo")
                    .withUsername("test")
                    .withPassword("test")
                    .withExposedPorts(5432);

    @Autowired
    private UserR2dbcRepository repository;

    @Autowired
    private R2dbcEntityTemplate entityTemplate;

    // Configuramos dinámicamente las credenciales y URLs para que Spring use el contenedor
    @DynamicPropertySource
    static void registerDynamicProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.r2dbc.url", () -> String.format(
                "r2dbc:postgresql://%s:%d/%s",
                postgresContainer.getHost(),
                postgresContainer.getMappedPort(5432),
                postgresContainer.getDatabaseName()
        ));
        registry.add("spring.r2dbc.username", postgresContainer::getUsername);
        registry.add("spring.r2dbc.password", postgresContainer::getPassword);
    }

    @BeforeAll
    static void runMigrations() {
        Flyway.configure()
                .dataSource(postgresContainer.getJdbcUrl(), postgresContainer.getUsername(), postgresContainer.getPassword())
                .load()
                .migrate();
    }

    @Test
    @DisplayName("Debería encontrar un usuario existente por su nombre de usuario")
    void shouldFindUserByUsername() {
        // Arrange
        String username = "mi_usuario";
        UserEntity newUser = new UserEntity(java.util.UUID.randomUUID().toString(), username, "hash", "ACTIVE");

        // Guardamos el usuario forzando un INSERT para tener datos de prueba
        entityTemplate.insert(newUser).block();

        // Act & Assert usando StepVerifier para flujos reactivos
        StepVerifier.create(repository.findByUsername(username))
                .expectNextMatches(user -> user.getUsername().equals(username))
                .verifyComplete();
    }

    @Test
    @DisplayName("Debería retornar vacío si el usuario no existe")
    void shouldReturnEmptyWhenUserDoesNotExist() {
        // Act & Assert
        StepVerifier.create(repository.findByUsername("usuario_fantasma"))
                .verifyComplete();
    }
}