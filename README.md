# backfill

An online appointment system for dental clinics. Its goal is to refill cancelled slots by offering them to a suitable patient on the waitlist.

## Features

- Manage dentists, treatments, working hours and time off
- Compute free slots on a 15-minute grid
- Book and cancel appointments with clear rules
- Register and sign in, with separate patient and admin access
- Turkish, phone-friendly screens for patients and the clinic admin
- Demo mode with one-click accounts and fictional data that is reset daily

## How is double booking prevented?

1. Every booking locks the dentist's row first and reads the calendar only after that, so requests for the same dentist wait for each other.
2. A PostgreSQL `EXCLUDE` constraint rejects overlapping appointments even if the application code has a bug.

[`BookingServiceTest`](backend/src/test/java/com/backfill/appointment/BookingServiceTest.java) sends 20 simultaneous requests for the same slot: exactly one succeeds.

## Security

- Passwords are stored as BCrypt hashes. Sign-in returns a JWT that is valid for 60 minutes.
- Roles and ownership are checked in the backend. Someone else's appointment returns `404`, so its existence is not revealed.
- Errors use `ProblemDetail` with a stable `code`, such as `SLOT_TAKEN`.
- The signing key is read from the `JWT_SECRET` environment variable and is never stored in the repository.

## Running the app

You only need Docker.

```bash
cp .env.example .env   # set POSTGRES_PASSWORD and JWT_SECRET
docker compose up --build
```

- App: http://localhost:8080
- API docs: http://localhost:8080/swagger-ui.html

Demo mode is on by default. For real use set `DEMO_MODE=false`, plus `ADMIN_EMAIL` and `ADMIN_PASSWORD` to create the first administrator.

For frontend work, run `npm ci` and `npm start` in `frontend`. It serves http://localhost:4200 and forwards `/api` to port 8080.

## Running the tests

The backend tests need Java 21 and a running Docker, because they use a real PostgreSQL database.

```bash
cd backend && ./mvnw test
cd frontend && npm test
```

GitHub Actions runs both on every push and also builds the Docker image.

## Tech stack

Java 21, Spring Boot 4, Spring Data JPA, Spring Security (JWT), PostgreSQL, Flyway, Angular, Angular Material, JUnit, Testcontainers, Vitest, Docker, GitHub Actions
