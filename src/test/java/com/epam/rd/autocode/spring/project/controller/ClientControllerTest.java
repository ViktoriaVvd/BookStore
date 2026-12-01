package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.ClientUpdateDTO;
import com.epam.rd.autocode.spring.project.service.ClientService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ui.ConcurrentModel;
import org.springframework.ui.Model;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClientControllerTest {

    @Mock
    private ClientService clientService;

    @InjectMocks
    private ClientController clientController;

    @Test
    void getAllClients_PopulatesClientsAndSortingAttributes() {
        Model model = new ConcurrentModel();
        when(clientService.getAllClientRows("email", "asc")).thenReturn(List.of());

        String view = clientController.getAllClients("email", "asc", model);

        assertEquals("clients/list", view);
        assertEquals("email", model.getAttribute("sortField"));
        assertEquals("asc", model.getAttribute("sortDir"));
        assertEquals("desc", model.getAttribute("reverseSortDir"));
    }

    @Test
    void updateBalance_WhenValid_UpdatesAndSetsSuccessMessage() {
        ClientUpdateDTO dto = new ClientUpdateDTO();
        BindingResult bindingResult = new BeanPropertyBindingResult(dto, "dto");
        RedirectAttributes ra = new RedirectAttributesModelMap();

        String view = clientController.updateBalance("c@test.com", dto, bindingResult, ra);

        assertEquals("redirect:/clients", view);
        assertEquals("client.balanceUpdated", ra.getFlashAttributes().get("successMessage"));
        verify(clientService).updateBalance("c@test.com", dto);
    }

    @Test
    void updateBalance_WhenValidationErrors_SetsErrorMessage() {
        ClientUpdateDTO dto = new ClientUpdateDTO();
        BindingResult bindingResult = new BeanPropertyBindingResult(dto, "dto");
        bindingResult.reject("balance.invalid");
        RedirectAttributes ra = new RedirectAttributesModelMap();

        String view = clientController.updateBalance("c@test.com", dto, bindingResult, ra);

        assertEquals("redirect:/clients", view);
        assertEquals("error.balance.invalid", ra.getFlashAttributes().get("errorMessage"));
        verifyNoInteractions(clientService);
    }

    @Test
    void deleteClient_DeletesAndRedirects() {
        RedirectAttributes ra = new RedirectAttributesModelMap();

        String view = clientController.deleteClient("c@test.com", ra);

        assertEquals("redirect:/clients", view);
        assertEquals("client.deletedMessage", ra.getFlashAttributes().get("successMessage"));
        verify(clientService).deleteClientByEmail("c@test.com");
    }

    @Test
    void blockAndUnblock_CallServiceAndSetFlashMessage() {
        RedirectAttributes ra1 = new RedirectAttributesModelMap();
        assertEquals("redirect:/clients", clientController.block("c@test.com", ra1));
        assertEquals("client.blocked", ra1.getFlashAttributes().get("successMessage"));
        verify(clientService).setBlocked("c@test.com", true);

        RedirectAttributes ra2 = new RedirectAttributesModelMap();
        assertEquals("redirect:/clients", clientController.unblock("c@test.com", ra2));
        assertEquals("client.unblocked", ra2.getFlashAttributes().get("successMessage"));
        verify(clientService).setBlocked("c@test.com", false);
    }
}