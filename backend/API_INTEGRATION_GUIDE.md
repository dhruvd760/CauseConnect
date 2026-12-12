# Happy Tails Alliance — Frontend API Integration Guide

This guide explains how the Next.js/React frontend (`http://localhost:3000`) integrates with the standalone Spring Boot backend (`http://localhost:8080/api/v1`).

## 1. Base Configuration & CORS

- **API Base URL:** `http://localhost:8080/api/v1`
- **CORS Allowed Origin:** `http://localhost:3000` (configurable via `CORS_ALLOWED_ORIGINS`)
- **Allowed Headers:** `Authorization`, `Content-Type`, `X-Recaptcha-Token`
- **Swagger UI:** `http://localhost:8080/swagger-ui.html`

## 2. Authentication & Token Handling

### Access & Refresh Tokens
- **Access Token:** JWT valid for 24 hours (`86400000` ms). Send in `Authorization: Bearer <accessToken>`.
- **Refresh Token:** Opaque token stored as a SHA-256 hash in the database (valid for 7 days). When the access token expires (HTTP `401`), call `POST /api/v1/auth/refresh`. Each refresh rotates the refresh token (the old one is immediately revoked).
- **Logout:** Call `POST /api/v1/auth/logout` with `{ "refreshToken": "..." }` and clear tokens from client storage.

### Google reCAPTCHA v3 Header
When `recaptcha.enabled=true` (production), the following `POST` endpoints require the `X-Recaptcha-Token` header:
- `POST /api/v1/auth/register`
- `POST /api/v1/auth/login`
- `POST /api/v1/ngos/register`
- `POST /api/v1/cases`

In `dev` and `test` profiles, `recaptcha.enabled` defaults to `false`.

---

## 3. Endpoint Reference & JSON Examples

### 3.1 Volunteer Registration
`POST /api/v1/auth/register`

**Request:**
```json
{
  "fullName": "Aarav Mehta",
  "email": "aarav@volunteer.org",
  "password": "Volunteer123!",
  "phone": "+91-9811122233",
  "role": "VOLUNTEER",
  "skills": "Dog Handling, First Aid",
  "city": "Mumbai",
  "latitude": 19.0760,
  "longitude": 72.8777,
  "availableForRescue": true
}
```

**Response (`201 Created`):**
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
  "refreshToken": "raw-refresh-token-string...",
  "tokenType": "Bearer",
  "expiresInMs": 86400000,
  "user": {
    "id": 1,
    "fullName": "Aarav Mehta",
    "email": "aarav@volunteer.org",
    "phone": "+91-9811122233",
    "provider": "LOCAL",
    "role": "VOLUNTEER",
    "skills": "Dog Handling, First Aid",
    "city": "Mumbai",
    "latitude": 19.076,
    "longitude": 72.8777,
    "availableForRescue": true,
    "createdAt": "2026-12-12T11:30:00"
  }
}
```

### 3.2 Volunteer / NGO Login
`POST /api/v1/auth/login`

**Request:**
```json
{
  "email": "aarav@volunteer.org",
  "password": "Volunteer123!"
}
```
**Response (`200 OK`):** Same `AuthResponse` structure as registration. Check `user.role` (`VOLUNTEER`, `NGO_ADMIN`, `CITIZEN`, `ADMIN`) to route the user to the appropriate dashboard.

### 3.3 Google OAuth2 Login
1. Direct the user's browser to:
   `http://localhost:8080/oauth2/authorization/google`
2. After Google authentication, the backend creates/links the user (default role `VOLUNTEER`) and redirects to:
   `http://localhost:3000/oauth2/redirect?token=<jwt>`
3. Read `token` from the query string, store it, and call `GET /api/v1/auth/me` with `Authorization: Bearer <token>` to load the user profile.

### 3.4 NGO Registration
`POST /api/v1/ngos/register`

**Request:**
```json
{
  "adminFullName": "Ananya Deshmukh",
  "adminEmail": "admin@happytails.org",
  "password": "NgoAdmin123!",
  "adminPhone": "+91-9820011223",
  "organizationName": "Happy Tails Alliance",
  "registrationNumber": "NGO-MH-2021-001",
  "missionStatement": "Rescuing and rehoming street animals.",
  "description": "Full organization description...",
  "contactEmail": "contact@happytails.org",
  "contactPhone": "+91-9820011223",
  "websiteUrl": "https://happytails.org",
  "address": "14 Carter Road, Bandra West",
  "city": "Mumbai"
}
```
**Response (`201 Created`):** Returns `accessToken`, `refreshToken`, `user`, and `ngo` object.

### 3.5 Opportunity Listing & Filtering
- **Dynamic Search:** `GET /api/v1/opportunities?status=UPCOMING&category=RESCUE_OPERATION&city=Mumbai&urgency=EMERGENCY&ngoId=1&keyword=stray&page=0&size=12&sort=startDateTime,asc`
- **Upcoming:** `GET /api/v1/opportunities/upcoming?page=0&size=12`
- **Completed Initiatives:** `GET /api/v1/opportunities/completed?page=0&size=12`
- **Details:** `GET /api/v1/opportunities/{id}`

### 3.6 Application Submission (Volunteer)
`POST /api/v1/opportunities/{opportunityId}/apply` (Requires `VOLUNTEER` JWT)

**Request:**
```json
{
  "motivationNote": "I have experience with dog rescue and first aid."
}
```
**Response (`201 Created`):** Returns `VolunteerApplicationResponse` with `status: "PENDING"`.

### 3.7 Application Approval / Rejection (NGO_ADMIN)
`PATCH /api/v1/applications/{applicationId}/decision` (Requires `NGO_ADMIN` JWT)

**Request:**
```json
{
  "decision": "ACCEPTED",
  "notes": "Application approved."
}
```
When `ACCEPTED`, a `ParticipationRecord` is automatically created with `attendanceStatus: "REGISTERED"` and `hoursLogged: 0.0`.

### 3.8 Volunteer Dashboard
`GET /api/v1/volunteers/me/dashboard` (Requires `VOLUNTEER` JWT)

**Response (`200 OK`):**
```json
{
  "totalHoursContributed": 12.0,
  "completedActivitiesCount": 2,
  "upcomingActivitiesCount": 1,
  "pendingApplicationsCount": 0,
  "impactTier": "COMMUNITY_HERO",
  "hoursByCategory": {
    "RESCUE_OPERATION": 6.0,
    "SHELTER_CARE": 0.0,
    "MEDICAL_AID": 0.0,
    "ADOPTION_DRIVE": 6.0,
    "AWARENESS": 0.0
  },
  "monthlyHoursTrend": [
    { "month": "2026-07", "hours": 0.0 },
    { "month": "2026-08", "hours": 0.0 },
    { "month": "2026-09", "hours": 0.0 },
    { "month": "2026-10", "hours": 0.0 },
    { "month": "2026-11", "hours": 6.0 },
    { "month": "2026-12", "hours": 6.0 }
  ],
  "recentCompletedActivities": [
    {
      "opportunityId": 6,
      "opportunityTitle": "Weekend Adoption & Vaccination Fair",
      "ngoName": "Paws & Care Foundation",
      "completedAt": "2026-12-02T17:30:00",
      "hoursContributed": 6.0,
      "ngoFeedback": "Helped onboard 4 adoptive families.",
      "category": "ADOPTION_DRIVE"
    }
  ]
}
```

### 3.9 NGO Participation Records & Opportunity Completion
- **List NGO Participations:** `GET /api/v1/ngos/me/participations`
- **Complete Opportunity:** `PATCH /api/v1/opportunities/{id}/complete` with optional `{ "verifiedHours": 5.0, "feedback": "Great team!" }`

### 3.10 Emergency Rescue Case Reporting
`POST /api/v1/cases` (Public, reCAPTCHA protected in production)

**Request:**
```json
{
  "animalType": "Dog",
  "description": "Injured stray dog near metro gate 2",
  "locationAddress": "Andheri West Metro Gate 2",
  "city": "Mumbai",
  "latitude": 19.1197,
  "longitude": 72.8464,
  "contactName": "Riya Sen",
  "contactPhone": "+91-9876543210",
  "urgency": "EMERGENCY"
}
```

### 3.11 Public Landing Page Statistics
`GET /api/v1/public/stats`

**Response (`200 OK`):**
```json
{
  "totalVolunteers": 3,
  "verifiedNgosCount": 2,
  "completedInitiativesCount": 2,
  "totalHoursServed": 12.0
}
```

## 4. Error Format (RFC 7807 ProblemDetail)
All errors return JSON with `status`, `title`, `detail`, `instance`, and `timestamp` (plus `errors` map for validation failures).
