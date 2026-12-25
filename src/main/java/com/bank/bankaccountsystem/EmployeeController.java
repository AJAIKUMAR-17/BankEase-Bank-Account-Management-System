package com.bank.bankaccountsystem;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class EmployeeController {

    private final AccountFreezeRequestService freezeRequestService;
    private final BankAccountRepository bankAccountRepository;

    public EmployeeController(
            AccountFreezeRequestService freezeRequestService,
            BankAccountRepository bankAccountRepository) {

        this.freezeRequestService = freezeRequestService;
        this.bankAccountRepository = bankAccountRepository;
    }

    @GetMapping("/employee/login")
    public String employeeLoginPage() {
        return "employee-login";
    }

    @GetMapping("/employee/dashboard")
    public String employeeDashboard(Model model) {

        long totalAccounts = bankAccountRepository.count();

        model.addAttribute("totalAccounts", totalAccounts);
        model.addAttribute("accounts", bankAccountRepository.findAll());

        return "employee-dashboard";
    }

    @GetMapping("/employee/freeze-requests")
    public String viewFreezeRequests(Model model) {

        model.addAttribute(
                "requests",
                freezeRequestService.getAllRequests());

        return "employee-freeze-requests";
    }

    @GetMapping("/employee/accounts")
    public String viewAllAccounts(Model model) {

        model.addAttribute(
                "accounts",
                bankAccountRepository.findAll());

        return "employee-account-list";
    }

    @PostMapping("/employee/freeze-request/approve/{id}")
    public String approveFreezeRequest(@PathVariable Long id) {

        freezeRequestService.approveRequest(id);

        return "redirect:/employee/freeze-requests?approved";
    }

    @PostMapping("/employee/freeze-request/reject/{id}")
    public String rejectFreezeRequest(@PathVariable Long id) {

        freezeRequestService.rejectRequest(id);

        return "redirect:/employee/freeze-requests?rejected";
    }
}