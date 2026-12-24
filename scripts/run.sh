#!/usr/bin/env bash
# Builds (tests included) and starts the console app. Needs only a JDK 25+.
# Options: --memory (nothing saved), --lang fr (French menu)
set -e
cd "$(dirname "$0")/.."
command -v java >/dev/null || { echo "Java 25+ is required: https://adoptium.net"; exit 1; }
v=$(java -version 2>&1 | sed -nE 's/.*version "([0-9]+).*/\1/p' | head -1)
[ "${v:-0}" -ge 25 ] || { echo "Java 25+ is required (found ${v:-unknown}): https://adoptium.net"; exit 1; }
./mvnw -q -B package
java -jar target/user-manager.jar "$@"
