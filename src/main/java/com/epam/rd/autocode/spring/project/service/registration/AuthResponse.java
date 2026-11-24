package com.epam.rd.autocode.spring.project.service.registration;

public record AuthResponse(
        Long id,
        String token,
        String email,
        String role
) {
}
