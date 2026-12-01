package com.epam.rd.autocode.spring.project.dto;

public record EmployeeRowDTO(
        boolean blocked,
        EmployeeDTO employee
) {
}
