package com.epam.rd.autocode.spring.project.conf;

import com.epam.rd.autocode.spring.project.model.Admin;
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

    public BookUserDetailsService(UserRepository repository,
                                  ClientRepository clientRepository,
                                  EmployeeRepository employeeRepository,
                                  ClientStatusService clientStatusService) {
        this.repository = repository;
        this.clientRepository = clientRepository;
        this.employeeRepository = employeeRepository;
        this.clientStatusService = clientStatusService;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        String normalizedEmail = email == null ? "" : email.trim().toLowerCase();
        var user = repository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + normalizedEmail));

        Role role = resolveRole(user, normalizedEmail);
        boolean blocked = false;

        if (role == Role.CLIENT) {
            var client = clientRepository.findByEmail(normalizedEmail);
            if (client.isPresent()) {
                blocked = Boolean.TRUE.equals(client.get().isBlocked());
            }
        }

        boolean active = role != Role.CLIENT || clientStatusService.isActive(normalizedEmail);

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPassword())
                .roles(role.name())
                .disabled(!active)
                .accountLocked(blocked)
                .build();
    }

    private Role resolveRole(Object user, String email) {
        if (user instanceof Admin) {
            return Role.ADMIN;
        }
        if (employeeRepository.findByEmail(email).isPresent()) {
            return Role.EMPLOYEE;
        }
        if (clientRepository.findByEmail(email).isPresent()) {
            return Role.CLIENT;
        }
        return Role.CLIENT;
    }
}