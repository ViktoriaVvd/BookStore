package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.cart.Cart;
import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.service.ClientService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.ui.ConcurrentModel;
import org.springframework.ui.Model;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ModelAdviceTest {

    @Mock
    private Cart cart;
    @Mock
    private ClientService clientService;

    @InjectMocks
    private ModelAdvice modelAdvice;

    @Test
    void cartCount_ReturnsTotalQuantityFromCart() {
        when(cart.getTotalQuantity()).thenReturn(4);
        assertEquals(4, modelAdvice.cartCount());
    }

    @Test
    void clientInfo_WhenNullAnonymousOrNonClient_DoesNothing() {
        Model model = new ConcurrentModel();
        Authentication anon = new AnonymousAuthenticationToken(
                "key", "anon", AuthorityUtils.createAuthorityList("ROLE_ANONYMOUS"));
        Authentication employee = new UsernamePasswordAuthenticationToken(
                "emp@test.com", "pass", AuthorityUtils.createAuthorityList("ROLE_EMPLOYEE"));

        modelAdvice.clientInfo(null, model);
        modelAdvice.clientInfo(anon, model);
        modelAdvice.clientInfo(employee, model);

        assertTrue(model.asMap().isEmpty());
        verifyNoInteractions(clientService);
    }

    @Test
    void clientInfo_WhenClientAuthenticated_AddsBalanceAndName() {
        Model model = new ConcurrentModel();
        Authentication clientAuth = new UsernamePasswordAuthenticationToken(
                "client@test.com", "pass", AuthorityUtils.createAuthorityList("ROLE_CLIENT"));

        ClientDTO dto = new ClientDTO();
        dto.setName("Olena");
        dto.setBalance(new BigDecimal("120.50"));
        when(clientService.getClientByEmail("client@test.com")).thenReturn(dto);

        modelAdvice.clientInfo(clientAuth, model);

        assertEquals(new BigDecimal("120.50"), model.getAttribute("clientBalance"));
        assertEquals("Olena", model.getAttribute("clientName"));
    }

    @Test
    void clientInfo_WhenClientNotFound_IgnoresException() {
        Model model = new ConcurrentModel();
        Authentication clientAuth = new UsernamePasswordAuthenticationToken(
                "missing@test.com", "pass", AuthorityUtils.createAuthorityList("ROLE_CLIENT"));
        when(clientService.getClientByEmail("missing@test.com")).thenThrow(new NotFoundException("Not found"));

        assertDoesNotThrow(() -> modelAdvice.clientInfo(clientAuth, model));
        assertTrue(model.asMap().isEmpty());
    }
}