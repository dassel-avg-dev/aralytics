# Aralytics

AI-powered diagnostic feedback and mastery analytics for Python / CS classrooms in Philippine schools.

## Summary

Aralytics is an AI-supported coding education platform that gives students personalized diagnostic feedback on quizzes and coding scenarios, and gives teachers class dashboards, mastery rosters, and learning analytics. The **core Must-Have MVP is fully implemented** (2-step fixed-key account activation, stateless JWT auth with `/forbidden` RBAC handling, teacher activity authoring, the student quiz lifecycle with durable drafts, deterministic scoring, and student/teacher dashboards), along with Should-Have extensions (notifications, persistent teacher settings, progress history and practice drills, CSV/PDF report exports, and the deterministic mock diagnostic engine — with live LLM integration remaining post-MVP). See [docs/PRD.md](./docs/PRD.md) for the product scope and [backend/README.md](./backend/README.md) for the API surface.

## Problem

Students learning to code often receive feedback that is generic or arrives too late to help them understand a mistake. When they cannot identify which concept or line of reasoning failed, they may lose confidence and stop engaging. Teachers handling large classes cannot always provide individualized feedback or quickly spot the concepts that need reteaching. Aralytics aims to make useful diagnostic feedback available quickly and give teachers actionable evidence for follow-up, without replacing teacher judgment.

## Users

- **Student — Miguel, 16**: high-school student learning Python who wants to know what went wrong, how to reason about the correction, and what to practice next.
- **Teacher — Mr. Reyes, 35**: CS/coding teacher who creates activities, reviews class and individual results, identifies students below a mastery threshold, and targets personal intervention.
- **School Administrator — Dr. Santos, 50**: principal or academic lead who evaluates learning outcomes, teacher workload, student privacy, and subscription value; represented by a client-side Admin Portal mockup (`/admin/login`, `/admin/dashboard`), while a backend `ADMIN` role remains post-MVP.

## Features (19 screens)

### Public & Auth (`frontend/src/screens/public/`)

| Route | Purpose |
|---|---|
| `/` | Product landing page, interactive Python diagnostic preview, and pilot inquiry entry point |
| `/login` | Student/Teacher demo login |
| `/register` | 2-step institutional onboarding (Step 1: Verify Key, Step 2: Set Credentials) |
| `/forgot-password` | Request a short-lived password-reset link |
| `/reset-password` | Set a new password from a reset token |

### Shared (`frontend/src/screens/shared/`)

| Route | Purpose |
|---|---|
| `/forbidden` | Custom 403 access-denied page for role-mismatched routes |
| `/profile` | Authenticated user profile and password settings (role-aware `StudentShell` / `AppShell`) |

### Student View (`frontend/src/screens/student/`, shared `StudentShell` layout)

| Route | Purpose |
|---|---|
| `/student/dashboard` | Student home: assigned work, streak, concept mastery, and Aral Coach summary |
| `/student/activities` | Assigned, remedial, upcoming, and completed activities |
| `/student/quiz` | Live quiz / coding scenario with durable answer drafts |
| `/student/feedback` | Diagnostic report and practice-drill UI |
| `/student/progress` | Feedback history and progress analytics |

### Teacher View (`frontend/src/screens/teacher/`, shared `AppShell` layout)

| Route | Purpose |
|---|---|
| `/teacher/dashboard` | Class KPIs, mastery overview, and flagged students |
| `/teacher/students` | Student roster and mastery detail |
| `/teacher/activities` | Activity/quiz management and create-activity drawer |
| `/teacher/reports` | Cohort reports and learning analytics |
| `/teacher/settings` | Classroom, grading, and diagnostic tone settings |

### Admin Portal (dev-only client-side mockup, `frontend/src/screens/admin/`)

Available only in `import.meta.env.DEV` builds (routes are not registered in production).

| Route | Purpose |
|---|---|
| `/admin/login` | School Administrator portal login (local mockup only) |
| `/admin/dashboard` | School Provisioning & Access Management (client-side demo data) |

## Tech Stack

| Layer | Package / Version | Notes |
|---|---|---|
| Framework | `react@^19`, `react-dom@^19` | Functional components + hooks only |
| Routing | `react-router-dom@^7` | SPA with 19 routes in `frontend/src/App.jsx` |
| Build tool | `vite@^8` | Dev server at `http://localhost:3000` |
| Styling | `tailwindcss@^4` + `@tailwindcss/vite` | Tokens configured via `@theme` in `frontend/src/index.css` |
| Linter | `oxlint` | `npm run lint` inside `frontend/` |
| Backend | Spring Boot `3.4.13`, Java `21` | `backend/`; Maven wrapper, Spring Web/JPA/Security/Validation/Actuator |
| Database | PostgreSQL `16+`, Flyway `10` | ERD schema in `backend/src/main/resources/db/migration`; dev-only seed (`dev,seed`); schema-only in `prod` |
| Auth | Spring Security + JJWT `0.12.7` | Stateless HS256 JWT, BCrypt, fixed-key activation (no public signup) |
| API docs | springdoc `2.8.17` | Swagger UI only under the `dev` profile |
| Backend tests | JUnit 5, MockMvc, Testcontainers | `./mvnw verify` in `backend/`; PostgreSQL migration IT is Docker-gated |

A live AI model is not connected yet: the diagnostic engine is deterministic for this milestone,
with an adapter stub that falls back to it. See [backend/README.md](./backend/README.md).

## Documentation

| Document | Description |
|---|---|
| [docs/SETUP.md](./docs/SETUP.md) | Quick-start, available commands, and demo credentials |
| [backend/README.md](./backend/README.md) | Backend setup, `ENV=development\|production` configuration, API map, design decisions, and tests |
| [docs/PRD.md](./docs/PRD.md) | Product requirements and implementation status |
| [docs/architecture.md](./docs/architecture.md) | Full-stack system architecture (React SPA, Spring Boot API, PostgreSQL 16, DiagnosticEngine) |
| [docs/requirements.md](./docs/requirements.md) | Functional / non-functional requirements breakdown |
| [docs/team-roles.md](./docs/team-roles.md) | Team roles and responsibilities |
| [CONTRIBUTING.md](./CONTRIBUTING.md) | Contribution guidelines and branch conventions |
| [docs/NAVIGATION.md](./docs/NAVIGATION.md) | Screen routes, navigation graph, and `/api/*` endpoint map (implemented vs 501) |
| [docs/HANDOFF.md](./docs/HANDOFF.md) | Warm Editorial EdTech v2 design system, shared UI primitives, and layout rules |
| [docs/FILETREE.md](./docs/FILETREE.md) | Complete directory and file purpose map |
| [docs/LOG.md](./docs/LOG.md) | Chronological append-only log of project changes |

## Running with Docker

If you have Docker Desktop installed, you can run the full stack (PostgreSQL + backend + frontend) without local Java/Node/Postgres:

```powershell
docker compose up --build -d
```

- Frontend: http://localhost:3000
- Backend API: http://localhost:8080
- Database starts empty. `docker-compose.yml` sets `SPRING_PROFILES_ACTIVE=prod` by default (schema only, no demo seed data, no dev-only Admin portal).

Stop and remove containers:

```powershell
docker compose down
```

## Running the Demo with Docker

Use the demo compose file for panel presentations (dev UI + seeded demo data):

```powershell
docker compose -f docker-compose.demo.yml up --build -d
```

- Uses `SPRING_PROFILES_ACTIVE=dev,seed` (seeds demo accounts/keys).
- Builds the frontend in development mode so dev-only routes (Admin portal mockup) are included.
- Standard `docker compose up` remains the production-style setup (no admin, no seed data).

Stop demo containers:

```powershell
docker compose -f docker-compose.demo.yml down
```

## Getting Started

### Prerequisites

- Node.js 20+ / npm 10+
- Docker Desktop (recommended — runs `postgres:16` and the Spring Boot backend with no local JDK or PostgreSQL install required), **or** JDK 21+ and PostgreSQL 16+ (19 works) reachable on port 5432
- `.env` at the repo root: `run-app.bat` auto-copies `.env.example` to `.env` if missing (defaults to `ENV=development`). For manual setup, run `Copy-Item .env.example .env` and set `DB_PASSWORD` if using a non-default local PostgreSQL password. Both `docker compose` (at repo root) and Vite (`frontend/`) read this single `.env` automatically.
- `GMAIL_USERNAME` and `GMAIL_APP_PASSWORD` are optional in `ENV=development` (blank by default so the API starts without SMTP credentials; set a Gmail App Password in `.env` to test password-reset email).

### One-click launch (Windows)

Run `run-app.bat` from the repository root (zero-setup):

- Auto-copies `.env.example` -> `.env` if `.env` is missing (defaults to `ENV=development`) and loads non-empty values from `.env` (no interactive Gmail prompt; still honors `GMAIL_USERNAME` / `GMAIL_APP_PASSWORD` from `.env`).
- Verifies Node.js 20+ and auto-installs `frontend/node_modules` if missing.
- **Docker-first**: when Docker Desktop is running, automatically runs `docker compose up -d --build` (`postgres:16` + Spring Boot backend, no local JDK or PostgreSQL install required). When Docker is unavailable, falls back to local PostgreSQL on port 5432 + `.\mvnw.cmd spring-boot:run`.
- Launches Vite on `http://localhost:3000` (skipping a duplicate window if `:3000` is already listening), waits for backend and frontend readiness, and opens `http://localhost:3000` in your browser.
- Default profile (local mode): `dev,seed` (demo data) when `ENV` is not `production`/`prod` and `SPRING_PROFILES_ACTIVE` is not set.
- Production mode: set `ENV=production` (or `prod`) and a real `JWT_SECRET` in `.env` before running. In production mode the script uses the `prod` profile (no seed, no dev fallbacks). You can also override with an explicit `SPRING_PROFILES_ACTIVE`.

To run only the environment check (`-Mode docker` or `-Mode local`, default `local`):

```powershell
powershell -ExecutionPolicy Bypass -File .\check-env.ps1 -Mode docker
```

Requires Node.js v20+ and npm v10+.

```powershell
cd frontend
npm install
npm run dev   # http://localhost:3000
```

Other commands (run inside `frontend/`, or from the root with `npm --prefix frontend`):

```powershell
npm run lint    # oxlint across frontend/src/
npm run build   # production bundle into frontend/dist/
```

When `ENV=development` during `npm run dev`, the login screen pre-fills seeded demo credentials and `/register` offers dev-only `"Fill Demo Key"` / `"Fill Demo Profile"` helpers (real API, local `seed` profile only). When `ENV=production` or building with `vite build`, demo credentials/autofill helpers are omitted.

**Test accounts / demo activation (dev,seed):**
- Student: `miguel@school.edu.ph` / `student123` (or activate: `STJUDE-MNL-2025` / `KEY-8821-PY`)
- Teacher: `maria.santos@university.edu.ph` / `teacher123` (or activate: `STJUDE-MNL-2025` / `FAC-2025-DEPED`)

See [docs/SETUP.md](./docs/SETUP.md).

### Backend (`ENV=development` vs `ENV=production`)

Requires JDK 21+ and PostgreSQL 16+ (or Docker). The API runs at `http://localhost:8080`. `run-app.bat` defaults to `dev,seed` unless `ENV=production`/`prod` is set or you set an explicit `SPRING_PROFILES_ACTIVE`.

- `dev,seed` (default local mode): uses `aralytics` DB (Flyway V1-V8 + V2 seed), Swagger UI on, demo accounts/keys available.
- `prod` (`ENV=production` or `prod`): uses `aralytics_prod` DB (schema only, V1-V8), Swagger disabled, and `ProductionConfigGuard` requires a real `JWT_SECRET` (>= 32 bytes, not the dev default). Set both `ENV=production` and `JWT_SECRET` before running production mode.

```powershell
# Option 1: Docker Compose (at repo root — reads root .env automatically)
Copy-Item .env.example .env       # edit ENV=development or ENV=production
docker compose up -d --build      # starts postgres + backend
docker compose down               # stop containers
```

Fresh Docker volumes auto-create both `aralytics` and `aralytics_prod` via `backend/docker/postgres-init.sql`. If you already have a pre-existing `postgres_data` Docker volume from earlier runs, create `aralytics_prod` once manually:

```powershell
docker exec aralytics-postgres psql -U postgres -c "CREATE DATABASE aralytics_prod;"
```

Or run PostgreSQL in Docker and the backend locally via the Maven wrapper:

```powershell
# Option 2: Maven wrapper against Postgres on localhost:5432
docker compose up -d postgres     # from repo root
cd backend
Get-Content ..\.env | Where-Object { $_ -match '^[A-Za-z_][A-Za-z0-9_]*=.+' } | ForEach-Object { $k,$v = $_ -split '=',2; Set-Item "Env:$k" $v }
.\mvnw.cmd spring-boot:run

.\mvnw.cmd -B verify              # unit + integration tests
```

Under `dev`, Swagger is exposed at `/swagger-ui.html` and readiness at `/actuator/health/readiness`. Under `prod`, `/actuator/health` is exposed, Swagger returns `404`, and `JWT_SECRET` must be a unique secret of at least 32 bytes. Demo credentials, API routes, and security rules are documented in [backend/README.md](./backend/README.md).

## Branching & Workflow

Work targets `main`; create branches as `feature/<issue>-<short-name>` for new work or `fix/<issue>-<short-name>` for bugs. Full process, commit expectations, and review steps: [CONTRIBUTING.md](./CONTRIBUTING.md).

## Team

| Name | Role |
|---|---|
| Dassel Bacaltos | Frontend Developer |
| James Dela Peña | Backend Developer |
| Kharl Christian Tumamak | DevOps |

## Repository

- https://github.com/dassel-avg-dev/aralytics
