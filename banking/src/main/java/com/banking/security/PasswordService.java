package com.banking.security;

/**
 * OOP — Interface for password hashing strategies.
 * Swappable: BCrypt today, Argon2 tomorrow — service layer never changes.
 */
public interface PasswordService {
    String hash(String rawPassword);
    boolean verify(String rawPassword, String hashedPassword);
}
