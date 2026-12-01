package com.epam.rd.autocode.spring.project.dto;

import jakarta.validation.constraints.*;
import jakarta.validation.groups.Default;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClientUpdateDTO {
    public interface Profile extends Default {}
    public interface Balance extends Default {}

    @NotBlank(groups = Profile.class, message = "{validation.client.name.notBlank}")
    @Size(max = 255, message = "{validation.client.name.size}")
    private String name;

    @NotNull(groups = Balance.class, message = "{validation.client.balance.notNull}")
    @DecimalMin(value = "0.00", message = "{validation.client.balance.min}")
    private BigDecimal balance;
}
