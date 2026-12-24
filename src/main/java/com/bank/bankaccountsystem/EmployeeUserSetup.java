
package com.bank.bankaccountsystem;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class EmployeeUserSetup implements CommandLineRunner {

    private final EmployeeUserRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.employee.username:}")
    private String username;

    @Value("${app.employee.password:}")
    private String password;

    public EmployeeUserSetup(
            EmployeeUserRepository employeeRepository,
            PasswordEncoder passwordEncoder) {

        this.employeeRepository = employeeRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {

        if (username.isBlank() || password.isBlank()) {
            System.out.println("Employee setup credentials not provided.");
            return;
        }

        if (employeeRepository.existsByUsername(username)) {
            System.out.println("Employee account already exists.");
            return;
        }

        EmployeeUser employee = new EmployeeUser();
        employee.setUsername(username);
        employee.setPassword(passwordEncoder.encode(password));
        employee.setEnabled(true);

        employeeRepository.save(employee);

        System.out.println("Initial employee account created successfully.");
    }
}
