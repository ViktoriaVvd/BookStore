package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.conf.BookUserDetailsService;
import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.dto.ClientUpdateDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.service.ClientService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ClientServiceImpl implements ClientService {

    private final ClientRepository clientRepository;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;
    private final BookUserDetailsService bookUserDetailsService;
    private final ClientStatusService clientStatusService;

    @Override
    public List<ClientDTO> getAllClients() {
        return clientRepository.findAll()
                .stream()
                .map(client -> modelMapper.map(client, ClientDTO.class))
                .toList();
    }

    @Override
    public ClientDTO getClientByEmail(String email) {
        String normalizedEmail = normalizeEmail(email);
        Client client = clientRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new NotFoundException("error.client.notFound"));
        return modelMapper.map(client, ClientDTO.class);
    }

    @Override
    @Transactional
    public ClientDTO updateClientByEmail(String email, ClientUpdateDTO updateClient) {
        String normalizedEmail = normalizeEmail(email);
        Client client = clientRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new NotFoundException("error.client.notFound"));

        if (updateClient.getBalance() != null) {
            client.setBalance(updateClient.getBalance());
        }

        if (updateClient.getActive() != null) {
            clientStatusService.setActive(normalizedEmail, updateClient.getActive());
        }

        Client savedClient = clientRepository.save(client);
        return modelMapper.map(savedClient, ClientDTO.class);
    }

    @Override
    @Transactional
    public void deleteClientByEmail(String email) {
        String normalizedEmail = normalizeEmail(email);
        Client client = clientRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new NotFoundException("error.client.notFound"));
        clientRepository.delete(client);
    }

    @Override
    @Transactional
    public ClientDTO addClient(ClientDTO clientDTO) {
        String normalizedEmail = normalizeEmail(clientDTO.getEmail());
        if (normalizedEmail != null && clientRepository.findByEmail(normalizedEmail).isPresent()) {
            throw new AlreadyExistException("error.client.alreadyExists");
        }

        Client entity = modelMapper.map(clientDTO, Client.class);
        entity.setEmail(normalizedEmail);

        if (clientDTO.getPassword() != null && !clientDTO.getPassword().isBlank()) {
            entity.setPassword(passwordEncoder.encode(clientDTO.getPassword()));
        }
        if (entity.getBalance() == null) {
            entity.setBalance(BigDecimal.ZERO);
        }

        Client savedClient = clientRepository.save(entity);
        return modelMapper.map(savedClient, ClientDTO.class);
    }

    @Override
    public boolean isActive(String email) {
        UserDetails userDetails = bookUserDetailsService.loadUserByUsername(email);
        return userDetails.isEnabled() && userDetails.isAccountNonLocked();
    }

    private String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase();
    }
}