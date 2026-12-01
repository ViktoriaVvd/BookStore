package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

public interface OrderService {

    List<OrderDTO> getOrdersByClient(String clientEmail);

    List<OrderDTO> getOrdersByEmployee(String employeeEmail);

    List<OrderDTO> getAllOrders();

    OrderDTO addOrder(OrderDTO order);

    @Transactional
    void confirmOrder(Long orderId, String employeeEmail);

    @Transactional
    void rejectOrder(Long orderId);

    Object getOrderRowsByClient(String name);

    Object getAllOrderRows();
}
