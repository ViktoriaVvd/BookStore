package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.model.User;
import com.epam.rd.autocode.spring.project.model.enums.Role;
import com.epam.rd.autocode.spring.project.repo.UserRepository;
import com.epam.rd.autocode.spring.project.service.ClientService;
import com.epam.rd.autocode.spring.project.service.registration.NewUserRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private ClientService clientService;

    @InjectMocks
    private AuthService authService;

    @Test
    void register_WhenValid_NormalizesEmailTrimsNameAndCreatesClient() {
        NewUserRequest request = new NewUserRequest(Role.CLIENT, "  Olena  ", "  OLENA@TEST.COM ", "secret123");
        when(userRepository.findByEmail("olena@test.com")).thenReturn(Optional.empty());

        authService.register(request);

        ArgumentCaptor<ClientDTO> captor = ArgumentCaptor.forClass(ClientDTO.class);
        verify(clientService).addClient(captor.capture());
        ClientDTO created = captor.getValue();
        assertEquals("olena@test.com", created.getEmail());
        assertEquals("Olena", created.getName());
        assertEquals("secret123", created.getPassword());
        assertEquals(BigDecimal.ZERO, created.getBalance());
    }

    @Test
    void register_WhenEmailExists_ThrowsAlreadyExistException() {
        NewUserRequest request = new NewUserRequest(Role.CLIENT, "Olena", "olena@test.com", "secret123");
        when(userRepository.findByEmail("olena@test.com")).thenReturn(Optional.of(new User()));

        assertThrows(AlreadyExistException.class, () -> authService.register(request));
        verifyNoInteractions(clientService);
    }
}