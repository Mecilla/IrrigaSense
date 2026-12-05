# Demo checklist (10 minutes)

## Setup before the presentation

- Start PostgreSQL with Docker Compose.
- Run the application and open Swagger UI.
- Authorize as farmer@example.com / demo1234.
- For a fresh database, field 1 is Tomato Field with threshold 35% and moisture 25%.

## Suggested live sequence

1. GET /api/farms and GET /api/fields (show records, pagination and sort).
2. POST /api/fields to create a new field, GET it by ID, PUT to update it, and DELETE it.
3. GET /api/fields/1/recommendation (expected IRRIGATION_NEEDED in the initial data).
4. POST a measurement for sensor 1 with moisturePct 50 and a timestamp later than existing readings.
5. GET the recommendation again (expected SUFFICIENT_MOISTURE).
6. Create or list an irrigation event; download /api/fields/1/report.pdf.
7. GET /api/fields/2 as farmer (403); switch to admin@example.com / demo1234 and retry (200).
8. Explain the UML, the controller/service/repository layers, Flyway migrations and the automated tests.

## Important class responsibilities

- IrrigaSenseApplication: starts the Spring Boot application.
- IrrigationController: maps HTTP requests and validates input DTOs.
- IrrigationService: business logic and ownership checks.
- Repositories: Spring Data JPA queries for the database.
- IrrigationRule: threshold comparison.
- SecurityConfig: HTTP Basic and role rules.
- PdfReport: PDF generation.
- V1__schema.sql / V2__demo_data.sql: schema and seed data.
