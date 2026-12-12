# Happy Tails Alliance — Temporary Demonstration Frontend

A clean, responsive **Next.js (TypeScript + Tailwind CSS)** temporary frontend built in `frontend-demo/` to demonstrate the **Happy Tails Alliance** backend.

> **Note:** The `backend/` directory was not modified, and the future `frontend/` directory was not created.

## Tech Stack
- **Next.js 15** (App Router) + **React 19**
- **TypeScript**
- **Tailwind CSS**
- **Lucide React**

## Running on Windows (PowerShell)

```powershell
cd "d:\Happy Tails\frontend-demo"
npm install
npm run dev
```

Open **http://localhost:3000** in your browser.

## Demo Mode vs. Real Backend Mode

- **Demo Mode (Default):** Enabled by `NEXT_PUBLIC_DEMO_MODE=true` in `.env.local` or via the **Demo Banner** toggle at the top of any page. Uses in-memory sample data (`src/data/mockData.ts` & `src/data/demoStore.ts`) so you can demonstrate every page without PostgreSQL or Spring Boot running. Changes in Demo Mode are clearly marked and never pretend to persist to PostgreSQL.
- **Real API Mode:**
  1. Start the Spring Boot backend on port `8080` (e.g., `.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=test"` or `dev`).
  2. Click **"Switch to Real API Mode"** in the top banner (or set `NEXT_PUBLIC_DEMO_MODE=false` in `.env.local`).
  3. Sign in with real credentials (or `dev` seed credentials) to interact with `http://localhost:8080/api/v1`.

## Integrated Backend Endpoints
- `POST /api/v1/auth/register`, `POST /api/v1/auth/login`, `POST /api/v1/auth/refresh`, `POST /api/v1/auth/logout`, `GET /api/v1/auth/me`
- `GET /oauth2/authorization/google` & `/oauth2/redirect?token=<jwt>`
- `POST /api/v1/ngos/register`, `GET /api/v1/ngos`, `GET /api/v1/ngos/me`, `PUT /api/v1/ngos/{id}`, `GET /api/v1/ngos/me/participations`
- `GET /api/v1/opportunities`, `GET /api/v1/opportunities/upcoming`, `GET /api/v1/opportunities/completed`, `GET /api/v1/opportunities/{id}`, `POST /api/v1/opportunities`, `PATCH /api/v1/opportunities/{id}/complete`
- `POST /api/v1/opportunities/{id}/apply`, `GET /api/v1/volunteers/me/applications`, `GET /api/v1/opportunities/{id}/applications`, `PATCH /api/v1/applications/{id}/decision`
- `GET /api/v1/volunteers/me/participations`, `PATCH /api/v1/participations/{id}/hours`, `PATCH /api/v1/participations/{id}/attendance`, `GET /api/v1/volunteers/me/dashboard`
- `GET /api/v1/public/stats`
- `POST /api/v1/cases`, `GET /api/v1/cases`, `PATCH /api/v1/cases/{id}/status`

## Missing Backend Endpoints (Documented)
- `POST /api/v1/auth/forgot-password` / reset-password flow (shown as a demo-only preview on `/forgot-password`).
- `PUT /api/v1/auth/me` for updating volunteer/citizen profile fields (profile page displays live `/auth/me` data and notes this limitation).
