package com.epam.rd.autocode.spring.project.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookItemDTO {

    @NotBlank(message = "{validation.bookItem.bookName.notBlank}")
    @Size(max = 255, message = "{validation.bookItem.bookName.size}")
    private String bookName;

    @NotNull(message = "{validation.bookItem.quantity.notNull}")
    @Min(value = 1, message = "{validation.bookItem.quantity.min}")
    private Integer quantity;
}