package com.epam.rd.autocode.spring.project.service.registration;

import com.epam.rd.autocode.spring.project.model.enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NewUserRequest(
        Role role,
        @NotBlank(message = "{validation.client.name.notBlank}")
        @Size(max = 255, message = "{validation.client.name.size}")
        String name,
        @NotBlank(message = "{validation.client.email.notBlank}")
        @Email(message = "{validation.client.email.invalid}")
        String email,
        @NotBlank(message = "{validation.user.password.notBlank}")
        @Size(min = 8, max = 255, message = "{validation.user.password.size}")
        String password) {

}
