package com.taskapi.task_api.service;

import com.taskapi.task_api.domain.entity.User;
import com.taskapi.task_api.domain.enums.Role;
import com.taskapi.task_api.dto.request.UserRoleRequest;
import com.taskapi.task_api.dto.request.UserUpdateRequest;
import com.taskapi.task_api.dto.response.UserResponse;
import com.taskapi.task_api.exception.ResourceNotFoundException;
import com.taskapi.task_api.mapper.UserMapper;
import com.taskapi.task_api.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private UserMapper userMapper;

    @InjectMocks
    private UserService userService;

    private User user;
    private UUID userId;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        user = User.builder()
                .id(userId)
                .name("João")
                .email("joao@email.com")
                .role(Role.USER)
                .active(true)
                .build();
    }

    @Test
    @DisplayName("Deve listar todos os usuários ativos")
    void findAll_shouldReturnActiveUsers() {
        when(userRepository.findAllActive()).thenReturn(List.of(user));
        when(userMapper.toResponse(user)).thenReturn(mock(UserResponse.class));

        var result = userService.findAll();
        assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("ADMIN deve acessar qualquer usuário")
    void findById_adminCanAccessAny() {
        UUID adminId = UUID.randomUUID();
        when(userRepository.findByIdAndActiveTrue(userId)).thenReturn(Optional.of(user));
        when(userMapper.toResponse(user)).thenReturn(mock(UserResponse.class));

        var result = userService.findById(userId, adminId, "ROLE_ADMIN");
        assertThat(result).isNotNull();
    }

    @Test
    @DisplayName("USER não deve acessar outro usuário")
    void findById_userCannotAccessOther() {
        UUID otherUserId = UUID.randomUUID();
        assertThatThrownBy(() -> userService.findById(userId, otherUserId, "ROLE_USER"))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    @DisplayName("Deve lançar exceção para usuário não encontrado")
    void findById_notFound() {
        when(userRepository.findByIdAndActiveTrue(userId)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> userService.findById(userId, userId, "ROLE_USER"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("Deve fazer soft delete do usuário")
    void delete_shouldSetActiveFalse() {
        when(userRepository.findByIdAndActiveTrue(userId)).thenReturn(Optional.of(user));
        when(userRepository.save(any())).thenReturn(user);

        userService.delete(userId);

        assertThat(user.getActive()).isFalse();
        verify(userRepository).save(user);
    }

    @Test
    @DisplayName("Deve atualizar role do usuário")
    void updateRole_shouldChangeRole() {
        UserRoleRequest request = new UserRoleRequest();
        request.setRole(Role.ADMIN);

        when(userRepository.findByIdAndActiveTrue(userId)).thenReturn(Optional.of(user));
        when(userRepository.save(any())).thenReturn(user);
        when(userMapper.toResponse(any())).thenReturn(mock(UserResponse.class));

        userService.updateRole(userId, request);

        assertThat(user.getRole()).isEqualTo(Role.ADMIN);
    }
}
