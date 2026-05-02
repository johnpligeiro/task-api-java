package com.taskapi.task_api.controller;

import com.taskapi.task_api.dto.request.TaskRequest;
import com.taskapi.task_api.dto.request.TaskStatusRequest;
import com.taskapi.task_api.dto.response.TaskResponse;
import com.taskapi.task_api.security.JwtService;
import com.taskapi.task_api.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tasks")
@RequiredArgsConstructor
@Tag(name = "Tasks", description = "Gerenciamento de tarefas")
@SecurityRequirement(name = "bearerAuth")
public class TaskController {

    private final TaskService taskService;
    private final JwtService jwtService;

    @GetMapping
    @Operation(summary = "Listar tarefas (USER vê as suas; ADMIN vê todas)")
    public ResponseEntity<List<TaskResponse>> findAll(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestHeader("Authorization") String token) {

        UUID requesterId = jwtService.extractUserId(token.substring(7));
        String role = userDetails.getAuthorities().iterator().next().getAuthority();
        return ResponseEntity.ok(taskService.findAll(requesterId, role));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar tarefa por ID")
    public ResponseEntity<TaskResponse> findById(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestHeader("Authorization") String token) {

        UUID requesterId = jwtService.extractUserId(token.substring(7));
        String role = userDetails.getAuthorities().iterator().next().getAuthority();
        return ResponseEntity.ok(taskService.findById(id, requesterId, role));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Criar nova tarefa")
    public ResponseEntity<TaskResponse> create(
            @Valid @RequestBody TaskRequest request,
            @RequestHeader("Authorization") String token) {

        UUID requesterId = jwtService.extractUserId(token.substring(7));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(taskService.create(request, requesterId));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar tarefa completa")
    public ResponseEntity<TaskResponse> update(
            @PathVariable UUID id,
            @Valid @RequestBody TaskRequest request,
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestHeader("Authorization") String token) {

        UUID requesterId = jwtService.extractUserId(token.substring(7));
        String role = userDetails.getAuthorities().iterator().next().getAuthority();
        return ResponseEntity.ok(taskService.update(id, request, requesterId, role));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Atualizar status da tarefa")
    public ResponseEntity<TaskResponse> updateStatus(
            @PathVariable UUID id,
            @Valid @RequestBody TaskStatusRequest request,
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestHeader("Authorization") String token) {

        UUID requesterId = jwtService.extractUserId(token.substring(7));
        String role = userDetails.getAuthorities().iterator().next().getAuthority();
        return ResponseEntity.ok(taskService.updateStatus(id, request, requesterId, role));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Deletar tarefa")
    public ResponseEntity<Void> delete(
            @PathVariable UUID id,
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestHeader("Authorization") String token) {

        UUID requesterId = jwtService.extractUserId(token.substring(7));
        String role = userDetails.getAuthorities().iterator().next().getAuthority();
        taskService.delete(id, requesterId, role);
        return ResponseEntity.noContent().build();
    }
}
