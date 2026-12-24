package com.yousai.users;

import java.time.LocalDate;

/** What the screen may show about a user. It has no password hash, so it cannot leak one. */
public record UserInfo(String username, LocalDate createdOn) { }
