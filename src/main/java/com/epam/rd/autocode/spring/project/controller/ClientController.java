package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.ClientUpdateDTO;
import com.epam.rd.autocode.spring.project.service.ClientService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/clients")
@RequiredArgsConstructor
public class ClientController {

    private final ClientService clientService;


    @GetMapping
    public String getAllClients(
            @RequestParam(defaultValue = "id") String sortField,
            @RequestParam(defaultValue = "asc") String sortDir,
            Model model) {
        model.addAttribute("clients", clientService.getAllClientRows(sortField, sortDir));
        model.addAttribute("sortField", sortField);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("reverseSortDir", sortDir.equals("asc") ? "desc" : "asc");
        return "clients/list";
    }

    @PostMapping("/balance")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String updateBalance(@RequestParam String email,
                                @Validated(ClientUpdateDTO.Balance.class)
                                @ModelAttribute ClientUpdateDTO dto,
                                BindingResult bindingResult,
                                RedirectAttributes ra) {
        if (bindingResult.hasErrors()) {
            ra.addFlashAttribute("errorMessage", "error.balance.invalid");
        } else {
            clientService.updateBalance(email, dto);
            ra.addFlashAttribute("successMessage", "client.balanceUpdated");
        }
        return "redirect:/clients";
    }

    @PostMapping("/delete/{email}")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String deleteClient(
            @PathVariable String email,
            RedirectAttributes redirectAttributes) {
        clientService.deleteClientByEmail(email);
        redirectAttributes.addFlashAttribute("successMessage", "client.deletedMessage");
        return "redirect:/clients";
    }

    @PostMapping("/block")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String block(@RequestParam String email, RedirectAttributes redirectAttributes) {
        clientService.setBlocked(email, true);
        redirectAttributes.addFlashAttribute("successMessage", "client.blocked");
        return "redirect:/clients";
    }

    @PostMapping("/unblock")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String unblock(@RequestParam String email, RedirectAttributes redirectAttributes) {
        clientService.setBlocked(email, false);
        redirectAttributes.addFlashAttribute("successMessage", "client.unblocked");
        return "redirect:/clients";
    }
}