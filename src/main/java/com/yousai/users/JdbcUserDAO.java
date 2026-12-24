package com.yousai.users;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Version 2 of the TP: JDBC with PreparedStatement (SQL-injection safe). Works with H2 or MySQL. */
public class JdbcUserDAO implements UserDAO {
    private final Connection conn;

    public JdbcUserDAO(Connection conn) throws SQLException {
        this.conn = conn;
        try (Statement st = conn.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS users (username VARCHAR(50) PRIMARY KEY, password VARCHAR(100) NOT NULL, created_on DATE)");
        }
        if (!hasCreationDate()) upgradeOldTable();
    }

    @Override
    public AddResult addUser(String username, String password) {
        User user = User.create(username, password);
        try (PreparedStatement ps = conn.prepareStatement("INSERT INTO users (username, password, created_on) VALUES (?, ?, ?)")) {
            ps.setString(1, user.username());
            ps.setString(2, user.passwordHash());
            ps.setObject(3, user.createdOn());
            ps.executeUpdate();
            return AddResult.ADDED;
        } catch (SQLIntegrityConstraintViolationException e) {
            return AddResult.DUPLICATE; // the PRIMARY KEY refused a username that already exists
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
    public List<UserInfo> search(String text) {
        List<UserInfo> found = new ArrayList<>();
        // LOCATE gives the position of the text, 0 if absent. Unlike LIKE, it has no special % or _ characters.
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT username, created_on FROM users WHERE LOCATE(LOWER(?), LOWER(username)) > 0 ORDER BY username")) {
            ps.setString(1, text);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) found.add(new UserInfo(rs.getString(1), rs.getObject(2, LocalDate.class)));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error searching users: " + e.getMessage(), e);
        }
        return found;
    }

    @Override
    public List<String> listUsernames() {
        List<String> names = new ArrayList<>();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT username FROM users ORDER BY username")) {
            while (rs.next()) names.add(rs.getString(1));
        } catch (SQLException e) {
            throw new IllegalStateException("Error listing users: " + e.getMessage(), e);
        }
        return names;
    }

    /** Asks the database for the list of columns: tables made by older versions have no created_on. */
    private boolean hasCreationDate() throws SQLException {
        try (ResultSet rs = conn.getMetaData().getColumns(conn.getCatalog(), conn.getSchema(), "%", "%")) {
            while (rs.next()) {
                if (rs.getString("TABLE_NAME").equalsIgnoreCase("users")
                        && rs.getString("COLUMN_NAME").equalsIgnoreCase("created_on")) return true;
            }
        }
        return false;
    }

    /** Runs once on an old table: hashes plain passwords, then adds the date column (last, so a crash restarts it). */
    private void upgradeOldTable() throws SQLException {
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
        try (Statement st = conn.createStatement()) {
            st.execute("ALTER TABLE users ADD COLUMN created_on DATE");
        }
    }
}
