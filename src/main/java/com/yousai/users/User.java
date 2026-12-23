package com.yousai.users;

/** Immutable user record. It only ever holds the password's hash, never the password. */
public record User(String username, String passwordHash) {
    /** Compact constructor: a record validates its own data. */
    public User {
        if (username == null || username.isBlank()) throw new IllegalArgumentException("username is required");
        if (!PasswordHasher.isHash(passwordHash)) throw new IllegalArgumentException("a password hash is required");
    }

    /** Builds a user from a typed password: the password is hashed here and then forgotten. */
    public static User create(String username, String password) {
        if (password == null || password.isEmpty()) throw new IllegalArgumentException("password is required");
        return new User(username, PasswordHasher.hash(password));
    }

    public boolean passwordMatches(String password) {
        return PasswordHasher.verify(password, passwordHash);
    }

    /** Printing a user never prints the hash either. */
    @Override
    public String toString() {
        return "User[" + username + "]";
    }
}
