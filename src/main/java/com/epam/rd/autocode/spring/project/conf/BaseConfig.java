package com.epam.rd.autocode.spring.project.conf;

import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.model.Employee;
import com.epam.rd.autocode.spring.project.model.User;
import com.epam.rd.autocode.spring.project.model.enums.Role;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import com.epam.rd.autocode.spring.project.repo.UserRepository;
import com.epam.rd.autocode.spring.project.service.impl.ClientStatusService;
import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class BaseConfig {

    @Bean
    public ModelMapper modelMapper() {
        ModelMapper modelMapper = new ModelMapper();
        modelMapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT)
                .setFieldMatchingEnabled(true)
                .setSkipNullEnabled(true)
                .setFieldAccessLevel(org.modelmapper.config.Configuration.AccessLevel.PRIVATE);
        return modelMapper;
    }

    @Bean
    public CommandLineRunner syncUsersAndEncodePasswords(
            UserRepository userRepository,
            ClientRepository clientRepository,
            EmployeeRepository employeeRepository,
            ClientStatusService clientStatusService,
            PasswordEncoder passwordEncoder) {
        return args -> {
            for (Client client : clientRepository.findAll()) {
                syncUser(
                        userRepository,
                        passwordEncoder,
                        clientStatusService,
                        client.getEmail(),
                        client.getName(),
                        client.getPassword(),
                        Role.CLIENT);
            }

            for (Employee employee : employeeRepository.findAll()) {
                syncUser(
                        userRepository,
                        passwordEncoder,
                        clientStatusService,
                        employee.getEmail(),
                        employee.getName(),
                        employee.getPassword(),
                        Role.EMPLOYEE);
            }

            for (User user : userRepository.findAll()) {
                String currentHash = user.getPassword();
                if (currentHash != null && !isBCryptHash(currentHash)) {
                    user.setPassword(passwordEncoder.encode(currentHash));
                    userRepository.save(user);
                }
            }
        };
    }

    private void syncUser(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            ClientStatusService clientStatusService,
            String email,
            String name,
            String rawOrHashedPassword,
            Role role) {
        if (email == null || email.isBlank()) {
            return;
        }
        String normalizedEmail = email.trim();
        String resolvedName = (name != null && !name.isBlank())
                ? name.trim()
                : normalizedEmail.substring(0, Math.max(1, normalizedEmail.indexOf('@') > 0 ? normalizedEmail.indexOf('@') : normalizedEmail.length()));

        String encodedOrExisting = rawOrHashedPassword == null
                ? null
                : (isBCryptHash(rawOrHashedPassword)
                ? rawOrHashedPassword
                : passwordEncoder.encode(rawOrHashedPassword));

        userRepository.findByEmail(normalizedEmail).ifPresentOrElse(existing -> {
            boolean changed = false;
            if (existing.getName() == null || existing.getName().isBlank()) {
                existing.setName(resolvedName);
                changed = true;
            }
            if ((existing.getPassword() == null || !isBCryptHash(existing.getPassword()))
                    && encodedOrExisting != null) {
                existing.setPassword(encodedOrExisting);
                changed = true;
            }
            if (changed) {
                userRepository.save(existing);
            }
        }, () -> {
            User newUser = new User();
            newUser.setEmail(normalizedEmail);
            newUser.setName(resolvedName);
            newUser.setPassword(encodedOrExisting);
            userRepository.save(newUser);
        });

        if (clientStatusService != null && role == Role.CLIENT) {
            clientStatusService.setActive(normalizedEmail, true);
        }
    }

    private boolean isBCryptHash(String value) {
        return value.startsWith("$2a$") || value.startsWith("$2b$") || value.startsWith("$2y$");
    }
}