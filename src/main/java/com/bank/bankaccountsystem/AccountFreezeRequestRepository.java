package com.bank.bankaccountsystem;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AccountFreezeRequestRepository
        extends JpaRepository<AccountFreezeRequest, Long> {

    List<AccountFreezeRequest> findAllByOrderByRequestDateDesc();

    List<AccountFreezeRequest> findByAccountNumberOrderByRequestDateDesc(
            String accountNumber);

    boolean existsByAccountNumberAndStatus(
            String accountNumber, String status);
}