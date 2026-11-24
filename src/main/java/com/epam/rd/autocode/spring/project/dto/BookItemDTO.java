package com.epam.rd.autocode.spring.project.dto;

import com.epam.rd.autocode.spring.project.model.Book;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookItemDTO {
    @NotNull(message = "{validation.bookItem.book.notNull}")
    private Book book;

    @NotNull(message = "{validation.bookItem.quantity.notNull}")
    @Min(value = 1, message = "{validation.bookItem.quantity.min}")
    private Integer quantity;
}
