# Critter Chronologer

Critter Chronologer is a Spring Boot scheduling service for a small animal-care business. It supports customers, pets, employees, employee availability, and care schedules that connect employees, pets, dates, and requested activities.

## Run the Application

Update `src/main/resources/application.properties` with your local MySQL username and password, then run:

```bash
mvn spring-boot:run
```

The app starts on port `8082`. A quick smoke endpoint is available at:

```text
http://localhost:8082/test
```

## Run Tests

Unit and functional tests use the H2 in-memory database configured in `src/test/resources/application.properties`.

```bash
mvn test
```

## Project Layout

- `pet`: pet DTOs, pet enum, and pet REST controller
- `user`: customer and employee DTOs, employee skill enum, and user REST controller
- `schedule`: schedule DTO and schedule REST controller
- `entity`: JPA entities for customers, pets, employees, and schedules
- `repository`: Spring Data JPA repositories
- `service`: transaction boundaries and domain coordination logic
