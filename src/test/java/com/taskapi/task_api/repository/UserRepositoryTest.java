package com.taskapi.task_api.repository;

import com.taskapi.task_api.domain.entity.User;
import com.taskapi.task_api.domain.enums.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    private User user;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .name("João Silva")
                .email("joao@example.com")
                .password("senhaHash")
                .role(Role.USER)
                .active(true)
                .build();
        userRepository.save(user);
    }

    @Test
    @DisplayName("Deve encontrar usuário por email")
    void findByEmail_shouldReturnUser() {
        Optional<User> found = userRepository.findByEmail("joao@example.com");
        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("João Silva");
    }

    @Test
    @DisplayName("Deve retornar vazio para email inexistente")
    void findByEmail_shouldReturnEmpty() {
        Optional<User> found = userRepository.findByEmail("naoexiste@example.com");
        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("Deve verificar existência de email")
    void existsByEmail_shouldReturnTrue() {
        assertThat(userRepository.existsByEmail("joao@example.com")).isTrue();
        assertThat(userRepository.existsByEmail("outro@example.com")).isFalse();
    }

    @Test
    @DisplayName("Deve listar apenas usuários ativos")
    void findAllActive_shouldReturnOnlyActiveUsers() {
        User inactive = User.builder()
                .name("Inativo")
                .email("inativo@example.com")
                .password("hash")
                .role(Role.USER)
                .active(false)
                .build();
        userRepository.save(inactive);

        var actives = userRepository.findAllActive();
        assertThat(actives).hasSize(1);
        assertThat(actives.get(0).getEmail()).isEqualTo("joao@example.com");
    }

    @Test
    @DisplayName("Deve encontrar usuário ativo por ID")
    void findByIdAndActiveTrue_shouldReturnUser() {
        var found = userRepository.findByIdAndActiveTrue(user.getId());
        assertThat(found).isPresent();
    }

    @Test
    @DisplayName("Não deve encontrar usuário inativo por ID")
    void findByIdAndActiveTrue_shouldReturnEmptyForInactive() {
        user.setActive(false);
        userRepository.save(user);

        var found = userRepository.findByIdAndActiveTrue(user.getId());
        assertThat(found).isEmpty();
    }
}
