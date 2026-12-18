# Campus Placement Management System

A web app where students apply to company placement drives and book interview slots, and placement officers create drives and manage each application's status.

## Screenshots
| Login | Student dashboard | Officer dashboard |
|---|---|---|
| ![Login](docs/login.png) | ![Student](docs/student.png) | ![Officer](docs/officer.png) |

## Features
- **Role-based login:** students and placement officers, using JWT. Nobody can register themselves as an officer.
- **Drives:** officers create company drives with minimum CGPA, maximum backlogs and allowed branches.
- **Eligibility checks:** a student can apply only if their CGPA, backlogs and branch meet the drive's rules.
- **No duplicate applications:** blocked in the service layer and by a database unique constraint.
- **Interview slots:** officers add slots with a capacity. Hibernate optimistic locking (`@Version`) stops two students taking the last seat at the same time.
- **Status flow:** Applied → Shortlisted → Interview → Selected or Rejected. Invalid jumps are rejected.

## Architecture
Student / Officer dashboard → Frontend (HTML, CSS, JavaScript) → Spring Security (JWT, role-based access) → REST controllers → Service layer (eligibility, booking, transactions) → JPA/Hibernate → MySQL, all runnable with Docker Compose.

## Tech stack
| Area | Tools |
|---|---|
| Backend | Java 17, Spring Boot, Spring MVC, Spring Security, Spring Data JPA, Hibernate |
| Database | MySQL (H2 in-memory for local demo and tests) |
| Frontend | HTML, CSS, JavaScript |
| Testing | JUnit, Mockito, REST Assured, Selenium, TestNG |
| DevOps | Docker, Docker Compose, Maven |

## Run locally (no Docker, no MySQL)
Needs JDK 17 or newer and Maven. In PowerShell, from the folder with `pom.xml`:
```powershell
$env:DB_PASSWORD="x"
$env:JWT_SECRET="replace_with_a_random_string_of_at_least_32_characters"
$env:OFFICER_PASSWORD="choose_an_officer_password"
$env:STUDENT_PASSWORD="choose_a_student_password"
mvn spring-boot:run "-Dspring-boot.run.useTestClasspath=true" "-Dspring-boot.run.arguments=--spring.datasource.url=jdbc:h2:mem:placement --spring.datasource.username=sa --spring.datasource.password= --spring.jpa.hibernate.ddl-auto=create-drop"
```
Open http://localhost:8080. Demo accounts are `student@demo.com` and `officer@demo.com`, with the passwords you set above. Data is kept in memory and is lost when the app stops.

## Run with Docker Compose (MySQL)
1. Copy `.env.example` to `.env` and set your own values. Never commit `.env`.
2. Run `docker compose up --build`
3. Open http://localhost:8080

## Run the tests
```
mvn test
```
Needs JDK 17+ and Chrome (for the Selenium tests).

## API overview
| Method | Endpoint | Who |
|---|---|---|
| POST | `/api/auth/register` | Anyone (creates a student) |
| POST | `/api/auth/login` | Anyone |
| GET | `/api/drives` | Logged-in users |
| POST | `/api/drives` | Officer |
| POST | `/api/drives/{id}/slots` | Officer |
| GET | `/api/drives/{id}/applications` | Officer |
| PATCH | `/api/applications/{id}/status?value=SHORTLISTED` | Officer |
| POST | `/api/drives/{id}/apply` | Student |
| GET | `/api/applications/mine` | Student |
| POST | `/api/applications/{id}/book/{slotId}` | Student |

## Security notes
- Passwords are hashed with BCrypt.
- Secrets come from environment variables, not from the code.
- This project is a learning project. Change the demo accounts and passwords before any real deployment.
