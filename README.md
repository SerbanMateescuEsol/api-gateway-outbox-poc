# PoC v2 — API gateway (aggregation)

Plain aggregation gateway: `poc-employee-hub` fans out to three mock downstream services with **RestClient**. Downstream failures fail the hub call.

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

  Client --> Hub
  Hub -->|"GET /employees/{id}"| HR
  Hub -->|"GET /employees/{id}/projects"| PM
  Hub -->|"POST /leaves"| Leaves
```

All three downstream services are in-memory mocks.

### Leave create

```mermaid
sequenceDiagram
  participant Client
  participant Hub as poc-employee-hub
  participant HR as poc-human-resources
  participant PM as poc-project-management
  participant Leaves as poc-employee-leaves

  Client->>Hub: POST /employee-leaves
  Hub->>HR: GET employee
  Hub->>PM: GET projects
  Note over Hub: Fail hub if either GET fails
  Hub->>Leaves: POST /leaves with name + projects
  alt Leaves OK
    Leaves-->>Hub: 201
    Hub-->>Client: 201
  else Leaves fails
    Leaves-->>Hub: error
    Hub-->>Client: 502 / mapped error
  end
```

## Ports

| Component | Port |
|---|---|
| Hub | 8080 |
| Human Resources | 8081 |
| Project Management | 8082 |
| Employee Leaves | 8083 |

## Prerequisites

- Java 21, Maven 3.9+

## Start

From the repository root:

```bash
mvn -DskipTests package
```

Four terminals (or `./scripts/start-apps.sh`):

```bash
mvn -pl poc-human-resources spring-boot:run
mvn -pl poc-project-management spring-boot:run
mvn -pl poc-employee-leaves spring-boot:run
mvn -pl poc-employee-hub spring-boot:run
```

## Teardown

Stop each Spring app with `Ctrl+C`, or if you used `scripts/start-apps.sh`:

```bash
jobs
kill %1 %2 %3 %4
# or:
pkill -f 'poc-human-resources|poc-project-management|poc-employee-leaves|poc-employee-hub'
```

Optional:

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

**POST leave**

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
| Leaves POST fails | 502 |
| All downstream OK | 201 |

## Notes

- Hub uses Spring **RestClient** for sync HTTP calls.
- If any downstream call fails, the hub fails the request (GET aggregate or POST leave).
