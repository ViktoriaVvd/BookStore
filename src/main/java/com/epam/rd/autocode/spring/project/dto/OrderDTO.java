package com.epam.rd.autocode.spring.project.dto;


import com.epam.rd.autocode.spring.project.model.enums.OrderStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderDTO{
    @NotBlank(message = "{validation.order.clientEmail.notBlank}")
    @Email(message = "{validation.order.clientEmail.invalid}")
    private String clientEmail;

    @Email(message = "{validation.order.employeeEmail.invalid}")
    private String employeeEmail;

    @PastOrPresent(message = "{validation.order.orderDate.pastOrPresent}")
    private LocalDateTime orderDate;

    @NotNull(message = "{validation.order.price.notNull}")
    @DecimalMin(value = "0.00", message = "{validation.order.price.min}")
    private BigDecimal price;

    @NotEmpty(message = "{validation.order.bookItems.notEmpty}")
    @Valid
    private List<BookItemDTO> bookItems;
}
