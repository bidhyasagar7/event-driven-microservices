# Event-Driven Microservices System
Independent Java portfolio demonstration of asynchronous service request processing. Source implementation provided; runtime and CI verification pending.

## Architecture
```mermaid
flowchart LR
 A[Client] --> B[Request service]
 B --> C[(Requests and outbox)]
 C --> D[Polling publisher]
 D --> E[Kafka]
 E --> F[Notification service]
 F --> G[(Notification database)]
 E --> H[Dead letter topic]
```
Java 21, Spring Boot 3.5, PostgreSQL 16, Kafka 3.9, Docker Compose, OpenAPI, JUnit and GitHub Actions. Each service owns its database. The request and outbox event are written in one transaction. The publisher waits for Kafka acknowledgement before marking an event published. Delivery is at least once; the consumer deduplicates by event ID. Consumer failures retry and then go to a dead letter topic. Notifications are database records, not actual emails.

## Run
```bash
printf 'DB_PASSWORD=%s\n' "$(openssl rand -hex 16)" > .env
docker compose up --build -d
docker compose ps
```
Wait for both services to start. Swagger: http://localhost:8081/swagger-ui/index.html and http://localhost:8082/swagger-ui/index.html.

## Verify
```bash
curl -i -X POST http://localhost:8081/api/requests -H 'Content-Type: application/json' -d '{"title":"Review advisor request"}'
curl http://localhost:8081/api/requests
curl http://localhost:8081/api/requests/outbox
curl http://localhost:8082/api/notifications
```
Allow a few seconds for asynchronous delivery. Match the request ID and confirm published_at is populated. Stop Kafka, create another request, confirm its outbox entry remains pending, restart Kafka and verify eventual delivery. Stop the stack with `docker compose down` (volumes retained). Never commit .env.

## Tests and limitations
Run `mvn -f request-service/pom.xml verify` and `mvn -f notification-service/pom.xml verify`. Included unit tests cover event serialization. Integration, retry, deduplication and failure recovery tests still need execution or expansion. Single broker, no authentication, local-only API ports, no TLS, no production deployment. Polling holds database locks during publishing; duplicate delivery remains possible. Production improvements include migrations, monitoring, outbox retention, retry classification, dead-letter replay, schema versioning and broker replication.

## Author
Bidhya Sagar Paudel | https://github.com/bidhyasagar7
