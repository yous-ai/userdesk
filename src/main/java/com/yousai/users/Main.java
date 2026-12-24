package com.yousai.users;

import java.io.Console;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.Scanner;

/**
 * Console user manager.
 *   java -jar user-manager.jar             -> embedded H2 database (file ./data/users)
 *   java -jar user-manager.jar --memory    -> in-memory array version
 *   java -jar user-manager.jar --lang fr   -> French menu (English by default)
 *   DB_URL / DB_USER / DB_PASSWORD env vars -> any JDBC database (e.g. MySQL with -Pmysql)
 * Author: Youssouf SAOULI
 */
public class Main {

    public static void main(String[] args) throws Exception {
        List<String> options = List.of(args);
        int lang = options.indexOf("--lang");
        String language = lang == -1 ? "en" : lang + 1 < args.length ? args[lang + 1] : "";
        if (!language.equals("en") && !language.equals("fr")) {
            System.out.println("Choose a language: --lang en or --lang fr");
            return;
        }
        ResourceBundle texts = ResourceBundle.getBundle("messages", Locale.of(language));
        Scanner keyboard = new Scanner(System.in);

        if (options.contains("--memory")) {
            System.out.println(texts.getString("storage.memory"));
            new Menu(new InMemoryUserDAO(), texts, keyboard, terminal()).run();
            return;
        }
        String url = env("DB_URL", "jdbc:h2:./data/users");
        try (Connection conn = DriverManager.getConnection(url, env("DB_USER", "sa"), env("DB_PASSWORD", ""))) {
            System.out.println(texts.getString("storage.database"));
            new Menu(new JdbcUserDAO(conn), texts, keyboard, terminal()).run();
        }
    }

    /** The real terminal, or null when the input comes from a file or another program. */
    private static Console terminal() {
        Console c = System.console();
        return c != null && c.isTerminal() ? c : null;
    }

    private static String env(String key, String def) {
        String v = System.getenv(key);
        return v == null || v.isBlank() ? def : v;
    }
}
