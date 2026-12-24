package com.yousai.users;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class PasswordHasherTest {
    @Test
    void onlyTheRightPasswordMatches() {
        String stored = PasswordHasher.hash("secret");
        assertFalse(stored.contains("secret"));
        assertTrue(PasswordHasher.verify("secret", stored));
        assertFalse(PasswordHasher.verify("Secret", stored));
    }

    @Test
    void samePasswordGivesDifferentHashes() {
        assertNotEquals(PasswordHasher.hash("secret"), PasswordHasher.hash("secret"));
    }

    /** Expected value computed separately with Python's hashlib.pbkdf2_hmac. */
    @Test
    void matchesAnotherPbkdf2Implementation() {
        String salt = Base64.getEncoder().encodeToString("0123456789abcdef".getBytes());
        assertTrue(PasswordHasher.verify("secret", "pbkdf2$1000$" + salt + "$tiKWHy4FAGCWE8gn6GtKhaxD2OeeAUUWXFT/p1aaNl8="));
    }

    @Test
    void plainTextIsNotAHash() {
        assertFalse(PasswordHasher.isHash("secret"));
        assertFalse(PasswordHasher.isHash("pbkdf2$1$a$b"));
        assertFalse(PasswordHasher.verify("secret", "secret"));
        assertThrows(IllegalArgumentException.class, () -> new User("ana", "secret", LocalDate.now()));
    }
}
