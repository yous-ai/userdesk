package com.yousai.users;

import java.io.Console;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Scanner;

/**
 * Console user manager.
 *   java -jar user-manager.jar            -> embedded H2 database (file ./data/users)
 *   java -jar user-manager.jar --memory   -> in-memory array version
 *   DB_URL / DB_USER / DB_PASSWORD env vars -> any JDBC database (e.g. MySQL with -Pmysql)
 * Author: Youssouf SAOULI
 */
public class Main {

    public static void main(String[] args) throws Exception {
        if (args.length > 0 && args[0].equals("--memory")) {
            System.out.println("Storage: in-memory array");
            new Menu(new InMemoryUserDAO(), new Scanner(System.in), terminal()).run();
            return;
        }
        String url = env("DB_URL", "jdbc:h2:./data/users");
        try (Connection conn = DriverManager.getConnection(url, env("DB_USER", "sa"), env("DB_PASSWORD", ""))) {
            System.out.println("Storage: " + url);
            new Menu(new JdbcUserDAO(conn), new Scanner(System.in), terminal()).run();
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
