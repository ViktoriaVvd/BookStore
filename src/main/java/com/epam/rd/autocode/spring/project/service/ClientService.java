package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.dto.ClientUpdateDTO;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface ClientService {

    List<ClientDTO> getAllClients(String sortField, String sortDir);

    ClientDTO getClientByEmail(String email);

    void deleteClientByEmail(String email);

    ClientDTO addClient(ClientDTO client);

    boolean isActive(String email);

    void setBlocked(String email, boolean blocked);

    @Transactional
    void updateOwnName(String email, ClientUpdateDTO dto);

    @Transactional
    void updateBalance(String email, ClientUpdateDTO dto);

    Object getAllClientRows(String sortField, String sortDir);
}
