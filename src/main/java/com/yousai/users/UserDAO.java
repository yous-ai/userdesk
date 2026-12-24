package com.yousai.users;

import java.util.List;

/** Data Access Object contract, implemented in memory (array) and with JDBC. */
public interface UserDAO {
    /** Hashes the password and stores the user. @return ADDED, DUPLICATE or FULL */
    AddResult addUser(String username, String password);
    /** @return true if a user was removed (the exact username is needed) */
    boolean deleteUser(String username);
    /** Users whose name contains the text, capitals ignored: "ad" finds "ada". Sorted by username. */
    List<UserInfo> search(String text);
    /** All usernames, sorted. */
    List<String> listUsernames();
}
