package com.epam.rd.autocode.spring.project.dto;

import com.epam.rd.autocode.spring.project.model.enums.OrderStatus;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class OrderExtDTO extends OrderDTO {
    private Long id;
    private OrderStatus status;

    public OrderExtDTO(Long id, OrderStatus status, String clientEmail, String employeeEmail,
                       LocalDateTime orderDate, BigDecimal price, List<BookItemDTO> bookItems) {
        super(clientEmail, employeeEmail, orderDate, price, bookItems);
        this.id = id;
        this.status = status;
    }
}
