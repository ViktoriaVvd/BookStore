package com.epam.rd.autocode.spring.project.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClientDTO {
    @NotBlank(message = "{validation.client.email.notBlank}")
    @Email(message = "{validation.client.email.invalid}")
    private String email;

    @NotBlank(message = "{validation.client.password.notBlank}")
    @Size(min = 4, max = 255, message = "{validation.client.password.size}")
    private String password;

    @NotBlank(message = "{validation.client.name.notBlank}")
    @Size(max = 255, message = "{validation.client.name.size}")
    private String name;

    @NotNull(message = "{validation.client.balance.notNull}")
    @DecimalMin(value = "0.00", message = "{validation.client.balance.min}")
    private BigDecimal balance;

    private Boolean active;
}