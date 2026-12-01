package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.cart.Cart;
import com.epam.rd.autocode.spring.project.cart.CartLine;
import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.dto.BookItemDTO;
import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.service.BookService;
import com.epam.rd.autocode.spring.project.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/cart")
@RequiredArgsConstructor
@PreAuthorize("hasRole('CLIENT')")
public class CartController {

    private final Cart cart;
    private final BookService bookService;
    private final OrderService orderService;

    @GetMapping
    public String view(Model model) {
        List<CartLine> lines = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        for (Map.Entry<String, Integer> e : cart.getItems().entrySet()) {
            BookDTO book = bookService.getBookByName(e.getKey());
            BigDecimal subtotal = book.getPrice().multiply(BigDecimal.valueOf(e.getValue()));
            lines.add(new CartLine(book.getName(), book.getPrice(), e.getValue(), subtotal));
            total = total.add(subtotal);
        }
        model.addAttribute("lines", lines);
        model.addAttribute("total", total);
        return "cart/view";
    }

    @PostMapping("/add")
    public String add(@RequestParam String bookName,
                      @RequestParam(defaultValue = "1") int quantity,
                      @RequestParam(defaultValue = "0") int page,
                      @RequestParam(required = false) String keyword,
                      RedirectAttributes ra) {
        if (quantity > 0) cart.add(bookName, quantity);
        ra.addAttribute("page", page);
        if (keyword != null && !keyword.isBlank()) ra.addAttribute("keyword", keyword);
        return "redirect:/books/allBooks";
    }

    @PostMapping("/update")
    public String update(@RequestParam String bookName, @RequestParam int quantity) {
        cart.setQuantity(bookName, quantity);
        return "redirect:/cart";
    }

    @PostMapping("/remove")
    public String remove(@RequestParam String bookName) {
        cart.remove(bookName);
        return "redirect:/cart";
    }

    @PostMapping("/checkout")
    public String checkout(Authentication authentication, RedirectAttributes ra) {
        if (cart.isEmpty()) return "redirect:/cart";

        List<BookItemDTO> items = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        for (Map.Entry<String, Integer> e : cart.getItems().entrySet()) {
            BookItemDTO item = new BookItemDTO();
            item.setBookName(e.getKey());
            item.setQuantity(e.getValue());
            items.add(item);
            total = total.add(bookService.getBookByName(e.getKey()).getPrice()
                    .multiply(BigDecimal.valueOf(e.getValue())));
        }
        OrderDTO order = new OrderDTO();
        order.setClientEmail(authentication.getName());
        order.setBookItems(items);
        order.setOrderDate(LocalDateTime.now());
        order.setPrice(total);
        try {
            orderService.addOrder(order);
        } catch (RuntimeException ex) {
            ra.addFlashAttribute("cartError", "cart.checkoutFailed");
            return "redirect:/cart";
        }
        cart.clear();
        ra.addFlashAttribute("msg", "orders.pending");
        return "redirect:/orders/client";
    }
}