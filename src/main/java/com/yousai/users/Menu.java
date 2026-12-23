package com.yousai.users;

import java.io.Console;
import java.util.List;
import java.util.Scanner;

/** Text menu, independent of the storage (works with any UserDAO). */
public class Menu {
    private final UserDAO dao;
    private final Scanner in;
    private final Console console; // null when the input is not a real terminal (tests, files)

    public Menu(UserDAO dao, Scanner in, Console console) {
        this.dao = dao;
        this.in = in;
        this.console = console;
    }

    public void run() {
        while (true) {
            System.out.println("\n=== User Management Menu ===");
            System.out.println("1) Add user\n2) Delete user\n3) Show user\n4) Show all users\n5) Exit");
            System.out.print("Choose an option [1-5]: ");
            if (!in.hasNextLine()) return;
            switch (in.nextLine().trim()) {
                case "1" -> {
                    String u = ask("Username: ");
                    String p = askPassword();
                    if (u.isEmpty() || p.isEmpty()) System.out.println("Username and password are required.");
                    else System.out.println(switch (dao.addUser(u, p)) {
                        case ADDED -> "User added successfully.";
                        case DUPLICATE -> "User already exists.";
                        case FULL -> "Storage is full: delete a user first.";
                    });
                }
                case "2" -> System.out.println(dao.deleteUser(ask("Username to delete: "))
                        ? "User removed successfully." : "No user found with that username.");
                case "3" -> dao.findUser(ask("Username to display: ")).ifPresentOrElse(
                        x -> System.out.println("User found: " + x.username() + " (password: hidden, only its hash is stored)"),
                        () -> System.out.println("No user found with that username."));
                case "4" -> {
                    List<User> all = dao.findAll();
                    if (all.isEmpty()) System.out.println("No users available.");
                    all.forEach(x -> System.out.println(" - " + x.username()));
                }
                case "5" -> { System.out.println("Bye!"); return; }
                default -> System.out.println("Invalid choice. Please enter a number between 1 and 5.");
            }
        }
    }

    private String ask(String label) {
        System.out.print(label);
        return in.hasNextLine() ? in.nextLine().trim() : "";
    }

    /** In a real terminal, the letters are not shown while typing. */
    private String askPassword() {
        if (console == null) return ask("Password: ");
        char[] typed = console.readPassword("Password: ");
        return typed == null ? "" : new String(typed).trim();
    }
}
