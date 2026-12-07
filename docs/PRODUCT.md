# Product

<!-- impeccable:product-schema 1 -->

## Platform

web

## Users

- **Primary — High-school Python/CS Student (Miguel, 16):** Learning Python in large Philippine school classes; receives delayed or generic feedback elsewhere and needs immediate, concept-level explanations of what failed, how to reason about the correction, and what to practice next.
- **Secondary — CS / Coding Teacher (Mr. Reyes, 35):** Authors multiple-choice and situational/code-scenario quizzes, monitors class and per-student mastery, identifies students below an intervention threshold, and exports cohort reports without drowning in manual grading.
- **Tertiary — School Administrator (Dr. Santos, 50):** Evaluates learning outcomes, teacher workload, student privacy compliance, and school provisioning; currently represented by a dev-only client-side Admin Portal mockup while a backend `ADMIN` role remains post-MVP.

## Product Purpose

Close the feedback gap in coding education by pairing deterministic quiz and code-scenario scoring with immediate, concept-tagged Socratic diagnostics for students and actionable class mastery analytics for teachers — augmenting teacher judgment at large class scale rather than replacing it.

Success means faster student comprehension and motivation, less teacher time spent on manual triage and grading, and clear evidence for targeted classroom intervention.

## Positioning

Diagnostic-first Python/CS classroom platform for Philippine schools that combines server-verified deterministic grading (no AI guessing on scores) with non-spoiler Socratic coaching (**Aral Coach**, zero answer leaks, no mood or emotion detection), school-governed 2-step institutional key onboarding (RA 10173), and teacher intervention analytics (configurable threshold defaulting to 70%).

## Operating Context

- Web application used in Philippine high-school Python/CS classrooms and school computer labs (including low-bandwidth lab environments).
- Institutional onboarding with no public self-registration: users activate accounts via a 2-step flow (Institution Code + issued student Access Key or Faculty PIN -> Verified School Banner -> credentials + Philippine Data Privacy Act RA 10173 consent).
- Role-separated workflows across Public/Auth (`/`, `/login`, `/register`, `/forgot-password`, `/reset-password`), Shared (`/forbidden`, `/profile`), Student (`/student/*`), Teacher (`/teacher/*`), and dev-only Admin (`/admin/*`).

## Capabilities and Constraints

- **Confirmed implemented capabilities:** 2-step fixed-key account activation; stateless JWT auth and server-side/route RBAC (`/forbidden`); student activity list and live quiz engine with durable drafts and idempotent deterministic scoring (`409` on duplicate submit); concept-tagged diagnostic reports (`MockDiagnosticEngine` returning supportive 2–4 sentence guidance without answer leaks); searchable progress history and 3-question weak-concept practice drills; teacher activity authoring (multiple-choice and situational/code-scenario); class KPIs, mastery roster, and configurable intervention threshold (default 70%); persistent teacher settings (threshold + feedback tone); in-app notifications; CSV and PDF cohort report exports; public pilot inquiry submission.
- **Confirmed technical & policy constraints:** Philippine Data Privacy Act of 2012 (RA 10173) compliance; BCrypt password hashing and >=32-byte production JWT secret; target <5s diagnostic generation and <3s dashboard load; zero answer leaks in diagnostic hints; no mood or emotion detection; no public self-signup; English-only UI currently (no EN/FIL switcher).
- **Explicitly undecided / post-MVP facts:**
  - Live local LLM integration (`LlmDiagnosticEngine`) and hosting architecture (Python microservice vs. Java ONNX) — deterministic `MockDiagnosticEngine` is active today.
  - Backend `ADMIN` role and live school key-provisioning/rotation workflow — `/admin/*` is dev-only client-side demo state today.
  - Production frontend JWT storage (`localStorage` vs. HTTP-only cookies) and Redis migration for the in-memory JWT denylist.
  - Subscription pricing, binding pilot-program terms (the landing page currently references a free 60-day pilot), canonical long-form naming ("Aralytics" vs. "Aralytics Pilipinas AI"), multi-language roadmap, and any formal accessibility compliance target.

## Brand Commitments

- Product name: **Aralytics**; student diagnostic coach name: **Aral Coach**.
- Existing brand assets: canonical header lockup component (`frontend/src/components/BrandLogo.jsx`) and favicon (`frontend/public/favicon.svg`).
- Current copy language is English-only (multi-language expansion is post-MVP Phase 5 in `docs/PRD.md`).

## Evidence on Hand

- Working full-stack MVP + Should-Have web application (`frontend/` + `backend/`) with 19 routed screens and verified backend/frontend flows.
- Interactive Python off-by-one `Aral Coach` diagnostic preview on `/` (`frontend/src/screens/public/LandingPage.jsx`).
- Seeded development demo data (`St. Jude` / `STJUDE-MNL-2025`, sample student/teacher accounts) in Flyway dev seed migrations, plus canonical docs (`README.md`, `docs/PRD.md`, `docs/architecture.md`).
- **Absences (do not fabricate):** No live pilot schools onboarded yet, no real customer testimonials, no case studies, no press coverage, no live classroom outcome metrics, and no live LLM latency benchmarks.

## Product Principles

1. **Teach reasoning, never spoil the answer** — guide students to the failing concept with Socratic prompts and zero answer leaks.
2. **Deterministic grading, assisted coaching** — calculate scores strictly server-side against stored answers; use diagnostics to explain concepts without guessing grades or detecting emotions.
3. **Augment teacher judgment at class scale** — highlight mastery gaps and intervention candidates quickly so teachers focus on personal follow-up rather than manual triage.
4. **School-governed privacy by default** — enforce institutional key activation, role-isolated data boundaries, and RA 10173 consent across every account flow.
