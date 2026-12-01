package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.BookItemDTO;
import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.dto.OrderRowDTO;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.model.Employee;
import com.epam.rd.autocode.spring.project.model.Order;
import com.epam.rd.autocode.spring.project.model.enums.OrderStatus;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import com.epam.rd.autocode.spring.project.repo.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private ClientRepository clientRepository;
    @Mock
    private EmployeeRepository employeeRepository;
    @Mock
    private BookRepository bookRepository;
    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private OrderServiceImpl orderService;

    @Test
    void getOrdersByClient_SortsDescendingByOrderDate() {
        Order older = new Order();
        older.setOrderDate(LocalDateTime.of(2026, 1, 1, 10, 0));
        Order newer = new Order();
        newer.setOrderDate(LocalDateTime.of(2026, 2, 1, 10, 0));

        when(orderRepository.findAllByClientEmail("c@test.com")).thenReturn(List.of(older, newer));
        when(modelMapper.map(any(Order.class), eq(OrderDTO.class))).thenAnswer(inv -> {
            Order o = inv.getArgument(0);
            OrderDTO dto = new OrderDTO();
            dto.setOrderDate(o.getOrderDate());
            return dto;
        });

        List<OrderDTO> result = orderService.getOrdersByClient("c@test.com");

        assertEquals(2, result.size());
        assertEquals(newer.getOrderDate(), result.get(0).getOrderDate());
        assertEquals(older.getOrderDate(), result.get(1).getOrderDate());
    }

    @Test
    void addOrder_WhenClientNotFound_ThrowsNotFoundException() {
        OrderDTO dto = new OrderDTO();
        dto.setClientEmail("missing@test.com");
        when(clientRepository.findByEmail("missing@test.com")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> orderService.addOrder(dto));
    }

    @Test
    void addOrder_WhenClientBlocked_ThrowsIllegalStateException() {
        Client client = new Client();
        client.setEmail("c@test.com");
        client.setBlocked(true);
        OrderDTO dto = new OrderDTO();
        dto.setClientEmail("c@test.com");
        when(clientRepository.findByEmail("c@test.com")).thenReturn(Optional.of(client));

        assertThrows(IllegalStateException.class, () -> orderService.addOrder(dto));
    }

    @Test
    void addOrder_WhenInsufficientFunds_ThrowsIllegalStateExceptionAndDoesNotSave() {
        Client client = new Client();
        client.setEmail("c@test.com");
        client.setBlocked(false);
        client.setBalance(new BigDecimal("10.00"));

        Book book = new Book();
        book.setName("Book 1");
        book.setPrice(new BigDecimal("25.00"));

        BookItemDTO itemDTO = new BookItemDTO();
        itemDTO.setBookName("Book 1");
        itemDTO.setQuantity(1);

        OrderDTO dto = new OrderDTO();
        dto.setClientEmail("c@test.com");
        dto.setBookItems(List.of(itemDTO));

        when(clientRepository.findByEmail("c@test.com")).thenReturn(Optional.of(client));
        when(bookRepository.findByName("Book 1")).thenReturn(Optional.of(book));

        assertThrows(IllegalStateException.class, () -> orderService.addOrder(dto));
        assertEquals(new BigDecimal("10.00"), client.getBalance());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void addOrder_WhenValid_DebitsBalanceCreatesPendingOrderAndSaves() {
        Client client = new Client();
        client.setEmail("c@test.com");
        client.setBlocked(false);
        client.setBalance(new BigDecimal("100.00"));

        Book book = new Book();
        book.setName("Spring in Action");
        book.setPrice(new BigDecimal("30.00"));

        BookItemDTO itemDTO = new BookItemDTO();
        itemDTO.setBookName("Spring in Action");
        itemDTO.setQuantity(2);

        OrderDTO input = new OrderDTO();
        input.setClientEmail("c@test.com");
        input.setBookItems(List.of(itemDTO));

        OrderDTO mappedBack = new OrderDTO();
        mappedBack.setBookItems(List.of(new BookItemDTO()));

        when(clientRepository.findByEmail("c@test.com")).thenReturn(Optional.of(client));
        when(bookRepository.findByName("Spring in Action")).thenReturn(Optional.of(book));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> {
            Order saved = inv.getArgument(0);
            saved.setId(77L);
            return saved;
        });
        when(modelMapper.map(any(Order.class), eq(OrderDTO.class))).thenReturn(mappedBack);

        OrderDTO result = orderService.addOrder(input);

        assertEquals(new BigDecimal("40.00"), client.getBalance());
        assertEquals("c@test.com", result.getClientEmail());
        assertEquals("Spring in Action", result.getBookItems().get(0).getBookName());
        verify(orderRepository).save(argThat(o ->
                o.getStatus() == OrderStatus.PENDING
                        && o.getPrice().compareTo(new BigDecimal("60.00")) == 0
                        && o.getBookItems().size() == 1));
    }

    @Test
    void confirmOrder_WhenPending_AssignsEmployeeAndConfirms() {
        Order order = new Order();
        order.setStatus(OrderStatus.PENDING);
        Employee emp = new Employee();
        emp.setEmail("emp@test.com");

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(employeeRepository.findByEmail("emp@test.com")).thenReturn(Optional.of(emp));

        orderService.confirmOrder(1L, "emp@test.com");

        assertEquals(OrderStatus.CONFIRMED, order.getStatus());
        assertSame(emp, order.getEmployee());
    }

    @Test
    void confirmOrder_WhenNotPending_DoesNothing() {
        Order order = new Order();
        order.setStatus(OrderStatus.REJECTED);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        orderService.confirmOrder(1L, "emp@test.com");

        assertEquals(OrderStatus.REJECTED, order.getStatus());
        verifyNoInteractions(employeeRepository);
    }

    @Test
    void rejectOrder_WhenPending_SetsRejectedStatus() {
        Order order = new Order();
        order.setStatus(OrderStatus.PENDING);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        orderService.rejectOrder(1L);

        assertEquals(OrderStatus.REJECTED, order.getStatus());
    }

    @Test
    void getOrderRowsByClient_MapsToOrderRowDTO() {
        Order order = new Order();
        order.setId(5L);
        order.setStatus(OrderStatus.PENDING);
        when(orderRepository.findAllByClientEmail("c@test.com")).thenReturn(List.of(order));
        when(modelMapper.map(order, OrderDTO.class)).thenReturn(new OrderDTO());

        List<OrderRowDTO> rows = orderService.getOrderRowsByClient("c@test.com");

        assertEquals(1, rows.size());
        assertEquals(5L, rows.get(0).id());
        assertEquals(OrderStatus.PENDING, rows.get(0).status());
    }
}