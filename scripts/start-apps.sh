#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

echo "Ensure Kafka is up: docker compose up -d"

mvn -q -DskipTests package

java -jar "$ROOT/poc-human-resources/target/poc-human-resources-0.1.0-SNAPSHOT.jar" &
java -jar "$ROOT/poc-project-management/target/poc-project-management-0.1.0-SNAPSHOT.jar" &
java -jar "$ROOT/poc-employee-leaves/target/poc-employee-leaves-0.1.0-SNAPSHOT.jar" &
java -jar "$ROOT/poc-employee-hub/target/poc-employee-hub-0.1.0-SNAPSHOT.jar" &

echo "Apps started (HR :8081, PM :8082, Leaves :8083, Hub :8080)."
echo "Use 'jobs' / kill to manage background JVMs in this shell."
