package com.yousai.users;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.sql.*;
import java.util.List;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;

/** Same contract tests run against both implementations. */
class UserDAOTest {
    private static Connection conn;

    static List<Supplier<UserDAO>> daos() {
        return List.of(InMemoryUserDAO::new, () -> {
            try {
                conn = newDatabase();
                return new JdbcUserDAO(conn);
            } catch (Exception e) { throw new RuntimeException(e); }
        });
    }

    @AfterEach
    void close() throws Exception { if (conn != null) conn.close(); conn = null; }

    @ParameterizedTest @MethodSource("daos")
    void addAndFind(Supplier<UserDAO> s) {
        UserDAO dao = s.get();
        assertEquals(AddResult.ADDED, dao.addUser("alice", "pw1"));
        User alice = dao.findUser("alice").orElseThrow();
        assertTrue(alice.passwordMatches("pw1"));
        assertFalse(alice.passwordMatches("pw2"));
    }

    @ParameterizedTest @MethodSource("daos")
    void duplicateRejected(Supplier<UserDAO> s) {
        UserDAO dao = s.get();
        dao.addUser("alice", "a");
        assertEquals(AddResult.DUPLICATE, dao.addUser("alice", "b"));
        assertEquals(1, dao.findAll().size());
    }

    @ParameterizedTest @MethodSource("daos")
    void deleteKeepsOthers(Supplier<UserDAO> s) {
        UserDAO dao = s.get();
        dao.addUser("a", "1"); dao.addUser("b", "2"); dao.addUser("c", "3");
        assertTrue(dao.deleteUser("b"));
        assertFalse(dao.deleteUser("b"));
        assertEquals(List.of("a", "c"), dao.findAll().stream().map(User::username).toList());
    }

    @ParameterizedTest @MethodSource("daos")
    void missingUser(Supplier<UserDAO> s) {
        assertTrue(s.get().findUser("nobody").isEmpty());
    }

    @ParameterizedTest @MethodSource("daos")
    void sqlInjectionIsHarmless(Supplier<UserDAO> s) {
        UserDAO dao = s.get();
        dao.addUser("bob", "x");
        assertFalse(dao.deleteUser("' OR '1'='1"));
        assertEquals(1, dao.findAll().size());
    }

    @Test
    void fullArrayIsNotADuplicate() {
        UserDAO dao = new InMemoryUserDAO(2);
        dao.addUser("a", "1"); dao.addUser("b", "2");
        assertEquals(AddResult.FULL, dao.addUser("c", "3"));
        assertEquals(AddResult.DUPLICATE, dao.addUser("a", "1"));
        dao.deleteUser("a");
        assertEquals(AddResult.ADDED, dao.addUser("c", "3"));
    }

    @Test
    void databaseNeverHoldsThePassword() throws Exception {
        conn = newDatabase();
        new JdbcUserDAO(conn).addUser("alice", "secret");
        assertTrue(PasswordHasher.isHash(storedPassword("alice")));
    }

    @Test
    void oldPlainPasswordsAreHashedOnce() throws Exception {
        conn = newDatabase();
        try (Statement st = conn.createStatement()) {
            st.execute("CREATE TABLE users (username VARCHAR(50) PRIMARY KEY, password VARCHAR(100) NOT NULL)");
            st.execute("INSERT INTO users VALUES ('ada', 'lovelace1815'), ('grace', 'cobol59')");
        }
        UserDAO dao = new JdbcUserDAO(conn);
        assertTrue(dao.findUser("ada").orElseThrow().passwordMatches("lovelace1815"));
        assertTrue(dao.findUser("grace").orElseThrow().passwordMatches("cobol59"));

        String afterFirstStart = storedPassword("ada");
        new JdbcUserDAO(conn); // second start: already hashed, nothing must change
        assertEquals(afterFirstStart, storedPassword("ada"));
    }

    private static Connection newDatabase() throws SQLException {
        return DriverManager.getConnection("jdbc:h2:mem:test" + System.nanoTime());
    }

    private static String storedPassword(String username) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT password FROM users WHERE username = ?")) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getString(1);
            }
        }
    }
}
