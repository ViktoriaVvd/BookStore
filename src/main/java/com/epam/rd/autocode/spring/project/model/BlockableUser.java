package com.epam.rd.autocode.spring.project.model;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;

@MappedSuperclass
@Getter
@Setter
public abstract class BlockableUser extends User {
    @Column(nullable = false, columnDefinition = "BOOLEAN DEFAULT FALSE")
    private boolean blocked = false;

    protected BlockableUser() {}
    protected BlockableUser(Long id, String email, String password, String name) {
        super(id, email, password, name);
    }
}