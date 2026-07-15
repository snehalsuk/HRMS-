# Production-Ready HRMS (Human Resource Management System) Specification

This document provides a highly detailed, production-ready specification and prompt templates for building a Human Resource Management System (HRMS) using **Java Spring Boot**, **React.js (TypeScript)**, and **MySQL**.

---

## 1. System Architecture Overview

The application follows a standard three-tier architecture with decoupled frontend and backend layers, securing all interactions via standard protocols:

```mermaid
graph TD
    Client[React SPA - TypeScript + Tailwind] -->|HTTPS / REST + JWT| Gateway[Spring Security / API Gateway]
    Gateway --> |Authentication/Routing| SpringBoot[Spring Boot REST Services]
    SpringBoot --> |Spring Data JPA| DB[(MySQL 8.x Database)]
    SpringBoot --> |Redis Cache| Cache[(Redis Cache)]
    SpringBoot --> |AWS S3 / Local Storage| Storage[File Storage]
```

### Technology Stack
*   **Backend:** Java 17/21, Spring Boot 3.x, Spring Security, Spring Data JPA, Hibernate, Flyway or Liquibase (Database Migrations), MapStruct (DTO mapping), JUnit 5 & Mockito.
*   **Frontend:** React 18+ (Vite, TypeScript), Redux Toolkit or React Query, Tailwind CSS, Shadcn UI / Material UI, Axios, React Router v6.
*   **Database:** MySQL 8.0+, Redis (for session cache & rate limiting).
*   **File Storage:** AWS S3 or Local File System (configurable for employee document uploads).

---

## 2. Core Modules & Feature Checklist

### Module 1: Authentication & Role-Based Access Control (RBAC)
- [ ] **JWT Authentication:** Stateful token issuance (Access Token short-lived ~15 mins, Refresh Token long-lived ~7 days stored in `HttpOnly` Secure cookies).
- [ ] **Role-Based Access Control (RBAC):**
  - **System Admin:** Manage organization settings, system configurations, and user accounts.
  - **HR Manager:** Full access to employee database, recruitment, payroll, and reports.
  - **Line Manager:** View and approve leave, attendance, and performance appraisals for direct reports.
  - **Employee:** View own profile, submit leave requests, clock-in/out, and download payslips.
- [ ] **Multi-Factor Authentication (MFA):** Configurable TOTP (Google Authenticator) for admin/HR roles.
- [ ] **Password Security:** Hashing with BCrypt (strength 12), account lockout after 5 failed attempts, password complexity validation.

### Module 2: Employee Information System (EIS)
- [ ] **Onboarding Workflow:** Form wizard to capture personal info, contact info, emergency contacts, bank details, and compliance documents.
- [ ] **Digital File Cabinet:** Upload and store IDs, contracts, resumes, and certification PDFs securely.
- [ ] **Job & Compensation History:** Track promotions, salary increments, department transfers, and job titles over time.
- [ ] **Organogram (Org Chart):** Interactive visual representation of reporting lines using dynamic tree visualization.
- [ ] **Search & Filtering:** Advanced search (by department, status, designation, date of joining) with pagination.

### Module 3: Attendance & Timesheet Management
- [ ] **Web Clock-In/Clock-Out:** Standard dashboard widget with timer.
- [ ] **IP & Geofencing Constraints:** Restrict clock-in/out to specific corporate IP addresses or GPS coordinates.
- [ ] **Timesheet Log:** Grid showing daily check-in, check-out, breaks, and net working hours.
- [ ] **Overtime (OT) Engine:** Auto-calculate overtime hours based on predefined rules (e.g., standard 8 hours/day).
- [ ] **Shift Scheduler:** Create weekly/monthly shifts and assign them to individuals or departments.

### Module 4: Leave & Time-Off Management
- [ ] **Leave Type Builder:** Define leave rules dynamically (Sick, Casual, Paid, Maternity/Paternity) with accrual limits, carry-forward caps, and encashment settings.
- [ ] **Accrual Engine:** Automatically credit leave balances monthly/annually.
- [ ] **Leave Request Workflow:** Apply for leave, attach medical certificates (optional), and trigger email/system notifications to supervisors.
- [ ] **Team Calendar:** Shared view showing scheduled leaves to prevent resource constraints.

### Module 5: Payroll & Compensation
- [ ] **Salary Structure Builder:** Define base salary, allowances (HRA, Special Allowance, Conveyance), and deductions (Provident Fund, Professional Tax, Health Insurance).
- [ ] **Payslip Generator:** Automatic monthly runs calculating net pay based on attendance, unpaid leaves, and tax brackets.
- [ ] **PDF & Email Dispatch:** Generate PDF payslips securely stored and email them to employees.
- [ ] **Tax (TDS) Computation:** Support basic tax deduction estimates based on financial year rules.

### Module 6: Performance Appraisal System (PMS)
- [ ] **OKR & Goal Setting:** Create Key Results (KRs) with metrics, weightage, and target dates.
- [ ] **Appraisal Cycles:** Yearly/bi-yearly evaluation cycles featuring:
  - Employee Self-Assessment.
  - Manager Review and Scoring.
  - Final HR Calibration.
- [ ] **Continuous Feedback:** Peer-to-peer feedback widget and continuous manager 1-on-1 notes.

### Module 7: Recruitment & Applicant Tracking System (ATS)
- [ ] **Job Board Manager:** Publish job openings with descriptions, requirements, and custom screening forms.
- [ ] **Candidate Pipeline:** Kanban board representing hiring stages (Applied -> Phone Screen -> Technical Interview -> Manager Fit -> Offer -> Hired/Rejected).
- [ ] **Interview Scheduler:** Synchronize with Outlook/Google calendars to book interview timeslots.

---

## 3. Database Schema Blueprint (MySQL)

Below is the optimized relational structure covering key entities:

```sql
-- 1. Users & Authentication
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL, -- ADMIN, HR, MANAGER, EMPLOYEE
    status VARCHAR(20) DEFAULT 'ACTIVE', -- ACTIVE, SUSPENDED, PENDING_MFA
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 2. Employees Details
CREATE TABLE employees (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT UNIQUE NOT NULL,
    employee_code VARCHAR(30) UNIQUE NOT NULL,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    gender VARCHAR(10),
    date_of_birth DATE,
    phone VARCHAR(20),
    joining_date DATE NOT NULL,
    department_id BIGINT,
    designation VARCHAR(50),
    manager_id BIGINT, -- Self-referencing foreign key to employees(id)
    bank_account_no VARCHAR(50),
    bank_ifsc VARCHAR(20),
    pan_or_ssn VARCHAR(30),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE RESTRICT
);

-- 3. Departments
CREATE TABLE departments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) UNIQUE NOT NULL,
    code VARCHAR(10) UNIQUE NOT NULL,
    manager_id BIGINT,
    FOREIGN KEY (manager_id) REFERENCES employees(id) ON DELETE SET NULL
);

-- Alter employees to add department reference constraint
ALTER TABLE employees ADD FOREIGN KEY (department_id) REFERENCES departments(id) ON DELETE SET NULL;

-- 4. Attendance
CREATE TABLE attendance (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_id BIGINT NOT NULL,
    work_date DATE NOT NULL,
    clock_in TIMESTAMP NULL,
    clock_out TIMESTAMP NULL,
    ip_address VARCHAR(45),
    latitude DECIMAL(9,6),
    longitude DECIMAL(9,6),
    status VARCHAR(20) NOT NULL, -- PRESENT, ABSENT, LATE, HALF_DAY
    FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE CASCADE,
    UNIQUE KEY uq_emp_date (employee_id, work_date)
);

-- 5. Leave Balances and Requests
CREATE TABLE leave_balances (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_id BIGINT NOT NULL,
    leave_type VARCHAR(20) NOT NULL, -- SICK, CASUAL, EARNED
    allocated DECIMAL(5,2) NOT NULL,
    used DECIMAL(5,2) DEFAULT 0.00,
    FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE CASCADE,
    UNIQUE KEY uq_emp_type (employee_id, leave_type)
);

CREATE TABLE leave_requests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_id BIGINT NOT NULL,
    leave_type VARCHAR(20) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    total_days DECIMAL(5,2) NOT NULL,
    reason TEXT NOT NULL,
    status VARCHAR(20) DEFAULT 'PENDING', -- PENDING, APPROVED, REJECTED
    approved_by BIGINT,
    comments TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE CASCADE,
    FOREIGN KEY (approved_by) REFERENCES employees(id) ON DELETE SET NULL
);

-- 6. Payroll
CREATE TABLE payrolls (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_id BIGINT NOT NULL,
    pay_period VARCHAR(7) NOT NULL, -- YYYY-MM
    basic_salary DECIMAL(12,2) NOT NULL,
    allowances DECIMAL(12,2) DEFAULT 0.00,
    deductions DECIMAL(12,2) DEFAULT 0.00,
    net_pay DECIMAL(12,2) NOT NULL,
    status VARCHAR(20) DEFAULT 'DRAFT', -- DRAFT, PAID, REJECTED
    processed_date DATE,
    FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE CASCADE,
    UNIQUE KEY uq_emp_period (employee_id, pay_period)
);
```

---

## 4. Production-Ready Backend Patterns (Spring Boot)

To ensure high maintainability, enforce the following architecture guidelines in Spring Boot:

1.  **Global Exception Handling:** Avoid leaking stack traces. Use a centralized `@RestControllerAdvice` mapping standard exceptions to structured JSON.
    ```json
    {
      "timestamp": "2026-07-15T11:05:00Z",
      "status": 400,
      "error": "Bad Request",
      "message": "Validation failed for field 'email'",
      "details": ["Email must be a valid format"]
    }
    ```
2.  **DTO Pattern:** Never return JPA Entities directly via REST controllers. Map to Data Transfer Objects (DTOs) using MapStruct or standard Java Records.
3.  **Auditing:** Implement Spring Data's `@CreatedBy`, `@CreatedDate`, `@LastModifiedBy`, and `@LastModifiedDate` using `AuditorAware<String>` to track user edits automatically.
4.  **Database Migration:** Integrate Flyway or Liquibase instead of using `hibernate.ddl-auto=update` in production environments.
5.  **CORS & Security Configurations:** Set up strict CORS configurations specifying allowed origins, headers, and credentials. Avoid `*` origins.

---

## 5. Production-Ready Frontend Patterns (React + Vite)

To achieve enterprise-grade scalability, structure the React application as follows:

1.  **Directory Structure:**
    ```
    src/
    ├── assets/          # Static files (images, icons)
    ├── components/      # Global reusable components (Buttons, Inputs, Modals)
    ├── features/        # Feature-based folders (auth, attendance, payroll)
    │   ├── api/         # Service APIs for feature
    │   ├── components/  # Feature-specific components
    │   └── hooks/       # Feature-specific custom hooks
    ├── hooks/           # Global custom hooks (useAuth, etc.)
    ├── layouts/         # App layouts (SidebarLayout, AuthLayout)
    ├── routes/          # Route configs, ProtectedRoute wrapper
    ├── store/           # Redux Toolkit or React Query config
    └── utils/           # Helper functions, formatter files
    ```
2.  **API Integration:** Use Axios instances configured with interceptors to inject JWT headers automatically and refresh expired access tokens using the refresh token cookie.
3.  **Protected Routes:** Create a `ProtectedRoute` wrapper component utilizing `useAuth` hook to evaluate role authorization.
4.  **Forms Management:** Use `React Hook Form` along with `Zod` or `Yup` schema validators to handle client-side validations seamlessly.

---

## 6. Code Generation Prompt for building the HRMS

Below is the copy-pasteable prompt optimized for AI coding models to execute the creation of this application.

```text
Act as a Principal Software Engineer and build a production-ready, clean-code Human Resource Management System (HRMS) using Java Spring Boot (v3.2+), React.js (TypeScript, Vite, Tailwind CSS), and MySQL.

Backend Requirements (Spring Boot):
1. Use 3-tier architecture: Controller -> Service -> Repository. Apply clean code principles.
2. Setup Spring Security with JWT authentication using HttpOnly Secure Cookies for the refresh token and JSON response for the short-lived access token.
3. Establish four user roles: ADMIN, HR, MANAGER, and EMPLOYEE, applying strict method-level security via @PreAuthorize.
4. Build robust entities for Employee, Attendance, LeaveRequest, Department, and Payroll with correct relations (OneToMany, ManyToOne) using FetchType.LAZY.
5. Provide standard global exception handling using @RestControllerAdvice, validation constraints, and map responses to an ApiResponse wrapper.
6. Write Flyway or Liquibase migration SQLs to build and pre-seed the database with default departments, admin user, and sample employees.

Frontend Requirements (React.js with Vite + TS + Tailwind):
1. Setup a clean, modular project structure with Tailwind CSS, React Router v6, and Axios.
2. Build an attractive, responsive UI utilizing a modern dashboard theme (sidebar, navbar, content layout, dark/light theme).
3. Implement a Protected Route system that validates JWT roles before allowing access.
4. Build the following features:
   - Login & User Profile Dashboard
   - Employee Directory (Admin/HR view: CRUD, Manager/Employee view: Read-Only)
   - Clock-In/Clock-Out widget with real-time log history
   - Leave Request Submissions with Status Indicators (Pending, Approved, Rejected)
5. Use React Hook Form + Zod for robust form handling.

Ensure complete code components with fully-implemented files, avoiding placeholder comments like '// implement here'. Write unit tests for at least the Auth service on the backend and Login component on the frontend.
```
