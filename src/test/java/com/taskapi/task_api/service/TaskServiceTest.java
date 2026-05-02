package com.taskapi.task_api.service;

import com.taskapi.task_api.domain.entity.Task;
import com.taskapi.task_api.domain.entity.User;
import com.taskapi.task_api.domain.enums.Role;
import com.taskapi.task_api.domain.enums.TaskPriority;
import com.taskapi.task_api.domain.enums.TaskStatus;
import com.taskapi.task_api.dto.request.TaskRequest;
import com.taskapi.task_api.dto.request.TaskStatusRequest;
import com.taskapi.task_api.dto.response.TaskResponse;
import com.taskapi.task_api.exception.ResourceNotFoundException;
import com.taskapi.task_api.mapper.TaskMapper;
import com.taskapi.task_api.repository.TaskRepository;
import com.taskapi.task_api.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock private TaskRepository taskRepository;
    @Mock private UserRepository userRepository;
    @Mock private TaskMapper taskMapper;

    @InjectMocks
    private TaskService taskService;

    private User owner;
    private Task task;
    private UUID ownerId;
    private UUID taskId;

    @BeforeEach
    void setUp() {
        ownerId = UUID.randomUUID();
        taskId = UUID.randomUUID();

        owner = User.builder()
                .id(ownerId)
                .name("Dono")
                .email("dono@email.com")
                .role(Role.USER)
                .active(true)
                .build();

        task = Task.builder()
                .id(taskId)
                .title("Tarefa")
                .status(TaskStatus.PENDING)
                .priority(TaskPriority.MEDIUM)
                .owner(owner)
                .build();
    }

    @Test
    @DisplayName("USER deve ver apenas suas tarefas")
    void findAll_userSeesOnlyOwn() {
        when(taskRepository.findByOwnerId(ownerId)).thenReturn(List.of(task));
        when(taskMapper.toResponse(any())).thenReturn(mock(TaskResponse.class));

        var result = taskService.findAll(ownerId, "ROLE_USER");
        assertThat(result).hasSize(1);
        verify(taskRepository).findByOwnerId(ownerId);
        verify(taskRepository, never()).findAll();
    }

    @Test
    @DisplayName("ADMIN deve ver todas as tarefas")
    void findAll_adminSeesAll() {
        when(taskRepository.findAll()).thenReturn(List.of(task));
        when(taskMapper.toResponse(any())).thenReturn(mock(TaskResponse.class));

        var result = taskService.findAll(ownerId, "ROLE_ADMIN");
        assertThat(result).hasSize(1);
        verify(taskRepository).findAll();
    }

    @Test
    @DisplayName("Deve criar tarefa para o usuário logado")
    void create_shouldAssignToOwner() {
        TaskRequest request = new TaskRequest();
        request.setTitle("Nova Tarefa");
        request.setStatus(TaskStatus.PENDING);
        request.setPriority(TaskPriority.LOW);

        when(userRepository.findByIdAndActiveTrue(ownerId)).thenReturn(Optional.of(owner));
        when(taskRepository.save(any())).thenReturn(task);
        when(taskMapper.toResponse(any())).thenReturn(mock(TaskResponse.class));

        taskService.create(request, ownerId);
        verify(taskRepository).save(any());
    }

    @Test
    @DisplayName("Deve lançar exceção ao acessar tarefa de outro usuário")
    void findById_foreignTask_throwsAccessDenied() {
        UUID otherId = UUID.randomUUID();
        when(taskRepository.findById(taskId)).thenReturn(Optional.of(task));

        assertThatThrownBy(() -> taskService.findById(taskId, otherId, "ROLE_USER"))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    @DisplayName("Deve atualizar status da tarefa")
    void updateStatus_shouldChangeStatus() {
        TaskStatusRequest request = new TaskStatusRequest();
        request.setStatus(TaskStatus.DONE);

        when(taskRepository.findById(taskId)).thenReturn(Optional.of(task));
        when(taskRepository.save(any())).thenReturn(task);
        when(taskMapper.toResponse(any())).thenReturn(mock(TaskResponse.class));

        taskService.updateStatus(taskId, request, ownerId, "ROLE_USER");
        assertThat(task.getStatus()).isEqualTo(TaskStatus.DONE);
    }

    @Test
    @DisplayName("Deve lançar exceção para tarefa não encontrada")
    void findById_notFound_throwsException() {
        when(taskRepository.findById(taskId)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> taskService.findById(taskId, ownerId, "ROLE_USER"))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
