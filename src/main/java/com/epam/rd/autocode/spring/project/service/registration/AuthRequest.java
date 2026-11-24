package com.epam.rd.autocode.spring.project.service.registration;

public record AuthRequest(
        String email,
        String password
) {
}
