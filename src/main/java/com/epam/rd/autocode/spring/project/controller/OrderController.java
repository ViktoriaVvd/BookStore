package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.service.BookService;
import com.epam.rd.autocode.spring.project.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final BookService bookService;

    @GetMapping("/client")
    @PreAuthorize("hasRole('CLIENT')")
    public String getClientOrders(Authentication authentication, Model model) {
        model.addAttribute("orders", orderService.getOrdersByClient(authentication.getName()));
        return "orders/list";
    }

    @GetMapping("/employee")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String getEmployeeOrders(Authentication authentication, Model model) {
        model.addAttribute("orders", orderService.getOrdersByEmployee(authentication.getName()));
        return "orders/list";
    }

    @GetMapping("/create")
    @PreAuthorize("hasAnyRole('CLIENT', 'EMPLOYEE')")
    public String showCreateForm(Authentication authentication, Model model) {
        OrderDTO orderDTO = new OrderDTO();
        if (authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_CLIENT".equals(a.getAuthority()))) {
            orderDTO.setClientEmail(authentication.getName());
        }
        model.addAttribute("order", orderDTO);
        model.addAttribute("books", bookService.getAllBooks());
        return "orders/create";
    }

    @PostMapping("/create")
    @PreAuthorize("hasAnyRole('CLIENT', 'EMPLOYEE')")
    public String createOrder(
            @Valid @ModelAttribute("order") OrderDTO orderDTO,
            BindingResult bindingResult,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_CLIENT".equals(a.getAuthority()))) {
            orderDTO.setClientEmail(authentication.getName());
        }
        if (bindingResult.hasErrors()) {
            model.addAttribute("books", bookService.getAllBooks());
            return "orders/create";
        }
        orderService.addOrder(orderDTO);
        redirectAttributes.addFlashAttribute("successMessage", "Order created successfully");
        boolean isClient = authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_CLIENT".equals(a.getAuthority()));
        return isClient ? "redirect:/orders/client" : "redirect:/orders/employee";
    }
}