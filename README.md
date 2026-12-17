# Campus Placement Management System

Students apply to company drives and book interview slots. Placement officers create drives and manage application status.

## Architecture
Frontend (HTML/CSS/JS) → Spring Security (JWT, roles) → REST Controllers → Service Layer → JPA/Hibernate → MySQL, all in Docker Compose.

## Run
1. Edit `.env` with your own passwords
2. `docker compose up --build`
3. Open http://localhost:8080

Demo logins: `student@demo.com` and `officer@demo.com`, with the passwords from `.env`.

## Test
`mvn test` (needs JDK 17+ and Chrome)

## Highlights
- Eligibility checks on CGPA, branch and backlogs
- Duplicate applications blocked by service check and DB unique constraint
- Interview slot double-booking prevented with Hibernate `@Version` optimistic locking
- Status flow: Applied → Shortlisted → Interview → Selected/Rejected
