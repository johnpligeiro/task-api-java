package com.taskapi.task_api.dto.request;

import com.taskapi.task_api.domain.enums.TaskPriority;
import com.taskapi.task_api.domain.enums.TaskStatus;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
public class TaskRequest {

    @NotBlank(message = "Título é obrigatório")
    @Size(min = 3, message = "Título deve ter no mínimo 3 caracteres")
    private String title;

    private String description;

    @NotNull(message = "Status é obrigatório")
    private TaskStatus status;

    @NotNull(message = "Prioridade é obrigatória")
    private TaskPriority priority;

    @FutureOrPresent(message = "Data de vencimento não pode ser no passado")
    private LocalDate dueDate;
}
