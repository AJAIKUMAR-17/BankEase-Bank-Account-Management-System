
package com.bank.bankaccountsystem;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface EmployeeUserRepository
        extends JpaRepository<EmployeeUser, Long> {

    Optional<EmployeeUser> findByUsername(String username);

    boolean existsByUsername(String username);
}
