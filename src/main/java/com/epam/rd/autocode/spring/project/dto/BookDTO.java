package com.epam.rd.autocode.spring.project.dto;

import com.epam.rd.autocode.spring.project.model.enums.AgeGroup;
import com.epam.rd.autocode.spring.project.model.enums.Genre;
import com.epam.rd.autocode.spring.project.model.enums.Language;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookDTO{
    @NotBlank(message = "{validation.book.name.notBlank}")
    @Size(max = 255, message = "{validation.book.name.size}")
    private String name;

    @NotBlank(message = "{validation.book.genre.notNull}")
    private String genre;

    @NotNull(message = "{validation.book.ageGroup.notNull}")
    private AgeGroup ageGroup;

    @NotNull(message = "{validation.book.price.notNull}")
    @DecimalMin(value = "0.01", message = "{validation.book.price.min}")
    private BigDecimal price;

    @PastOrPresent(message = "{validation.book.publicationDate.pastOrPresent}")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate publicationDate;

    @NotBlank(message = "{validation.book.author.notBlank}")
    @Size(max = 255, message = "{validation.book.author.size}")
    private String author;

    @NotNull(message = "{validation.book.pages.notNull}")
    @Min(value = 1, message = "{validation.book.pages.min}")
    private Integer pages;

    @Size(max = 255, message = "{validation.book.characteristics.size}")
    private String characteristics;

    @Size(max = 1000, message = "{validation.book.description.size}")
    private String description;

    @NotNull(message = "{validation.book.language.notNull}")
    private Language language;
}
