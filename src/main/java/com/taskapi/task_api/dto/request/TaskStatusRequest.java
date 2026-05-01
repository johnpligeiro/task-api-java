package com.taskapi.task_api.dto.request;

import com.taskapi.task_api.domain.enums.TaskStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TaskStatusRequest {

    @NotNull(message = "Status é obrigatório")
    private TaskStatus status;
}
