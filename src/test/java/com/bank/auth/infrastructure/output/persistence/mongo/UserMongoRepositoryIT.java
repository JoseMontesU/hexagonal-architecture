package com.bank.auth.infrastructure.output.persistence.mongo;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import reactor.test.StepVerifier;

@SpringBootTest
@Testcontainers
class UserMongoRepositoryIT {

    @Container
    @ServiceConnection
    static MongoDBContainer mongoDBContainer = new MongoDBContainer("mongo:6.0.14");

    @Autowired
    private UserMongoRepository repository;

    @Autowired
    private ReactiveMongoTemplate reactiveMongoTemplate;

    @Test
    @DisplayName("Debería encontrar un usuario existente por su nombre de usuario")
    void shouldFindUserByUsername() {
        // Arrange
        String username = "mi_usuario";
        UserDocument newUser = new UserDocument(null, username, "hash", "ACTIVE");

        reactiveMongoTemplate.save(newUser).block();

        // Act & Assert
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
