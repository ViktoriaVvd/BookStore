package com.epam.rd.autocode.spring.project.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Data
@NoArgsConstructor
public class EmployeeUpdateDTO {
    @NotBlank @Size(max = 255)
    private String name;

    @NotBlank(message = "{validation.emloyee.email.notBlank}")
    @Email(message = "{validation.emloyee.email.invalid}")
    private String email;

    @NotBlank
    @Size(max = 50)
    private String phone;

    @Past
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate birthDate;
}