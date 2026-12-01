package com.epam.rd.autocode.spring.project.dto;

public record ClientRowDTO(
        boolean blocked,
        ClientDTO client
) {
}
