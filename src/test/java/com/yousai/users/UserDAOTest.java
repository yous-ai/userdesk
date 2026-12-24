package com.yousai.users;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.sql.*;
import java.time.LocalDate;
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
    void partOfTheNameIsEnough(Supplier<UserDAO> s) {
        UserDAO dao = s.get();
        dao.addUser("linus", "1"); dao.addUser("Ada", "2"); dao.addUser("ibrada", "3");
        assertEquals(List.of("Ada", "ibrada"), dao.search("ad").stream().map(UserInfo::username).toList());
        assertEquals(LocalDate.now(), dao.search("LIN").getFirst().createdOn());
        assertTrue(dao.search("zz").isEmpty());
    }

    @ParameterizedTest @MethodSource("daos")
    void percentIsAnOrdinaryCharacter(Supplier<UserDAO> s) {
        UserDAO dao = s.get();
        dao.addUser("ada", "1");
        assertTrue(dao.search("%").isEmpty());
        assertTrue(dao.search("a_a").isEmpty());
    }

    @ParameterizedTest @MethodSource("daos")
    void duplicateRejected(Supplier<UserDAO> s) {
        UserDAO dao = s.get();
        assertEquals(AddResult.ADDED, dao.addUser("alice", "a"));
        assertEquals(AddResult.DUPLICATE, dao.addUser("alice", "b"));
        assertEquals(List.of("alice"), dao.listUsernames());
    }

    @ParameterizedTest @MethodSource("daos")
    void deleteKeepsOthers(Supplier<UserDAO> s) {
        UserDAO dao = s.get();
        dao.addUser("c", "3"); dao.addUser("b", "2"); dao.addUser("a", "1");
        assertTrue(dao.deleteUser("b"));
        assertFalse(dao.deleteUser("b"));
        assertEquals(List.of("a", "c"), dao.listUsernames());
    }

    @ParameterizedTest @MethodSource("daos")
    void sqlInjectionIsHarmless(Supplier<UserDAO> s) {
        UserDAO dao = s.get();
        dao.addUser("bob", "x");
        assertFalse(dao.deleteUser("' OR '1'='1"));
        assertTrue(dao.search("' OR '1'='1").isEmpty());
        assertEquals(List.of("bob"), dao.listUsernames());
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
        assertTrue(PasswordHasher.verify("secret", storedPassword("alice")));
    }

    @Test
    void oldTableIsUpgradedOnce() throws Exception {
        conn = newDatabase();
        try (Statement st = conn.createStatement()) {
            st.execute("CREATE TABLE users (username VARCHAR(50) PRIMARY KEY, password VARCHAR(100) NOT NULL)");
            st.execute("INSERT INTO users VALUES ('ada', 'lovelace1815'), ('grace', 'cobol59')");
        }
        UserDAO dao = new JdbcUserDAO(conn);
        assertTrue(PasswordHasher.verify("lovelace1815", storedPassword("ada")));
        assertTrue(PasswordHasher.verify("cobol59", storedPassword("grace")));
        assertNull(dao.search("ada").getFirst().createdOn()); // nobody knows when an old user was added

        String afterFirstStart = storedPassword("ada");
        new JdbcUserDAO(conn); // second start: nothing must change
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
