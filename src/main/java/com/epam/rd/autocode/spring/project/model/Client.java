package com.epam.rd.autocode.spring.project.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Entity
@Table(name = "CLIENTS")
@Data
@EqualsAndHashCode(callSuper = true)
public class Client extends BlockableUser  {

    @Column(name = "balance")
    private BigDecimal balance;

    public Client() {}
    public Client(Long id, String email, String password, String name, BigDecimal balance) {
        super(id, email, password, name);
        this.balance = balance;
    }
}