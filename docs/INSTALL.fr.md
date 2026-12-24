# Installation et lancement (guide débutant)

*[English](INSTALL.md)*

Envie d'essayer rapidement ? Ouvrez la **démo en ligne** (lien dans le README).

## Lancer le vrai programme Java
1. Installez un **JDK 25 (LTS actuelle) ou plus** (gratuit) : https://adoptium.net -> « Latest LTS ». Vérifiez dans un terminal : `java -version`.
   Inutile d'installer Maven ou MySQL : le projet contient le Maven Wrapper et utilise une base H2 embarquée.
2. Téléchargez le projet (GitHub **Code** -> **Download ZIP**, décompressez).
3. Windows : double-cliquez sur `scripts\run.bat` · macOS/Linux : `./scripts/run.sh`
   Le premier lancement télécharge les dépendances (environ 1 minute), exécute les tests automatisés puis affiche le menu.
4. Tapez `1` pour ajouter un utilisateur, `3` pour chercher avec une partie du nom, `4` pour les lister, `5` pour quitter. Les données sont enregistrées dans `data/users.mv.db`.

Autres modes :
- Menu en français : ajoutez `--lang fr`, par exemple `scripts\run.bat --lang fr`.
- `scripts\run.bat --memory` / `./scripts/run.sh --memory` : version tableau (rien n'est enregistré).
- MySQL (optionnel) : `./mvnw -Pmysql package`, puis définissez `DB_URL=jdbc:mysql://localhost:3306/mabase`, `DB_USER`, `DB_PASSWORD` avant `java -jar target/user-manager.jar`.

## Tests seuls
`./mvnw test` (Windows : `mvnw.cmd test`)

## Problèmes fréquents
- `java n'est pas reconnu` : réinstallez le JDK en cochant « Set JAVA_HOME / add to PATH ».
- `release version 25 not supported` : JDK trop ancien, installez la version 25+ (LTS actuelle, sept. 2025).
