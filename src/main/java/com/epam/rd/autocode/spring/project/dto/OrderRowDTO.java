package com.epam.rd.autocode.spring.project.dto;

import com.epam.rd.autocode.spring.project.model.enums.OrderStatus;

public record OrderRowDTO(
        Long id,
        OrderStatus status,
        OrderDTO order
) {
}
