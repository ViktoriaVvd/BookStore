package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.service.ClientService;
import com.epam.rd.autocode.spring.project.service.EmployeeService;
import lombok.AllArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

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
            model.addAttribute("client", clientService.getClientByEmail(email));
            return "accounts/client";
        }
        if (hasRole(authentication, "ROLE_EMPLOYEE") || hasRole(authentication, "ROLE_ADMIN")) {
            model.addAttribute("employee", employeeService.getEmployeeByEmail(email));
            return "accounts/employee";
        }
        throw new AccessDeniedException("Unsupported role");
    }

    private boolean hasRole(Authentication auth, String role) {
        return auth.getAuthorities().stream().anyMatch(a -> role.equals(a.getAuthority()));
    }
}
