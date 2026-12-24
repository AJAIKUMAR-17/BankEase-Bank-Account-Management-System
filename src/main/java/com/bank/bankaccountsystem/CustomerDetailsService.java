
package com.bank.bankaccountsystem;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomerDetailsService implements UserDetailsService {

    private final CustomerUserRepository customerRepository;
    private final EmployeeUserRepository employeeRepository;

    public CustomerDetailsService(
            CustomerUserRepository customerRepository,
            EmployeeUserRepository employeeRepository) {

        this.customerRepository = customerRepository;
        this.employeeRepository = employeeRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        var employee = employeeRepository.findByUsername(username);

        if (employee.isPresent()) {
            EmployeeUser user = employee.get();

            return User.withUsername(user.getUsername())
                    .password(user.getPassword())
                    .roles("EMPLOYEE")
                    .disabled(!user.isEnabled())
                    .build();
        }

        var customer = customerRepository.findByUsername(username);

        if (customer.isPresent()) {
            CustomerUser user = customer.get();

            return User.withUsername(user.getUsername())
                    .password(user.getPassword())
                    .roles("CUSTOMER")
                    .disabled(!user.isEnabled())
                    .build();
        }

        throw new UsernameNotFoundException("User not found");
    }
}
