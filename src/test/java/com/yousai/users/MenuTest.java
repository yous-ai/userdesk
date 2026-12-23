package com.yousai.users;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

/** Types into the menu like a user and reads what it prints. */
class MenuTest {
    @Test
    void addThenShowNeverPrintsThePassword() {
        UserDAO dao = new InMemoryUserDAO();
        String screen = play(dao, "1\nana\nsecret\n3\nana\n5\n");
        assertTrue(screen.contains("User added successfully."));
        assertTrue(screen.contains("User found: ana"));
        assertFalse(screen.contains("secret"));
        assertFalse(screen.contains(dao.findUser("ana").orElseThrow().passwordHash()));
    }

    @Test
    void fullStorageHasItsOwnMessage() {
        String screen = play(new FullDAO(), "1\nana\nsecret\n5\n");
        assertTrue(screen.contains("Storage is full"));
        assertFalse(screen.contains("already exists"));
    }

    private static String play(UserDAO dao, String typed) {
        PrintStream realScreen = System.out;
        ByteArrayOutputStream screen = new ByteArrayOutputStream();
        System.setOut(new PrintStream(screen));
        try {
            new Menu(dao, new Scanner(typed), null).run();
        } finally {
            System.setOut(realScreen);
        }
        return screen.toString();
    }

    /** A storage that is always full. */
    private static class FullDAO implements UserDAO {
        public AddResult addUser(String username, String password) { return AddResult.FULL; }
        public boolean deleteUser(String username) { return false; }
        public Optional<User> findUser(String username) { return Optional.empty(); }
        public List<User> findAll() { return List.of(); }
    }
}
