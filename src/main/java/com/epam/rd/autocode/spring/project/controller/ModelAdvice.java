package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.cart.Cart;
import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.service.ClientService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.math.BigDecimal;

@ControllerAdvice
@RequiredArgsConstructor
public class ModelAdvice {

    private final Cart cart;
    private final ClientService clientService;

    @ModelAttribute("cartCount")
    public int cartCount() {
        return cart.getTotalQuantity();
    }

    @ModelAttribute
    public void clientInfo(Authentication authentication, Model model) {
        if (authentication == null
                || authentication instanceof AnonymousAuthenticationToken
                || authentication.getAuthorities().stream()
                .noneMatch(a -> "ROLE_CLIENT".equals(a.getAuthority()))) {
            return;
        }
        try {
            ClientDTO client = clientService.getClientByEmail(authentication.getName());
            model.addAttribute("clientBalance", client.getBalance());
            model.addAttribute("clientName", client.getName());
        } catch (NotFoundException ignored) {
        }
    }
}