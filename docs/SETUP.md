# SETUP.md — Aralytics Setup & Developer Guide

> Quick-start instructions, default demo credentials for Student & Teacher views, and available workspace commands.

---

## 1. Prerequisites

- **Node.js**: `v20.x` or later (`v22.x` recommended)
- **npm**: `v10.x` or later
- **Git**: `v2.40+`
- **Backend**: JDK 21+ and PostgreSQL 16+ (19 works) on `localhost:5432` (databases `aralytics` and `aralytics_prod`, user `postgres`; set `DB_PASSWORD` for your local password, default `postgres`), or Docker to run `docker compose up -d` from the repository root (reads root `.env`).

---

## Running with Docker

If you have Docker Desktop installed, you can run the full stack (PostgreSQL + backend + frontend) without local Java/Node/Postgres:

### Demo / Presentation Stack (`dev,seed` + Admin UI — recommended for testing & demos)

```powershell
docker compose -f docker-compose.demo.yml up -d --build
```

- Frontend: http://localhost:3000 (dev build with Admin portal mockup)
- Backend API: http://localhost:8080 (Swagger UI: http://localhost:8080/swagger-ui.html)
- Uses `SPRING_PROFILES_ACTIVE=dev,seed` on its own `postgres_demo_data` volume (seeded demo accounts & activation keys ready out of the box).
- Stop with: `docker compose -f docker-compose.demo.yml down`

### Production-Style Stack (`prod` — empty schema, no demo seed, no Admin UI)

```powershell
docker compose up -d --build
```

- Frontend: http://localhost:3000
- Backend API: http://localhost:8080
- Stop and remove containers: `docker compose down --remove-orphans`
- **Troubleshooting Flyway `V2` mismatch**: if you previously ran `dev,seed` against `postgres_data`, switching to `prod` can fail with `Detected applied migration not resolved locally: 2`. Run `docker compose down -v --remove-orphans` once to reset the volume.

## 2. Quick Start

### One-click launch (Windows)

Run `.\run-app.bat` from the repository root for zero-setup startup:

- Auto-copies `.env.example` -> `.env` if `.env` is missing (defaults to `ENV=development`) and loads non-empty values from `.env` (no interactive Gmail prompt; still honors `GMAIL_USERNAME` / `GMAIL_APP_PASSWORD` from `.env`).
- Auto-installs `frontend/node_modules` if missing.
- **Docker-first**: automatically runs `docker compose up -d --build` (containerized `db` + `backend` `prod` + `frontend` `:3000`, skipping duplicate Vite launch since `:3000` is bound by Docker); falls back to local PostgreSQL + `.\mvnw.cmd spring-boot:run` when Docker is unavailable. *(For seeded demo data in Docker, use `docker compose -f docker-compose.demo.yml up -d --build` instead.)*
- Waits for readiness on `:8080` and `:3000`, then opens `http://localhost:3000` in your browser.
- Local mode defaults to `dev,seed`; set `ENV=production` and a real `JWT_SECRET` in `.env` for `prod` mode, or set an explicit `SPRING_PROFILES_ACTIVE`.

### Manual setup (local without Docker)

```powershell
# 1. Create root .env (ENV=development keeps demo data; prod is the default when ENV is unset)
Copy-Item .env.example .env

# 2. Run the backend locally with the demo seed (requires local PostgreSQL 16 on :5432):
cd backend
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev,seed"
cd ..

# 3. Install frontend dependencies & start Vite dev server (http://localhost:3000)
npm --prefix frontend install
npm --prefix frontend run dev
```

---

## 3. Default Credentials (Student & Teacher)

### Login Screen (`/login`)

When `ENV=development` (and not a production `vite build`), `/login` pre-fills default demo credentials automatically when switching between the **Student** and **Teacher / Educator** tabs. When `ENV=production` or `vite build` runs, both fields start empty and no demo credentials are bundled:

| Role | Identifier (Email / ID) | Alternate ID | Default Password | Redirects To |
|---|---|---|---|---|
| **Student** | `miguel@school.edu.ph` | `s2024-9102` | `student123` | `/student/dashboard` |
| **Teacher / Educator** | `maria.santos@university.edu.ph` | `t2024-0104` | `teacher123` | `/teacher/dashboard` |
| **Admin (mockup)** | `admin@school.edu.ph` | — | `admin123` | `/admin/dashboard` |


- Student demo: `miguel@school.edu.ph` / `student123` (or demo activation key `STJUDE-MNL-2025` / `KEY-8821-PY`).
- Teacher demo: `maria.santos@university.edu.ph` / `teacher123` (or demo activation PIN `STJUDE-MNL-2025` / `FAC-2025-DEPED`).
> The Admin screen is a client-side mockup: `/admin/login` checks the credentials above locally and stores a fake `ADMIN` session; there is no admin API or backend role.

> **Backend Required**: Sign In calls `POST /api/auth/login`; the app only navigates on a successful response and shows the API error otherwise.

---

### Account Activation & Registration (`/register`)

When testing the 2-step institutional onboarding flow on `/register` (`1. Verify Key` -> Verified School Banner -> `2. Set Credentials`), the backend must be running with `ENV=development` (which activates `dev,seed` on `aralytics`). Seeded institution/key hints and dev-only `"Fill Demo Key"` / `"Fill Demo Profile"` autofill buttons appear in development only and are omitted in `ENV=production` / `vite build`. Step 1 calls `POST /api/auth/verify-key` to validate the Institution Code and Access Key / Faculty PIN, then Step 2 calls `POST /api/auth/activate` with full name, email, password, and RA 10173 consent.

| Role | School / Institution Code | Issued Access Key / PIN | Password Requirement | Redirects To |
|---|---|---|---|---|
| **Student Activation** | `STJUDE-MNL-2025` | `KEY-8821-PY` | 8+ chars, ≥1 number, matching confirm (e.g. `Student123!`) | `/student/dashboard` |
| **Teacher / School Setup** | `STJUDE-MNL-2025` | `FAC-2025-DEPED` | 8+ chars, ≥1 number, matching confirm (e.g. `Teacher123!`) | `/teacher/dashboard` |

### Testing the 403 Forbidden Page (`/forbidden`)

- **Role-mismatch redirect (full UI with Access Details card):** Sign in as a `STUDENT` and visit any teacher route (e.g. `/teacher/dashboard`), or sign in as a `TEACHER` and visit any student route (e.g. `/student/dashboard`). `RequireAuth` redirects to `/forbidden` with route/role state showing `Requested Route`, `Your Role`, `Required Role`, and the **Go to My Dashboard**, **Go Back**, and **Switch Account** actions.
- **Direct visit (generic layout check):** Open `http://localhost:3000/forbidden` directly while signed out (shows **Sign In** / **Back to Home**) or signed in (shows **Go to My Dashboard** / **Switch Account**) without the Access Details card.
- **API 403 vs. Page 403:** Backend `403` responses render the inline `DataError` ("Access denied") banner rather than redirecting to `/forbidden`.

---

## 4. Available Commands

Run inside `frontend/` (or from root with `npm --prefix frontend run <script>`):

| Command | Description |
|---|---|
| `npm run dev` | Starts Vite dev server with HMR at `http://localhost:3000` |
| `npm run build` | Builds production bundle into `frontend/dist/` |
| `npm run preview` | Serves the production build locally for verification |
| `npm run lint` | Runs `oxlint` across `frontend/src/` (must exit with 0 errors) |
| `npm run fetch-screens` | Runs `node ../fetch-screens.mjs --out ../screens/stitch` to pull Stitch HTML/PNG exports |

---

## 5. Repository Structure

```text
aralytics/
├── .env.example          # Unified root env template (ENV=development|production)
├── docker-compose.yml    # Production-style Docker stack (PostgreSQL 16 + backend :8080 + frontend :3000)
├── docker-compose.demo.yml # Demo Docker stack (dev,seed + Admin UI + isolated postgres_demo_data)
├── run-app.bat           # One-click Windows launcher (backend :8080 + frontend :3000)
├── README.md             # Project overview and quick start
├── docs/
│   ├── SETUP.md          # Setup, commands, and default Student/Teacher credentials (this file)
│   ├── NAVIGATION.md     # Frontend screen routes, navigation links, and backend /api/* endpoint map
│   ├── PRD.md            # Product requirements and MVP/post-MVP scope
│   ├── HANDOFF.md        # Architecture, Warm Editorial EdTech v2 design system, and layout rules
│   ├── FILETREE.md       # Complete directory & file purpose map
│   ├── LOG.md            # Chronological log of project changes
│   ├── architecture.md   # Full-stack system architecture overview
│   ├── requirements.md   # Requirements index and MVP scope summary
│   └── team-roles.md     # Team roster and role descriptions
├── backend/              # Spring Boot 3.4.13 / Java 21 REST API + Flyway PostgreSQL 16 migrations + postman/
├── screens/              # Raw Stitch HTML + PNG reference exports (gitignored)
└── frontend/             # React 19 + Vite 8 + Tailwind CSS v4 SPA
    ├── public/           # Static public assets
    └── src/
        ├── api/          # REST client (client.js) and data-fetching hook (useApiResource.js)
        ├── components/   # BrandLogo, DataState, NotificationBell, ui/ (Avatar, Badge, Button, Card), layout/ (Sidebar, StudentShell, TopBar)
        └── screens/
            ├── public/   # /, /login, /register, /forgot-password, /reset-password
            ├── shared/   # /forbidden, /profile
            ├── student/  # /student/dashboard, /student/activities, /student/quiz, /student/feedback, /student/progress
            ├── teacher/  # /teacher/dashboard, /teacher/students, /teacher/activities, /teacher/reports, /teacher/settings
            └── admin/    # /admin/login, /admin/dashboard (client-side mockup)
```
