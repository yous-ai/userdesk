# UserDesk — Un gestionnaire d'utilisateurs Java avec DAO, JDBC et H2, jouable dans le navigateur

<p align="center"><picture><source media="(prefers-color-scheme: dark)" srcset="brand/logo-dark.png"><img src="brand/logo-light.png" alt="UserDesk logo" height="72"></picture></p>

*[English](README.md)*

![UserDesk — Capture d'écran](docs/screenshots/desktop-fr.png)

**Démo en ligne : https://yous-ai.github.io/userdesk/** (version interactive de l'application console, dans le navigateur)

Projet Java de **Youssouf SAOULI** (IA School). Un gestionnaire d'utilisateurs en console construit en deux étapes pendant le cours, réunies dans un seul projet Maven :

1. **Version en mémoire** : tableau de taille fixe, décalage manuel des éléments à la suppression (`InMemoryUserDAO`).
2. **Version base de données** : JDBC avec `PreparedStatement` (protection contre l'injection SQL) (`JdbcUserDAO`). D'abord sur MySQL, elle fonctionne maintenant directement avec une base **H2 embarquée** ; MySQL reste disponible via un profil Maven optionnel.

Les deux implémentent la même interface `UserDAO` (patron DAO) ; les mêmes tests JUnit 5 tournent sur les deux.

Améliorations : une seule base de code au lieu de trois classes `Main`, mots de passe stockés uniquement sous forme d'empreintes PBKDF2 salées et jamais affichés, aucun identifiant en dur (variables d'environnement), validation des saisies, tests automatisés, JAR exécutable.

## Démarrage rapide
- Windows : `run.bat` · macOS/Linux : `./run.sh` (seul un JDK 25+ est nécessaire)
- Guide pas à pas : [INSTALL.fr.md](INSTALL.fr.md)

## Mots de passe
Chaque mot de passe passe par PBKDF2 (HMAC-SHA256, sel aléatoire, 600 000 tours), inclus dans le JDK. Seul `pbkdf2$tours$sel$empreinte` est stocké. Une base créée par la première version est convertie au démarrage suivant. Des morceaux d'un ancien mot de passe peuvent rester dans le fichier H2 jusqu'à ce que H2 le réécrive : pour une base d'exercice, supprimer le dossier `data/` est le plus propre. C'est un projet de cours : il n'a pas de connexion utilisateur.

## Stack
Java 25 (LTS) · Maven (wrapper) · JDBC · H2 · MySQL (optionnel) · JUnit 5 · GitHub Pages

## Mots-clés
Java, JDBC, patron DAO, base H2, MySQL, PreparedStatement, injection SQL, Maven, JUnit 5, CRUD, application console, programmation orientée objet, Youssouf SAOULI

## Licence
MIT – © 2026 Youssouf SAOULI
