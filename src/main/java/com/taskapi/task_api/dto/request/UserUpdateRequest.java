package com.taskapi.task_api.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserUpdateRequest {

    @NotBlank(message = "Nome é obrigatório")
    private String name;

    @Size(min = 8, message = "Senha deve ter no mínimo 8 caracteres")
    private String password;
}
