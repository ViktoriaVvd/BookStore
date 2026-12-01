package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.conf.BookUserDetailsService;
import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.dto.ClientRowDTO;
import com.epam.rd.autocode.spring.project.dto.ClientUpdateDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.service.ClientService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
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

    private static final Logger log = LoggerFactory.getLogger(ClientServiceImpl.class);

    @Override
    public List<ClientDTO> getAllClients(String sortField, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortField).ascending()
                : Sort.by(sortField).descending();
        List<Client> clients = clientRepository.findAll(sort);
        return clients.stream()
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
    public void deleteClientByEmail(String email) {
        String normalizedEmail = normalizeEmail(email);
        Client client = clientRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> {
                    log.warn("Cannot delete client: not found email={}", normalizedEmail);
                    return new NotFoundException("error.client.notFound");
                });
        clientRepository.delete(client);
        log.info("Client deleted email={}", normalizedEmail);
    }

    @Override
    @Transactional
    public ClientDTO addClient(ClientDTO clientDTO) {
        String normalizedEmail = normalizeEmail(clientDTO.getEmail());
        if (normalizedEmail != null && clientRepository.findByEmail(normalizedEmail).isPresent()) {
            log.warn("Cannot create client: already exists email={}", normalizedEmail);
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
        log.info("Client created email={}", normalizedEmail);
        return modelMapper.map(savedClient, ClientDTO.class);
    }

    @Override
    public boolean isActive(String email) {
        UserDetails userDetails = bookUserDetailsService.loadUserByUsername(email);
        return userDetails.isEnabled() && userDetails.isAccountNonLocked();
    }

    @Override
    @Transactional
    public void setBlocked(String email, boolean blocked) {
        String normalizedEmail = normalizeEmail(email);
        Client client = clientRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new NotFoundException("error.client.notFound"));
        client.setBlocked(blocked);
        log.info("Client blocked status updated email={} blocked={}", normalizedEmail, blocked);
    }

    @Override
    @Transactional
    public void updateOwnName(String email, ClientUpdateDTO dto) {
        String normalizedEmail = normalizeEmail(email);
        Client client = clientRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new NotFoundException("error.client.notFound"));
        client.setName(dto.getName().trim());
        log.info("Client updated own name email={} newName={}", normalizedEmail, dto.getName());
    }

    @Transactional
    @Override
    public void updateBalance(String email, ClientUpdateDTO dto) {
        String normalizedEmail = normalizeEmail(email);
        Client client = clientRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new NotFoundException("error.client.notFound"));
        BigDecimal newBalance = dto.getBalance().setScale(2, RoundingMode.HALF_UP);
        client.setBalance(newBalance);
        log.info("Client balance updated email={} balance={}", normalizedEmail, newBalance);
    }

    @Override
    public List<ClientRowDTO> getAllClientRows(String sortField, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortField).ascending()
                : Sort.by(sortField).descending();
        return clientRepository.findAll(sort)
                .stream()
                .map(client -> new ClientRowDTO(
                        client.isBlocked(),
                        modelMapper.map(client, ClientDTO.class)
                ))
                .toList();
    }

    private String normalizeEmail(String email) {
        return email == null ? null : email.trim().toLowerCase();
    }
}