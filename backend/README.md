# Happy Tails Alliance — Backend

Production-ready REST API backend for **Happy Tails Alliance**, a Volunteer, NGO, and Animal Rescue Management Portal built with **Java 21** and **Spring Boot 3.4.3**.

## Features
- **Stateless JWT Authentication** with SHA-256 hashed refresh token rotation and revocation.
- **Google OAuth2 Social Login** with automatic account linking and JWT redirect.
- **Google reCAPTCHA v3** protection for registration, login, and emergency rescue case submissions.
- **Role-Based Access Control & Ownership Validation** (`VOLUNTEER`, `NGO_ADMIN`, `CITIZEN`, `ADMIN`).
- **NGO & Opportunity Management** with dynamic filtering, pagination, upcoming/completed views, and impact summaries.
- **Volunteer Application & Capacity Control** with pessimistic locking and database unique constraints.
- **Participation Tracking & Volunteer Dashboard** with impact tiers (`NEWCOMER`, `COMMUNITY_HERO`, `GUARDIAN_ANGEL`), category breakdown, and 6-month trends.
- **Emergency Animal Rescue Cases** for public reporting and NGO triage.
- **Springdoc OpenAPI / Swagger UI** with JWT Bearer support.

## Technology Stack
| Component | Version / Technology |
|---|---|
| Java | 21 (LTS) |
| Spring Boot | 3.4.3 |
| Build Tool | Maven 3.9+ |
| Primary Database | PostgreSQL |
| Test Database | H2 (PostgreSQL compatibility mode) |
| Security | Spring Security + JJWT 0.12.6 + OAuth2 Client |
| API Docs | Springdoc OpenAPI 2.8.5 |
| Testing | JUnit 5 + Mockito + Spring MockMvc |

## Prerequisites
1. **Java 21** (`java -version` should show 21.x)
2. **Maven 3.9+** (`mvn -version`)
3. **PostgreSQL 15+** (for production / `dev` profile)

## Database Setup (PostgreSQL)
Open `psql` or pgAdmin and run:
```sql
CREATE DATABASE happy_tails_db;
```

## Environment Variables (Windows PowerShell)
Set these before running in production/default mode:
```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/happy_tails_db"
$env:DB_USERNAME="postgres"
$env:DB_PASSWORD="your_postgres_password"
$env:JWT_SECRET="your-256-bit-minimum-secret-key-at-least-32-chars"
$env:GOOGLE_CLIENT_ID="your-google-client-id"
$env:GOOGLE_CLIENT_SECRET="your-google-client-secret"
$env:RECAPTCHA_SECRET_KEY="your-recaptcha-v3-secret-key"
```

## Running the Backend (Windows PowerShell)

### 1. Run with `dev` profile (PostgreSQL + Demo Seed Data)
```powershell
cd "d:\Happy Tails\backend"
$env:DB_PASSWORD="your_postgres_password"
mvn spring-boot:run "-Dspring-boot.run.profiles=dev"
```

### 2. Run with `test` profile (In-Memory H2, no PostgreSQL needed)
```powershell
cd "d:\Happy Tails\backend"
mvn spring-boot:run "-Dspring-boot.run.profiles=test"
```

### 3. Run Automated Tests & Package
```powershell
cd "d:\Happy Tails\backend"
mvn clean test
mvn clean package
```

## Swagger UI & Postman
- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON:** `http://localhost:8080/v3/api-docs`
- **Postman Collection:** `backend/Happy_Tails_Alliance.postman_collection.json`

## Demo Credentials (`dev` profile only)
> Never use demo credentials in production.

| Role | Email | Password |
|---|---|---|
| NGO Admin (Happy Tails Alliance) | `admin@happytails.org` | `NgoAdmin123!` |
| NGO Admin (Paws & Care Foundation) | `admin@pawsandcare.org` | `NgoAdmin123!` |
| Volunteer (Community Hero - 12h) | `aarav@volunteer.org` | `Volunteer123!` |
| Volunteer | `priya@volunteer.org` | `Volunteer123!` |
| Volunteer | `rohan@volunteer.org` | `Volunteer123!` |

## Frontend Integration
See [API_INTEGRATION_GUIDE.md](./API_INTEGRATION_GUIDE.md) for complete Next.js/React integration details, token rotation, OAuth2 redirect handling, and JSON payloads.
