
package com.bank.bankaccountsystem;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface BankAccountRepository extends JpaRepository<BankAccount, Long> {

    Optional<BankAccount> findByAccountNumber(String accountNumber);

    boolean existsByAccountNumber(String accountNumber);

    Optional<BankAccount> findByAccountNumberAndEmailIgnoreCase(
            String accountNumber, String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
}
