package com.epam.rd.autocode.spring.project.dto;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class EmployeeExtDTOTest {

    private static final LocalDate BIRTH = LocalDate.of(1990, 5, 20);

    private static EmployeeExtDTO create(boolean blocked) {
        return new EmployeeExtDTO("emp@mail.com", "pass", "Anna",
                "+380501234567", BIRTH, new BigDecimal("50"), blocked);
    }

    @Test
    void noArgsConstructor_setsDefaults() {
        EmployeeExtDTO dto = new EmployeeExtDTO();
        assertFalse(dto.isBlocked());
        assertNull(dto.getEmail());
        assertNull(dto.getBirthDate());
    }

    @Test
    void allArgsConstructor_setsParentAndOwnFields() {
        EmployeeExtDTO dto = create(true);
        assertEquals("emp@mail.com", dto.getEmail());
        assertEquals("pass", dto.getPassword());
        assertEquals("Anna", dto.getName());
        assertEquals("+380501234567", dto.getPhone());
        assertEquals(BIRTH, dto.getBirthDate());
        assertTrue(dto.isBlocked());
    }

    @Test
    void setBlocked_changesValue() {
        EmployeeExtDTO dto = create(false);
        dto.setBlocked(true);
        assertTrue(dto.isBlocked());
    }

    @Test
    void equalsAndHashCode_equalObjects() {
        EmployeeExtDTO a = create(false);
        EmployeeExtDTO b = create(false);
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void equals_differentBlocked_notEqual() {
        assertNotEquals(create(true), create(false));
    }

    @Test
    void equals_differentParentField_notEqual() {
        EmployeeExtDTO a = create(false);
        EmployeeExtDTO b = create(false);
        b.setPhone("000");
        assertNotEquals(a, b);
    }

    @Test
    void equals_nullAndOtherType() {
        EmployeeExtDTO dto = create(false);
        assertNotEquals(null, dto);
        assertNotEquals("string", dto);
    }

    @Test
    void toString_containsBlocked() {
        assertTrue(create(true).toString().contains("blocked=true"));
    }
}