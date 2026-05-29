package com.banking.security;

import org.mindrot.jbcrypt.BCrypt;

/**
 * OOP — Concrete BCrypt implementation of PasswordService.
 * Password hashing is isolated here; nothing else imports BCrypt directly.
 *
 * Security note:
 *   - BCrypt.gensalt() generates a cryptographically random salt per hash.
 *   - Work factor defaults to 10 rounds — slow enough to resist brute-force.
 *   - The salt is embedded in the hash string, so only one column is needed.
 */
public class BCryptPasswordService implements PasswordService {

    private static final int WORK_FACTOR = 10;

    @Override
    public String hash(String rawPassword) {
        if (rawPassword == null || rawPassword.isBlank())
            throw new IllegalArgumentException("Password must not be blank.");
        return BCrypt.hashpw(rawPassword, BCrypt.gensalt(WORK_FACTOR));
    }

    @Override
    public boolean verify(String rawPassword, String hashedPassword) {
        if (rawPassword == null || hashedPassword == null) return false;
        return BCrypt.checkpw(rawPassword, hashedPassword);
    }
}
