package com.taskapi.task_api.repository;

import com.taskapi.task_api.domain.entity.Task;
import com.taskapi.task_api.domain.entity.User;
import com.taskapi.task_api.domain.enums.Role;
import com.taskapi.task_api.domain.enums.TaskPriority;
import com.taskapi.task_api.domain.enums.TaskStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class TaskRepositoryTest {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserRepository userRepository;

    private User owner;
    private Task task;

    @BeforeEach
    void setUp() {
        owner = userRepository.save(User.builder()
                .name("Dono")
                .email("dono@example.com")
                .password("hash")
                .role(Role.USER)
                .active(true)
                .build());

        task = taskRepository.save(Task.builder()
                .title("Tarefa Teste")
                .status(TaskStatus.PENDING)
                .priority(TaskPriority.MEDIUM)
                .owner(owner)
                .build());
    }

    @Test
    @DisplayName("Deve listar tarefas por owner")
    void findByOwnerId_shouldReturnTasks() {
        List<Task> tasks = taskRepository.findByOwnerId(owner.getId());
        assertThat(tasks).hasSize(1);
        assertThat(tasks.get(0).getTitle()).isEqualTo("Tarefa Teste");
    }

    @Test
    @DisplayName("Deve filtrar tarefas por status e owner")
    void findByOwnerIdAndStatus_shouldReturnFilteredTasks() {
        List<Task> pending = taskRepository.findByOwnerIdAndStatus(owner.getId(), TaskStatus.PENDING);
        assertThat(pending).hasSize(1);

        List<Task> done = taskRepository.findByOwnerIdAndStatus(owner.getId(), TaskStatus.DONE);
        assertThat(done).isEmpty();
    }

    @Test
    @DisplayName("Deve verificar propriedade de tarefa")
    void existsByIdAndOwnerId_shouldReturnTrue() {
        assertThat(taskRepository.existsByIdAndOwnerId(task.getId(), owner.getId())).isTrue();
    }
}
