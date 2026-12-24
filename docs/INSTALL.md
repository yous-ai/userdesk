# Install and run (beginner guide)

*[Français](INSTALL.fr.md)*

Just want to try it? Open the **live demo** (link in the README): it reproduces the program in your browser.

## Run the real Java program
1. Install a **JDK 25 (current LTS) or newer** (free): https://adoptium.net -> "Latest LTS". Check in a terminal: `java -version`.
   You do **not** need to install Maven or MySQL: the project ships the Maven Wrapper and uses an embedded H2 database.
2. Download the project (GitHub **Code** -> **Download ZIP**, unzip).
3. Windows: double-click `scripts\run.bat` · macOS/Linux: `./scripts/run.sh`
   The first run downloads the dependencies (about 1 minute), runs the automated tests, then opens the menu.
4. Type `1` to add a user, `3` to search with part of a name, `4` to list them, `5` to quit. Data is saved in `data/users.mv.db`.

Other modes:
- French menu: add `--lang fr`, for example `scripts\run.bat --lang fr`.
- `scripts\run.bat --memory` / `./scripts/run.sh --memory`: array-based version (nothing saved).
- MySQL (optional): build with `./mvnw -Pmysql package`, then set
  `DB_URL=jdbc:mysql://localhost:3306/mydb`, `DB_USER`, `DB_PASSWORD` environment variables before `java -jar target/user-manager.jar`.

## Tests only
`./mvnw test` (Windows: `mvnw.cmd test`)

## Troubleshooting
- `java is not recognized`: reinstall the JDK and tick "Set JAVA_HOME / add to PATH".
- `release version 25 not supported`: your JDK is too old, install 25+ (current LTS, Sept 2025).
