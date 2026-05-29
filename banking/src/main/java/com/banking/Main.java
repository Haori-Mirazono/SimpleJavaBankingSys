package com.banking;

import com.banking.controller.AccountController;
import com.banking.controller.AuthController;
import com.banking.util.SessionHolder;
import com.banking.view.ConsoleView;

/**
 * Entry point — drives the MVC loop.
 *
 *   Main → Controller → Service → DAO → DB
 *                    ↓
 *                  View (console)
 */
public class Main {

    private static final ConsoleView       view              = new ConsoleView();
    private static final AuthController    authController    = new AuthController();
    private static final AccountController accountController = new AccountController();

    public static void main(String[] args) {
        view.printBanner();
        runMainLoop();
    }

    private static void runMainLoop() {
        boolean running = true;
        while (running) {
            view.showMainMenu();
            switch (view.promptChoice()) {
                case "1" -> { if (authController.handleLogin()) runDashboard(); }
                case "2" -> authController.handleRegister();
                case "0" -> { view.print("  Goodbye!"); running = false; }
                default  -> view.printError("Invalid option.");
            }
        }
    }

    private static void runDashboard() {
        boolean active = true;
        while (active && SessionHolder.isLoggedIn()) {
            view.showDashboard(SessionHolder.getClient().getFullName());
            switch (view.promptChoice()) {
                case "1" -> accountController.handleViewAccounts();
                case "2" -> accountController.handleOpenAccount();
                case "3" -> accountController.handleCheckBalance();
                case "4" -> accountController.handleDeposit();
                case "5" -> accountController.handleWithdraw();
                case "6" -> accountController.handleTransfer();
                case "7" -> accountController.handleTransactionHistory();
                case "0" -> { authController.handleLogout(); active = false; }
                default  -> view.printError("Invalid option.");
            }
        }
    }
}
