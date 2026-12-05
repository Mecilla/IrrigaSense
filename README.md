# IrrigaSense — Smart Irrigation Management API

Advanced Java Programming course project. A Spring Boot backend that manages
farms, fields, simulated soil moisture and irrigation history. It does not
connect to physical sensors or irrigation equipment.

## Technology

Java 21, Spring Boot 3.3, Maven, Spring Data JPA, PostgreSQL 16, Flyway,
Spring Security (HTTP Basic), OpenAPI/Swagger UI, PDFBox and JUnit.

## Running locally

Requirements: Java JDK 21 (Maven is included via the Maven Wrapper),
and Docker Desktop with Docker Compose. Alternatively use a local PostgreSQL
server with the database and user configured below.

1. In a terminal at the project root, start PostgreSQL:

   ```sh
   docker compose up -d
   docker compose ps
   ```

2. Wait until the PostgreSQL service is healthy. Build and run:

   ```sh
   ./mvnw clean package
   java -jar target/irrigasense-1.0.0.jar
   ```

   On Windows PowerShell, use `.\mvnw.cmd clean package` instead.
   Alternatively run `./mvnw spring-boot:run` or open `pom.xml` in IntelliJ
   and run IrrigaSenseApplication with JDK 21.

3. Open http://localhost:8080/swagger-ui.html, click **Authorize**, and
   enter one of the demo accounts below.

Flyway creates the schema and demo data automatically, and validates
migration versions on later starts. Data persists in a named Docker volume.

| Demo email | Password | Role |
|---|---|---|
| farmer@example.com | demo1234 | USER |
| other@example.com | demo1234 | USER |
| admin@example.com | demo1234 | ADMIN |

These are deliberately public local-demo credentials (BCrypt hashes in the
database). Do not expose the application publicly with this configuration.
HTTP Basic requires HTTPS in a production deployment, and the demo credentials
would need to be replaced. The project is a local coursework demonstration.

Database defaults: `jdbc:postgresql://localhost:5432/irrigasense`, username
`irrigasense`, password `irrigasense`. Override via the `DB_URL`, `DB_USER`
and `DB_PASSWORD` environment variables.

Stop the database without deleting its data: `docker compose down`.

## API

All API endpoints require credentials. USER accounts may access only resources
belonging to their own farms; ADMIN can access all resources and list users.
Field deletion also deletes its sensors, readings and irrigation events.

| Method | Route | Action |
|---|---|---|
| GET | /api/farms | List accessible farms |
| POST | /api/farms | Create a farm |
| GET | /api/farms/{id} | Read a farm |
| GET | /api/fields?page=0&limit=20&sort=name | Paginated fields |
| POST | /api/fields | Create a field |
| GET | /api/fields/{id} | Read a field |
| PUT | /api/fields/{id} | Update a field |
| DELETE | /api/fields/{id} | Delete a field |
| POST | /api/sensors | Register a sensor |
| GET | /api/fields/{id}/sensors | List sensors |
| POST | /api/fields/{id}/readings | Record a measurement |
| GET | /api/fields/{id}/readings | View measurements |
| GET | /api/fields/{id}/recommendation | Evaluate the latest measurement |
| POST | /api/fields/{id}/irrigation-events | Record an irrigation event |
| GET | /api/fields/{id}/irrigation-events | List irrigation events |
| GET | /api/fields/{id}/report.pdf | Download PDF |
| GET | /api/admin/users | List user accounts (ADMIN only) |

API documentation: http://localhost:8080/v3/api-docs and Swagger UI.

Example request bodies:

- Create farm: `{"name":"My Farm","location":"Budapest"}`
- Create/update field: `{"farmId":1,"name":"Pepper Field","cropType":"Pepper","areaM2":120,"thresholdPct":35}`
- Register sensor: `{"fieldId":1,"code":"MY-01"}`
- Record reading: `{"sensorId":1,"moisturePct":50,"recordedAt":"2026-12-05T12:00:00Z"}`
- Record irrigation event: `{"startedAt":"2026-12-05T13:00:00Z","durationMin":15,"status":"COMPLETED"}`

In a fresh database, demo field 1 belongs to the farmer and has a 35% threshold
and a 25% measurement, so its recommendation is IRRIGATION_NEEDED. The latest
reading is determined by timestamp (and ID if times match). If no reading exists,
the status is NO_DATA. At or above the threshold, it is SUFFICIENT_MOISTURE.

## Tests

Run `mvn test`. By default, integration tests use an in-memory H2 database in
PostgreSQL compatibility mode and apply the same Flyway migrations. Unit tests
cover the recommendation rule; HTTP integration tests cover CRUD, authorization,
pagination, new measurements and PDF output.

The GitHub Actions workflow uses a real PostgreSQL test database. To run locally
against PostgreSQL instead, set TEST_DB_URL, TEST_DB_USER and TEST_DB_PASSWORD
to point to a **separate fresh test database** and run `mvn test`.

## Domain model

See [the UML entity diagram](docs/domain-model.md). Six tables are used:
users, farms, fields, sensors, readings and irrigation_events. Foreign keys
connect the entities. The API separates DTOs from persistence entities so that
password hashes are not returned to clients.

## AI usage disclosure

ChatGPT was used to assist with project design, initial code generation, testing, troubleshooting, and documentation. I configured the development environment, built and ran the application locally, and manually verified the API functionality, including CRUD operations, pagination, authorization, irrigation recommendations, and PDF generation.
