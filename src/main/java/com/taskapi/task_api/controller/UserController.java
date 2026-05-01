package com.taskapi.task_api.controller;

import com.taskapi.task_api.dto.request.UserRoleRequest;
import com.taskapi.task_api.dto.request.UserUpdateRequest;
import com.taskapi.task_api.dto.response.UserResponse;
import com.taskapi.task_api.security.JwtService;
import com.taskapi.task_api.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "Gerenciamento de usuários")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserService userService;
    private final JwtService jwtService;

    @GetMapping
    @Operation(summary = "Listar todos os usuários [ADMIN]")
    public ResponseEntity<List<UserResponse>> findAll() {
        return ResponseEntity.ok(userService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar usuário por ID")
    public ResponseEntity<UserResponse> findById(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestHeader("Authorization") String token) {

        UUID requesterId = jwtService.extractUserId(token.substring(7));
        String role = userDetails.getAuthorities().iterator().next().getAuthority();
        return ResponseEntity.ok(userService.findById(id, requesterId, role));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar usuário")
    public ResponseEntity<UserResponse> update(
            @PathVariable UUID id,
            @Valid @RequestBody UserUpdateRequest request,
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestHeader("Authorization") String token) {

        UUID requesterId = jwtService.extractUserId(token.substring(7));
        String role = userDetails.getAuthorities().iterator().next().getAuthority();
        return ResponseEntity.ok(userService.update(id, request, requesterId, role));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Deletar usuário (soft delete) [ADMIN]")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        userService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/role")
    @Operation(summary = "Alterar role do usuário [ADMIN]")
    public ResponseEntity<UserResponse> updateRole(
            @PathVariable UUID id,
            @Valid @RequestBody UserRoleRequest request) {
        return ResponseEntity.ok(userService.updateRole(id, request));
    }
}
