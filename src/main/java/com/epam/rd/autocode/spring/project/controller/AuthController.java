package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.model.enums.Role;
import com.epam.rd.autocode.spring.project.service.impl.AuthService;
import com.epam.rd.autocode.spring.project.service.registration.NewUserRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @GetMapping("/login")
    public String loginPage(Authentication authentication) {
        if (isLoggedIn(authentication)) {
            return "redirect:/profile";
        }
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerPage(Authentication authentication, Model model) {
        if (isLoggedIn(authentication)) {
            return "redirect:/books/allBooks";
        }
        model.addAttribute("userRequest", new NewUserRequest(Role.CLIENT, "", "", ""));
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("userRequest") NewUserRequest request,
                           BindingResult bindingResult,
                           RedirectAttributes ra) {
        if (!bindingResult.hasErrors()) {
            try {
                NewUserRequest safe = new NewUserRequest(Role.CLIENT, request.name(), request.email(), request.password());
                authService.register(safe);
                ra.addFlashAttribute("successMessage", "auth.registered");
                return "redirect:/login";
            } catch (AlreadyExistException e) {
                bindingResult.rejectValue("email", "error.client.alreadyExists");
            }
        }
        return "auth/register";
    }

    private boolean isLoggedIn(Authentication authentication) {
        return authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);
    }
}