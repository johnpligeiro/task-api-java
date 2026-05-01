package com.taskapi.task_api.service;

import com.taskapi.task_api.domain.entity.User;
import com.taskapi.task_api.domain.enums.Role;
import com.taskapi.task_api.dto.request.LoginRequest;
import com.taskapi.task_api.dto.request.RegisterRequest;
import com.taskapi.task_api.dto.response.AuthResponse;
import com.taskapi.task_api.exception.BusinessException;
import com.taskapi.task_api.mapper.UserMapper;
import com.taskapi.task_api.repository.UserRepository;
import com.taskapi.task_api.security.JwtService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtService jwtService;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private UserMapper userMapper;

    @InjectMocks
    private AuthService authService;

    @Test
    @DisplayName("Deve registrar usuário com sucesso")
    void register_success() {
        RegisterRequest request = new RegisterRequest();
        request.setName("João");
        request.setEmail("joao@email.com");
        request.setPassword("senha123");

        User savedUser = User.builder()
                .id(UUID.randomUUID())
                .name("João")
                .email("joao@email.com")
                .role(Role.USER)
                .active(true)
                .build();

        when(userRepository.existsByEmail(any())).thenReturn(false);
        when(passwordEncoder.encode(any())).thenReturn("hashSenha");
        when(userRepository.save(any())).thenReturn(savedUser);
        when(jwtService.generateToken(any(), any(), any())).thenReturn("token.jwt");
        when(userMapper.toResponse(any())).thenReturn(null);

        AuthResponse response = authService.register(request);

        assertThat(response.getAccessToken()).isEqualTo("token.jwt");
        assertThat(response.getTokenType()).isEqualTo("Bearer");
        verify(userRepository).save(any());
    }

    @Test
    @DisplayName("Deve lançar exceção ao registrar email duplicado")
    void register_duplicateEmail_throwsException() {
        RegisterRequest request = new RegisterRequest();
        request.setEmail("joao@email.com");

        when(userRepository.existsByEmail("joao@email.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Email já cadastrado");
    }

    @Test
    @DisplayName("Deve autenticar usuário com sucesso")
    void login_success() {
        LoginRequest request = new LoginRequest();
        request.setEmail("joao@email.com");
        request.setPassword("senha123");

        User user = User.builder()
                .id(UUID.randomUUID())
                .email("joao@email.com")
                .role(Role.USER)
                .active(true)
                .build();

        when(userRepository.findByEmail("joao@email.com")).thenReturn(Optional.of(user));
        when(jwtService.generateToken(any(), any(), any())).thenReturn("token.jwt");
        when(userMapper.toResponse(any())).thenReturn(null);
        doNothing().when(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));

        AuthResponse response = authService.login(request);

        assertThat(response.getAccessToken()).isEqualTo("token.jwt");
    }
}
