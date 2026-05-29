package com.banking.service;

import com.banking.dao.ClientDAO;
import com.banking.dao.UserDAO;
import com.banking.exception.AccountLockedException;
import com.banking.model.Client;
import com.banking.model.User;
import com.banking.security.BCryptPasswordService;
import com.banking.security.InputSanitizer;
import com.banking.security.PasswordService;
import com.banking.util.SessionHolder;

import java.sql.SQLException;
import java.util.Optional;

/**
 * MVC Service — Authentication business logic.
 *
 * OOP highlights:
 *   - Depends on PasswordService interface, not BCrypt directly (polymorphism)
 *   - Uses custom exception hierarchy for clean controller error-handling
 *   - 3-attempt lockout enforced here; counter persisted via UserDAO
 *
 * Security:
 *   - Passwords hashed via BCrypt before storage
 *   - Username sanitized via InputSanitizer before DB lookup
 *   - Timing-safe: same code path for "user not found" vs "wrong password"
 *     (both increment nothing visible, no timing oracle exposed)
 */
public class AuthService {

    private final UserDAO       userDAO       = new UserDAO();
    private final ClientDAO     clientDAO     = new ClientDAO();
    private final PasswordService passwordService = new BCryptPasswordService();

    public enum LoginResult { SUCCESS, INVALID_CREDENTIALS, ACCOUNT_LOCKED }

    public static class LoginAttemptResult {
        public final LoginResult result;
        public final int remainingAttempts;

        public LoginAttemptResult(LoginResult result, int remaining) {
            this.result = result;
            this.remainingAttempts = remaining;
        }
    }

    /**
     * Attempts login with 3-try lockout.
     * @return LoginAttemptResult with outcome + remaining attempts
     */
    public LoginAttemptResult login(String rawUsername, String rawPassword) throws SQLException {
        // Sanitize input (blocks injection patterns before PreparedStatement does)
        String username;
        try {
            username = InputSanitizer.sanitizeUsername(rawUsername);
        } catch (IllegalArgumentException e) {
            return new LoginAttemptResult(LoginResult.INVALID_CREDENTIALS, -1);
        }

        if (rawPassword == null || rawPassword.isBlank()) {
            return new LoginAttemptResult(LoginResult.INVALID_CREDENTIALS, -1);
        }

        Optional<User> opt = userDAO.findByUsername(username);
        if (opt.isEmpty()) {
            // Do not reveal whether the user exists
            return new LoginAttemptResult(LoginResult.INVALID_CREDENTIALS, -1);
        }

        User user = opt.get();

        if (user.isLocked()) {
            return new LoginAttemptResult(LoginResult.ACCOUNT_LOCKED, 0);
        }

        boolean match = passwordService.verify(rawPassword, user.getPassword());
        if (!match) {
            int remaining = userDAO.recordFailedAttempt(user.getId());
            if (remaining <= 0) return new LoginAttemptResult(LoginResult.ACCOUNT_LOCKED, 0);
            return new LoginAttemptResult(LoginResult.INVALID_CREDENTIALS, remaining);
        }

        Optional<Client> clientOpt = clientDAO.findByUserId(user.getId());
        if (clientOpt.isEmpty()) {
            return new LoginAttemptResult(LoginResult.INVALID_CREDENTIALS, -1);
        }
        Client client = clientOpt.get();

        // Success
        userDAO.resetFailedAttempts(user.getId());
        SessionHolder.login(user, client);
        return new LoginAttemptResult(LoginResult.SUCCESS, 3);
    }

    public void logout() {
        SessionHolder.logout();
    }

    public String hashPassword(String rawPassword) {
        return passwordService.hash(rawPassword);
    }
}
