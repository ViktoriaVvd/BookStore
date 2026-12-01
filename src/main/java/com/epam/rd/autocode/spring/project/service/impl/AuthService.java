package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.repo.UserRepository;
import com.epam.rd.autocode.spring.project.service.ClientService;
import com.epam.rd.autocode.spring.project.service.registration.NewUserRequest;
import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final ClientService clientService;

    @Transactional
    public void register(NewUserRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.findByEmail(email).isPresent()) {
            throw new AlreadyExistException("error.client.alreadyExists");
        }
        ClientDTO dto = new ClientDTO();
        dto.setEmail(email);
        dto.setName(request.name().trim());
        dto.setPassword(request.password());
        dto.setBalance(BigDecimal.ZERO);
        clientService.addClient(dto);
    }
}