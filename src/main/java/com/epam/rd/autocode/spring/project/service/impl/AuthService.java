package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.UserDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.model.User;
import com.epam.rd.autocode.spring.project.model.enums.Role;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.repo.UserRepository;
import com.epam.rd.autocode.spring.project.service.registration.NewUserRequest;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository repository;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;
    private final ClientRepository clientRepository;
    private final ClientStatusService clientStatusService;

    @Transactional
    public UserDTO register(NewUserRequest request) {
        String email = request.email() == null ? null : request.email().trim();
        if (email != null && repository.findByEmail(email).isPresent()) {
            throw new AlreadyExistException("error.user.alreadyExists");
        }
        User user = modelMapper.map(request, User.class);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.password()));
        User saved = repository.save(user);

        Client client = new Client();
        client.setEmail(email);
        client.setPassword(saved.getPassword());
        client.setName(saved.getName());
        client.setBalance(BigDecimal.ZERO);
        clientRepository.save(client);

        if (email != null) {
            clientStatusService.setActive(email, true);
        }
        UserDTO result = modelMapper.map(saved, UserDTO.class);
        result.setRole(Role.CLIENT);
        return result;
    }
}