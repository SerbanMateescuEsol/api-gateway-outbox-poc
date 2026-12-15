# PoC v2 — API gateway with Kafka response audit

Aggregation gateway: hub calls downstream services, then **publishes the response to Kafka** (`acks=all`) for audit before returning to the client.

## Architecture

### Services

```mermaid
flowchart LR
  Client[Client]
  Hub["poc-employee-hub :8080"]
  Kafka[Kafka :9092]
  HR["poc-human-resources :8081"]
  PM["poc-project-management :8082"]
  Leaves["poc-employee-leaves :8083"]

  Client --> Hub
  Hub -->|"1 GET employee"| HR
  Hub -->|"1 GET projects"| PM
  Hub -->|"1 POST leaves"| Leaves
  Hub -->|"2 publish response audit"| Kafka
```

HR, PM, and Leaves are in-memory mocks.

### Request flow

```mermaid
sequenceDiagram
  participant Client
  participant Hub
  participant Downstream as HR_PM_Leaves
  participant Kafka

  Client->>Hub: GET or POST
  Hub->>Downstream: RestClient calls
  Downstream-->>Hub: response body
  Hub->>Kafka: publish audit record with request + response
  Kafka-->>Hub: acks=all
  Hub-->>Client: 200/201 or mapped error
```

If Kafka publish fails after downstream succeeded → **502** `audit_publish_failed` (downstream side effects may already exist).

## Ports

| Component | Port |
|---|---|
| Hub | 8080 |
| Human Resources | 8081 |
| Project Management | 8082 |
| Employee Leaves | 8083 |
| Kafka | 9092 |

## Prerequisites

- Java 21, Maven 3.9+
- Docker Compose (Kafka)

## Start

**1. Kafka**

```bash
docker compose up -d
```

**2. Build and apps**

```bash
mvn -DskipTests package
```

Four terminals (or `./scripts/start-apps.sh` after Compose is up):

```bash
mvn -pl poc-human-resources spring-boot:run
mvn -pl poc-project-management spring-boot:run
mvn -pl poc-employee-leaves spring-boot:run
mvn -pl poc-employee-hub spring-boot:run
```

## Teardown

```bash
pkill -f 'poc-human-resources|poc-project-management|poc-employee-leaves|poc-employee-hub'
docker compose down -v
mvn clean   # optional
```

## Seed employees

| Employee ID | Name |
|---|---|
| `11111111-1111-1111-1111-111111111111` | Ada Lovelace |
| `22222222-2222-2222-2222-222222222222` | Alan Turing |

## Curl examples

```bash
curl -s "http://localhost:8080/employees/11111111-1111-1111-1111-111111111111" | jq

curl -s -X POST "http://localhost:8080/employee-leaves" \
  -H "Content-Type: application/json" \
  -d '{
    "employeeId": "11111111-1111-1111-1111-111111111111",
    "leaveStartDate": "2026-12-20",
    "leaveEndDate": "2026-12-24"
  }' | jq
```

## Watch audit messages

```bash
docker compose exec kafka /kafka/bin/kafka-console-consumer.sh \
  --bootstrap-server kafka:9092 \
  --topic hub.audit.responses \
  --from-beginning
```

## Error-handling behaviour

| Failure | Hub response |
|---|---|
| HR/PM 404 | 404 |
| HR/PM or Leaves down / 5xx | 502 |
| Kafka publish of response fails | 502 `audit_publish_failed` |
| Success | 200 / 201 |

```yaml
hub:
  audit:
    topic: hub.audit.responses
```

## Notes

- Topic `hub.audit.responses` stores hub **request** and **response** (`EMPLOYEE_RETRIEVED`, `LEAVE_CREATED`).
- Flow: **downstream → publish audit (request + response) → return**.
