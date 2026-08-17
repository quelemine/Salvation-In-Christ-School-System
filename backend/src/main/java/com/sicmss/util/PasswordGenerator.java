package com.sicmss.util;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Utility class for generating secure random passwords.
 */
public class PasswordGenerator {

    private static final String LOWERCASE = "abcdefghijklmnopqrstuvwxyz";
    private static final String UPPERCASE = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String DIGITS = "0123456789";
    private static final String SPECIAL_CHARS = "!@#$%^&*";
    private static final String ALL_CHARS = LOWERCASE + UPPERCASE + DIGITS + SPECIAL_CHARS;

    private static final int DEFAULT_LENGTH = 12;
    private static final SecureRandom random = new SecureRandom();

    /**
     * Generate a secure random password with default length (12 characters).
     * The password will contain at least one lowercase, one uppercase, one digit, and one special character.
     *
     * @return generated password
     */
    public static String generatePassword() {
        return generatePassword(DEFAULT_LENGTH);
    }

    /**
     * Generate a secure random password with specified length.
     * The password will contain at least one lowercase, one uppercase, one digit, and one special character.
     *
     * @param length desired password length (minimum 8)
     * @return generated password
     */
    public static String generatePassword(int length) {
        if (length < 8) {
            throw new IllegalArgumentException("Password length must be at least 8 characters");
        }

        List<Character> passwordChars = new ArrayList<>();

        // Ensure at least one character from each category
        passwordChars.add(LOWERCASE.charAt(random.nextInt(LOWERCASE.length())));
        passwordChars.add(UPPERCASE.charAt(random.nextInt(UPPERCASE.length())));
        passwordChars.add(DIGITS.charAt(random.nextInt(DIGITS.length())));
        passwordChars.add(SPECIAL_CHARS.charAt(random.nextInt(SPECIAL_CHARS.length())));

        // Fill the rest with random characters from all categories
        for (int i = 4; i < length; i++) {
            passwordChars.add(ALL_CHARS.charAt(random.nextInt(ALL_CHARS.length())));
        }

        // Shuffle to avoid predictable pattern
        Collections.shuffle(passwordChars, random);

        // Convert to string
        StringBuilder password = new StringBuilder();
        for (char c : passwordChars) {
            password.append(c);
        }

        return password.toString();
    }

    /**
     * Generate a SICMSS-branded default password.
     * Format: SICMSS@ followed by 5 random alphanumeric characters.
     *
     * @return generated password
     */
    public static String generateSICMSSPassword() {
        String alphanumeric = LOWERCASE + UPPERCASE + DIGITS;
        StringBuilder randomPart = new StringBuilder();
        for (int i = 0; i < 5; i++) {
            randomPart.append(alphanumeric.charAt(random.nextInt(alphanumeric.length())));
        }
        return "SICMSS@" + randomPart.toString();
    }
}
