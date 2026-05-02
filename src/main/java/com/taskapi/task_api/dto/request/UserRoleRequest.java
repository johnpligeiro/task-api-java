package com.taskapi.task_api.dto.request;

import com.taskapi.task_api.domain.enums.Role;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UserRoleRequest {

    @NotNull(message = "Role é obrigatória")
    private Role role;
}
