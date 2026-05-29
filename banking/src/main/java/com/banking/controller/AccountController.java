package com.banking.controller;

import com.banking.exception.BankingException;
import com.banking.model.Account;
import com.banking.model.Transaction;
import com.banking.service.AccountService;
import com.banking.view.ConsoleView;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

/**
 * MVC Controller — Account operations.
 * Reads from View → calls Service → passes results back to View.
 * Catches all exceptions and routes errors to the View layer.
 */
public class AccountController {

    private final ConsoleView    view           = new ConsoleView();
    private final AccountService accountService = new AccountService();

    public void handleViewAccounts() {
        try {
            List<Account> accounts = accountService.getMyAccounts();
            view.showAccounts(accounts);
        } catch (SQLException e) {
            view.printError("Could not load accounts: " + e.getMessage());
        }
    }

    public void handleOpenAccount() {
        view.print("  ── OPEN NEW ACCOUNT ──");
        String name = view.prompt("Account name (e.g. My Savings)");
        try {
            Account account = accountService.createAccount(name);
            view.printSuccess("Account created! Number: " + account.getNumber());
        } catch (BankingException | IllegalArgumentException e) {
            view.printError(e.getMessage());
        } catch (SQLException e) {
            view.printError("Could not create account: " + e.getMessage());
        }
    }

    public void handleCheckBalance() {
        view.print("  ── CHECK BALANCE ──");
        String accountNo = view.prompt("Account number");
        try {
            Account account = accountService.checkBalance(accountNo);
            view.showBalance(account);
        } catch (BankingException e) {
            view.printError(e.getMessage());
        } catch (SQLException e) {
            view.printError("Could not retrieve balance: " + e.getMessage());
        }
    }

    public void handleDeposit() {
        view.print("  ── DEPOSIT ──");
        String accountNo = view.prompt("Account number");
        String amountStr = view.prompt("Amount");
        try {
            BigDecimal amount  = parseAmount(amountStr);
            Account account    = accountService.deposit(accountNo, amount);
            view.printSuccess(String.format("Deposited %.2f. New balance: %.2f",
                    amount, account.getBalance()));
        } catch (BankingException | IllegalArgumentException e) {
            view.printError(e.getMessage());
        } catch (SQLException e) {
            view.printError("Deposit failed: " + e.getMessage());
        }
    }

    public void handleWithdraw() {
        view.print("  ── WITHDRAW ──");
        String accountNo = view.prompt("Account number");
        String amountStr = view.prompt("Amount");
        try {
            BigDecimal amount = parseAmount(amountStr);
            Account account   = accountService.withdraw(accountNo, amount);
            view.printSuccess(String.format("Withdrew %.2f. New balance: %.2f",
                    amount, account.getBalance()));
        } catch (BankingException | IllegalArgumentException e) {
            view.printError(e.getMessage());
        } catch (SQLException e) {
            view.printError("Withdrawal failed: " + e.getMessage());
        }
    }

    public void handleTransfer() {
        view.print("  ── TRANSFER ──");
        String from      = view.prompt("From account number");
        String to        = view.prompt("To account number");
        String amountStr = view.prompt("Amount");
        try {
            BigDecimal amount = parseAmount(amountStr);
            accountService.transfer(from, to, amount);
            view.printSuccess(String.format("Transferred %.2f from %s to %s", amount, from, to));
        } catch (BankingException | IllegalArgumentException e) {
            view.printError(e.getMessage());
        } catch (SQLException e) {
            view.printError("Transfer failed: " + e.getMessage());
        }
    }

    public void handleTransactionHistory() {
        try {
            List<Transaction> history = accountService.getTransactionHistory();
            view.showTransactions(history);
        } catch (SQLException e) {
            view.printError("Could not load history: " + e.getMessage());
        }
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    private BigDecimal parseAmount(String raw) {
        try {
            if (raw == null) throw new NumberFormatException();
            return new BigDecimal(raw.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid amount: '" + raw + "'. Please enter a numeric value.");
        }
    }
}
