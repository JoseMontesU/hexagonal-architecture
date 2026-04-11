package com.bank.auth.infrastructure.output.persistence;

import com.bank.auth.infrastructure.output.persistence.mongo.UserDocument;
import com.bank.auth.infrastructure.output.persistence.mongo.UserMongoRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserPersistenceAdapterTest {

    @Mock
    private UserMongoRepository repository;

    @InjectMocks
    private UserPersistenceAdapter adapter;

    @Test
    @DisplayName("Debería retornar un User de dominio cuando el repositorio encuentra la entidad")
    void findByUsername_WhenUserExists_ReturnsDomainUser() {
        // Arrange
        String username = "testuser";
        UserDocument entity = new UserDocument("1", username, "encoded_pass", "ACTIVE");

        when(repository.findByUsername(username)).thenReturn(Mono.just(entity));

        // Act & Assert
        StepVerifier.create(adapter.findByUsername(username))
                .expectNextMatches(user ->
                        user.getUsername().equals(username) &&
                                user.getId().equals("1") &&
                                user.getStatus().equals("ACTIVE")
                )
                .verifyComplete();

        verify(repository).findByUsername(username);
    }

    @Test
    @DisplayName("Debería retornar Mono.empty() cuando el usuario no existe en la base de datos")
    void findByUsername_WhenUserDoesNotExist_ReturnsEmptyMono() {
        // Arrange
        String username = "nonexistent";
        when(repository.findByUsername(username)).thenReturn(Mono.empty());

        // Act & Assert
        StepVerifier.create(adapter.findByUsername(username))
                .expectNextCount(0)
                .verifyComplete();

        verify(repository).findByUsername(username);
    }
}