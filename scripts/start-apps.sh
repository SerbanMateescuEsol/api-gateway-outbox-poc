#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

mvn -q -DskipTests package

java -jar "$ROOT/poc-human-resources/target/poc-human-resources-0.1.0-SNAPSHOT.jar" &
java -jar "$ROOT/poc-project-management/target/poc-project-management-0.1.0-SNAPSHOT.jar" &
java -jar "$ROOT/poc-employee-leaves/target/poc-employee-leaves-0.1.0-SNAPSHOT.jar" &

echo "Waiting for leaves service (Flyway + publication) on :8083 ..."
for i in $(seq 1 60); do
  if curl -sf "http://localhost:8083/leaves/00000000-0000-0000-0000-000000000000" >/dev/null 2>&1 \
    || curl -sf -o /dev/null -w "%{http_code}" "http://localhost:8083/leaves/00000000-0000-0000-0000-000000000000" | grep -qE '404|500'; then
    # any HTTP response from Tomcat means the app is up
    code="$(curl -s -o /dev/null -w "%{http_code}" "http://localhost:8083/leaves/00000000-0000-0000-0000-000000000000" || true)"
    if [[ -n "${code}" && "${code}" != "000" ]]; then
      break
    fi
  fi
  sleep 2
  if [[ "$i" -eq 60 ]]; then
    echo "Leaves service did not become ready" >&2
    exit 1
  fi
done

echo "Registering outbox Debezium connector..."
"$ROOT/scripts/register-connector.sh"

java -jar "$ROOT/poc-employee-hub/target/poc-employee-hub-0.1.0-SNAPSHOT.jar" &

echo "Apps started (HR :8081, PM :8082, Leaves :8083, Hub :8080)."
echo "Use 'jobs' / kill to manage background JVMs in this shell."
