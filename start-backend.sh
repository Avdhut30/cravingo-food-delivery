#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"

if [[ ! -x "${JAVA_HOME:-}/bin/java.exe" && ! -x "${JAVA_HOME:-}/bin/java" ]]; then
  if [[ -x '/c/Program Files/Android/Android Studio/jbr/bin/java.exe' ]]; then
    export JAVA_HOME='/c/Program Files/Android/Android Studio/jbr'
  else
    echo 'Set JAVA_HOME to a JDK 17 or later before starting the backend.' >&2
    exit 1
  fi
fi
export PATH="$JAVA_HOME/bin:$PATH"
docker compose up -d --wait postgres-db
cd food-delivery-backend
# Reuse a complete cached distribution when the wrapper download is unavailable.
for cached_maven in "$HOME"/.m2/wrapper/dists/apache-maven-*/*/bin/mvn; do
  if [[ -f "$cached_maven" ]]; then
    exec bash "$cached_maven" spring-boot:run -Dspring-boot.run.profiles=local
  fi
done
exec bash mvnw spring-boot:run -Dspring-boot.run.profiles=local
