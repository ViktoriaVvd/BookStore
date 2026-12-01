package com.epam.rd.autocode.spring.project.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class UserDTOTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void closeFactory() {
        factory.close();
    }

    private static UserDTO valid() {
        return new UserDTO("user@mail.com", "pass1234", "John");
    }

    private static boolean hasViolationOn(Set<ConstraintViolation<UserDTO>> violations, String property) {
        return violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals(property));
    }

    @Test
    void noArgsConstructor_setsNulls() {
        UserDTO dto = new UserDTO();
        assertNull(dto.getEmail());
        assertNull(dto.getPassword());
        assertNull(dto.getName());
    }

    @Test
    void allArgsConstructor_setsFields() {
        UserDTO dto = valid();
        assertEquals("user@mail.com", dto.getEmail());
        assertEquals("pass1234", dto.getPassword());
        assertEquals("John", dto.getName());
    }

    @Test
    void setters_changeValues() {
        UserDTO dto = new UserDTO();
        dto.setEmail("a@b.com");
        dto.setPassword("secret");
        dto.setName("Anna");
        assertEquals("a@b.com", dto.getEmail());
        assertEquals("secret", dto.getPassword());
        assertEquals("Anna", dto.getName());
    }

    @Test
    void equalsAndHashCode_equalObjects() {
        assertEquals(valid(), valid());
        assertEquals(valid().hashCode(), valid().hashCode());
    }

    @Test
    void equals_differentField_notEqual() {
        UserDTO other = valid();
        other.setName("Other");
        assertNotEquals(valid(), other);
        assertNotEquals(null, valid());
        assertNotEquals("string", valid());
    }

    @Test
    void toString_containsFields() {
        String s = valid().toString();
        assertTrue(s.contains("user@mail.com"));
        assertTrue(s.contains("John"));
    }

    @Test
    void validDto_hasNoViolations() {
        assertTrue(validator.validate(valid()).isEmpty());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   "})
    void email_blank_isInvalid(String email) {
        UserDTO dto = valid();
        dto.setEmail(email);
        assertTrue(hasViolationOn(validator.validate(dto), "email"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"plainaddress", "@no-local.com", "user@", "user@@mail.com"})
    void email_badFormat_isInvalid(String email) {
        UserDTO dto = valid();
        dto.setEmail(email);
        assertTrue(hasViolationOn(validator.validate(dto), "email"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void password_blank_isInvalid(String password) {
        UserDTO dto = valid();
        dto.setPassword(password);
        assertTrue(hasViolationOn(validator.validate(dto), "password"));
    }

    @Test
    void password_tooShort_isInvalid() {
        UserDTO dto = valid();
        dto.setPassword("abc");
        assertTrue(hasViolationOn(validator.validate(dto), "password"));
    }

    @Test
    void password_boundaryLengths_areValid() {
        UserDTO dto = valid();
        dto.setPassword("abcd");
        assertFalse(hasViolationOn(validator.validate(dto), "password"));
        dto.setPassword("a".repeat(255));
        assertFalse(hasViolationOn(validator.validate(dto), "password"));
    }

    @Test
    void password_tooLong_isInvalid() {
        UserDTO dto = valid();
        dto.setPassword("a".repeat(256));
        assertTrue(hasViolationOn(validator.validate(dto), "password"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"  "})
    void name_blank_isInvalid(String name) {
        UserDTO dto = valid();
        dto.setName(name);
        assertTrue(hasViolationOn(validator.validate(dto), "name"));
    }

    @Test
    void name_boundaryLength_isValid() {
        UserDTO dto = valid();
        dto.setName("a".repeat(255));
        assertFalse(hasViolationOn(validator.validate(dto), "name"));
    }

    @Test
    void name_tooLong_isInvalid() {
        UserDTO dto = valid();
        dto.setName("a".repeat(256));
        assertTrue(hasViolationOn(validator.validate(dto), "name"));
    }

    @Test
    void emptyDto_violatesAllThreeFields() {
        Set<ConstraintViolation<UserDTO>> violations = validator.validate(new UserDTO());
        assertTrue(hasViolationOn(violations, "email"));
        assertTrue(hasViolationOn(violations, "password"));
        assertTrue(hasViolationOn(violations, "name"));
    }
}