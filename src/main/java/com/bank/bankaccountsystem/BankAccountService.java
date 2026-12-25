
package com.bank.bankaccountsystem;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class BankAccountService {

    private final BankAccountRepository repository;
    private final TransactionRepository transactionRepository;

    public BankAccountService(
            BankAccountRepository repository,
            TransactionRepository transactionRepository) {

        this.repository = repository;
        this.transactionRepository = transactionRepository;
    }

    public BankAccount createAccount(BankAccount account) {

        String accountNumber;

        do {
            accountNumber = String.valueOf(
                    new java.security.SecureRandom()
                            .nextLong(1_000_000_000L, 10_000_000_000L));
        } while (repository.existsByAccountNumber(accountNumber));

        account.setAccountNumber(accountNumber);

        account.setBalance(BigDecimal.ZERO);
        account.setAccountStatus("ACTIVE");

        return repository.save(account);
    }

    public BankAccount findAccount(String accountNumber) {

        return repository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Account not found!"));
    }

    @Transactional
    public BankAccount deposit(String accountNumber, BigDecimal amount) {

        BankAccount account = findAccount(accountNumber);

        checkTransactionAllowed(account, amount);

        account.setBalance(account.getBalance().add(amount));

        repository.save(account);

        saveTransaction(accountNumber, "DEPOSIT", amount);

        return account;
    }

    @Transactional
    public BankAccount withdraw(String accountNumber, BigDecimal amount) {

        BankAccount account = findAccount(accountNumber);

        checkTransactionAllowed(account, amount);

        if (account.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient balance!");
        }

        account.setBalance(account.getBalance().subtract(amount));

        repository.save(account);

        saveTransaction(accountNumber, "WITHDRAWAL", amount);

        return account;
    }

    private void saveTransaction(
            String accountNumber,
            String type,
            BigDecimal amount) {

        Transaction transaction = new Transaction();

        transaction.setAccountNumber(accountNumber);
        transaction.setTransactionType(type);
        transaction.setAmount(amount);
        transaction.setTransactionDate(LocalDateTime.now());

        transactionRepository.save(transaction);
    }

    public BankAccount freezeAccount(String accountNumber) {

        BankAccount account = findAccount(accountNumber);
        account.setAccountStatus("FROZEN");

        return repository.save(account);
    }

    public BankAccount unfreezeAccount(String accountNumber) {

        BankAccount account = findAccount(accountNumber);
        account.setAccountStatus("ACTIVE");

        return repository.save(account);
    }

    private void checkTransactionAllowed(
            BankAccount account,
            BigDecimal amount) {

        if (!"ACTIVE".equals(account.getAccountStatus())) {
            throw new IllegalArgumentException(
                    "Transactions are currently blocked for this account!");
        }

        if (amount == null ||
                amount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Amount must be greater than zero!");
        }
    }

    public java.util.List<Transaction> getTransactionHistory(String accountNumber) {
        findAccount(accountNumber);
        return transactionRepository.findByAccountNumberOrderByTransactionDateDesc(accountNumber);
    }

    @Transactional
    public void transfer(String fromAccountNumber, String toAccountNumber, BigDecimal amount) {
        if (fromAccountNumber.equals(toAccountNumber)) {
            throw new IllegalArgumentException("Cannot transfer money to the same account!");
        }
        BankAccount sender = findAccount(fromAccountNumber);
        BankAccount receiver = findAccount(toAccountNumber);

        checkTransactionAllowed(sender, amount);
        checkTransactionAllowed(receiver, amount);

        if (sender.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient balance!");
        }
        sender.setBalance(sender.getBalance().subtract(amount));
        receiver.setBalance(receiver.getBalance().add(amount));

        repository.save(sender);
        repository.save(receiver);

        saveTransaction(fromAccountNumber, "TRANSFER_SENT", amount);
        saveTransaction(toAccountNumber, "TRANSFER_RECEIVED", amount);
    }

    public BankAccount updateAccount(String accountNumber, String accountHolderName, String email, String phoneNumber,
            String accountType) {

        BankAccount account = findAccount(accountNumber);

        account.setAccountHolderName(accountHolderName);
        account.setEmail(email);
        account.setPhoneNumber(phoneNumber);
        account.setAccountType(accountType);

        return repository.save(account);
    }

    public BankAccount closeAccount(String accountNumber) {

        BankAccount account = findAccount(accountNumber);

        if ("CLOSED".equals(account.getAccountStatus())) {
            throw new IllegalArgumentException("This account is already closed!");
        }

        if (account.getBalance().compareTo(BigDecimal.ZERO) > 0) {
            throw new IllegalArgumentException(
                    "Please withdraw or transfer the remaining balance before closing the account!");
        }

        account.setAccountStatus("CLOSED");

        return repository.save(account);
    }

}
