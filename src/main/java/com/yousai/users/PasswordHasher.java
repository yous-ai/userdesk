package com.yousai.users;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Turns a password into a hash that cannot simply be turned back.
 * Stored text: pbkdf2$iterations$salt$hash
 */
public final class PasswordHasher {
    private static final int ITERATIONS = 600_000; // slow on purpose: guessing millions of passwords takes too long
    private static final int SALT_BYTES = 16;
    private static final int HASH_BITS = 256;

    private PasswordHasher() { }

    public static String hash(String password) {
        byte[] salt = new byte[SALT_BYTES];
        new SecureRandom().nextBytes(salt); // a new salt each time: same password, different hash
        byte[] hash = pbkdf2(password, salt, ITERATIONS);
        Base64.Encoder text = Base64.getEncoder();
        return "pbkdf2$" + ITERATIONS + "$" + text.encodeToString(salt) + "$" + text.encodeToString(hash);
    }

    /** Hashes the typed password with the same salt, then compares the two results. */
    public static boolean verify(String password, String stored) {
        if (!isHash(stored)) return false;
        String[] parts = stored.split("\\$");
        byte[] salt = Base64.getDecoder().decode(parts[2]);
        byte[] expected = Base64.getDecoder().decode(parts[3]);
        byte[] actual = pbkdf2(password, salt, Integer.parseInt(parts[1]));
        return MessageDigest.isEqual(expected, actual);
    }

    /** True if the text has the exact shape written by hash(): 16-byte salt, 32-byte hash. */
    public static boolean isHash(String text) {
        return text != null && text.matches("pbkdf2\\$[1-9][0-9]{0,8}\\$[A-Za-z0-9+/]{22}==\\$[A-Za-z0-9+/]{43}=");
    }

    private static byte[] pbkdf2(String password, byte[] salt, int iterations) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iterations, HASH_BITS);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Cannot hash the password", e);
        }
    }
}
