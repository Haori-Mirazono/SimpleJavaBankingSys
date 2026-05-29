package com.banking.service;

import com.banking.dao.ClientDAO;
import com.banking.dao.UserDAO;
import com.banking.model.Client;
import com.banking.model.User;
import com.banking.security.InputSanitizer;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Optional;

public class ClientService {

    private final UserDAO   userDAO   = new UserDAO();
    private final ClientDAO clientDAO = new ClientDAO();
    private final AuthService authService = new AuthService();

    /**
     * Registers a new user + client profile in one operation.
     */
    public Client register(String rawUsername, String rawPassword,
                           String firstName, String middleName, String lastName,
                           String suffix, String gender, LocalDate dateOfBirth) throws SQLException {

        // Validate required fields before writing to the database.
        String username = InputSanitizer.sanitizeUsername(rawUsername);
        if (rawPassword == null || rawPassword.isBlank())
            throw new IllegalArgumentException("Password is required.");
        if (firstName == null || firstName.isBlank())
            throw new IllegalArgumentException("First name is required.");
        if (lastName == null || lastName.isBlank())
            throw new IllegalArgumentException("Last name is required.");
        if (gender == null || gender.isBlank())
            throw new IllegalArgumentException("Gender is required.");
        if (dateOfBirth == null)
            throw new IllegalArgumentException("Date of birth is required.");

        Optional<User> existingUser = userDAO.findByUsername(username);
        if (existingUser.isPresent())
            throw new IllegalArgumentException("Username already exists. Please choose a different username.");

        // 1. Create user with hashed password
        User user = new User(username, authService.hashPassword(rawPassword));
        userDAO.create(user);

        // 2. Create linked client profile
        Client client = new Client();
        client.setUserId(user.getId());
        client.setFirstName(InputSanitizer.sanitize(firstName, 100));
        client.setMiddleName(middleName == null || middleName.isBlank()
                ? null : InputSanitizer.sanitize(middleName, 100));
        client.setLastName(InputSanitizer.sanitize(lastName, 100));
        client.setSuffix(suffix == null || suffix.isBlank()
                ? null : InputSanitizer.sanitize(suffix, 50));
        client.setGender(InputSanitizer.sanitize(gender, 20));
        client.setDateOfBirth(dateOfBirth);

        return clientDAO.create(client, user.getId());
    }
}
