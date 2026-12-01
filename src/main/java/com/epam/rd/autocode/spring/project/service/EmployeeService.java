package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.dto.EmployeeDTO;
import com.epam.rd.autocode.spring.project.dto.EmployeeRowDTO;
import com.epam.rd.autocode.spring.project.dto.EmployeeUpdateDTO;

import java.util.List;

public interface EmployeeService {

    List<EmployeeDTO> getAllEmployees(String sortField, String sortDir);

    EmployeeDTO getEmployeeByEmail(String email);

    EmployeeDTO updateEmployeeByEmail(String email, EmployeeUpdateDTO dto);
    void setBlocked(String email, boolean blocked);

    void deleteEmployeeByEmail(String email);

    EmployeeDTO addEmployee(EmployeeDTO employee);

    List<EmployeeRowDTO> getAllEmployeeRows(String sortField, String sortDir);
}
