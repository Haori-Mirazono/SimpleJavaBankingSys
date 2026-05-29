package com.banking.util;

import com.banking.model.Client;
import com.banking.model.User;

/**
 * Holds the currently logged-in user/client for the duration of the session.
 * Simple static holder — suitable for a single-user CLI app.
 */
public class SessionHolder {
    private static User   currentUser;
    private static Client currentClient;

    private SessionHolder() {}

    public static void login(User user, Client client) {
        currentUser   = user;
        currentClient = client;
    }

    public static void logout() {
        currentUser   = null;
        currentClient = null;
    }

    public static User getUser()     { return currentUser; }
    public static Client getClient() { return currentClient; }
    public static boolean isLoggedIn() { return currentUser != null; }
}
