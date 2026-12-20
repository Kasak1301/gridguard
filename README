# GridGuard

A REST API for monitoring the health of electrical machines. Register motors and transformers, send sensor readings (vibration, current, temperature), and get automatic fault alerts.

Built with Java 21 and Spring Boot, with stateless JWT authentication and per-user data isolation.

## Features

- **Account system**: register, log in, and receive a signed JWT (valid for 1 hour)
- **Machine registry**: each user manages their own motors and transformers
- **Sensor readings**: submit vibration, current and temperature readings, and query them by time range
- **Automatic fault detection**: every saved reading is checked against limits, and a `WARNING` or `CRITICAL` alert is created in the same transaction
- **Data isolation**: users can only ever see their own machines, readings and alerts

## Tech stack

| Area | Technology |
|---|---|
| Language / framework | Java 21, Spring Boot 4.2.1 |
| API | Spring Web (REST), Bean Validation |
| Persistence | Spring Data JPA (Hibernate), H2 in-memory (development) |
| Security | Spring Security, stateless JWT (HS256), BCrypt password hashing |
| Build | Maven (wrapper included) |

## Architecture

```
Client ──HTTP──▶ Controller ──▶ Service ──▶ Repository ──▶ Database
                    │              │
                    │              └─ fault detection (on every saved reading)
                    └─ DTOs in / out (entities never leave the service layer)
```

- **Layered structure**: controller, service and repository layers, with separate entity and DTO classes so the database model never leaks into API responses.
- **Stateless auth**: JWT handled through Spring Security's built-in resource server support, so there is no session storage and no extra JWT library.
- **Ownership checks**: machines are looked up by id *and* owner. Another user's machine returns `404`, not `403`, so its existence is never revealed.
- **Time handling**: timestamps are stored as UTC `Instant` values. The range query defaults to all time when `from` and `to` are omitted.

## Data model

| Table | Columns |
|---|---|
| `users` | id, email (unique), password hash, created_at |
| `machines` | id, owner (user), name, type (`MOTOR` / `TRANSFORMER`), location |
| `readings` | id, machine, recorded_at, vibration, current_amps, temperature (indexed on machine and time) |
| `alerts` | id, machine, reading, severity (`WARNING` / `CRITICAL`), message, created_at |

## API endpoints

| Method | Path | Auth | Purpose |
|---|---|---|---|
| POST | `/auth/register` | No | Create an account |
| POST | `/auth/login` | No | Get a JWT access token |
| GET | `/auth/me` | Yes | Current user |
| POST | `/machines` | Yes | Register a machine |
| GET | `/machines` | Yes | List my machines |
| POST | `/machines/{id}/readings` | Yes | Submit a sensor reading |
| GET | `/machines/{id}/readings?from=&to=` | Yes | Readings in a time range |
| GET | `/machines/{id}/alerts` | Yes | Alerts for a machine, newest first |
| GET | `/health` | No | Health check |

## Getting started

**Requirements:** JDK 21. Maven is not needed, since the wrapper is included.

```bash
git clone https://github.com/Kasak1301/gridguard.git
cd gridguard
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
```

The API starts on `http://localhost:8080`. The H2 database is in-memory, so data is reset on every restart.

## Try it

```bash
# 1. Register and log in
curl -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"me@example.com","password":"changeme123"}'

curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"me@example.com","password":"changeme123"}'
# → copy the token from the response
export TOKEN="<paste token here>"

# 2. Register a machine
curl -X POST http://localhost:8080/machines \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"name":"Pump Motor 1","type":"MOTOR","location":"Plant A"}'

# 3. Submit a reading (use the machine id from step 2)
curl -X POST http://localhost:8080/machines/1/readings \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"vibration":8.2,"currentAmps":14.5,"temperature":95}'

# 4. See the alerts it triggered
curl http://localhost:8080/machines/1/alerts \
  -H "Authorization: Bearer $TOKEN"
```

A reading with vibration `8.2` and temperature `95` currently produces two `CRITICAL` alerts.

> **Note:** the fault limits are placeholder values for now. They are not yet based on industry standards, so do not use this for real equipment.

## Roadmap

- [x] JWT authentication and per-user data isolation
- [x] Machines, readings and alerts
- [x] Rule-based fault detection
- [ ] JUnit tests for authentication and the reading-to-alert flow
- [ ] PostgreSQL with Docker Compose
- [ ] Replace placeholder limits with standards-based thresholds (e.g. ISO 20816 for vibration)
- [ ] Anomaly-detection model to complement fixed thresholds
- [ ] Dashboard

## License

MIT
