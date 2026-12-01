package com.epam.rd.autocode.spring.project.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeDTO{
    @NotBlank(message = "{validation.emloyee.email.notBlank}")
    @Email(message = "{validation.emloyee.email.invalid}")
    private String email;

    @NotBlank(message = "{validation.emloyee.password.notBlank}")
    @Size(min = 4, max = 255, message = "{validation.emloyee.password.size}")
    private String password;

    @NotBlank(message = "{validation.emloyee.name.notBlank}")
    @Size(max = 255, message = "{validation.emloyee.name.size}")
    private String name;

    @NotBlank(message = "{validation.employee.phone.notBlank}")
    @Size(max = 50, message = "{validation.employee.phone.size}")
    private String phone;

    @Past(message = "{validation.employee.birthDate.past}")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate birthDate;

}
