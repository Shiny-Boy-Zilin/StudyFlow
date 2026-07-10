#!/bin/sh
set -eu

PROJECT_DIR="$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)"
JAVA_HOME="${JAVA_HOME:-$HOME/.local/tools/jdk-21.0.11+10/Contents/Home}"

cd "$PROJECT_DIR"

if [ ! -f target/studyflow-0.0.1-SNAPSHOT.jar ]; then
  "$HOME/.local/tools/apache-maven-3.9.16/bin/mvn" package -DskipTests
fi

nohup "$JAVA_HOME/bin/java" -jar target/studyflow-0.0.1-SNAPSHOT.jar > "$PROJECT_DIR/studyflow.log" 2>&1 &
echo "Started StudyFlow at http://localhost:8080"
echo "Log: $PROJECT_DIR/studyflow.log"
