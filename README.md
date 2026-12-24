# UserDesk — A Java user manager with DAO, JDBC and H2, playable in the browser

<p align="center"><picture><source media="(prefers-color-scheme: dark)" srcset="docs/brand/logo-dark.png"><img src="docs/brand/logo-light.png" alt="UserDesk logo" height="72"></picture></p>

*[Français](README.fr.md)*

![UserDesk — Screenshot](docs/screenshots/desktop-en.png)

**Live demo: https://youssouf-saouli.github.io/userdesk/** (interactive browser version of the console app)

Java project by **Youssouf SAOULI** (IA School). A console user manager built in two steps during the course, now merged into one Maven project:

1. **In-memory version**: fixed-size array, manual element shifting on delete (`InMemoryUserDAO`).
2. **Database version**: JDBC with `PreparedStatement` (protection against SQL injection) (`JdbcUserDAO`). Originally on MySQL, it now runs out of the box on an **embedded H2** database; MySQL stays available as an optional Maven profile.

Both implement the same `UserDAO` interface (DAO pattern), so the menu works with either, and the same JUnit 5 contract tests run on both.

Improvements over the original course version: single code base instead of three `Main` classes, passwords stored only as salted PBKDF2 hashes and never displayed, no hard-coded credentials (env vars), input validation, automated tests, executable fat JAR.

## What it does
Add, search (part of a name is enough: `ad` finds `ada`), list and delete users from a console menu, in English or French.

| Start with | Users are kept | How |
|---|---|---|
| `--memory` | until you quit | a Java array |
| nothing | after you quit | a file written by the H2 database, reached in SQL through JDBC |

On the live demo you can switch between the two and see the SQL behind each action.

## Quick start
- Windows: `scripts\run.bat` · macOS/Linux: `./scripts/run.sh` (only a JDK 25+ is needed); add `--lang fr` for the French menu
- Beginner guide: [docs/INSTALL.md](docs/INSTALL.md)

## Passwords
Each password goes through PBKDF2 (HMAC-SHA256, random salt, 600,000 rounds), included in the JDK. Only `pbkdf2$rounds$salt$hash` is stored. A database created by an older version is converted at the next start. Bits of an old password may stay in the H2 file until H2 rewrites it: for an exercise database, deleting the `data/` folder is the cleanest way. This is a course project: it has no login.

## Structure
```
pom.xml                 libraries and build rules (Maven looks for it here, at the root)
mvnw, mvnw.cmd, .mvn/   Maven wrapper (it needs to sit next to pom.xml)
src/main/java/com/yousai/users/
  Main.java             start, storage and language choice
  Menu.java             the console menu
  UserDAO.java          the contract both storages follow
  InMemoryUserDAO.java  array storage
  JdbcUserDAO.java      database storage, all the SQL
  User.java             what is stored (name, password hash, date)
  UserInfo.java         what may be shown (name, date)
  AddResult.java        ADDED, DUPLICATE, FULL
  PasswordHasher.java   PBKDF2 (JDK)
src/main/resources/     messages_en.properties, messages_fr.properties
src/test/java/          JUnit 5 tests
scripts/                run.sh, run.bat
docs/                   website (GitHub Pages), install guides, brand, screenshots
```

## Stack
Java 25 (LTS) · Maven (wrapper) · JDBC · H2 · MySQL (optional) · JUnit 5 · GitHub Pages

## Keywords
Java, JDBC, DAO pattern, H2 database, MySQL, PreparedStatement, SQL injection, Maven, JUnit 5, CRUD, console application, object-oriented programming, Youssouf SAOULI

## License
MIT – © 2026 Youssouf SAOULI
