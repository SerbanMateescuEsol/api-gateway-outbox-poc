# PoC v2 — API gateway + transactional outbox confirmation

Study **error handling** and **write confirmation** on an aggregation gateway.

`poc-employee-hub` fans out to mock HR / project services and creates leaves via `poc-employee-leaves`. Leave creation is confirmed only after Kafka receives a CDC event from the leaves **transactional outbox** (Debezium / Kafka Connect). The hub HTTP `201` from leaves is **not** treated as final success.

## Architecture

### Services

```mermaid
flowchart LR
  Client[Client]

  subgraph apps [Spring apps]
    Hub["poc-employee-hub :8080"]
    HR["poc-human-resources :8081"]
    PM["poc-project-management :8082"]
    Leaves["poc-employee-leaves :8083"]
  end

  subgraph infra [Docker Compose]
    PG[(Postgres :5433)]
    Connect["Kafka Connect :8084"]
    Kafka[Kafka :9092]
  end

  Client --> Hub
  Hub -->|"GET /employees/{id}"| HR
  Hub -->|"GET /employees/{id}/projects"| PM
  Hub -->|"POST /leaves"| Leaves
  Leaves --> PG
  Connect -->|"CDC outbox"| PG
  Connect -->|"leave.public.outbox"| Kafka
  Hub -->|"await LeaveCreated"| Kafka
```

HR and PM are in-memory mocks. Leaves persists to Postgres. The hub treats the leaves HTTP response as provisional until Kafka confirms the outbox event.

### Outbox confirmation (leave create)

```mermaid
sequenceDiagram
  participant Client
  participant Hub as poc-employee-hub
  participant HR as poc-human-resources
  participant PM as poc-project-management
  participant Leaves as poc-employee-leaves
  participant PG as Postgres
  participant Connect as Kafka_Connect
  participant Kafka

  Client->>Hub: POST /employee-leaves
  Hub->>HR: GET employee
  Hub->>PM: GET projects
  Note over Hub: Fail hub if either GET fails
  Hub->>Hub: correlationId = UUID
  Hub->>Leaves: POST /leaves + correlationId
  Leaves->>PG: same TX insert employee_leave + outbox
  Leaves-->>Hub: 201 after commit
  Note over Hub: Do not return success yet
  Connect->>PG: CDC read outbox
  Connect->>Kafka: LeaveCreated on leave.public.outbox
  Hub->>Kafka: await event by correlationId
  alt confirmed within timeout
    Hub-->>Client: 201 leave created
  else timeout
    Hub-->>Client: 504 confirmation_timeout
  end
```

Same DB transaction writes the leave row and the outbox row. Debezium publishes the outbox insert to Kafka; the hub only returns success after matching `correlationId` (or fails with **504** if `hub.leave-confirmation.timeout` elapses).

## Ports

| Component | Port |
|---|---|
| Hub | 8080 |
| Human Resources | 8081 |
| Project Management | 8082 |
| Employee Leaves | 8083 |
| Kafka Connect | 8084 |
| Kafka | 9092 |
| Postgres | 5433 |

## Prerequisites

- Java 21, Maven 3.9+
- Docker Compose

## Start

**1. Infra**

```bash
cd PoC_v2_api-gateway+outbox
docker compose up -d
```

**2. Build**

```bash
mvn -DskipTests package
```

**3. Apps** (four terminals, or use `scripts/start-apps.sh`)

```bash
mvn -pl poc-human-resources spring-boot:run
mvn -pl poc-project-management spring-boot:run
mvn -pl poc-employee-leaves spring-boot:run
# after leaves is up (Flyway creates outbox + publication):
./scripts/register-connector.sh
mvn -pl poc-employee-hub spring-boot:run
```

## Teardown

**1. Stop the Spring apps**

If you started them in separate terminals, stop each with `Ctrl+C`.

If you used `scripts/start-apps.sh` (background JVMs in that shell):

```bash
# from the same shell
jobs
kill %1 %2 %3 %4   # adjust job ids as listed
# or:
pkill -f 'poc-human-resources|poc-project-management|poc-employee-leaves|poc-employee-hub'
```

**2. Remove the Debezium connector** (optional; Compose down also drops Connect state)

```bash
curl -sf -X DELETE http://localhost:8084/connectors/leaves-outbox-source || true
```

**3. Stop infra and delete volumes** (Postgres data, Kafka topics, Connect offsets)

```bash
cd PoC_v2_api-gateway+outbox
docker compose down -v
```

Use `docker compose down` (without `-v`) if you want to keep the Postgres volume between runs.

**4. Clean Maven build output** (optional)

```bash
mvn clean
```

## Seed employees

| Employee ID | Name |
|---|---|
| `11111111-1111-1111-1111-111111111111` | Ada Lovelace |
| `22222222-2222-2222-2222-222222222222` | Alan Turing |

## Curl examples

**GET aggregated employee**

```bash
curl -s "http://localhost:8080/employees/11111111-1111-1111-1111-111111111111" | jq
```

**POST leave (waits for outbox → Kafka confirmation)**

```bash
curl -s -X POST "http://localhost:8080/employee-leaves" \
  -H "Content-Type: application/json" \
  -d '{
    "employeeId": "11111111-1111-1111-1111-111111111111",
    "leaveStartDate": "2026-12-20",
    "leaveEndDate": "2026-12-24"
  }' | jq
```

## Error-handling behaviour

| Failure | Hub response |
|---|---|
| HR/PM 404 | 404 |
| HR/PM down / 5xx | 502 |
| Leaves POST fails | 502 (no Kafka wait) |
| Leaves OK, no CDC event in time | **504** (leave row may already exist) |
| Leaves OK + Kafka `LeaveCreated` | **201** |

Confirmation timeout (default **5s**):

```yaml
hub:
  leave-confirmation:
    timeout: 5s
    topic: leave.public.outbox
```

### Demo timeout

Stop Connect so outbox rows are not published, then POST a leave:

```bash
docker compose stop connect
# POST /employee-leaves → expect 504 after timeout
```

Restart Connect and re-register if needed:

```bash
docker compose start connect
./scripts/register-connector.sh
```

## Notes

- HR and PM are in-memory mocks; leaves uses real Postgres.
- Outbox write and leave insert share one DB transaction; Debezium reads `public.outbox`.
- On hub **504**, compensation is intentionally out of scope for this PoC.
