package com.yousai.users;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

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
    public List<UserInfo> search(String text) {
        List<UserInfo> found = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            User u = users[i];
            if (u.username().toLowerCase().contains(text.toLowerCase())) found.add(new UserInfo(u.username(), u.createdOn()));
        }
        found.sort(Comparator.comparing(UserInfo::username));
        return found;
    }

    @Override
    public List<String> listUsernames() {
        List<String> names = new ArrayList<>();
        for (int i = 0; i < count; i++) names.add(users[i].username());
        names.sort(Comparator.naturalOrder());
        return names;
    }

    private int indexOf(String username) {
        for (int i = 0; i < count; i++) if (users[i].username().equals(username)) return i;
        return -1;
    }
}
