# UserDesk — Un gestionnaire d'utilisateurs Java avec DAO, JDBC et H2, jouable dans le navigateur

<p align="center"><picture><source media="(prefers-color-scheme: dark)" srcset="docs/brand/logo-dark.png"><img src="docs/brand/logo-light.png" alt="UserDesk logo" height="72"></picture></p>

*[English](README.md)*

![UserDesk — Capture d'écran](docs/screenshots/desktop-fr.png)

**Démo en ligne : https://youssouf-saouli.github.io/userdesk/** (version interactive de l'application console, dans le navigateur)

Projet Java de **Youssouf SAOULI** (IA School). Un gestionnaire d'utilisateurs en console construit en deux étapes pendant le cours, réunies dans un seul projet Maven :

1. **Version en mémoire** : tableau de taille fixe, décalage manuel des éléments à la suppression (`InMemoryUserDAO`).
2. **Version base de données** : JDBC avec `PreparedStatement` (protection contre l'injection SQL) (`JdbcUserDAO`). D'abord sur MySQL, elle fonctionne maintenant directement avec une base **H2 embarquée** ; MySQL reste disponible via un profil Maven optionnel.

Les deux implémentent la même interface `UserDAO` (patron DAO) ; les mêmes tests JUnit 5 tournent sur les deux.

Améliorations : une seule base de code au lieu de trois classes `Main`, mots de passe stockés uniquement sous forme d'empreintes PBKDF2 salées et jamais affichés, aucun identifiant en dur (variables d'environnement), validation des saisies, tests automatisés, JAR exécutable.

## Ce que ça fait
Ajouter, chercher (une partie du nom suffit : `ad` trouve `ada`), lister et supprimer des utilisateurs depuis un menu console, en français ou en anglais.

| Lancer avec | Les utilisateurs sont gardés | Comment |
|---|---|---|
| `--memory` | jusqu'à la fermeture | un tableau Java |
| rien | après la fermeture | un fichier écrit par la base H2, interrogée en SQL via JDBC |

Sur la démo en ligne, on passe de l'un à l'autre et on voit le SQL derrière chaque action.

## Démarrage rapide
- Windows : `scripts\run.bat` · macOS/Linux : `./scripts/run.sh` (seul un JDK 25+ est nécessaire) ; ajoutez `--lang fr` pour le menu en français
- Guide pas à pas : [docs/INSTALL.fr.md](docs/INSTALL.fr.md)

## Mots de passe
Chaque mot de passe passe par PBKDF2 (HMAC-SHA256, sel aléatoire, 600 000 tours), inclus dans le JDK. Seul `pbkdf2$tours$sel$empreinte` est stocké. Une base créée par une ancienne version est convertie au démarrage suivant. Des morceaux d'un ancien mot de passe peuvent rester dans le fichier H2 jusqu'à ce que H2 le réécrive : pour une base d'exercice, supprimer le dossier `data/` est le plus propre. C'est un projet de cours : il n'a pas de connexion utilisateur.

## Structure
```
pom.xml                 bibliothèques et règles de build (Maven le cherche ici, à la racine)
mvnw, mvnw.cmd, .mvn/   wrapper Maven (il doit être à côté de pom.xml)
src/main/java/com/yousai/users/
  Main.java             démarrage, choix du stockage et de la langue
  Menu.java             le menu console
  UserDAO.java          le contrat suivi par les deux stockages
  InMemoryUserDAO.java  stockage dans un tableau
  JdbcUserDAO.java      stockage en base, tout le SQL
  User.java             ce qui est stocké (nom, empreinte, date)
  UserInfo.java         ce qui peut être affiché (nom, date)
  AddResult.java        ADDED, DUPLICATE, FULL
  PasswordHasher.java   PBKDF2 (JDK)
src/main/resources/     messages_en.properties, messages_fr.properties
src/test/java/          tests JUnit 5
scripts/                run.sh, run.bat
docs/                   site (GitHub Pages), guides d'installation, marque, captures
```

## Stack
Java 25 (LTS) · Maven (wrapper) · JDBC · H2 · MySQL (optionnel) · JUnit 5 · GitHub Pages

## Mots-clés
Java, JDBC, patron DAO, base H2, MySQL, PreparedStatement, injection SQL, Maven, JUnit 5, CRUD, application console, programmation orientée objet, Youssouf SAOULI

## Licence
MIT – © 2026 Youssouf SAOULI
