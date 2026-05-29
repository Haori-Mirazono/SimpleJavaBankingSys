package com.banking.view;

import com.banking.model.Account;
import com.banking.model.Transaction;

import java.util.List;
import java.util.Scanner;

/**
 * MVC — View layer.
 * ALL console I/O lives here. No business logic. No service calls.
 * Controllers call methods on this class; nothing else prints or reads.
 */
public class ConsoleView {

    private final Scanner scanner = new Scanner(System.in);

    // ── Banners & headers ─────────────────────────────────────────────────────

    public void printBanner() {
        System.out.println("╔══════════════════════════════════════════╗");
        System.out.println("║       SIMPLE BANKING SYSTEM  v2.0        ║");
        System.out.println("╚══════════════════════════════════════════╝");
    }

    public void printLine() { System.out.println("─".repeat(44)); }

    public void print(String msg)          { System.out.println(msg); }
    public void printError(String msg)     { System.out.println("  [✗] " + msg); }
    public void printSuccess(String msg)   { System.out.println("  [✓] " + msg); }
    public void printWarning(String msg)   { System.out.println("  [!] " + msg); }

    // ── Menus ─────────────────────────────────────────────────────────────────

    public void showMainMenu() {
        printLine();
        System.out.println("  1. Login");
        System.out.println("  2. Register");
        System.out.println("  0. Exit");
        printLine();
    }

    public void showDashboard(String clientName) {
        printLine();
        System.out.println("  Welcome, " + clientName + "!");
        printLine();
        System.out.println("  1. View accounts");
        System.out.println("  2. Open new account");
        System.out.println("  3. Check balance");
        System.out.println("  4. Deposit");
        System.out.println("  5. Withdraw");
        System.out.println("  6. Transfer");
        System.out.println("  7. Transaction history");
        System.out.println("  0. Logout");
        printLine();
    }

    // ── Account display ───────────────────────────────────────────────────────

    public void showAccounts(List<Account> accounts) {
        if (accounts.isEmpty()) { print("  No accounts found."); return; }
        printLine();
        System.out.printf("  %-20s %-22s %10s%n", "Account No.", "Name", "Balance");
        printLine();
        for (Account a : accounts)
            System.out.printf("  %-20s %-22s %10.2f%n",
                    a.getNumber(), a.getName(), a.getBalance());
        printLine();
    }

    public void showBalance(Account account) {
        printLine();
        System.out.printf("  Account : %s%n", account.getNumber());
        System.out.printf("  Name    : %s%n", account.getName());
        System.out.printf("  Balance : PHP %.2f%n", account.getBalance());
        printLine();
    }

    // ── Transaction history ───────────────────────────────────────────────────

    public void showTransactions(List<Transaction> transactions) {
        if (transactions.isEmpty()) { print("  No transactions found."); return; }
        printLine();
        System.out.printf("  %-14s %-10s %-16s %-16s %9s%n",
                "Ref No.", "Type", "From", "To", "Amount");
        printLine();
        for (Transaction t : transactions)
            System.out.printf("  %-14s %-10s %-16s %-16s %9.2f%n",
                    t.getTransactionNumber(), t.getType(),
                    t.getSentFrom(), t.getSentTo(), t.getAmount());
        printLine();
    }

    // ── Input prompts ─────────────────────────────────────────────────────────

    public String prompt(String label) {
        System.out.print("  " + label + ": ");
        return scanner.nextLine().trim();
    }

    public String promptPassword(String label) {
        // In production use System.console().readPassword() to suppress echo
        System.out.print("  " + label + ": ");
        return scanner.nextLine().trim();
    }

    public String promptChoice() {
        System.out.print("  Choice: ");
        return scanner.nextLine().trim();
    }

    // ── Login feedback ────────────────────────────────────────────────────────

    public void showLoginFailed(int remaining) {
        if (remaining > 0)
            printError("Invalid credentials. " + remaining + " attempt(s) remaining.");
        else
            printError("Account locked — too many failed attempts. Contact support.");
    }

    public void showAccountLocked() {
        printError("Your account is locked. Please contact support.");
    }
}
