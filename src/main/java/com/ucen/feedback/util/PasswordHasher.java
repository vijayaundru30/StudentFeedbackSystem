package com.ucen.feedback.util;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Password hashing with PBKDF2-HMAC-SHA256 (built into the JDK, no extra library).
 * Stored format:  iterations:salt(base64):hash(base64)
 *
 * Passwords are never stored or compared in plain text.
 *
 * Command line (creates / resets an admin):
 *   java -cp target/classes com.ucen.feedback.util.PasswordHasher admin MyStrongPass@1
 * It prints an INSERT statement to run in MySQL.
 */
public class PasswordHasher {

    private static final int ITERATIONS = 120_000;
    private static final int SALT_BYTES = 16;
    private static final int KEY_BITS = 256;

    private PasswordHasher() { }

    public static String hash(String password) {
        byte[] salt = new byte[SALT_BYTES];
        new SecureRandom().nextBytes(salt);
        byte[] key = derive(password.toCharArray(), salt, ITERATIONS);
        return ITERATIONS + ":" + Base64.getEncoder().encodeToString(salt)
                + ":" + Base64.getEncoder().encodeToString(key);
    }

    public static boolean verify(String password, String stored) {
        try {
            String[] parts = stored.split(":");
            if (parts.length != 3) {
                return false;
            }
            int iterations = Integer.parseInt(parts[0]);
            byte[] salt = Base64.getDecoder().decode(parts[1]);
            byte[] expected = Base64.getDecoder().decode(parts[2]);
            byte[] actual = derive(password.toCharArray(), salt, iterations);
            return MessageDigest.isEqual(expected, actual); // constant-time comparison
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static byte[] derive(char[] password, byte[] salt, int iterations) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password, salt, iterations, KEY_BITS);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Password hashing is not available", e);
        }
    }

    /** Helper to create the admin row: prints the SQL to run in MySQL. */
    public static void main(String[] args) {
        if (args.length != 2) {
            System.out.println("Usage: PasswordHasher <username> <password>");
            return;
        }
        String username = args[0];
        String password = args[1];
        if (!username.matches("[A-Za-z0-9_.-]{3,30}")) {
            System.out.println("Username must be 3-30 letters, digits, '_', '.' or '-'.");
            return;
        }
        if (password.length() < 8) {
            System.out.println("Password must be at least 8 characters.");
            return;
        }
        System.out.println("Run this in MySQL Workbench:\n");
        System.out.println("INSERT INTO feedback_db.admins (username, password_hash) VALUES ('"
                + username + "', '" + hash(password) + "')\n"
                + "ON DUPLICATE KEY UPDATE password_hash = VALUES(password_hash);");
    }
}
