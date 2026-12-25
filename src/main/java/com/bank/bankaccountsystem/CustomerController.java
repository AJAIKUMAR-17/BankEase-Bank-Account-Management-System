
package com.bank.bankaccountsystem;

import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.math.BigDecimal;
import com.lowagie.text.Document;
import com.lowagie.text.Font;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Element;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfWriter;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.springframework.format.annotation.DateTimeFormat;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@Controller
public class CustomerController {

    private final CustomerUserService customerUserService;
    private final TransactionRepository transactionRepository;
    private final BankAccountService bankAccountService;
    private final AccountFreezeRequestService freezeRequestService;

    public CustomerController(
            CustomerUserService customerUserService, TransactionRepository transactionRepository,
            BankAccountService bankAccountService, AccountFreezeRequestService freezeRequestService) {
        this.customerUserService = customerUserService;
        this.transactionRepository = transactionRepository;
        this.bankAccountService = bankAccountService;
        this.freezeRequestService = freezeRequestService;
    }

    @GetMapping("/customer/register")
    public String showRegistrationPage() {
        return "customer-register";
    }

    @PostMapping("/customer/register")
    public String registerCustomer(@RequestParam String accountNumber, @RequestParam String email,
            @RequestParam String username, @RequestParam String password, Model model) {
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
        CustomerUser customer = customerUserService.getCustomerByUsername(principal.getName());
        BankAccount account = customer.getBankAccount();
        model.addAttribute("customer", customer);
        model.addAttribute("account", account);
        return "customer-dashboard";
    }

    @GetMapping("/customer/transactions")
    public String customerTransactionHistory(Principal principal, Model model,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        CustomerUser customer = customerUserService.getCustomerByUsername(principal.getName());
        String accountNumber = customer.getBankAccount().getAccountNumber();
        var transactions = transactionRepository.findByAccountNumberOrderByTransactionDateDesc(accountNumber);
        if ((fromDate == null) != (toDate == null)) {
            model.addAttribute("error", "Please select both dates.");
        } else if (fromDate != null && fromDate.isAfter(toDate)) {
            model.addAttribute("error", "From Date cannot be after To Date.");
        } else if (fromDate != null) {
            transactions = transactionRepository.findByAccountNumberAndTransactionDateBetweenOrderByTransactionDateDesc(
                    accountNumber, fromDate.atStartOfDay(), toDate.plusDays(1).atStartOfDay().minusNanos(1));
        }

        model.addAttribute("customer", customer);
        model.addAttribute("transactions", transactions);
        model.addAttribute("fromDate", fromDate);
        model.addAttribute("toDate", toDate);
        return "customer-transaction-history";
    }

    @GetMapping("/customer/transfer")
    public String showCustomerTransferPage(Principal principal, Model model) {
        CustomerUser customer = customerUserService.getCustomerByUsername(principal.getName());
        model.addAttribute("account", customer.getBankAccount());
        return "customer-transfer";
    }

    @PostMapping("/customer/transfer")
    public String processCustomerTransfer(@RequestParam String toAccountNumber, @RequestParam BigDecimal amount,
            Principal principal, Model model) {
        CustomerUser customer = customerUserService.getCustomerByUsername(principal.getName());
        String fromAccountNumber = customer.getBankAccount().getAccountNumber();
        try {
            bankAccountService.transfer(fromAccountNumber, toAccountNumber, amount);
            return "redirect:/customer/transfer?success";
        } catch (IllegalArgumentException e) {
            model.addAttribute("account", customer.getBankAccount());
            model.addAttribute("error", e.getMessage());
            return "customer-transfer";
        }
    }

    @GetMapping("/customer/statement/download")
    public void downloadAccountStatement(
            Principal principal,
            HttpServletResponse response,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate)
            throws Exception {

        CustomerUser customer = customerUserService.getCustomerByUsername(principal.getName());

        String accountNumber = customer.getBankAccount().getAccountNumber();

        if ((fromDate == null) != (toDate == null)
                || (fromDate != null && fromDate.isAfter(toDate))) {
            response.sendRedirect("/customer/transactions?dateError");
            return;
        }

        var transactions = fromDate == null
                ? transactionRepository.findByAccountNumberOrderByTransactionDateDesc(accountNumber)
                : transactionRepository.findByAccountNumberAndTransactionDateBetweenOrderByTransactionDateDesc(
                        accountNumber,
                        fromDate.atStartOfDay(),
                        toDate.plusDays(1).atStartOfDay().minusNanos(1));

        response.setContentType("application/pdf");
        response.setHeader(
                "Content-Disposition",
                "attachment; filename=BankEase-Account-Statement.pdf");

        Document document = new Document();
        PdfWriter.getInstance(document, response.getOutputStream());

        document.open();

        Font titleFont = new Font(Font.HELVETICA, 20, Font.BOLD);

        Paragraph title = new Paragraph("BankEase - Account Statement", titleFont);

        title.setAlignment(Element.ALIGN_CENTER);
        document.add(title);

        document.add(new Paragraph(" "));
        document.add(new Paragraph("Account Number: " + accountNumber));

        if (fromDate != null) {
            document.add(new Paragraph("From Date: " + fromDate));
            document.add(new Paragraph("To Date: " + toDate));
        } else {
            document.add(new Paragraph("Date Range: All Transactions"));
        }

        document.add(new Paragraph("Total Transactions: " + transactions.size()));
        document.add(new Paragraph(" "));

        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(100);

        table.addCell("Transaction ID");
        table.addCell("Type");
        table.addCell("Amount (Rs.)");
        table.addCell("Date");

        for (Transaction transaction : transactions) {
            table.addCell(String.valueOf(transaction.getId()));
            table.addCell(transaction.getTransactionType());
            table.addCell(transaction.getAmount().toString());
            table.addCell(String.valueOf(transaction.getTransactionDate()));
        }

        document.add(table);
        document.close();
    }

    @GetMapping("/customer/change-password")
    public String showChangePasswordPage() {
        return "customer-change-password";
    }

    @PostMapping("/customer/change-password")
    public String changePassword(
            @RequestParam String currentPassword,
            @RequestParam String newPassword,
            @RequestParam String confirmPassword,
            Principal principal,
            Model model) {

        try {
            customerUserService.changePassword(
                    principal.getName(),
                    currentPassword,
                    newPassword,
                    confirmPassword);

            return "redirect:/customer/change-password?success";

        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "customer-change-password";
        }
    }

    @GetMapping("/customer/profile")
    public String showCustomerProfile(Principal principal, Model model) {

        CustomerUser customer = customerUserService.getCustomerByUsername(principal.getName());

        model.addAttribute("account", customer.getBankAccount());

        return "customer-profile";
    }

    @PostMapping("/customer/profile")
    public String updateCustomerProfile(
            @RequestParam String email,
            @RequestParam String phoneNumber,
            Principal principal,
            Model model) {

        try {
            customerUserService.updateCustomerProfile(
                    principal.getName(), email, phoneNumber);

            return "redirect:/customer/profile?success";

        } catch (IllegalArgumentException e) {

            CustomerUser customer = customerUserService.getCustomerByUsername(principal.getName());

            model.addAttribute("account", customer.getBankAccount());
            model.addAttribute("error", e.getMessage());

            return "customer-profile";
        }
    }

    @GetMapping("/customer/freeze-request")
    public String showFreezeRequestPage(
            Principal principal, Model model) {

        CustomerUser customer = customerUserService.getCustomerByUsername(principal.getName());

        String accountNumber = customer.getBankAccount().getAccountNumber();

        model.addAttribute("account", customer.getBankAccount());

        model.addAttribute("requests",
                freezeRequestService.getCustomerRequests(accountNumber));

        return "customer-freeze-request";
    }

    @PostMapping("/customer/freeze-request")
    public String submitFreezeRequest(
            @RequestParam String reason,
            Principal principal,
            Model model) {

        CustomerUser customer = customerUserService.getCustomerByUsername(principal.getName());

        String accountNumber = customer.getBankAccount().getAccountNumber();

        try {
            freezeRequestService.submitRequest(accountNumber, reason);

            return "redirect:/customer/freeze-request?success";

        } catch (IllegalArgumentException e) {

            model.addAttribute("account", customer.getBankAccount());
            model.addAttribute("requests",
                    freezeRequestService.getCustomerRequests(accountNumber));
            model.addAttribute("error", e.getMessage());

            return "customer-freeze-request";
        }
    }

}
