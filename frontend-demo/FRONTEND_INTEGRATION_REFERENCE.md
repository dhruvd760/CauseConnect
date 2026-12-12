# Frontend-to-Backend API Integration Reference

All API calls are isolated in `src/services/` and routed through `src/lib/apiClient.ts` (`NEXT_PUBLIC_API_BASE_URL=http://localhost:8080/api/v1`).

| Frontend Feature / Page | Service File | Backend Endpoint(s) |
|---|---|---|
| Landing Page (`/`) | `publicService.ts`, `opportunityService.ts`, `ngoService.ts` | `GET /public/stats`, `GET /opportunities/upcoming`, `GET /ngos`, `GET /opportunities/completed` |
| Login (`/login`) | `authService.ts` | `POST /auth/login`, `GET /oauth2/authorization/google` |
| OAuth2 Callback (`/oauth2/redirect`) | `authService.ts` | `GET /auth/me` |
| Volunteer Registration (`/register`) | `authService.ts` | `POST /auth/register` |
| NGO Registration (`/register-ngo`) | `ngoService.ts` | `POST /ngos/register` |
| Opportunities Search (`/opportunities`) | `opportunityService.ts` | `GET /opportunities?status=&category=&city=&urgency=&ngoId=&keyword=` |
| Opportunity Details & Apply (`/opportunities/[id]`) | `opportunityService.ts`, `applicationService.ts` | `GET /opportunities/{id}`, `GET /volunteers/me/applications`, `POST /opportunities/{id}/apply` |
| Volunteer Dashboard (`/volunteer/dashboard`) | `participationService.ts`, `applicationService.ts`, `opportunityService.ts` | `GET /volunteers/me/dashboard`, `GET /volunteers/me/applications`, `GET /volunteers/me/participations`, `GET /opportunities/upcoming` |
| NGO Dashboard (`/ngo/dashboard`) | `ngoService.ts`, `opportunityService.ts`, `applicationService.ts`, `participationService.ts` | `GET /ngos/me`, `POST /opportunities`, `PATCH /opportunities/{id}/complete`, `GET /opportunities/{id}/applications`, `PATCH /applications/{id}/decision`, `GET /ngos/me/participations`, `PATCH /participations/{id}/attendance` |
| Emergency Rescue Cases (`/emergencies`) | `emergencyService.ts` | `POST /cases`, `GET /cases`, `PATCH /cases/{id}/status` |
| Profile & Settings (`/profile`) | `authService.ts` | `GET /auth/me`, `POST /auth/logout` |
