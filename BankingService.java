package com.mercy.banking.service;

import com.mercy.banking.dto.*;
import com.mercy.banking.exception.*;
import com.mercy.banking.model.*;
import com.mercy.banking.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class BankingService {
    private final UserRepository users;
    private final AccountRepository accounts;
    private final TransactionRepository transactions;

    public BankingService(UserRepository users, AccountRepository accounts, TransactionRepository transactions) {
        this.users = users;
        this.accounts = accounts;
        this.transactions = transactions;
    }

    public List<Account> myAccounts(String email) {
        User user = user(email);
        return accounts.findByUserId(user.getId());
    }

    public Account createAccount(String email) {
        User user = user(email);
        Account account = Account.builder()
                .user(user)
                .accountNumber(generateAccountNumber())
                .balance(BigDecimal.ZERO)
                .build();
        return accounts.save(account);
    }

    @Transactional
    public Account deposit(String email, String accountNumber, BigDecimal amount) {
        Account account = ownedAccount(email, accountNumber);
        account.setBalance(account.getBalance().add(amount));
        saveTransaction(account, amount, TransactionType.DEPOSIT, "DEP-" + UUID.randomUUID());
        return account;
    }

    @Transactional
    public Account withdraw(String email, String accountNumber, BigDecimal amount) {
        Account account = ownedAccount(email, accountNumber);
        if (account.getBalance().compareTo(amount) < 0) {
            throw new BadRequestException("Insufficient balance");
        }
        account.setBalance(account.getBalance().subtract(amount));
        saveTransaction(account, amount, TransactionType.WITHDRAWAL, "WDL-" + UUID.randomUUID());
        return account;
    }

    @Transactional
    public void transfer(String email, String fromNumber, TransferRequest request) {
        Account from = ownedAccount(email, fromNumber);
        Account to = accounts.findByAccountNumber(request.toAccountNumber())
                .orElseThrow(() -> new ResourceNotFoundException("Destination account not found"));

        if (from.getAccountNumber().equals(to.getAccountNumber())) {
            throw new BadRequestException("Cannot transfer to the same account");
        }
        if (from.getBalance().compareTo(request.amount()) < 0) {
            throw new BadRequestException("Insufficient balance");
        }

        from.setBalance(from.getBalance().subtract(request.amount()));
        to.setBalance(to.getBalance().add(request.amount()));

        String ref = "TRF-" + UUID.randomUUID();
        saveTransaction(from, request.amount(), TransactionType.TRANSFER_OUT, ref);
        saveTransaction(to, request.amount(), TransactionType.TRANSFER_IN, ref);
    }

    public List<Transaction> history(String email, String accountNumber) {
        Account account = ownedAccount(email, accountNumber);
        return transactions.findByAccountIdOrderByCreatedAtDesc(account.getId());
    }

    private void saveTransaction(Account account, BigDecimal amount, TransactionType type, String ref) {
        transactions.save(Transaction.builder()
                .account(account)
                .amount(amount)
                .type(type)
                .reference(ref)
                .createdAt(LocalDateTime.now())
                .build());
    }

    private User user(String email) {
        return users.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private Account ownedAccount(String email, String number) {
        Account account = accounts.findByAccountNumber(number)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
        if (!account.getUser().getEmail().equalsIgnoreCase(email)) {
            throw new BadRequestException("You do not own this account");
        }
        return account;
    }

    private String generateAccountNumber() {
        String number;
        do {
            number = String.valueOf(ThreadLocalRandom.current().nextLong(1000000000L, 9999999999L));
        } while (accounts.findByAccountNumber(number).isPresent());
        return number;
    }
}
