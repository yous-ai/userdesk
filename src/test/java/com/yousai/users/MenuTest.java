package com.yousai.users;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

/** Types into the menu like a user and reads what it prints. */
class MenuTest {
    @Test
    void addThenSearchNeverPrintsThePassword() {
        String screen = play(new InMemoryUserDAO(), "en", "1\nana\nsecret\n3\nAN\n5\n");
        assertTrue(screen.contains("User added."));
        assertTrue(screen.contains(" - ana, added on "));
        assertFalse(screen.contains("secret"));
        assertFalse(screen.contains("pbkdf2"));
    }

    @Test
    void frenchMenu() {
        String screen = play(new InMemoryUserDAO(), "fr", "4\n3\nzz\n5\n");
        assertTrue(screen.contains("1) Ajouter un utilisateur"));
        assertTrue(screen.contains("Aucun utilisateur pour l'instant."));
        assertTrue(screen.contains("Aucun nom ne contient « zz »."));
        assertTrue(screen.contains("Au revoir !"));
    }

    @Test
    void bothLanguagesHaveTheSameTexts() {
        assertEquals(texts("en").keySet(), texts("fr").keySet());
    }

    @Test
    void wrongInputsGetAClearMessage() {
        String screen = play(new InMemoryUserDAO(), "en", "9\n3\n\n1\n" + "x".repeat(51) + "\npw\n1\n\npw\n5\n");
        assertTrue(screen.contains("Type a number from 1 to 5"));
        assertTrue(screen.contains("Type at least one letter"));
        assertTrue(screen.contains("50 characters at most"));
        assertTrue(screen.contains("Username and password are required"));
    }

    @Test
    void fullStorageHasItsOwnMessage() {
        String screen = play(new FullDAO(), "en", "1\nana\nsecret\n5\n");
        assertTrue(screen.contains("Storage is full"));
        assertFalse(screen.contains("already exists"));
    }

    private static ResourceBundle texts(String language) {
        return ResourceBundle.getBundle("messages", Locale.of(language));
    }

    private static String play(UserDAO dao, String language, String typed) {
        PrintStream realScreen = System.out;
        ByteArrayOutputStream screen = new ByteArrayOutputStream();
        System.setOut(new PrintStream(screen, true, StandardCharsets.UTF_8));
        try {
            new Menu(dao, texts(language), new Scanner(typed), null).run();
        } finally {
            System.setOut(realScreen);
        }
        return screen.toString(StandardCharsets.UTF_8);
    }

    /** A storage that is always full. */
    private static class FullDAO implements UserDAO {
        public AddResult addUser(String username, String password) { return AddResult.FULL; }
        public boolean deleteUser(String username) { return false; }
        public List<UserInfo> search(String text) { return List.of(); }
        public List<String> listUsernames() { return List.of(); }
    }
}
