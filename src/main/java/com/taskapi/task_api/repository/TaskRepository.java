package com.taskapi.task_api.repository;

import com.taskapi.task_api.domain.entity.Task;
import com.taskapi.task_api.domain.enums.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TaskRepository extends JpaRepository<Task, UUID> {

    List<Task> findByOwnerId(UUID ownerId);

    List<Task> findByOwnerIdAndStatus(UUID ownerId, TaskStatus status);

    Optional<Task> findByIdAndOwnerId(UUID id, UUID ownerId);

    boolean existsByIdAndOwnerId(UUID id, UUID ownerId);
}
