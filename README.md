# GridGuard

![CI](https://github.com/Kasak1301/gridguard/actions/workflows/ci.yml/badge.svg)



A REST API for monitoring the health of motors and transformers. Users register their machines, send sensor readings (vibration, current, temperature) and get alerts when a reading crosses a threshold.

## Features

- JWT-based registration and login
- Each user can access only their own machines
- Reading history with time-range filtering
- Automatic WARNING and CRITICAL alerts
- PostgreSQL schema versioned with Flyway

**Tech stack:** Java 21, Spring Boot, Spring Security, Spring Data JPA, PostgreSQL 16, Flyway, Docker Compose, Maven

## Alert rules

| Metric | WARNING | CRITICAL |
|---|---|---|
| Vibration (mm/s) | 4.5 or more | 7.0 or more |
| Temperature (°C) | 75 or more | 90 or more |
| Current (% of rated) | above 110% | above 125% |

Current alerts apply only to machines with a `ratedCurrent` (in amps). The thresholds are fixed demo values; an ML-based model is planned. 

## Run locally

API docs (Swagger UI): http://localhost:8080/swagger-ui.html

You need Java 21 and Docker. The commands below are for Windows PowerShell.

```powershell
git clone https://github.com/Kasak1301/gridguard.git
cd gridguard

$env:DB_PASSWORD="choose-a-database-password"
$env:JWT_SECRET="choose-a-random-secret-of-32-or-more-characters"
$env:SPRING_PROFILES_ACTIVE="postgres"

docker compose up -d
.\mvnw spring-boot:run
```

The API runs at `http://localhost:8080`. PostgreSQL is exposed on port 5433.

## API

| Method | Endpoint | Description |
|---|---|---|
| GET | `/health` | Health check |
| POST | `/auth/register` | Create an account (password: 8 to 72 characters) |
| POST | `/auth/login` | Get an access token |
| GET | `/auth/me` | Current user |
| POST | `/machines` | Add a machine (`type`: `motor` or `transformer`) |
| GET | `/machines` | List your machines |
| POST | `/machines/{id}/readings` | Submit a reading |
| GET | `/machines/{id}/readings` | List readings (optional `from`, `to` in ISO-8601) |
| GET | `/machines/{id}/alerts` | List alerts, newest first |

Send the token as `Authorization: Bearer <accessToken>`.

## Example

Run this in a second PowerShell window while the app is running.

```powershell
$base = "http://localhost:8080"
$cred = @{ email = "demo@example.com"; password = "password123" } | ConvertTo-Json

Invoke-RestMethod "$base/auth/register" -Method Post -ContentType "application/json" -Body $cred
$token = (Invoke-RestMethod "$base/auth/login" -Method Post -ContentType "application/json" -Body $cred).accessToken
$auth = @{ Authorization = "Bearer $token" }

$machine = @{ name = "Pump Motor 1"; type = "motor"; location = "Lab A" } | ConvertTo-Json
$id = (Invoke-RestMethod "$base/machines" -Method Post -Headers $auth -ContentType "application/json" -Body $machine).id

$reading = @{ vibration = 7.4; current = 12.5; temperature = 80 } | ConvertTo-Json
Invoke-RestMethod "$base/machines/$id/readings" -Method Post -Headers $auth -ContentType "application/json" -Body $reading

Invoke-RestMethod "$base/machines/$id/alerts" -Headers $auth
```

This reading creates one CRITICAL vibration alert and one WARNING temperature alert. If you run the example again, registration returns `409 Conflict` because the account already exists; the other steps still work.

## Tests

In a window where `SPRING_PROFILES_ACTIVE` is not set:

```powershell
.\mvnw clean test
```
