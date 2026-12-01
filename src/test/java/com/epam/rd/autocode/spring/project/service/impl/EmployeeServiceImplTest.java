package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.EmployeeDTO;
import com.epam.rd.autocode.spring.project.dto.EmployeeRowDTO;
import com.epam.rd.autocode.spring.project.dto.EmployeeUpdateDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Employee;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {

    @Mock
    private EmployeeRepository employeeRepository;
    @Mock
    private ModelMapper modelMapper;
    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    @Test
    void getAllEmployees_ReturnsMappedList() {
        Employee emp = new Employee();
        EmployeeDTO dto = new EmployeeDTO();
        when(employeeRepository.findAll(Sort.by("name").ascending())).thenReturn(List.of(emp));
        when(modelMapper.map(emp, EmployeeDTO.class)).thenReturn(dto);

        List<EmployeeDTO> result = employeeService.getAllEmployees("name", "asc");

        assertEquals(List.of(dto), result);
    }

    @Test
    void getEmployeeByEmail_WhenFound_ReturnsDto() {
        Employee emp = new Employee();
        EmployeeDTO dto = new EmployeeDTO();
        when(employeeRepository.findByEmail("emp@test.com")).thenReturn(Optional.of(emp));
        when(modelMapper.map(emp, EmployeeDTO.class)).thenReturn(dto);

        assertSame(dto, employeeService.getEmployeeByEmail("emp@test.com"));
    }

    @Test
    void getEmployeeByEmail_WhenNotFound_ThrowsNotFoundException() {
        when(employeeRepository.findByEmail("emp@test.com")).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> employeeService.getEmployeeByEmail("emp@test.com"));
    }

    @Test
    void updateEmployeeByEmail_UpdatesFieldsAndSaves() {
        Employee emp = new Employee();
        Employee saved = new Employee();
        EmployeeUpdateDTO update = new EmployeeUpdateDTO();
        update.setName("New Name");
        update.setPhone("+380991234567");
        update.setBirthDate(LocalDate.of(1992, 3, 15));
        EmployeeDTO resultDto = new EmployeeDTO();

        when(employeeRepository.findByEmail("emp@test.com")).thenReturn(Optional.of(emp));
        when(employeeRepository.save(emp)).thenReturn(saved);
        when(modelMapper.map(saved, EmployeeDTO.class)).thenReturn(resultDto);

        EmployeeDTO result = employeeService.updateEmployeeByEmail("emp@test.com", update);

        assertSame(resultDto, result);
        assertEquals("New Name", emp.getName());
        assertEquals("+380991234567", emp.getPhone());
        assertEquals(LocalDate.of(1992, 3, 15), emp.getBirthDate());
    }

    @Test
    void setBlocked_UpdatesBlockedFlag() {
        Employee emp = new Employee();
        when(employeeRepository.findByEmail("emp@test.com")).thenReturn(Optional.of(emp));

        employeeService.setBlocked("emp@test.com", true);

        assertTrue(emp.isBlocked());
    }

    @Test
    void deleteEmployeeByEmail_DeletesEmployee() {
        Employee emp = new Employee();
        when(employeeRepository.findByEmail("emp@test.com")).thenReturn(Optional.of(emp));

        employeeService.deleteEmployeeByEmail("emp@test.com");

        verify(employeeRepository).delete(emp);
    }

    @Test
    void addEmployee_WhenDuplicate_ThrowsAlreadyExistException() {
        EmployeeDTO dto = new EmployeeDTO();
        dto.setEmail("emp@test.com");
        when(employeeRepository.findByEmail("emp@test.com")).thenReturn(Optional.of(new Employee()));

        assertThrows(AlreadyExistException.class, () -> employeeService.addEmployee(dto));
        verify(employeeRepository, never()).save(any());
    }

    @Test
    void addEmployee_EncodesPasswordAndSaves() {
        EmployeeDTO dto = new EmployeeDTO();
        dto.setEmail("emp@test.com");
        dto.setPassword("pass123");

        Employee mapped = new Employee();
        Employee saved = new Employee();
        EmployeeDTO resultDto = new EmployeeDTO();

        when(employeeRepository.findByEmail("emp@test.com")).thenReturn(Optional.empty());
        when(modelMapper.map(dto, Employee.class)).thenReturn(mapped);
        when(passwordEncoder.encode("pass123")).thenReturn("hashed123");
        when(employeeRepository.save(mapped)).thenReturn(saved);
        when(modelMapper.map(saved, EmployeeDTO.class)).thenReturn(resultDto);

        assertSame(resultDto, employeeService.addEmployee(dto));
        assertEquals("hashed123", mapped.getPassword());
    }

    @Test
    void getAllEmployeeRows_FallsBackToNameSortForUnsafeField() {
        Employee emp = new Employee();
        emp.setBlocked(false);
        EmployeeDTO dto = new EmployeeDTO();
        when(employeeRepository.findAll(Sort.by("name").descending())).thenReturn(List.of(emp));
        when(modelMapper.map(emp, EmployeeDTO.class)).thenReturn(dto);

        List<EmployeeRowDTO> rows = employeeService.getAllEmployeeRows("dropTable", "desc");

        assertEquals(1, rows.size());
        assertFalse(rows.get(0).blocked());
        assertSame(dto, rows.get(0).employee());
    }
}