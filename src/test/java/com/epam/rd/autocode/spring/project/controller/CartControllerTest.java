package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.cart.Cart;
import com.epam.rd.autocode.spring.project.cart.CartLine;
import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.service.BookService;
import com.epam.rd.autocode.spring.project.service.OrderService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.ui.ConcurrentModel;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartControllerTest {

    @Mock
    private Cart cart;
    @Mock
    private BookService bookService;
    @Mock
    private OrderService orderService;

    @InjectMocks
    private CartController cartController;

    @Test
    void view_CalculatesLinesAndTotal() {
        Map<String, Integer> items = new LinkedHashMap<>();
        items.put("Book A", 2);
        items.put("Book B", 1);
        when(cart.getItems()).thenReturn(items);

        BookDTO bookA = new BookDTO();
        bookA.setName("Book A");
        bookA.setPrice(new BigDecimal("10.50"));

        BookDTO bookB = new BookDTO();
        bookB.setName("Book B");
        bookB.setPrice(new BigDecimal("5.00"));

        when(bookService.getBookByName("Book A")).thenReturn(bookA);
        when(bookService.getBookByName("Book B")).thenReturn(bookB);

        Model model = new ConcurrentModel();
        String view = cartController.view(model);

        assertEquals("cart/view", view);
        @SuppressWarnings("unchecked")
        List<CartLine> lines = (List<CartLine>) model.getAttribute("lines");
        assertEquals(2, lines.size());
        assertEquals(new BigDecimal("26.00"), model.getAttribute("total"));
    }

    @Test
    void add_WhenQuantityPositive_AddsToCartAndPreservesQueryParams() {
        RedirectAttributes ra = new RedirectAttributesModelMap();
        String view = cartController.add("Book A", 2, 1, "spring", ra);
        assertEquals("redirect:/books/allBooks", view);
        verify(cart).add("Book A", 2);
        assertEquals("1", ra.getAttribute("page"));
        assertEquals("spring", ra.getAttribute("keyword"));
    }

    @Test
    void add_WhenQuantityNonPositiveOrBlankKeyword_DoesNotAddOrSetKeyword() {
        RedirectAttributes ra = new RedirectAttributesModelMap();

        String view = cartController.add("Book A", 0, 0, "   ", ra);

        assertEquals("redirect:/books/allBooks", view);
        verify(cart, never()).add(any(), anyInt());
        assertEquals("0", ra.getAttribute("page"));
        assertFalse(ra.containsAttribute("keyword"));
    }

    @Test
    void update_SetsQuantityAndRedirectsToCart() {
        assertEquals("redirect:/cart", cartController.update("Book A", 3));
        verify(cart).setQuantity("Book A", 3);
    }

    @Test
    void remove_RemovesBookAndRedirectsToCart() {
        assertEquals("redirect:/cart", cartController.remove("Book A"));
        verify(cart).remove("Book A");
    }

    @Test
    void checkout_WhenCartEmpty_RedirectsToCart() {
        when(cart.isEmpty()).thenReturn(true);
        Authentication auth = mock(Authentication.class);
        RedirectAttributes ra = new RedirectAttributesModelMap();

        assertEquals("redirect:/cart", cartController.checkout(auth, ra));
        verifyNoInteractions(orderService);
    }

    @Test
    void checkout_WhenSuccess_CreatesOrderClearsCartAndRedirects() {
        when(cart.isEmpty()).thenReturn(false);
        when(cart.getItems()).thenReturn(Map.of("Book A", 2));

        BookDTO bookA = new BookDTO();
        bookA.setPrice(new BigDecimal("15.00"));
        when(bookService.getBookByName("Book A")).thenReturn(bookA);

        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("client@test.com");
        RedirectAttributes ra = new RedirectAttributesModelMap();

        String view = cartController.checkout(auth, ra);

        assertEquals("redirect:/orders/client", view);
        assertEquals("orders.pending", ra.getFlashAttributes().get("msg"));

        ArgumentCaptor<OrderDTO> captor = ArgumentCaptor.forClass(OrderDTO.class);
        verify(orderService).addOrder(captor.capture());
        OrderDTO saved = captor.getValue();
        assertEquals("client@test.com", saved.getClientEmail());
        assertEquals(new BigDecimal("30.00"), saved.getPrice());
        assertEquals(1, saved.getBookItems().size());
        verify(cart).clear();
    }

    @Test
    void checkout_WhenOrderServiceThrows_SetsFlashErrorAndRedirectsToCart() {
        when(cart.isEmpty()).thenReturn(false);
        when(cart.getItems()).thenReturn(Map.of("Book A", 1));

        BookDTO bookA = new BookDTO();
        bookA.setPrice(BigDecimal.TEN);
        when(bookService.getBookByName("Book A")).thenReturn(bookA);

        Authentication auth = mock(Authentication.class);
        when(auth.getName()).thenReturn("client@test.com");
        doThrow(new RuntimeException("Insufficient funds")).when(orderService).addOrder(any());
        RedirectAttributes ra = new RedirectAttributesModelMap();

        String view = cartController.checkout(auth, ra);

        assertEquals("redirect:/cart", view);
        assertEquals("cart.checkoutFailed", ra.getFlashAttributes().get("cartError"));
        verify(cart, never()).clear();
    }
}