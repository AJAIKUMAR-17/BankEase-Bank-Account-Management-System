
package com.bank.bankaccountsystem;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class BankAccountController {

    private final BankAccountService service;

    public BankAccountController(BankAccountService service) {
        this.service = service;
    }

    
    @GetMapping("/create-account")
    public String createAccountPage() {
        return "create-account";
    }

    
    @PostMapping("/create-account")
    public String createAccount(@ModelAttribute BankAccount account) {
        service.createAccount(account);
        return "redirect:/employee/dashboard";
    }
    
    @GetMapping("/view-account")
    public String viewAccountPage() {
        return "view-account";
    }

    
    @GetMapping("/search-account")
    public String searchAccount(@RequestParam String accountNumber, Model model) {
        model.addAttribute("account", service.findAccount(accountNumber));
        return "account-details";
    }


    
    @GetMapping("/deposit")
    public String depositPage() {
        return "deposit";
    }

    
    @PostMapping("/deposit")
    public String deposit(
            @RequestParam String accountNumber,
            @RequestParam java.math.BigDecimal amount,
            Model model) {

        try {
            BankAccount account = service.deposit(accountNumber, amount);
            model.addAttribute("account", account);
            model.addAttribute("message", "Deposit successful!");
            return "account-details";

        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "deposit";
        }
    }


    
    @GetMapping("/withdraw")
    public String withdrawPage() {
        return "withdraw";
    }

    
    @PostMapping("/withdraw")
    public String withdraw(
            @RequestParam String accountNumber,
            @RequestParam java.math.BigDecimal amount,
            Model model) {

        try {
            BankAccount account = service.withdraw(accountNumber, amount);
            model.addAttribute("account", account);
            model.addAttribute("message", "Withdrawal successful!");
            return "account-details";

        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "withdraw";
        }
    }

    @GetMapping("/transaction-control")
    public String transactionControlPage() {
        return "transaction-control";
    }

    @PostMapping("/freeze-account")
    public String freezeAccount(@RequestParam String accountNumber, Model model) {
        try {
            BankAccount account = service.freezeAccount(accountNumber);
            model.addAttribute("account", account);
            model.addAttribute("message", "Account frozen successfully!");
            return "account-details";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "transaction-control";
        }
    }

    @PostMapping("/unfreeze-account")
    public String unfreezeAccount(@RequestParam String accountNumber, Model model) {
        try {
            BankAccount account = service.unfreezeAccount(accountNumber);
            model.addAttribute("account", account);
            model.addAttribute("message", "Account activated successfully!");
            return "account-details";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "transaction-control";
        }
    }

    @GetMapping("/transaction-history")
    public String transactionHistory(@RequestParam String accountNumber,Model model){
        BankAccount account = service.findAccount(accountNumber);

         model.addAttribute("account", account);
        model.addAttribute("transactions",service.getTransactionHistory(accountNumber));

        return "transaction-history";
    }
    @GetMapping("/transaction-history-search")
    public String transactionHistorySearch() {
        return "transaction-history-search";
    }
    @GetMapping("/transfer")
    public String transferPage() {
        return "transfer";
    }
    @PostMapping("/transfer")
    public String transfer(@RequestParam String fromAccountNumber,@RequestParam String toAccountNumber,@RequestParam java.math.BigDecimal amount,Model model) {
        try {
            service.transfer(fromAccountNumber,toAccountNumber,amount);
            model.addAttribute("message","Money transferred successfully!");
            return "transfer-success";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "transfer";
        }
    }
    @GetMapping("/update-account")
    public String updateAccountPage() {
        return "update-account";
    }
    @PostMapping("/update-account")
    public String updateAccount(@RequestParam String accountNumber,@RequestParam String accountHolderName,@RequestParam String email,@RequestParam String phoneNumber,@RequestParam String accountType,Model model) {
        try {
            BankAccount account = service.updateAccount(accountNumber,accountHolderName,email,phoneNumber,accountType);
            model.addAttribute("account", account);
            model.addAttribute("message", "Account details updated successfully!");
            return "account-details";

        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "update-account";
        }
    }

    @GetMapping("/close-account")
    public String closeAccountPage() {
        return "close-account";
    }

    @PostMapping("/close-account")
    public String closeAccount(@RequestParam String accountNumber,Model model) {
        try {
            BankAccount account = service.closeAccount(accountNumber);
            model.addAttribute("account", account);
            model.addAttribute("message","Bank account closed successfully!");
            return "account-details";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "close-account";
        }
    }
}
