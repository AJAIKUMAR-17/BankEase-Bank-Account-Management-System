
package com.bank.bankaccountsystem;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerUserService {

        private final CustomerUserRepository customerRepository;
        private final BankAccountRepository bankAccountRepository;
        private final PasswordEncoder passwordEncoder;

        public CustomerUserService(
                        CustomerUserRepository customerRepository,
                        BankAccountRepository bankAccountRepository,
                        PasswordEncoder passwordEncoder) {

                this.customerRepository = customerRepository;
                this.bankAccountRepository = bankAccountRepository;
                this.passwordEncoder = passwordEncoder;
        }

        @Transactional
        public CustomerUser registerCustomer(
                        String accountNumber,
                        String email,
                        String username,
                        String password) {

                if (accountNumber == null || email == null ||
                                username == null || password == null ||
                                accountNumber.isBlank() || email.isBlank() ||
                                username.isBlank() || password.isBlank()) {

                        throw new IllegalArgumentException(
                                        "All fields are required!");
                }

                username = username.trim();

                if (password.length() < 8) {
                        throw new IllegalArgumentException(
                                        "Password must contain at least 8 characters!");
                }

                if (customerRepository.existsByUsername(username)) {
                        throw new IllegalArgumentException(
                                        "Username already exists!");
                }

                BankAccount account = bankAccountRepository
                                .findByAccountNumberAndEmailIgnoreCase(
                                                accountNumber.trim(), email.trim())
                                .orElseThrow(() -> new IllegalArgumentException(
                                                "Bank account details do not match!"));

                if (!"ACTIVE".equals(account.getAccountStatus())) {
                        throw new IllegalArgumentException(
                                        "Only active bank accounts can register!");
                }

                if (customerRepository.existsByBankAccount_Id(account.getId())) {
                        throw new IllegalArgumentException(
                                        "This bank account is already registered!");
                }

                CustomerUser customer = new CustomerUser();

                customer.setUsername(username);
                customer.setPassword(passwordEncoder.encode(password));
                customer.setBankAccount(account);
                customer.setEnabled(true);

                return customerRepository.save(customer);
        }

        public CustomerUser getCustomerByUsername(String username) {
                return customerRepository.findByUsername(username)
                                .orElseThrow(() -> new IllegalArgumentException("Customer account not found!"));
        }

        @Transactional
        public void changePassword(
                        String username,
                        String currentPassword,
                        String newPassword,
                        String confirmPassword) {

                CustomerUser customer = getCustomerByUsername(username);

                if (!passwordEncoder.matches(
                                currentPassword, customer.getPassword())) {
                        throw new IllegalArgumentException(
                                        "Current password is incorrect!");
                }

                if (newPassword == null || newPassword.length() < 8) {
                        throw new IllegalArgumentException(
                                        "New password must contain at least 8 characters!");
                }

                if (!newPassword.equals(confirmPassword)) {
                        throw new IllegalArgumentException(
                                        "New passwords do not match!");
                }

                if (passwordEncoder.matches(
                                newPassword, customer.getPassword())) {
                        throw new IllegalArgumentException(
                                        "New password must be different from current password!");
                }

                customer.setPassword(passwordEncoder.encode(newPassword));

                customerRepository.save(customer);
        }

        @Transactional
        public void updateCustomerProfile(
                        String username,
                        String email,
                        String phoneNumber) {

                CustomerUser customer = getCustomerByUsername(username);
                BankAccount account = customer.getBankAccount();

                if (email == null || email.isBlank()
                                || phoneNumber == null || phoneNumber.isBlank()) {
                        throw new IllegalArgumentException(
                                        "All fields are required!");
                }

                email = email.trim();
                phoneNumber = phoneNumber.trim();

                if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
                        throw new IllegalArgumentException(
                                        "Please enter a valid email address!");
                }

                if (!phoneNumber.matches("^\\+?[0-9]{7,15}$")) {
                        throw new IllegalArgumentException(
                                        "Please enter a valid phone number!");
                }

                if (bankAccountRepository.existsByEmailIgnoreCaseAndIdNot(
                                email, account.getId())) {
                        throw new IllegalArgumentException(
                                        "This email is already registered!");
                }

                account.setEmail(email);
                account.setPhoneNumber(phoneNumber);

                bankAccountRepository.save(account);
        }

}
