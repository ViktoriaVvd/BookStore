package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.service.OrderService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.ui.ConcurrentModel;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderControllerTest {

    @Mock
    private OrderService orderService;

    @InjectMocks
    private OrderController orderController;

    @Test
    void getClientOrders_AddsClientOrdersToModel() {
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("client@test.com");
        when(orderService.getOrderRowsByClient("client@test.com")).thenReturn(List.of());
        Model model = new ConcurrentModel();

        String view = orderController.getClientOrders(auth, model);

        assertEquals("orders/list", view);
        assertNotNull(model.getAttribute("orders"));
    }

    @Test
    void getEmployeeOrders_AddsAllOrdersToModel() {
        when(orderService.getAllOrderRows()).thenReturn(List.of());
        Model model = new ConcurrentModel();

        String view = orderController.getEmployeeOrders(model);

        assertEquals("orders/list", view);
        assertNotNull(model.getAttribute("orders"));
    }

    @Test
    void confirm_ConfirmsOrderAndRedirects() {
        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("emp@test.com");
        RedirectAttributes ra = new RedirectAttributesModelMap();

        String view = orderController.confirm(10L, auth, ra);

        assertEquals("redirect:/orders/employee", view);
        assertEquals("orders.confirmed", ra.getFlashAttributes().get("msg"));
        verify(orderService).confirmOrder(10L, "emp@test.com");
    }

    @Test
    void reject_RejectsOrderAndRedirects() {
        RedirectAttributes ra = new RedirectAttributesModelMap();

        String view = orderController.reject(10L, ra);

        assertEquals("redirect:/orders/employee", view);
        assertEquals("orders.rejected", ra.getFlashAttributes().get("msg"));
        verify(orderService).rejectOrder(10L);
    }
}