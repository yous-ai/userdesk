# UserDesk — A Java user manager with DAO, JDBC and H2, playable in the browser

<p align="center"><picture><source media="(prefers-color-scheme: dark)" srcset="brand/logo-dark.png"><img src="brand/logo-light.png" alt="UserDesk logo" height="72"></picture></p>

*[Français](README.fr.md)*

![UserDesk — Screenshot](docs/screenshots/desktop-en.png)

**Live demo: https://yous-ai.github.io/userdesk/** (interactive browser version of the console app)

Java project by **Youssouf SAOULI** (IA School). A console user manager built in two steps during the course, now merged into one Maven project:

1. **In-memory version**: fixed-size array, manual element shifting on delete (`InMemoryUserDAO`).
2. **Database version**: JDBC with `PreparedStatement` (protection against SQL injection) (`JdbcUserDAO`). Originally on MySQL, it now runs out of the box on an **embedded H2** database; MySQL stays available as an optional Maven profile.

Both implement the same `UserDAO` interface (DAO pattern), so the menu works with either, and the same JUnit 5 contract tests run on both.

Improvements over the original course version: single code base instead of three `Main` classes, passwords stored only as salted PBKDF2 hashes and never displayed, no hard-coded credentials (env vars), input validation, automated tests, executable fat JAR.

## Quick start
- Windows: `run.bat` · macOS/Linux: `./run.sh` (only a JDK 25+ is needed)
- Beginner guide: [INSTALL.md](INSTALL.md)

## Passwords
Each password goes through PBKDF2 (HMAC-SHA256, random salt, 600,000 rounds), included in the JDK. Only `pbkdf2$rounds$salt$hash` is stored. A database created by the first version is converted at the next start. Bits of an old password may stay in the H2 file until H2 rewrites it: for an exercise database, deleting the `data/` folder is the cleanest way. This is a course project: it has no login.

## Structure
```
src/main/java/com/yousai/users/
  User.java            record (username + password hash)
  PasswordHasher.java  salted PBKDF2 from the JDK (600,000 rounds)
  AddResult.java       ADDED, DUPLICATE or FULL
  UserDAO.java         DAO interface
  InMemoryUserDAO.java array implementation
  JdbcUserDAO.java     JDBC implementation (H2 / MySQL)
  Menu.java            console menu
  Main.java            entry point (H2 by default, --memory, or DB_URL)
src/test/java/...      JUnit 5 parameterized contract tests
docs/index.html        browser demo (GitHub Pages)
```

## Stack
Java 25 (LTS) · Maven (wrapper) · JDBC · H2 · MySQL (optional) · JUnit 5 · GitHub Pages

## Keywords
Java, JDBC, DAO pattern, H2 database, MySQL, PreparedStatement, SQL injection, Maven, JUnit 5, CRUD, console application, object-oriented programming, Youssouf SAOULI

## License
MIT – © 2026 Youssouf SAOULI
