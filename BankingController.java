package com.mercy.banking.controller;

import com.mercy.banking.dto.*;
import com.mercy.banking.model.*;
import com.mercy.banking.service.BankingService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/banking")
public class BankingController {
    private final BankingService service;

    public BankingController(BankingService service) {
        this.service = service;
    }

    @GetMapping("/accounts")
    public List<Account> accounts(Authentication auth) {
        return service.myAccounts(auth.getName());
    }

    @PostMapping("/accounts")
    public Account createAccount(Authentication auth) {
        return service.createAccount(auth.getName());
    }

    @PostMapping("/accounts/{accountNumber}/deposit")
    public Account deposit(Authentication auth, @PathVariable String accountNumber,
                           @Valid @RequestBody AmountRequest request) {
        return service.deposit(auth.getName(), accountNumber, request.amount());
    }

    @PostMapping("/accounts/{accountNumber}/withdraw")
    public Account withdraw(Authentication auth, @PathVariable String accountNumber,
                            @Valid @RequestBody AmountRequest request) {
        return service.withdraw(auth.getName(), accountNumber, request.amount());
    }

    @PostMapping("/accounts/{accountNumber}/transfer")
    public ResponseEntity<?> transfer(Authentication auth, @PathVariable String accountNumber,
                                      @Valid @RequestBody TransferRequest request) {
        service.transfer(auth.getName(), accountNumber, request);
        return ResponseEntity.ok(java.util.Map.of("message", "Transfer successful"));
    }

    @GetMapping("/accounts/{accountNumber}/transactions")
    public List<Transaction> transactions(Authentication auth, @PathVariable String accountNumber) {
        return service.history(auth.getName(), accountNumber);
    }
}
