package com.banking.security;

/**
 * SQL Injection Protection.
 *
 * The PRIMARY defence is always using PreparedStatements (parameterized queries)
 * throughout all DAO classes — user input is NEVER concatenated into SQL strings.
 *
 * This class provides a secondary validation layer:
 *   - Rejects strings that contain known SQL injection patterns.
 *   - Strips leading/trailing whitespace.
 *   - Enforces maximum field lengths.
 *
 * Usage:
 *   String safeName = InputSanitizer.sanitize(rawInput, 50);
 */
public class InputSanitizer {

    // Common SQL injection patterns to reject outright
    private static final String[] BLOCKED_PATTERNS = {
        "--", ";", "/*", "*/", "xp_", "exec(", "execute(",
        "insert ", "update ", "delete ", "drop ", "truncate ",
        "union ", "select ", "or 1=1", "' or '", "\" or \""
    };

    private InputSanitizer() {}

    /**
     * Trims whitespace, checks max length, and rejects SQL injection patterns.
     *
     * @param input    raw user input
     * @param maxLen   maximum allowed character length
     * @return trimmed, validated input
     * @throws IllegalArgumentException if input is null, too long, or suspicious
     */
    public static String sanitize(String input, int maxLen) {
        if (input == null) throw new IllegalArgumentException("Input must not be null.");

        String trimmed = input.trim();

        if (trimmed.isEmpty()) throw new IllegalArgumentException("Input must not be blank.");

        if (trimmed.length() > maxLen)
            throw new IllegalArgumentException(
                "Input exceeds maximum length of " + maxLen + " characters.");

        String lower = trimmed.toLowerCase();
        for (String pattern : BLOCKED_PATTERNS) {
            if (lower.contains(pattern))
                throw new IllegalArgumentException(
                    "Invalid input: potentially unsafe characters detected.");
        }

        return trimmed;
    }

    /**
     * Validates that a string is a safe numeric account/transaction number
     * (alphanumeric + hyphens only).
     */
    public static String sanitizeAccountNumber(String input) {
        if (input == null || !input.matches("[A-Za-z0-9\\-]+"))
            throw new IllegalArgumentException("Invalid account number format.");
        return input.trim();
    }

    /**
     * Validates a username: alphanumeric + underscore, 3–50 chars.
     */
    public static String sanitizeUsername(String input) {
        String trimmed = sanitize(input, 50);
        if (!trimmed.matches("[A-Za-z0-9_]{3,50}"))
            throw new IllegalArgumentException(
                "Username must be 3–50 characters, letters/numbers/underscores only.");
        return trimmed;
    }
}
