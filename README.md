# HRMS

Full implementation of the [HRMS specification](./HRMS_SPECIFICATION.md):

- **Module 1 — Authentication & RBAC**: JWT access tokens + HttpOnly refresh cookie, BCrypt password hashing, four roles (`ADMIN`, `HR`, `MANAGER`, `EMPLOYEE`) enforced with `@PreAuthorize`. TOTP-based MFA (compatible with Google Authenticator/Authy) with QR-code enrollment. Account lockout after failed attempts is **not** implemented.
- **Module 2 — Employee Information System**: Employee CRUD (Admin/HR), read-only directory for Manager/Employee, search & filter with pagination, flat org-chart data endpoint.
- **Module 3 — Attendance**: Clock-in/clock-out widget, timesheet history, automatic overtime calculation, IP capture on clock events. Geofencing enforcement and shift scheduling are **not** implemented.
- **Module 4 — Leave Management**: Configurable leave types (accrual rate, annual cap, carry-forward, encashment, document requirement), monthly/annual accrual engine (scheduled + manual trigger), apply/approve/reject/cancel workflow with optional document upload, team calendar.
- **Module 5 — Payroll**: Per-employee salary structure (basic/HRA/allowances/deductions), monthly payroll run that factors in unpaid-leave (absence) days, PDF payslip generation (Apache PDFBox), payslip email notification (logged only unless SMTP is configured — see below).
- **Module 6 — Performance Appraisal (PMS)**: OKRs/goals with weighted key results and progress tracking, appraisal cycles with a self-assessment → manager review → HR calibration workflow, peer feedback and manager 1-on-1 notes.
- **Module 7 — Recruitment (ATS)**: Job posting management, Kanban-style candidate pipeline (Applied → Phone Screen → Technical Interview → Manager Fit → Offer → Hired/Rejected) with resume upload, interview scheduling with double-booking prevention. **No external calendar (Google/Outlook) sync** — that requires OAuth app registration with real credentials, which wasn't available here.

## Stack

- Backend: Java 17, Spring Boot 3.2, Spring Security, Spring Data JPA, Flyway, MySQL 8, MapStruct, JJWT, Apache PDFBox, ZXing (QR codes), Spring Mail.
- Frontend: React 18 + TypeScript + Vite, Tailwind CSS, React Router v6, TanStack Query, React Hook Form + Zod, Axios.

## Prerequisites

Install these before running the backend:

- JDK 17 or 21
- Maven 3.9+
- MySQL 8.0+

Node.js 18+ and npm are required for the frontend.

## Backend setup

1. Create the database and a dedicated user (adjust credentials as you like — just keep them in sync with the env vars below):

   ```sql
   CREATE DATABASE hrms_db CHARACTER SET utf8mb4;
   CREATE USER 'hrms_user'@'localhost' IDENTIFIED BY 'hrms_password';
   GRANT ALL PRIVILEGES ON hrms_db.* TO 'hrms_user'@'localhost';
   FLUSH PRIVILEGES;
   ```

2. Set environment variables (or export them in your shell before running). At minimum, override `JWT_SECRET` — never use the placeholder value outside local dev:

   | Variable | Default | Notes |
   |---|---|---|
   | `DB_URL` | `jdbc:mysql://localhost:3306/hrms_db?...` | |
   | `DB_USERNAME` | `hrms_user` | |
   | `DB_PASSWORD` | `hrms_password` | |
   | `JWT_SECRET` | placeholder in `application.yml` | **Must** be overridden with a long random value outside local dev |
   | `CORS_ALLOWED_ORIGINS` | `http://localhost:5173` | Comma-separate for multiple origins |
   | `COOKIE_SECURE` | `true` | Set to `false` only when testing locally over plain HTTP (browsers won't send `Secure` cookies over `http://`) |
   | `STORAGE_BASE_PATH` | `./uploads` | Local filesystem directory for leave documents, resumes, and generated payslip PDFs |
   | `MAIL_ENABLED` | `false` | When `false`, "sent" emails (e.g. payslip-ready notices) are logged instead of delivered |
   | `MAIL_HOST` / `MAIL_PORT` / `MAIL_USERNAME` / `MAIL_PASSWORD` / `MAIL_FROM` | — | Only needed if `MAIL_ENABLED=true` |

3. Run it:

   ```bash
   cd hrms-backend
   mvn spring-boot:run
   ```

   Flyway runs automatically on startup, creating the schema and seeding demo data (migrations `V1`–`V7`). The API listens on `http://localhost:8080`.

4. Run backend tests:

   ```bash
   mvn test
   ```

### Seeded accounts

| Username | Password | Role |
|---|---|---|
| `admin` | `Admin@123` | ADMIN |
| `hpatel` | `Password@123` | HR |
| `mjohnson` | `Password@123` | MANAGER |
| `jsmith` | `Password@123` | EMPLOYEE |

**Change these immediately in any shared or non-local environment.**

## Frontend setup

```bash
cd hrms-frontend
cp .env.example .env    # defaults to http://localhost:8080/api
npm install
npm run dev
```

Visit `http://localhost:5173`. Sign in with one of the seeded accounts above.

Other scripts:

```bash
npm run build   # type-check + production build
npm run test    # vitest unit tests
```

## Notes on what's intentionally simplified

- **Employee codes** are auto-generated sequentially (`EMP-0001`, ...) rather than configurable.
- **Refresh tokens** are tracked server-side (hashed) in a `refresh_tokens` table so they can be revoked on logout/rotation, since HttpOnly cookies alone give no revocation control.
- **Attendance status** (`PRESENT`/`LATE`/`HALF_DAY`) is derived automatically from clock-in time and total hours worked, per simple fixed rules (late after 9:15am, half-day under 4 hours) — no admin-configurable rules engine yet.
- **Leave day counting** is inclusive calendar days between start/end dates — no working-day/holiday calendar.
- **TDS (tax) computation** uses an illustrative simplified income-slab estimate (see `TdsCalculator.java`) — it is **not** a compliant statutory tax engine and should not be used for real payroll without replacing the slab logic with jurisdiction-specific rules.
- **MFA** uses standard TOTP (RFC 6238, compatible with any authenticator app) implemented in-house rather than a third-party auth provider; QR codes are generated server-side via ZXing.
- **Email dispatch** (payslip-ready notices) is logged, not sent, unless `MAIL_ENABLED=true` with real SMTP credentials configured.
- **Interview scheduling** is internal-only — synchronizing with Google/Outlook calendars would require registering an OAuth app with those providers, which needs credentials this environment doesn't have.
- Redis (session cache / rate limiting) from the architecture diagram is not wired up — nothing here currently needs it.
