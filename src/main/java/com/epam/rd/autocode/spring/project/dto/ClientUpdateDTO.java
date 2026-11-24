package com.epam.rd.autocode.spring.project.dto;

import jakarta.validation.constraints.DecimalMin;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClientUpdateDTO {
    @DecimalMin(value = "0.00", message = "{validation.client.balance.min}")
    private BigDecimal balance;
    private Boolean active;
}
