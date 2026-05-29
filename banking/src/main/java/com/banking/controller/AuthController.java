package com.banking.controller;

import com.banking.model.Client;
import com.banking.service.AuthService;
import com.banking.service.ClientService;
import com.banking.view.ConsoleView;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * MVC — Controller layer for authentication.
 * Reads from View, calls Service, sends results back to View.
 */
public class AuthController {

    private final ConsoleView   view          = new ConsoleView();
    private final AuthService   authService   = new AuthService();
    private final ClientService clientService = new ClientService();

    /**
     * Handles login with 3-attempt lockout.
     * @return true if login succeeded
     */
    public boolean handleLogin() {
        view.printLine();
        view.print("  ── LOGIN ──");
        String username = view.prompt("Username");
        String password = view.promptPassword("Password");

        try {
            AuthService.LoginAttemptResult result = authService.login(username, password);

            switch (result.result) {
                case SUCCESS -> {
                    view.printSuccess("Login successful!");
                    return true;
                }
                case INVALID_CREDENTIALS -> {
                    view.showLoginFailed(result.remainingAttempts);
                    return false;
                }
                case ACCOUNT_LOCKED -> {
                    view.showAccountLocked();
                    return false;
                }
            }
        } catch (SQLException e) {
            view.printError("Database error: " + e.getMessage());
        }
        return false;
    }

    /**
     * Handles new client registration.
     */
    public void handleRegister() {
        view.printLine();
        view.print("  ── REGISTER ──");
        try {
            String username    = view.prompt("Username");
            String password    = view.promptPassword("Password");
            String firstName   = view.prompt("First name");
            String middleName  = view.prompt("Middle name (leave blank if none)");
            String lastName    = view.prompt("Last name");
            String suffix      = view.prompt("Suffix (leave blank if none)");
            String gender      = view.prompt("Gender");
            String dobStr      = view.prompt("Date of birth (YYYY-MM-DD)");

            LocalDate dob;
            try {
                dob = LocalDate.parse(dobStr);
            } catch (DateTimeParseException e) {
                view.printError("Date of birth must be in YYYY-MM-DD format.");
                return;
            }

            Client client = clientService.register(
                    username, password,
                    firstName, middleName.isBlank() ? null : middleName,
                    lastName, suffix.isBlank() ? null : suffix,
                    gender, dob);

            view.printSuccess("Registration successful! Welcome, " + client.getFullName() + ". Please log in.");
        } catch (Exception e) {
            view.printError("Registration failed: " + e.getMessage());
        }
    }

    public void handleLogout() {
        authService.logout();
        view.printSuccess("Logged out.");
    }
}
