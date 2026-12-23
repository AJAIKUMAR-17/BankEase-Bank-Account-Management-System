
package com.bank.bankaccountsystem;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CustomerUserRepository
        extends JpaRepository<CustomerUser, Long> {

    Optional<CustomerUser> findByUsername(String username);

    boolean existsByUsername(String username);
    boolean existsByBankAccount_Id(Long bankAccountId);
}
