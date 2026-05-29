package com.banking.service;

import com.banking.dao.AccountDAO;
import com.banking.dao.TransactionDAO;
import com.banking.exception.AccountNotFoundException;
import com.banking.exception.InsufficientFundsException;
import com.banking.exception.UnauthorizedAccessException;
import com.banking.model.Account;
import com.banking.model.Transaction;
import com.banking.security.InputSanitizer;
import com.banking.util.SessionHolder;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

/**
 * MVC Service — Account business logic (Deposit, Check Balance, Withdraw, Transfer).
 *
 * OOP highlights:
 *   - Throws specific exceptions (InsufficientFundsException, UnauthorizedAccessException)
 *   - Private helpers enforce DRY (getAccountOrThrow, assertOwner, recordTransaction)
 *   - No console I/O — pure domain logic
 *
 * Security:
 *   - Account numbers sanitized via InputSanitizer
 *   - Ownership check on every write operation
 *   - Amount validated (must be > 0)
 */
public class AccountService {

    private final AccountDAO     accountDAO     = new AccountDAO();
    private final TransactionDAO transactionDAO = new TransactionDAO();

    // ── Account management ────────────────────────────────────────────────────

    public Account createAccount(String rawName) throws SQLException {
        String name = InputSanitizer.sanitize(rawName, 150);
        Account account = new Account();
        account.setClientId(SessionHolder.getClient().getId());
        account.setNumber(generateAccountNumber());
        account.setName(name);
        account.setBalance(BigDecimal.ZERO);
        return accountDAO.create(account, SessionHolder.getUser().getId());
    }

    public List<Account> getMyAccounts() throws SQLException {
        return accountDAO.findByClientId(SessionHolder.getClient().getId());
    }

    // ── Check Balance ─────────────────────────────────────────────────────────

    public Account checkBalance(String accountNumber) throws SQLException {
        Account account = getAccountOrThrow(accountNumber);
        assertOwner(account);
        return account; // controller displays the balance
    }

    // ── Deposit ───────────────────────────────────────────────────────────────

    public Account deposit(String accountNumber, BigDecimal amount) throws SQLException {
        validateAmount(amount);
        Account account = getAccountOrThrow(accountNumber);
        assertOwner(account);

        account.setBalance(account.getBalance().add(amount));
        accountDAO.updateBalance(account, SessionHolder.getUser().getId());
        recordTransaction(Transaction.Type.DEPOSIT, amount, "EXTERNAL", account.getNumber());
        return account;
    }

    // ── Withdraw ──────────────────────────────────────────────────────────────

    public Account withdraw(String accountNumber, BigDecimal amount) throws SQLException {
        validateAmount(amount);
        Account account = getAccountOrThrow(accountNumber);
        assertOwner(account);

        if (account.getBalance().compareTo(amount) < 0)
            throw new InsufficientFundsException(account.getBalance(), amount);

        account.setBalance(account.getBalance().subtract(amount));
        accountDAO.updateBalance(account, SessionHolder.getUser().getId());
        recordTransaction(Transaction.Type.WITHDRAW, amount, account.getNumber(), "EXTERNAL");
        return account;
    }

    // ── Transfer ──────────────────────────────────────────────────────────────

    public void transfer(String fromNumber, String toNumber, BigDecimal amount) throws SQLException {
        validateAmount(amount);
        Account from = getAccountOrThrow(fromNumber);
        Account to   = getAccountOrThrow(toNumber);
        assertOwner(from);

        if (from.getBalance().compareTo(amount) < 0)
            throw new InsufficientFundsException(from.getBalance(), amount);

        from.setBalance(from.getBalance().subtract(amount));
        to.setBalance(to.getBalance().add(amount));

        Long performedBy = SessionHolder.getUser().getId();
        accountDAO.updateBalance(from, performedBy);
        accountDAO.updateBalance(to, performedBy);
        recordTransaction(Transaction.Type.TRANSFER, amount, fromNumber, toNumber);
    }

    // ── Transaction history ───────────────────────────────────────────────────

    public List<Transaction> getTransactionHistory() throws SQLException {
        return transactionDAO.findByClientId(SessionHolder.getClient().getId());
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private Account getAccountOrThrow(String number) throws SQLException {
        String safe = InputSanitizer.sanitizeAccountNumber(number);
        return accountDAO.findByNumber(safe)
                .orElseThrow(() -> new AccountNotFoundException(number));
    }

    private void assertOwner(Account account) {
        if (!account.getClientId().equals(SessionHolder.getClient().getId()))
            throw new UnauthorizedAccessException();
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("Amount must be greater than zero.");
    }

    private void recordTransaction(Transaction.Type type, BigDecimal amount,
                                   String from, String to) throws SQLException {
        Transaction tx = new Transaction();
        tx.setClientId(SessionHolder.getClient().getId());
        tx.setTransactionNumber(generateTxNumber());
        tx.setType(type);
        tx.setAmount(amount);
        tx.setSentFrom(from);
        tx.setSentTo(to);
        transactionDAO.create(tx, SessionHolder.getUser().getId());
    }

    private String generateAccountNumber() {
        return "ACC-" + System.currentTimeMillis();
    }

    private String generateTxNumber() {
        return "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
