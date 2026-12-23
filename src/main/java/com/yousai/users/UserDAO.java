package com.yousai.users;

import java.util.List;
import java.util.Optional;

/** Data Access Object contract, implemented in memory (array) and with JDBC. */
public interface UserDAO {
    /** Hashes the password and stores the user. @return ADDED, DUPLICATE or FULL */
    AddResult addUser(String username, String password);
    /** @return true if a user was removed */
    boolean deleteUser(String username);
    Optional<User> findUser(String username);
    List<User> findAll();
}
