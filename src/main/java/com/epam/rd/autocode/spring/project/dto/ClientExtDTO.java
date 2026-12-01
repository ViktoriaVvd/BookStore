package com.epam.rd.autocode.spring.project.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
public class ClientExtDTO extends ClientDTO {
    private boolean blocked;

    public ClientExtDTO(String email, String password, String name,
                        BigDecimal balance, boolean blocked) {
        super(email, password, name, balance);
        this.blocked = blocked;
    }
}
