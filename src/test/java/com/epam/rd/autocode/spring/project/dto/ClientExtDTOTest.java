package com.epam.rd.autocode.spring.project.dto;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ClientExtDTOTest {

    private static ClientExtDTO create(boolean blocked) {
        return new ClientExtDTO("client@mail.com", "pass", "John",
                new BigDecimal("100.00"), blocked);
    }

    @Test
    void noArgsConstructor_setsDefaults() {
        ClientExtDTO dto = new ClientExtDTO();
        assertFalse(dto.isBlocked());
        assertNull(dto.getEmail());
        assertNull(dto.getName());
    }

    @Test
    void allArgsConstructor_setsParentAndOwnFields() {
        ClientExtDTO dto = create(true);
        assertEquals("client@mail.com", dto.getEmail());
        assertEquals("pass", dto.getPassword());
        assertEquals("John", dto.getName());
        assertEquals(new BigDecimal("100.00"), dto.getBalance());
        assertTrue(dto.isBlocked());
    }

    @Test
    void setBlocked_changesValue() {
        ClientExtDTO dto = create(false);
        dto.setBlocked(true);
        assertTrue(dto.isBlocked());
    }

    @Test
    void equalsAndHashCode_equalObjects() {
        ClientExtDTO a = create(true);
        ClientExtDTO b = create(true);
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void equals_differentBlocked_notEqual() {
        assertNotEquals(create(true), create(false));
    }

    @Test
    void equals_differentParentField_notEqual() {
        ClientExtDTO a = create(true);
        ClientExtDTO b = create(true);
        b.setName("Other");
        assertNotEquals(a, b);
    }

    @Test
    void equals_nullAndOtherType() {
        ClientExtDTO dto = create(true);
        assertNotEquals(null, dto);
        assertNotEquals("string", dto);
        assertEquals(dto, dto);
    }

    @Test
    void toString_containsBlocked() {
        assertTrue(create(true).toString().contains("blocked=true"));
    }
}