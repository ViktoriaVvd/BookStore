package com.epam.rd.autocode.spring.project.dto;

import com.epam.rd.autocode.spring.project.model.enums.OrderStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OrderExtDTOTest {

    private static final LocalDateTime DATE = LocalDateTime.of(2026, 1, 15, 10, 30);

    private static OrderExtDTO create(Long id, OrderStatus status) {
        return new OrderExtDTO(id, status, "client@mail.com", "emp@mail.com",
                DATE, new BigDecimal("99.99"), List.of(new BookItemDTO()));
    }

    private static OrderStatus anyStatus() {
        return OrderStatus.values()[0];
    }

    private static OrderStatus otherStatus() {
        OrderStatus[] v = OrderStatus.values();
        return v[v.length - 1];
    }

    @Test
    void noArgsConstructor_setsDefaults() {
        OrderExtDTO dto = new OrderExtDTO();
        assertNull(dto.getId());
        assertNull(dto.getStatus());
        assertNull(dto.getClientEmail());
    }

    @Test
    void allArgsConstructor_setsParentAndOwnFields() {
        OrderExtDTO dto = create(1L, anyStatus());
        assertEquals(1L, dto.getId());
        assertEquals(anyStatus(), dto.getStatus());
        assertEquals("client@mail.com", dto.getClientEmail());
        assertEquals("emp@mail.com", dto.getEmployeeEmail());
        assertEquals(DATE, dto.getOrderDate());
        assertEquals(new BigDecimal("99.99"), dto.getPrice());
        assertEquals(1, dto.getBookItems().size());
    }

    @Test
    void setters_changeValues() {
        OrderExtDTO dto = new OrderExtDTO();
        dto.setId(5L);
        dto.setStatus(otherStatus());
        assertEquals(5L, dto.getId());
        assertEquals(otherStatus(), dto.getStatus());
    }

    @Test
    void equalsAndHashCode_equalObjects() {
        OrderExtDTO a = create(1L, anyStatus());
        OrderExtDTO b = create(1L, anyStatus());
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void equals_differentId_notEqual() {
        assertNotEquals(create(1L, anyStatus()), create(2L, anyStatus()));
    }

    @Test
    void equals_differentStatus_notEqual() {
        if (anyStatus() != otherStatus()) {
            assertNotEquals(create(1L, anyStatus()), create(1L, otherStatus()));
        }
    }

    @Test
    void equals_differentParentField_notEqual() {
        OrderExtDTO a = create(1L, anyStatus());
        OrderExtDTO b = create(1L, anyStatus());
        b.setClientEmail("other@mail.com");
        assertNotEquals(a, b);
    }

    @Test
    void equals_nullAndOtherType() {
        OrderExtDTO dto = create(1L, anyStatus());
        assertNotEquals(null, dto);
        assertNotEquals("string", dto);
    }

    @Test
    void toString_containsOwnFields() {
        String s = create(7L, anyStatus()).toString();
        assertTrue(s.contains("id=7"));
        assertTrue(s.contains("status="));
    }
}