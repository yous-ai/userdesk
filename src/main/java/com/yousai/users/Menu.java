package com.yousai.users;

import java.io.Console;
import java.util.List;
import java.util.ResourceBundle;
import java.util.Scanner;

/** Text menu, independent of the storage (any UserDAO) and of the language (any messages file). */
public class Menu {
    private final UserDAO dao;
    private final ResourceBundle texts;
    private final Scanner in;
    private final Console console; // null when the input is not a real terminal (tests, files)

    public Menu(UserDAO dao, ResourceBundle texts, Scanner in, Console console) {
        this.dao = dao;
        this.texts = texts;
        this.in = in;
        this.console = console;
    }

    public void run() {
        while (true) {
            System.out.println();
            say("menu");
            System.out.print(texts.getString("ask.choice") + " ");
            if (!in.hasNextLine()) return;
            switch (in.nextLine().trim()) {
                case "1" -> add();
                case "2" -> say(dao.deleteUser(ask("ask.delete")) ? "deleted" : "delete.none");
                case "3" -> search();
                case "4" -> list();
                case "5" -> { say("bye"); return; }
                default -> say("invalid");
            }
        }
    }

    private void add() {
        String username = ask("ask.username");
        String password = askPassword();
        if (username.isEmpty() || password.isEmpty()) say("add.required");
        else if (username.length() > User.MAX_USERNAME) say("add.long", User.MAX_USERNAME);
        else say(switch (dao.addUser(username, password)) {
            case ADDED -> "add.done";
            case DUPLICATE -> "add.duplicate";
            case FULL -> "add.full";
        });
    }

    private void search() {
        String text = ask("ask.search");
        if (text.isEmpty()) { say("search.empty"); return; }
        List<UserInfo> found = dao.search(text);
        if (found.isEmpty()) say("search.none", text);
        for (UserInfo u : found) {
            if (u.createdOn() == null) say("search.line.nodate", u.username());
            else say("search.line", u.username(), u.createdOn());
        }
    }

    private void list() {
        List<String> names = dao.listUsernames();
        if (names.isEmpty()) say("list.none");
        for (String name : names) System.out.println(" - " + name);
    }

    /** Prints a text of the messages file; each %s in it is replaced by a value. */
    private void say(String key, Object... values) {
        System.out.println(String.format(texts.getString(key), values));
    }

    private String ask(String key) {
        System.out.print(texts.getString(key) + " ");
        return in.hasNextLine() ? in.nextLine().trim() : "";
    }

    /** In a real terminal, the letters are not shown while typing. */
    private String askPassword() {
        if (console == null) return ask("ask.password");
        char[] typed = console.readPassword("%s ", texts.getString("ask.password"));
        return typed == null ? "" : new String(typed).trim();
    }
}
