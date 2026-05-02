package com.taskapi.task_api.service;

import com.taskapi.task_api.domain.entity.Task;
import com.taskapi.task_api.domain.entity.User;
import com.taskapi.task_api.dto.request.TaskRequest;
import com.taskapi.task_api.dto.request.TaskStatusRequest;
import com.taskapi.task_api.dto.response.TaskResponse;
import com.taskapi.task_api.exception.ResourceNotFoundException;
import com.taskapi.task_api.mapper.TaskMapper;
import com.taskapi.task_api.repository.TaskRepository;
import com.taskapi.task_api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final TaskMapper taskMapper;

    public List<TaskResponse> findAll(UUID requesterId, String requesterRole) {
        List<Task> tasks = isAdmin(requesterRole)
                ? taskRepository.findAll()
                : taskRepository.findByOwnerId(requesterId);
        return tasks.stream().map(taskMapper::toResponse).toList();
    }

    public TaskResponse findById(UUID id, UUID requesterId, String requesterRole) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tarefa", "id", id));
        checkOwnership(task, requesterId, requesterRole);
        return taskMapper.toResponse(task);
    }

    @Transactional
    public TaskResponse create(TaskRequest request, UUID requesterId) {
        User owner = userRepository.findByIdAndActiveTrue(requesterId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário", "id", requesterId));

        Task task = Task.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .status(request.getStatus())
                .priority(request.getPriority())
                .dueDate(request.getDueDate())
                .owner(owner)
                .build();

        return taskMapper.toResponse(taskRepository.save(task));
    }

    @Transactional
    public TaskResponse update(UUID id, TaskRequest request, UUID requesterId, String requesterRole) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tarefa", "id", id));
        checkOwnership(task, requesterId, requesterRole);

        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setStatus(request.getStatus());
        task.setPriority(request.getPriority());
        task.setDueDate(request.getDueDate());

        return taskMapper.toResponse(taskRepository.save(task));
    }

    @Transactional
    public TaskResponse updateStatus(UUID id, TaskStatusRequest request, UUID requesterId, String requesterRole) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tarefa", "id", id));
        checkOwnership(task, requesterId, requesterRole);
        task.setStatus(request.getStatus());
        return taskMapper.toResponse(taskRepository.save(task));
    }

    @Transactional
    public void delete(UUID id, UUID requesterId, String requesterRole) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tarefa", "id", id));
        checkOwnership(task, requesterId, requesterRole);
        taskRepository.delete(task);
    }

    private void checkOwnership(Task task, UUID requesterId, String requesterRole) {
        if (!isAdmin(requesterRole) && !task.getOwner().getId().equals(requesterId)) {
            throw new AccessDeniedException("Você não tem permissão para acessar esta tarefa");
        }
    }

    private boolean isAdmin(String role) {
        return "ROLE_ADMIN".equals(role);
    }
}
