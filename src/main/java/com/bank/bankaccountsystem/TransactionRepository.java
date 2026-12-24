
package com.bank.bankaccountsystem;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.time.LocalDateTime;
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByAccountNumberOrderByTransactionDateDesc(String accountNumber);
    List<Transaction> findByAccountNumberAndTransactionDateBetweenOrderByTransactionDateDesc(
        String accountNumber,
        LocalDateTime startDate,
        LocalDateTime endDate
);

}
