package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.BookItemDTO;
import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.dto.OrderRowDTO;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.model.BookItem;
import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.model.Employee;
import com.epam.rd.autocode.spring.project.model.Order;
import com.epam.rd.autocode.spring.project.model.enums.OrderStatus;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import com.epam.rd.autocode.spring.project.repo.OrderRepository;
import com.epam.rd.autocode.spring.project.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final ClientRepository clientRepository;
    private final EmployeeRepository employeeRepository;
    private final BookRepository bookRepository;
    private final ModelMapper modelMapper;

    private static final Logger log = LoggerFactory.getLogger(OrderServiceImpl.class);

    @Override
    public List<OrderDTO> getOrdersByClient(String clientEmail) {
        return orderRepository.findAllByClientEmail(clientEmail)
                .stream()
                .sorted(Comparator.comparing(Order::getOrderDate,
                        Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                .map(this::toOrderDTO)
                .toList();
    }

    @Override
    public List<OrderDTO> getOrdersByEmployee(String employeeEmail) {
        return orderRepository.findAllByEmployeeEmail(employeeEmail)
                .stream()
                .map(this::toOrderDTO)
                .toList();
    }

    @Override
    public List<OrderDTO> getAllOrders() {
        return orderRepository.findAll()
                .stream()
                .sorted(Comparator.comparing(Order::getOrderDate,
                        Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                .map(this::toOrderDTO)
                .toList();
    }

    @Override
    @Transactional
    public OrderDTO addOrder(OrderDTO orderDTO) {
        String clientEmail = orderDTO.getClientEmail() != null ? orderDTO.getClientEmail().trim() : null;
        if (clientEmail == null || clientEmail.isBlank()) {
            log.warn("Order creation rejected: missing client email");
            throw new NotFoundException("error.client.notFound");
        }
        Client client = clientRepository.findByEmail(clientEmail)
                .orElseThrow(() -> {
                    log.warn("Order creation rejected: client not found email={}", clientEmail);
                    return new NotFoundException("error.client.notFound");
                });
        if (client.isBlocked()) {
            log.warn("Order creation rejected: client is blocked email={}", clientEmail);
            throw new IllegalStateException("error.client.blocked");
        }
        Employee employee = null;
        if (orderDTO.getEmployeeEmail() != null && !orderDTO.getEmployeeEmail().isBlank()) {
            employee = employeeRepository.findByEmail(orderDTO.getEmployeeEmail().trim())
                    .orElseThrow(() -> new NotFoundException("error.employee.notFound"));
        }
        Order order = new Order();
        order.setClient(client);
        order.setEmployee(employee);
        order.setStatus(OrderStatus.PENDING);
        order.setOrderDate(orderDTO.getOrderDate() != null ? orderDTO.getOrderDate() : LocalDateTime.now());
        List<BookItem> items = new ArrayList<>();
        BigDecimal totalPrice = BigDecimal.ZERO;
        if (orderDTO.getBookItems() != null) {
            for (BookItemDTO itemDTO : orderDTO.getBookItems()) {
                String bookName = itemDTO.getBookName() != null ? itemDTO.getBookName().trim() : null;
                Book book = bookRepository.findByName(bookName)
                        .orElseThrow(() -> new NotFoundException("error.book.notFound"));
                int quantity = itemDTO.getQuantity() != null ? itemDTO.getQuantity() : 1;
                BigDecimal bookPrice = book.getPrice() != null ? book.getPrice() : BigDecimal.ZERO;
                BookItem item = new BookItem();
                item.setBook(book);
                item.setQuantity(quantity);
                item.setOrder(order);
                items.add(item);
                totalPrice = totalPrice.add(bookPrice.multiply(BigDecimal.valueOf(quantity)));
            }
        }
        order.setBookItems(items);
        order.setPrice(totalPrice);
        BigDecimal balance = client.getBalance() != null ? client.getBalance() : BigDecimal.ZERO;
        if (totalPrice.compareTo(balance) > 0) {
            log.warn("Order creation rejected: insufficient funds client={} total={} balance={}",
                    clientEmail, totalPrice, balance);
            throw new IllegalStateException("error.order.insufficientFunds");
        }
        client.setBalance(balance.subtract(totalPrice));
        Order savedOrder = orderRepository.save(order);
        log.info("Order created id={} client={} total={} itemsCount={}",
                savedOrder.getId(), clientEmail, totalPrice, items.size());
        return toOrderDTO(savedOrder);
    }

    @Transactional
    @Override
    public void confirmOrder(Long orderId, String employeeEmail) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("error.order.notFound"));
        if (order.getStatus() != OrderStatus.PENDING) {
            log.warn("Order confirm skipped: orderId={} currentStatus={}", orderId, order.getStatus());
            return;
        }
        Employee employee = employeeRepository.findByEmail(employeeEmail)
                .orElseThrow(() -> new NotFoundException("error.employee.notFound"));
        order.setEmployee(employee);
        order.setStatus(OrderStatus.CONFIRMED);
        log.info("Order confirmed orderId={} employee={}", orderId, employeeEmail);
    }

    @Transactional
    @Override
    public void rejectOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("error.order.notFound"));
        if (order.getStatus() == OrderStatus.PENDING) {
            order.setStatus(OrderStatus.REJECTED);
            Client client = order.getClient();
            if (client != null && order.getPrice() != null) {
                BigDecimal balance = client.getBalance() != null ? client.getBalance() : BigDecimal.ZERO;
                client.setBalance(balance.add(order.getPrice()));
                log.info("Refund issued client={} amount={}", client.getEmail(), order.getPrice());
            }
            log.info("Order rejected orderId={}", orderId);
        } else {
            log.warn("Order reject skipped: orderId={} currentStatus={}", orderId, order.getStatus());
        }
    }

    private OrderDTO toOrderDTO(Order order) {
        OrderDTO dto = modelMapper.map(order, OrderDTO.class);
        dto.setClientEmail(order.getClient() != null ? order.getClient().getEmail() : null);
        if (order.getEmployee() != null) {
            dto.setEmployeeEmail(order.getEmployee().getEmail());
        }
        if (dto.getBookItems() != null && order.getBookItems() != null) {
            for (int i = 0; i < dto.getBookItems().size() && i < order.getBookItems().size(); i++) {
                BookItem sourceItem = order.getBookItems().get(i);
                BookItemDTO targetItem = dto.getBookItems().get(i);
                if (sourceItem.getBook() != null) {
                    targetItem.setBookName(sourceItem.getBook().getName());
                }
            }
        }
        return dto;
    }

    public List<OrderRowDTO> getAllOrderRows() {
        return orderRepository.findAll()
                .stream()
                .sorted(Comparator.comparing(Order::getOrderDate,
                        Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                .map(this::toOrderRowDTO)
                .toList();
    }

    public List<OrderRowDTO> getOrderRowsByClient(String clientEmail) {
        return orderRepository.findAllByClientEmail(clientEmail)
                .stream()
                .sorted(Comparator.comparing(Order::getOrderDate,
                        Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                .map(this::toOrderRowDTO)
                .toList();
    }

    private OrderRowDTO toOrderRowDTO(Order order) {
        return new OrderRowDTO(
                order.getId(),
                order.getStatus(),
                toOrderDTO(order)
        );
    }
}