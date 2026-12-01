package com.epam.rd.autocode.spring.project.cart;

import lombok.Value;

import java.math.BigDecimal;

@Value
public class CartLine {
    String bookName;
    BigDecimal price;
    int quantity;
    BigDecimal subtotal;
}