package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.conf.BookUserDetailsService;
import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.dto.ClientRowDTO;
import com.epam.rd.autocode.spring.project.dto.ClientUpdateDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClientServiceImplTest {

    @Mock
    private ClientRepository clientRepository;
    @Mock
    private ModelMapper modelMapper;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private BookUserDetailsService bookUserDetailsService;
    @Mock
    private ClientStatusService clientStatusService;

    @InjectMocks
    private ClientServiceImpl clientService;

    @Test
    void getAllClients_RespectsSortDirection() {
        Client client = new Client();
        ClientDTO dto = new ClientDTO();
        when(clientRepository.findAll(Sort.by("name").ascending())).thenReturn(List.of(client));
        when(clientRepository.findAll(Sort.by("name").descending())).thenReturn(List.of(client));
        when(modelMapper.map(client, ClientDTO.class)).thenReturn(dto);

        assertEquals(1, clientService.getAllClients("name", "asc").size());
        assertEquals(1, clientService.getAllClients("name", "desc").size());
    }

    @Test
    void getClientByEmail_NormalizesEmailAndReturnsDto() {
        Client client = new Client();
        ClientDTO dto = new ClientDTO();
        when(clientRepository.findByEmail("user@test.com")).thenReturn(Optional.of(client));
        when(modelMapper.map(client, ClientDTO.class)).thenReturn(dto);

        assertSame(dto, clientService.getClientByEmail("  USER@TEST.COM "));
    }

    @Test
    void getClientByEmail_WhenNotFound_ThrowsNotFoundException() {
        when(clientRepository.findByEmail("missing@test.com")).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> clientService.getClientByEmail("missing@test.com"));
    }

    @Test
    void deleteClientByEmail_WhenExists_DeletesClient() {
        Client client = new Client();
        when(clientRepository.findByEmail("user@test.com")).thenReturn(Optional.of(client));

        clientService.deleteClientByEmail("USER@test.COM");

        verify(clientRepository).delete(client);
    }

    @Test
    void addClient_WhenDuplicateEmail_ThrowsAlreadyExistException() {
        ClientDTO dto = new ClientDTO();
        dto.setEmail("user@test.com");
        when(clientRepository.findByEmail("user@test.com")).thenReturn(Optional.of(new Client()));

        assertThrows(AlreadyExistException.class, () -> clientService.addClient(dto));
        verify(clientRepository, never()).save(any());
    }

    @Test
    void addClient_EncodesPasswordSetsDefaultBalanceAndSaves() {
        ClientDTO input = new ClientDTO();
        input.setEmail("  NEW@TEST.COM ");
        input.setPassword("rawPass");

        Client mapped = new Client();
        Client saved = new Client();
        ClientDTO output = new ClientDTO();

        when(clientRepository.findByEmail("new@test.com")).thenReturn(Optional.empty());
        when(modelMapper.map(input, Client.class)).thenReturn(mapped);
        when(passwordEncoder.encode("rawPass")).thenReturn("encodedPass");
        when(clientRepository.save(mapped)).thenReturn(saved);
        when(modelMapper.map(saved, ClientDTO.class)).thenReturn(output);

        ClientDTO result = clientService.addClient(input);

        assertSame(output, result);
        assertEquals("new@test.com", mapped.getEmail());
        assertEquals("encodedPass", mapped.getPassword());
        assertEquals(BigDecimal.ZERO, mapped.getBalance());
    }

    @Test
    void isActive_ReturnsTrueOnlyWhenEnabledAndUnlocked() {
        UserDetails activeUser = User.withUsername("a@test.com")
                .password("p").roles("CLIENT").disabled(false).accountLocked(false).build();
        UserDetails lockedUser = User.withUsername("b@test.com")
                .password("p").roles("CLIENT").disabled(false).accountLocked(true).build();

        when(bookUserDetailsService.loadUserByUsername("a@test.com")).thenReturn(activeUser);
        when(bookUserDetailsService.loadUserByUsername("b@test.com")).thenReturn(lockedUser);

        assertTrue(clientService.isActive("a@test.com"));
        assertFalse(clientService.isActive("b@test.com"));
    }

    @Test
    void setBlocked_UpdatesBlockedFlag() {
        Client client = new Client();
        when(clientRepository.findByEmail("user@test.com")).thenReturn(Optional.of(client));

        clientService.setBlocked("USER@test.COM", true);

        assertTrue(client.isBlocked());
    }

    @Test
    void updateOwnName_TrimsAndUpdatesName() {
        Client client = new Client();
        ClientUpdateDTO dto = new ClientUpdateDTO();
        dto.setName("  Updated Name  ");
        when(clientRepository.findByEmail("user@test.com")).thenReturn(Optional.of(client));

        clientService.updateOwnName("user@test.com", dto);

        assertEquals("Updated Name", client.getName());
    }

    @Test
    void updateBalance_RoundsHalfUpToTwoDecimals() {
        Client client = new Client();
        ClientUpdateDTO dto = new ClientUpdateDTO();
        dto.setBalance(new BigDecimal("12.345"));
        when(clientRepository.findByEmail("user@test.com")).thenReturn(Optional.of(client));

        clientService.updateBalance("user@test.com", dto);

        assertEquals(new BigDecimal("12.35"), client.getBalance());
    }

    @Test
    void getAllClientRows_MapsBlockedFlagAndDto() {
        Client client = new Client();
        client.setBlocked(true);
        ClientDTO dto = new ClientDTO();
        when(clientRepository.findAll(Sort.by("id").ascending())).thenReturn(List.of(client));
        when(modelMapper.map(client, ClientDTO.class)).thenReturn(dto);

        List<ClientRowDTO> rows = clientService.getAllClientRows("id", "asc");

        assertEquals(1, rows.size());
        assertTrue(rows.get(0).blocked());
        assertSame(dto, rows.get(0).client());
    }
}