
package com.bank.bankaccountsystem;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.math.BigDecimal;
    @Controller
    public class CustomerController {

        private final CustomerUserService customerUserService;
        private final TransactionRepository transactionRepository;
        private final BankAccountService bankAccountService;

        public CustomerController(
        CustomerUserService customerUserService,TransactionRepository transactionRepository,BankAccountService bankAccountService) {
            this.customerUserService = customerUserService;
            this.transactionRepository = transactionRepository;
            this.bankAccountService = bankAccountService;
        }
        @GetMapping("/customer/register")
        public String showRegistrationPage() {
            return "customer-register";
        }

        @PostMapping("/customer/register")
        public String registerCustomer(@RequestParam String accountNumber,@RequestParam String email,@RequestParam String username,@RequestParam String password,Model model) {
            try {
                customerUserService.registerCustomer(accountNumber, email, username, password);
                return "redirect:/customer/login?registered";
            } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "customer-register";
        }
    }
    @GetMapping("/customer/login")
    public String showLoginPage() {
        return "customer-login";
    }

    @GetMapping("/customer/dashboard")
    public String customerDashboard(Principal principal, Model model) {
        CustomerUser customer =customerUserService.getCustomerByUsername(principal.getName());
        BankAccount account = customer.getBankAccount();
        model.addAttribute("customer", customer);
        model.addAttribute("account", account);
        return "customer-dashboard";
    }
    @GetMapping("/customer/transactions")
    public String customerTransactionHistory(Principal principal, Model model) {
        CustomerUser customer =customerUserService.getCustomerByUsername(principal.getName());
        String accountNumber =customer.getBankAccount().getAccountNumber();
        model.addAttribute("customer", customer);
        model.addAttribute("transactions",transactionRepository.findByAccountNumberOrderByTransactionDateDesc(accountNumber));
        return "customer-transaction-history";
    }
    @GetMapping("/customer/transfer")
    public String showCustomerTransferPage(Principal principal, Model model) {
        CustomerUser customer =customerUserService.getCustomerByUsername(principal.getName());
        model.addAttribute("account", customer.getBankAccount());
        return "customer-transfer";
    }
    @PostMapping("/customer/transfer")
    public String processCustomerTransfer(@RequestParam String toAccountNumber,@RequestParam BigDecimal amount,Principal principal,Model model) {
        CustomerUser customer =customerUserService.getCustomerByUsername(principal.getName());
        String fromAccountNumber =customer.getBankAccount().getAccountNumber();
        try {
            bankAccountService.transfer(fromAccountNumber,toAccountNumber,amount);
            return "redirect:/customer/transfer?success";
        } catch (IllegalArgumentException e) {
            model.addAttribute("account", customer.getBankAccount());
            model.addAttribute("error", e.getMessage());
            return "customer-transfer";
        }
    }
}

