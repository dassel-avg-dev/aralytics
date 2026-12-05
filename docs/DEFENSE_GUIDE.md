# DEFENSE_GUIDE.md — Aralytics Panel Cheat Sheet

Quick reference for the live panel demo. Based on the current codebase (branch `feat/admin-portal`, PostgreSQL + Flyway, Spring Boot + React/Vite).

## 5 Presentation Screens (demo flow)

### 1) Landing Page (`/`)
- **What to show:** Hero/preview, “Activate School Key” CTA, pilot inquiry section.
- **Expected behavior:** “Activate School Key” routes to `/register` (Student tab default). “Start Free Classroom Pilot” / inquiry links go to the landing pilot form (`#pilot-signup`).
- **Demo note:** Pilot form submits to `POST /api/public/pilot-inquiry`.

### 2) Unified Login (`/login`)
- **What to show:** Student / Teacher tab toggle, sign-in form.
- **Payload (real API):** `POST /api/auth/login` with `{ identifier, password }`.
- **Redirect (by backend role):** `STUDENT` -> `/student/dashboard`, `TEACHER` -> `/teacher/dashboard`.
- **Error case:** Wrong password/unknown account shows a visible inline error (no crash).
- **Demo creds (dev,seed):** Student `miguel@school.edu.ph` / `student123`; Teacher `maria.santos@university.edu.ph` / `teacher123`.

### 3) Student Activation Step 1 — Verify Key (`/register`, Student tab)
- **What to show:** Institution Code + Access Key verification.
- **Demo key:** `STJUDE-MNL-2025` / `KEY-8821-PY` (“Fill Demo Key” in dev only).
- **API:** `POST /api/auth/verify-key` with `{ institutionCode, accessKey, role: "STUDENT" }`.
- **Expected behavior:** Valid key returns an activation token and moves to Step 2; invalid key shows a clear error. Verify button is disabled while request is in flight (prevents double-submit).

### 4) Student Activation Step 2 — Set Credentials (`/register`)
- **What to show:** Full name, email, password + confirm, consent, complete registration.
- **API:** `POST /api/auth/activate` with `{ activationToken, fullName, email, password }`.
- **Expected behavior:** Activation token from Step 1 is reused; success saves session and redirects by role. Password rule enforced (8+ chars and at least 1 number); mismatch/invalid input shows clear error.
- **Edge case handled:** Expired/invalid activation token returns user to re-verify.

### 5) Teacher Activation Step 1 — Verify Faculty PIN (`/register`, Teacher tab)
- **What to show:** “Faculty Registration PIN” label (not student access key).
- **Demo PIN:** `STJUDE-MNL-2025` / `FAC-2025-DEPED` (“Fill Demo Key” in dev only).
- **API:** `POST /api/auth/verify-key` with `{ institutionCode, accessKey, role: "TEACHER" }` (`accessKey` field carries the faculty PIN).
- **Expected behavior:** Valid PIN returns activation token and moves to Step 2; backend validates institution code + key/PIN + role.

## Architecture Decisions

- **PostgreSQL + Flyway:** PostgreSQL is the only supported database. Flyway migrations (`V1`-`V8`) manage schema; `dev,seed` loads demo data, `prod` is schema-only. This keeps local/demo/prod schema consistent and reviewable.
- **JWT (stateless auth):** Login/activation issue signed JWTs (HS256). Backend validates JWT on each request via `JwtFilter`; role checks are enforced server-side (403/forbidden path handled). Token version (`tokenVersion`) is stored in DB for invalidation on password reset/change flows.
- **React SPA + Spring Boot API:** Frontend (React/Vite) calls REST API (`/api/...`). Role-based UI routing is backed by backend role/authorization, not frontend-only trust.
- **Flyway migration history:** Legacy pre-PostgreSQL migration scripts are kept under `backend/src/main/resources/db/migration_mysql_legacy/` for reference only (not on Flyway classpath).

## Security Hardening (implemented)

- **Rate limiting (brute-force guard):** In-memory attempt limits on auth endpoints (login/verify-key/forgot/reset) with per-IP+identifier/keying rules; returns 429 when exceeded. `shortcut:` per-process/in-memory (resets on restart; not shared across instances).
- **JWT revocation:** Logout revokes the current JWT JTI (denylist checked by filter). Password reset/change flows bump token version for DB-backed invalidation.
- **Hashed reset tokens:** Password reset tokens are stored as SHA-256 hashes (raw token emailed); reset lookup is locked/atomic and token is consumed before password update.
- **Duplicate-submit conflict mapping:** Quiz/answer submission maps DB unique-constraint conflicts (`SQLState 23505`) to HTTP 409 “already submitted” (no 500).
- **Atomic/safe auth flows:** Activation verifies key + role + institution; activation token is one-time pending state; duplicate emails/user conflicts handled cleanly.
- **Production guard:** `ProductionConfigGuard` blocks unsafe prod startup (e.g., missing/blank/dev-default JWT secret in prod, prod+seed misconfig).
- **Admin mockup gated:** `/admin` portal is frontend-only and DEV-gated (`import.meta.env.DEV`), lazy-loaded in frontend; no backend admin API.

## Known Limits (say this honestly if asked)

- JWT denylists and activation tokens are in-memory and reset on backend restart.
- Auth rate limiter is in-memory per backend process (not distributed).
- Admin portal is a DEV-only frontend mockup (no real admin backend).
- Docker-gated Postgres integration tests were not run in this environment (no Docker). Latest local verification: `mvnw.cmd -DskipITs=false verify` and `npm run build` passed.
