package com.taskapi.task_api.service;

import com.taskapi.task_api.domain.entity.User;
import com.taskapi.task_api.dto.request.UserRoleRequest;
import com.taskapi.task_api.dto.request.UserUpdateRequest;
import com.taskapi.task_api.dto.response.UserResponse;
import com.taskapi.task_api.exception.ResourceNotFoundException;
import com.taskapi.task_api.mapper.UserMapper;
import com.taskapi.task_api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    public List<UserResponse> findAll() {
        return userRepository.findAllActive()
                .stream()
                .map(userMapper::toResponse)
                .toList();
    }

    public UserResponse findById(UUID id, UUID requesterId, String requesterRole) {
        if (!isAdminOrSelf(id, requesterId, requesterRole)) {
            throw new AccessDeniedException("Você não tem permissão para visualizar este usuário");
        }
        User user = userRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário", "id", id));
        return userMapper.toResponse(user);
    }

    @Transactional
    public UserResponse update(UUID id, UserUpdateRequest request, UUID requesterId, String requesterRole) {
        if (!isAdminOrSelf(id, requesterId, requesterRole)) {
            throw new AccessDeniedException("Você não tem permissão para atualizar este usuário");
        }
        User user = userRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário", "id", id));

        user.setName(request.getName());
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        return userMapper.toResponse(userRepository.save(user));
    }

    @Transactional
    public void delete(UUID id) {
        User user = userRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário", "id", id));
        user.setActive(false);
        userRepository.save(user);
    }

    @Transactional
    public UserResponse updateRole(UUID id, UserRoleRequest request) {
        User user = userRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário", "id", id));
        user.setRole(request.getRole());
        return userMapper.toResponse(userRepository.save(user));
    }

    private boolean isAdminOrSelf(UUID targetId, UUID requesterId, String requesterRole) {
        return "ROLE_ADMIN".equals(requesterRole) || targetId.equals(requesterId);
    }
}
