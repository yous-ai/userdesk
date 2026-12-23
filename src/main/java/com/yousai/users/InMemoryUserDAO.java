package com.yousai.users;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Version 1 of the TP: fixed-size array, manual shifting on delete. */
public class InMemoryUserDAO implements UserDAO {
    public static final int MAX_USERS = 100;
    private final User[] users;
    private int count = 0;

    public InMemoryUserDAO() { this(MAX_USERS); }

    /** A smaller array, so that tests can fill it quickly. */
    InMemoryUserDAO(int size) { users = new User[size]; }

    @Override
    public AddResult addUser(String username, String password) {
        if (indexOf(username) != -1) return AddResult.DUPLICATE;
        if (count >= users.length) return AddResult.FULL;
        users[count++] = User.create(username, password);
        return AddResult.ADDED;
    }

    @Override
    public boolean deleteUser(String username) {
        int i = indexOf(username);
        if (i == -1) return false;
        for (int j = i; j < count - 1; j++) users[j] = users[j + 1];
        users[--count] = null;
        return true;
    }

    @Override
    public Optional<User> findUser(String username) {
        int i = indexOf(username);
        return i == -1 ? Optional.empty() : Optional.of(users[i]);
    }

    @Override
    public List<User> findAll() {
        List<User> list = new ArrayList<>();
        for (int i = 0; i < count; i++) list.add(users[i]);
        return list;
    }

    private int indexOf(String username) {
        for (int i = 0; i < count; i++) if (users[i].username().equals(username)) return i;
        return -1;
    }
}
