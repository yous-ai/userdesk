package com.yousai.users;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Version 2 of the TP: JDBC with PreparedStatement (SQL-injection safe). Works with H2 or MySQL. */
public class JdbcUserDAO implements UserDAO {
    private final Connection conn;

    public JdbcUserDAO(Connection conn) throws SQLException {
        this.conn = conn;
        try (Statement st = conn.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS users (username VARCHAR(50) PRIMARY KEY, password VARCHAR(100) NOT NULL)");
        }
        hashOldPasswords();
    }

    /** Databases made by the first version hold plain passwords: replace each one with its hash. */
    private void hashOldPasswords() throws SQLException {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT username, password FROM users");
             PreparedStatement ps = conn.prepareStatement("UPDATE users SET password = ? WHERE username = ?")) {
            while (rs.next()) {
                if (PasswordHasher.isHash(rs.getString(2))) continue;
                ps.setString(1, PasswordHasher.hash(rs.getString(2)));
                ps.setString(2, rs.getString(1));
                ps.executeUpdate();
            }
        }
    }

    @Override
    public AddResult addUser(String username, String password) {
        if (findUser(username).isPresent()) return AddResult.DUPLICATE;
        User user = User.create(username, password);
        try (PreparedStatement ps = conn.prepareStatement("INSERT INTO users (username, password) VALUES (?, ?)")) {
            ps.setString(1, user.username());
            ps.setString(2, user.passwordHash());
            ps.executeUpdate();
            return AddResult.ADDED;
        } catch (SQLException e) {
            throw new IllegalStateException("Error adding user: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean deleteUser(String username) {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM users WHERE username = ?")) {
            ps.setString(1, username);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Error deleting user: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<User> findUser(String username) {
        try (PreparedStatement ps = conn.prepareStatement("SELECT username, password FROM users WHERE username = ?")) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(new User(rs.getString(1), rs.getString(2))) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error reading user: " + e.getMessage(), e);
        }
    }

    @Override
    public List<User> findAll() {
        List<User> list = new ArrayList<>();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT username, password FROM users ORDER BY username")) {
            while (rs.next()) list.add(new User(rs.getString(1), rs.getString(2)));
        } catch (SQLException e) {
            throw new IllegalStateException("Error listing users: " + e.getMessage(), e);
        }
        return list;
    }
}
