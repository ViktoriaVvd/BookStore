package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.dto.ClientUpdateDTO;
import com.epam.rd.autocode.spring.project.service.ClientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/clients")
@RequiredArgsConstructor
public class ClientController {

    private final ClientService clientService;

    @GetMapping
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String getAllClients(Model model) {
        model.addAttribute("clients", clientService.getAllClients());
        return "clients/list";
    }

    @GetMapping("/edit/{email}")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String showEditForm(@PathVariable String email, Model model) {
        ClientDTO client = clientService.getClientByEmail(email);
        boolean active = clientService.isActive(email);
        ClientUpdateDTO updateDTO = new ClientUpdateDTO();
        updateDTO.setBalance(client.getBalance());
        updateDTO.setActive(active);
        model.addAttribute("clientEmail", email);
        model.addAttribute("clientUpdate", updateDTO);
        return "clients/edit";
    }

    @PostMapping("/edit/{email}")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String updateClient(
            @PathVariable String email,
            @Valid @ModelAttribute("clientUpdate") ClientUpdateDTO updateDTO,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("clientEmail", email);
            return "clients/edit";
        }
        clientService.updateClientByEmail(email, updateDTO);
        redirectAttributes.addFlashAttribute("successMessage", "Client updated successfully");
        return "redirect:/clients";
    }

    @PostMapping("/delete/{email}")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String deleteClient(
            @PathVariable String email,
            RedirectAttributes redirectAttributes) {
        clientService.deleteClientByEmail(email);
        redirectAttributes.addFlashAttribute("successMessage", "Client deleted successfully");
        return "redirect:/clients";
    }
}