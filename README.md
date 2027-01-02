# 🌊 PRAVAH: Urban Flood Nowcasting System

PRAVAH estimates flood risk for localities in Guwahati using rainfall forecasts and drainage capacity, and shows it on a web dashboard. Built for Smart India Hackathon 2026, problem statement SIH26085.

- **Live demo:** https://pravah-bice.vercel.app/
- **Backend API:** https://pravah-ergp.onrender.com

> **Prototype notice:** rainfall forecasts come from Open-Meteo. Water-level sensors, rainfall sensors, drainage capacities and base zone risks are hardcoded sample values. Do not use this for real emergency decisions.

## Features

- Flood-risk levels for 10 localities (`LOW`, `MEDIUM`, `MEDIUM_HIGH`, `HIGH`, `VERY_HIGH`)
- 7-day rainfall forecast, cached in memory for 30 minutes
- Alerts based on zone risk and simulated sensor readings
- Dashboard metrics and drainage data
- User registration and login with JWT, BCrypt password hashing and `CITIZEN` / `AUTHORITY` roles

## How it works

```text
Open-Meteo forecast ──> daily rainfall ──┐
Drainage capacity (sample) ──────────────┼──> risk rules ──> REST API ──> dashboard
Base zone risk (sample) ─────────────────┘
```

Risk is calculated with fixed threshold rules, not a machine-learning model.

## Tech stack

| Layer | Technology |
|---|---|
| Backend | Java 17, Spring Boot 4.1.1, Spring Security, Spring Data JPA |
| Database | PostgreSQL |
| Auth | JWT (jjwt) |
| Frontend | React 19, TypeScript, TanStack Start, Vite, Tailwind CSS, Leaflet |
| Weather data | Open-Meteo |

## Project structure

```text
PRAVAH/
├── src/main/java/com/pravah/
│   ├── config/       # Security, JWT filter, CORS
│   ├── controller/   # REST endpoints
│   ├── service/      # Risk, weather, sensors, alerts, auth
│   ├── model/        # Domain classes and User entity
│   ├── repository/   # Database access
│   ├── dto/          # Request and response bodies
│   └── exception/    # Error handling
├── frontend/         # React dashboard
├── Dockerfile
└── pom.xml
```

## Run the backend

You need Java 17 and PostgreSQL.

1. Create the database:

   ```sql
   CREATE DATABASE pravah_db;
   ```

2. Set the environment variables:

   | Variable | Required | Default |
   |---|---|---|
   | `DB_PASSWORD` | Yes | none |
   | `JWT_SECRET` | Yes | none (Base64, at least 32 bytes) |
   | `DB_URL` | No | `jdbc:postgresql://localhost:5432/pravah_db` |
   | `DB_USERNAME` | No | `postgres` |
   | `PORT` | No | `8081` |

   You can generate a secret with `openssl rand -base64 32`.

3. Start the server:

   ```bash
   ./mvnw spring-boot:run       # Windows: mvnw.cmd spring-boot:run
   ```

### With Docker

```bash
docker build -t pravah .
docker run -p 8081:8081 \
  -e DB_URL=jdbc:postgresql://host.docker.internal:5432/pravah_db \
  -e DB_PASSWORD=your_password \
  -e JWT_SECRET=your_base64_secret \
  pravah
```

On Linux, also add `--add-host=host.docker.internal:host-gateway`.

## Run the frontend

```bash
cd frontend
npm install
npm run dev
```

The frontend currently calls the deployed backend URL directly. To use a local backend, change the URLs in `frontend/src`. The backend allows browser requests only from `http://localhost:5173` and the live demo, so if Vite starts on another port, add it in `CorsConfig.java`.

## API

### Public

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Create a citizen account |
| POST | `/api/auth/login` | Get a JWT |
| GET | `/api/flood-zones` | Locality risk levels |
| GET | `/api/weather` | Raw hourly precipitation forecast |
| GET | `/api/rainfall` | Daily rainfall totals |
| GET | `/api/prediction?rainfall=55` | Risk level for a rainfall value in mm |
| GET | `/api/alerts` | Current alerts |
| GET | `/api/water-sensors` | Simulated water-level sensors |
| GET | `/api/rainfall-sensors` | Simulated rainfall sensors |
| GET | `/api/drainage` | Drainage capacity per locality |
| GET | `/api/dashboard-metrics` | Summary figures |

### Authentication

Register:

```json
{ "name": "Asha", "email": "asha@example.com", "password": "a-strong-password" }
```

Log in with `email` and `password`. The response contains a `message` and a `token`, valid for 24 hours. Send it to protected endpoints as:

```http
Authorization: Bearer <token>
```

`/api/admin/**` is reserved for the `AUTHORITY` role. No admin endpoints exist yet.

## Roadmap

- Handle weather API failures without treating them as zero rainfall
- Input validation and automated tests
- Login in the frontend and authority features
- Store zones and rainfall history in PostgreSQL
- Real sensor and municipal drainage data
- Automated flood alerts
- Redis and Kafka when scale and event flows call for them

## Developer

**Agrima Agarwal**, B.Tech Computer Science and Engineering
