package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @GetMapping("/client")
    @PreAuthorize("hasRole('CLIENT')")
    public String getClientOrders(Authentication authentication, Model model) {
        model.addAttribute("orders", orderService.getOrderRowsByClient(authentication.getName()));
        return "orders/list";
    }

    @GetMapping("/employee")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String getEmployeeOrders(Model model) {
        model.addAttribute("orders", orderService.getAllOrderRows());
        return "orders/list";
    }

    @PostMapping("/{id}/confirm")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String confirm(@PathVariable Long id,
                          Authentication authentication,
                          RedirectAttributes ra) {
        orderService.confirmOrder(id, authentication.getName());
        ra.addFlashAttribute("msg", "orders.confirmed");
        return "redirect:/orders/employee";
    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public String reject(@PathVariable Long id, RedirectAttributes ra) {
        orderService.rejectOrder(id);
        ra.addFlashAttribute("msg", "orders.rejected");
        return "redirect:/orders/employee";
    }
}