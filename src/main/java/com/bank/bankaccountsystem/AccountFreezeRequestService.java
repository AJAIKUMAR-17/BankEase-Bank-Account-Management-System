package com.bank.bankaccountsystem;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AccountFreezeRequestService {

    private final AccountFreezeRequestRepository requestRepository;
    private final BankAccountService bankAccountService;

    public AccountFreezeRequestService(
            AccountFreezeRequestRepository requestRepository,
            BankAccountService bankAccountService) {

        this.requestRepository = requestRepository;
        this.bankAccountService = bankAccountService;
    }

    @Transactional
    public void submitRequest(String accountNumber, String reason) {

        BankAccount account =
                bankAccountService.findAccount(accountNumber);

        if (!"ACTIVE".equals(account.getAccountStatus())) {
            throw new IllegalArgumentException(
                    "Only active accounts can request a freeze!");
        }

        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException(
                    "Please provide a reason!");
        }

        if (requestRepository.existsByAccountNumberAndStatus(
                accountNumber, "PENDING")) {
            throw new IllegalArgumentException(
                    "A freeze request is already pending!");
        }

        AccountFreezeRequest request = new AccountFreezeRequest();

        request.setAccountNumber(accountNumber);
        request.setReason(reason.trim());
        request.setStatus("PENDING");

        requestRepository.save(request);
    }

    public List<AccountFreezeRequest> getCustomerRequests(
            String accountNumber) {

        return requestRepository
                .findByAccountNumberOrderByRequestDateDesc(accountNumber);
    }

    public List<AccountFreezeRequest> getAllRequests() {

        return requestRepository.findAllByOrderByRequestDateDesc();
    }

    @Transactional
    public void approveRequest(Long id) {

        AccountFreezeRequest request = getPendingRequest(id);

        bankAccountService.freezeAccount(request.getAccountNumber());

        request.setStatus("APPROVED");
        requestRepository.save(request);
    }

    @Transactional
    public void rejectRequest(Long id) {

        AccountFreezeRequest request = getPendingRequest(id);

        request.setStatus("REJECTED");
        requestRepository.save(request);
    }

    private AccountFreezeRequest getPendingRequest(Long id) {

        AccountFreezeRequest request = requestRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Freeze request not found!"));

        if (!"PENDING".equals(request.getStatus())) {
            throw new IllegalArgumentException(
                    "This request has already been processed!");
        }

        return request;
    }
}