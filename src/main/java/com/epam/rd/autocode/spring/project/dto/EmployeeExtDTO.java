package com.epam.rd.autocode.spring.project.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class EmployeeExtDTO extends EmployeeDTO {
    private boolean blocked;

    public EmployeeExtDTO(String email, String password, String name,
                          String phone, LocalDate birthDate,
                          BigDecimal balance, boolean blocked) {
        super(email, password, name, phone, birthDate);
        this.blocked = blocked;
    }
}
