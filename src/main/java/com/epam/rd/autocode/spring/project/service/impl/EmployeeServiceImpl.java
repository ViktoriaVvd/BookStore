package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.EmployeeDTO;
import com.epam.rd.autocode.spring.project.dto.EmployeeRowDTO;
import com.epam.rd.autocode.spring.project.dto.EmployeeUpdateDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Employee;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import com.epam.rd.autocode.spring.project.service.EmployeeService;
import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@AllArgsConstructor
@Transactional(readOnly = true)
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;

    private static final Logger log = LoggerFactory.getLogger(EmployeeServiceImpl.class);

    @Override
    public List<EmployeeDTO> getAllEmployees(String sortField, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortField).ascending()
                : Sort.by(sortField).descending();
        List<Employee> employees = employeeRepository.findAll(sort);
        return employees.stream()
                .map(employee -> modelMapper.map(employee, EmployeeDTO.class))
                .toList();
    }

    @Override
    public EmployeeDTO getEmployeeByEmail(String email) {
        Employee employee = employeeRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("error.employee.notFound"));
        return modelMapper.map(employee, EmployeeDTO.class);
    }

    @Override
    @Transactional
    public EmployeeDTO updateEmployeeByEmail(String email, EmployeeUpdateDTO dto) {
        Employee employee = employeeRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("error.employee.notFound"));
        employee.setName(dto.getName());
        employee.setPhone(dto.getPhone());
        employee.setBirthDate(dto.getBirthDate());
        Employee saved = employeeRepository.save(employee);
        log.info("Employee updated email={}", email);
        return modelMapper.map(saved, EmployeeDTO.class);
    }

    @Override
    @Transactional
    public void setBlocked(String email, boolean blocked) {
        Employee employee = employeeRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("error.employee.notFound"));
        employee.setBlocked(blocked);
        log.info("Employee blocked status updated email={} blocked={}", email, blocked);
    }

    @Override
    @Transactional
    public void deleteEmployeeByEmail(String email) {
        Employee employee = employeeRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("error.employee.notFound"));
        employeeRepository.delete(employee);
        log.info("Employee deleted email={}", email);
    }

    @Override
    @Transactional
    public EmployeeDTO addEmployee(EmployeeDTO employee) {
        if (employee.getEmail() != null && employeeRepository.findByEmail(employee.getEmail()).isPresent()) {
            log.warn("Cannot create employee: already exists email={}", employee.getEmail());
            throw new AlreadyExistException("error.employee.alreadyExists");
        }
        Employee entity = modelMapper.map(employee, Employee.class);
        if (employee.getPassword() != null && !employee.getPassword().isBlank()) {
            entity.setPassword(passwordEncoder.encode(employee.getPassword()));
        }
        Employee savedEmployee = employeeRepository.save(entity);
        log.info("Employee created email={}", employee.getEmail());
        return modelMapper.map(savedEmployee, EmployeeDTO.class);
    }

    @Override
    public List<EmployeeRowDTO> getAllEmployeeRows(String sortField, String sortDir) {
        Sort sort = buildSort(sortField, sortDir);
        return employeeRepository.findAll(sort)
                .stream()
                .map(employee -> new EmployeeRowDTO(
                        employee.isBlocked(),
                        modelMapper.map(employee, EmployeeDTO.class)
                ))
                .toList();
    }

    private Sort buildSort(String sortField, String sortDir) {
        String safeField = switch (sortField) {
            case "name", "email", "phone", "birthDate", "blocked" -> sortField;
            default -> "name";
        };
        return "desc".equalsIgnoreCase(sortDir)
                ? Sort.by(safeField).descending()
                : Sort.by(safeField).ascending();
    }
}