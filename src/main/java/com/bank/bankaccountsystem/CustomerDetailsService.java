
package com.bank.bankaccountsystem;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomerDetailsService implements UserDetailsService {

    private final CustomerUserRepository customerRepository;

    public CustomerDetailsService(
            CustomerUserRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        CustomerUser customer = customerRepository
                .findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Customer not found"));

        return User.withUsername(customer.getUsername())
                .password(customer.getPassword())
                .roles("CUSTOMER")
                .disabled(!customer.isEnabled())
                .build();
    }
}
