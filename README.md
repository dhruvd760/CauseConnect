# Happy Tails Alliance — Volunteer & NGO Management Portal (CauseConnect)

Spring Boot 3 (Java 17) RESTful backend connecting animal rescue NGOs, volunteers, and citizens for rescue operations, shelter care, medical aid, adoption drives, and emergency case reporting.

---

## Tech Stack

- **Java 17**, **Spring Boot 3.5.x**
- **Spring Web**, **Spring Validation**, **Spring Data JPA**
- **Spring Security** (Stateless JWT + Google OAuth2 Client + Google reCAPTCHA v3 filter)
- **PostgreSQL** (production/default) & **H2** (in-memory `dev` and `test` profiles)
- **Springdoc OpenAPI / Swagger UI** (`/swagger-ui.html`)
- **JUnit 5**, **Mockito**, **MockMvc**

---

## Environment Variables

Configure the following environment variables for production or PostgreSQL runs:

| Variable | Description | Default (if unset) |
| --- | --- | --- |
| `DB_URL` | PostgreSQL JDBC URL | `jdbc:postgresql://localhost:5432/happytails` |
| `DB_USERNAME` | Database username | `postgres` |
| `DB_PASSWORD` | Database password | `postgres` |
| `JWT_SECRET` | Base64 or raw HMAC-SHA256 secret (32+ bytes) | Dev placeholder |
| `GOOGLE_CLIENT_ID` | Google OAuth2 client ID | `placeholder-google-client-id` |
| `GOOGLE_CLIENT_SECRET` | Google OAuth2 client secret | `placeholder-google-client-secret` |
| `RECAPTCHA_SECRET_KEY` | Google reCAPTCHA v3 secret key | `placeholder-recaptcha-secret-key` |
| `RECAPTCHA_ENABLED` | Enable/disable reCAPTCHA verification (`true`/`false`) | `true` (`false` in `dev`) |
| `CORS_ALLOWED_ORIGINS` | Comma-separated allowed frontend origins | `http://localhost:3000` |
| `OAUTH2_REDIRECT_URI` | Frontend redirect URI after Google OAuth2 login | `http://localhost:3000/oauth2/redirect` |

---

## Running Locally

### Option 1: Development Profile (H2 In-Memory + Seed Data)

No external database or reCAPTCHA keys are required. The `dev` profile uses H2 in PostgreSQL compatibility mode, disables reCAPTCHA verification, and runs `DataSeeder` to populate:
- 2 verified NGOs (**Happy Tails Alliance** and **Paws & Whiskers Care Foundation**)
- 3 volunteers
- 4 upcoming opportunities (including an urgent stray rescue case) and 2 completed initiatives
- Sample applications, participation records, and an emergency case

1. Start the application with the `dev` profile:
   ```powershell
   .\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
   ```
2. Access the API and tools:
   - **Swagger UI**: `http://localhost:8080/swagger-ui.html`
   - **OpenAPI JSON**: `http://localhost:8080/v3/api-docs`
   - **H2 Console**: `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:happytails`, user: `sa`, empty password)
   - **Actuator Health**: `http://localhost:8080/actuator/health`

Seeded `dev` login password for all sample accounts is `HappyTails123!`:
- NGO Admin (Happy Tails Alliance): `admin@happytails.org`
- NGO Admin (Paws & Whiskers Care Foundation): `admin@pawscare.org`
- Volunteer: `priya.volunteer@example.com`

### Option 2: PostgreSQL Profile (Default / Production)

1. Create a PostgreSQL database (e.g., `happytails`).
2. Export the required environment variables:
   ```powershell
   $env:DB_URL="jdbc:postgresql://localhost:5432/happytails"
   $env:DB_USERNAME="postgres"
   $env:DB_PASSWORD="your-db-password"
   $env:JWT_SECRET="replace-with-a-strong-256-bit-secret"
   $env:GOOGLE_CLIENT_ID="your-google-client-id"
   $env:GOOGLE_CLIENT_SECRET="your-google-client-secret"
   $env:RECAPTCHA_SECRET_KEY="your-recaptcha-secret-key"
   ```
3. Run the application:
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

---

## Running Tests

Run the full JUnit 5 + Mockito unit test suite and `@SpringBootTest` + `MockMvc` integration smoke test (uses `src/test/resources/application-test.yml` with H2):

```powershell
.\mvnw.cmd test
```

---

## Key API Endpoints

- **Auth**: `POST /api/v1/auth/register`, `POST /api/v1/auth/login`, `POST /api/v1/auth/refresh`, `GET/PUT /api/v1/auth/me`
- **Public Stats**: `GET /api/v1/public/stats`
- **NGOs**: `POST /api/v1/ngos/register`, `GET /api/v1/ngos`, `GET /api/v1/ngos/{id}`, `GET /api/v1/ngos/me`, `GET /api/v1/ngos/me/opportunities`, `GET /api/v1/ngos/me/participations`, `PUT /api/v1/ngos/{id}`
- **Opportunities**: `GET /api/v1/opportunities`, `GET /api/v1/opportunities/upcoming`, `GET /api/v1/opportunities/completed`, `GET /api/v1/opportunities/{id}`, `POST /api/v1/opportunities`, `PUT /api/v1/opportunities/{id}`, `POST /api/v1/opportunities/{id}/complete`
- **Applications**: `POST /api/v1/opportunities/{id}/apply`, `GET /api/v1/opportunities/{id}/applications`, `PATCH /api/v1/applications/{id}/decision`, `POST /api/v1/applications/{id}/withdraw`
- **Volunteer Portal**: `GET /api/v1/volunteers/me/dashboard`, `GET /api/v1/volunteers/me/applications`, `GET /api/v1/volunteers/me/participations`
- **Participations**: `PATCH /api/v1/participations/{id}/hours` (also `PATCH /api/v1/participations/{id}`)
- **Emergency Cases**: `POST /api/v1/emergencies`, `GET /api/v1/emergencies`, `GET /api/v1/emergencies/{id}`, `POST /api/v1/emergencies/{id}/claim`, `POST /api/v1/emergencies/{id}/resolve`
