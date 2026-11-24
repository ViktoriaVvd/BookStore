package com.epam.rd.autocode.spring.project.dto;

import com.epam.rd.autocode.spring.project.model.enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserDTO {
    @NotBlank(message = "{validation.user.email.notBlank}")
    @Email(message = "{validation.user.email.invalid}")
    private String email;

    @NotBlank(message = "{validation.user.password.notBlank}")
    @Size(min = 4, max = 255, message = "{validation.user.password.size}")
    private String password;

    @NotBlank(message = "{validation.user.name.notBlank}")
    @Size(max = 255, message = "{validation.user.name.size}")
    private String name;

    private Role role;
}
