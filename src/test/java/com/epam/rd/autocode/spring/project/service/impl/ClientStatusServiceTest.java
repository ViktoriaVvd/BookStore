package com.epam.rd.autocode.spring.project.service.impl;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ClientStatusServiceTest {

    @Test
    void isActive_DefaultsToTrueAndRespectsSetActiveCaseInsensitively() {
        ClientStatusService service = new ClientStatusService();

        assertTrue(service.isActive("new@test.com"));

        service.setActive("USER@TEST.COM", false);
        assertFalse(service.isActive("user@test.com"));

        service.setActive("user@test.com", true);
        assertTrue(service.isActive("USER@TEST.COM"));
    }
}