package com.epam.rd.autocode.spring.project.conf;

import com.epam.rd.autocode.spring.project.model.enums.Role;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import com.epam.rd.autocode.spring.project.repo.UserRepository;
import com.epam.rd.autocode.spring.project.service.impl.ClientStatusService;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class BookUserDetailsService implements UserDetailsService {

    private final UserRepository repository;
    private final ClientRepository clientRepository;
    private final EmployeeRepository employeeRepository;
    private final ClientStatusService clientStatusService;

    public BookUserDetailsService(UserRepository repository, ClientRepository clientRepository, EmployeeRepository employeeRepository, ClientStatusService clientStatusService) {
        this.repository = repository;
        this.clientRepository = clientRepository;
        this.employeeRepository = employeeRepository;
        this.clientStatusService = clientStatusService;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        String normalizedEmail = email == null ? "" : email.trim();
        var user = repository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + normalizedEmail));
        Role role = resolveRole(normalizedEmail);
        boolean active = isUserActive(normalizedEmail, role);
        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPassword())
                .roles(role.name())
                .disabled(!active)
                .build();
    }
    private Role resolveRole(String email) {
        if (employeeRepository.findByEmail(email).isPresent()) {
            return Role.EMPLOYEE;
        }
        if (clientRepository.findByEmail(email).isPresent()) {
            return Role.CLIENT;
        }
        return Role.CLIENT;
    }

    private boolean isUserActive(String email, Role role) {
        if (role == Role.EMPLOYEE) {
            return true;
        }
        return clientStatusService.isActive(email);
    }
}