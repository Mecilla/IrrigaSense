# Development verification (2026-12-05)

The Java application was compiled and packaged using Java 21 and Maven 3.9.9.

- PostgreSQL 16.6: 11 tests run, 0 failures, 0 errors, 0 skipped.
- H2 (PostgreSQL compatibility mode): 11 tests run, 0 failures, 0 errors, 0 skipped.
- Spring Boot executable JAR packaging: BUILD SUCCESS.
- Live HTTP smoke check using the packaged JAR and PostgreSQL:
  - OpenAPI exposed 17 operations.
  - Farmer's farm, sensors and irrigation history returned JSON.
  - Demo field with 25% moisture and 35% threshold returned IRRIGATION_NEEDED.
  - Field report returned a PDF with the expected PDF signature.

These checks were performed in the development environment, not yet on the
student's laptop. Run the README instructions to verify the local setup before
submission.
