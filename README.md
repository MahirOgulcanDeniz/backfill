# backfill

An online appointment system for dental clinics. Its goal is to refill cancelled slots by offering them to a suitable patient on the waitlist.

## Features

- Manage dentists, treatments, working hours and time off
- Compute free slots on a 15-minute grid
- Book and cancel appointments with clear rules

## How is double booking prevented?

1. Every booking locks the dentist's row first and reads the calendar only after that, so requests for the same dentist wait for each other.
2. A PostgreSQL `EXCLUDE` constraint rejects overlapping appointments even if the application code has a bug.

[`BookingServiceTest`](backend/src/test/java/com/backfill/appointment/BookingServiceTest.java) sends 20 simultaneous requests for the same slot: exactly one succeeds.

## Running the tests

You need Java 21 and a running Docker. The tests use a real PostgreSQL database.

```bash
cd backend
./mvnw test
```

## Tech stack

Java 21, Spring Boot 4, Spring Data JPA, PostgreSQL, Flyway, JUnit, Testcontainers
