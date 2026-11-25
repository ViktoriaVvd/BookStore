package com.epam.rd.autocode.spring.project.service.impl;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ClientStatusService {
    private final Map<String, Boolean> activeByEmail = new ConcurrentHashMap<>();
    public void setActive(String email, boolean active) {
        activeByEmail.put(email.toLowerCase(), active);
    }
    public boolean isActive(String email) {
        return activeByEmail.getOrDefault(email.toLowerCase(), true);
    }
}
