# Event-Driven Microservices System

[![Java CI](https://github.com/bidhyasagar7/event-driven-microservices/actions/workflows/ci.yml/badge.svg)](https://github.com/bidhyasagar7/event-driven-microservices/actions/workflows/ci.yml)

An independent enterprise-style distributed systems project demonstrating asynchronous service communication, transactional consistency, reliable event publishing and idempotent event consumption using Java, Spring Boot, Apache Kafka and PostgreSQL.

## Project Status

- Implementation completed.
- Docker Compose build successful.
- End-to-end event processing verified locally.
- Source code published on GitHub.
- GitHub Actions CI passed on the initial commit.

## Engineering Objectives

- Demonstrate event-driven microservices architecture.
- Maintain consistency between database operations and event publishing.
- Reduce direct dependencies between distributed services.
- Handle duplicate event delivery through idempotent processing.
- Implement retry mechanisms and dead-letter event handling.
- Maintain independent database ownership.
- Provide reproducible containerized development environments.

## Technology Stack

| Category | Technologies |
|---|---|
| Programming Language | Java 21 |
| Backend Framework | Spring Boot 3.5 |
| Messaging | Apache Kafka 3.9.1 |
| Database | PostgreSQL 16 |
| Architecture | Event-Driven Microservices |
| Design Patterns | Transactional Outbox, Idempotent Consumer |
| Data Access | Spring JDBC |
| API Documentation | OpenAPI, Swagger UI |
| Testing | JUnit 5 |
| Containerization | Docker, Docker Compose |
| CI | GitHub Actions |
| Build Tool | Maven |
| Version Control | Git, GitHub |

## System Architecture

```mermaid
flowchart TD
    A[Client / REST API] --> B[Request Service]
    B --> C[(Request PostgreSQL)]
    C --> D[Transactional Outbox]
    D --> E[Outbox Publisher]
    E --> F[Apache Kafka]
    F --> G[Notification Service]
    G --> H[(Notification PostgreSQL)]
    G --> I[Retry Handler]
    I --> J[Dead Letter Topic]
```

## Microservices

### Request Service

Port: 8081

Responsibilities:

- Expose REST APIs for service request creation and retrieval.
- Validate incoming request data.
- Persist service requests in PostgreSQL.
- Create outbox events within the same database transaction.
- Publish pending events to Apache Kafka.
- Update event publication status after Kafka acknowledgement.

### Notification Service

Port: 8082

Responsibilities:

- Consume asynchronous Kafka events.
- Process service request notifications.
- Prevent duplicate notification records using event identifiers.
- Persist notification records in an independent PostgreSQL database.
- Handle consumer failures through retry and dead-letter mechanisms.

Notifications are stored as database records. Actual email delivery is outside the current project scope.

## Architectural Design Decisions

### 1. Database-per-Service Pattern

Each microservice owns its database.

This separates data ownership and prevents direct database dependencies between services.

### 2. Transactional Outbox Pattern

The service request and corresponding outbox event are persisted within the same database transaction.

A scheduled publisher retrieves unpublished events and sends them to Kafka. The event is marked as published only after Kafka acknowledges the message.

This addresses the dual-write consistency problem between database persistence and message publishing.

### 3. At-Least-Once Delivery

The architecture supports at-least-once event delivery.

If publishing succeeds but the database status update fails, the event may be published again. Consumers must therefore tolerate duplicate messages.

### 4. Idempotent Consumer Pattern

The notification service uses unique event identifiers to prevent duplicate notification records.

### 5. Retry and Dead Letter Handling

Failed consumer operations are retried before unsuccessful events are routed to a dead letter topic.

This separates failed messages from normal event processing.

## Event Processing Workflow

```mermaid
sequenceDiagram
    participant C as Client
    participant R as Request Service
    participant DB as Request Database
    participant P as Outbox Publisher
    participant K as Kafka
    participant N as Notification Service
    participant ND as Notification Database

    C->>R: POST /api/requests
    R->>DB: Save request and outbox event
    DB-->>R: Commit transaction
    R-->>C: HTTP 201 Created
    P->>DB: Retrieve pending events
    P->>K: Publish event
    K-->>P: Acknowledge publication
    P->>DB: Mark event published
    K->>N: Deliver event
    N->>ND: Persist notification
```

## Repository Structure

```text
event-driven-microservices/
├── request-service/
│   ├── src/main/java/
│   ├── src/main/resources/
│   ├── src/test/java/
│   ├── Dockerfile
│   └── pom.xml
├── notification-service/
│   ├── src/main/java/
│   ├── src/main/resources/
│   ├── src/test/java/
│   ├── Dockerfile
│   └── pom.xml
├── .github/
│   └── workflows/
│       └── ci.yml
├── .env.example
├── .gitignore
├── compose.yaml
└── README.md
```

## Getting Started

### Prerequisites

- Docker Desktop
- Docker Compose
- Git
- Java 21 and Maven for local development

### Clone Repository

```bash
git clone https://github.com/bidhyasagar7/event-driven-microservices.git
cd event-driven-microservices
```

### Configure Environment Variables

Generate a secure database password:

```bash
printf 'DB_PASSWORD=%s\n' "$(openssl rand -hex 16)" > .env
```

Never commit the `.env` file.

### Start Application

```bash
docker compose up --build -d
```

Verify container status:

```bash
docker compose ps
```

## Running Services

| Service | Port |
|---|---|
| Request Service | 8081 |
| Notification Service | 8082 |
| Apache Kafka | 9092 (internal) |
| Request PostgreSQL | 5432 (internal) |
| Notification PostgreSQL | 5432 (internal) |

## API Documentation

| Service | Swagger UI |
|---|---|
| Request Service | http://localhost:8081/swagger-ui/index.html |
| Notification Service | http://localhost:8082/swagger-ui/index.html |

## REST API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/requests` | Create service request |
| GET | `/api/requests` | Retrieve service requests |
| GET | `/api/requests/outbox` | Retrieve outbox event status |
| GET | `/api/notifications` | Retrieve processed notifications |

Request endpoints use port 8081. The notification endpoint uses port 8082.

## End-to-End Verification

### Create Service Request

```bash
curl -i -X POST http://localhost:8081/api/requests \
-H 'Content-Type: application/json' \
-d '{"title":"Review advisor request"}'
```

Expected response: HTTP 201 Created.

### Retrieve Requests

```bash
curl http://localhost:8081/api/requests
```

### Inspect Transactional Outbox

```bash
curl http://localhost:8081/api/requests/outbox
```

Confirm that the event contains a populated `published_at` timestamp.

### Verify Notification Processing

```bash
curl http://localhost:8082/api/notifications
```

Confirm that the notification contains the corresponding request ID and event ID.

Allow a few seconds for asynchronous event delivery.

## Local Performance Observation

A single local functional test on Apple Silicon recorded the following processing times:

| Operation | Observed Time |
|---|---:|
| Request creation to outbox publication | 1,191 ms |
| Event publication to notification persistence | 233 ms |
| Total end-to-end processing | 1,424 ms |

These measurements are from one local test. They do not represent production latency, throughput or load-testing benchmarks.

## Testing

Run the request service tests:

```bash
mvn -f request-service/pom.xml verify
```

Run the notification service tests:

```bash
mvn -f notification-service/pom.xml verify
```

The included unit tests cover event serialization.

## Failure Recovery Test Scenario

Stop Kafka:

```bash
docker compose stop kafka
```

Create another service request and inspect its outbox entry.

Restart Kafka:

```bash
docker compose start kafka
```

Verify that the pending event is eventually published and processed by the notification service.

This failure recovery scenario requires independent verification.


## Continuous Integration

GitHub Actions provides automated build and test verification.

Workflow configuration:

```text
.github/workflows/ci.yml
```

## Troubleshooting

### Kafka Storage Permission Error

If Kafka fails with an `AccessDeniedException` during storage initialization, correct the Kafka volume ownership.

```bash
docker compose down

docker run --rm --user root \
  -v event-driven-microservices_kafka-data:/data \
  --entrypoint /bin/sh \
  apache/kafka:3.9.1 \
  -c "chown -R 1000:1000 /data"

docker compose up -d
```

This command assumes the default Compose project name is `event-driven-microservices`.

The solution was verified during local deployment on Apple Silicon.

### Inspect Application Logs

```bash
docker compose logs --tail=100 kafka
docker compose logs --tail=100 request-service
docker compose logs --tail=100 notification-service
```

### Stop Application

```bash
docker compose down
```

Database and Kafka volumes are retained.

## Security and Technical Limitations

- Database credentials are configured through environment variables.
- Sensitive environment files are excluded from version control.
- API ports are bound to localhost.
- Database and Kafka ports are internal to the Docker network.
- Kafka uses a single broker without authentication or TLS.
- REST APIs do not currently implement authentication.
- Outbox polling holds database locks during publication.
- Duplicate event delivery remains possible.
- No production deployment or scalability benchmark has been performed.

## Future Enhancements

- Kubernetes deployment using Helm.
- AWS infrastructure deployment.
- OAuth2 and JWT authentication.
- Flyway database migrations.
- Avro and Kafka Schema Registry.
- OpenTelemetry distributed tracing.
- Prometheus and Grafana monitoring.
- Testcontainers integration testing.
- Automated failure recovery testing.
- Dead letter event replay.
- Outbox retention and cleanup policies.
- Kafka broker replication.
- Performance testing using k6 or JMeter.

## Project Scope

This independent portfolio project demonstrates distributed systems concepts, asynchronous processing, database consistency and reliable messaging.

All business scenarios are fictional. The implementation does not contain proprietary employer code or production customer data.

## Author

**Bidhya Sagar Paudel**

Full Stack Java Developer

- GitHub: https://github.com/bidhyasagar7
- LinkedIn: https://www.linkedin.com/in/bidhyasagarpaudel/
