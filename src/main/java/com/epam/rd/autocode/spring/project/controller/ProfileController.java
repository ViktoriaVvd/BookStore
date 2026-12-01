package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.dto.ClientUpdateDTO;
import com.epam.rd.autocode.spring.project.dto.EmployeeDTO;
import com.epam.rd.autocode.spring.project.dto.EmployeeUpdateDTO;
import com.epam.rd.autocode.spring.project.service.ClientService;
import com.epam.rd.autocode.spring.project.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@AllArgsConstructor
public class ProfileController {
    private final ClientService clientService;
    private final EmployeeService employeeService;

    @GetMapping("/profile")
    @PreAuthorize("isAuthenticated()")
    public String profile(Authentication authentication, Model model) {
        String email = authentication.getName();

        if (hasRole(authentication, "ROLE_CLIENT")) {
            ClientDTO client = clientService.getClientByEmail(email);
            ClientUpdateDTO form = new ClientUpdateDTO();
            form.setName(client.getName());
            model.addAttribute("client", client);
            model.addAttribute("profileForm", form);
            return "accounts/client";
        }
        if (hasRole(authentication, "ROLE_EMPLOYEE") || hasRole(authentication, "ROLE_ADMIN")) {
            model.addAttribute("employee", employeeService.getEmployeeByEmail(email));
            return "accounts/employee";
        }
        throw new AccessDeniedException("Unsupported role");
    }
    @PostMapping("/profile/client")
    @PreAuthorize("hasRole('CLIENT')")
    public String updateClient(Authentication authentication,
                               @Validated(ClientUpdateDTO.Profile.class)
                               @ModelAttribute("profileForm") ClientUpdateDTO form,
                               BindingResult bindingResult,
                               RedirectAttributes ra) {
        if (bindingResult.hasErrors()) {
            ra.addFlashAttribute("errorMessage", "error.name.invalid");
            return "redirect:/books/allBooks";
        }
        clientService.updateOwnName(authentication.getName(), form);
        ra.addFlashAttribute("successMessage", "profile.updated");
        return "redirect:/books/allBooks";
    }

    @PostMapping("/profile/employee")
    @PreAuthorize("hasAnyRole('EMPLOYEE','ADMIN')")
    public String updateEmployee(Authentication authentication,
                                 @Valid @ModelAttribute("employee") EmployeeUpdateDTO dto,
                                 BindingResult bindingResult,
                                 RedirectAttributes redirectAttributes) {
        String email = authentication.getName();
        dto.setEmail(email);
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "error.name.invalid");
            return "redirect:/profile";
        }
        employeeService.updateEmployeeByEmail(email, dto);
        redirectAttributes.addFlashAttribute("successMessage", "profile.updated");
        return "redirect:/profile";
    }

    private boolean hasRole(Authentication auth, String role) {
        return auth.getAuthorities().stream().anyMatch(a -> role.equals(a.getAuthority()));
    }
}