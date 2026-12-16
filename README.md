# Volunteer Shift Hub (Spring Boot / Lab 02 - Part 1 Foundation)

Project setup and JPA domain foundation for **Volunteer Shift Hub**, kept separate from Lab 01.

## Tech Stack
- Java 17+
- Spring Boot 3.4.3 (Spring Web MVC, Spring Data JPA, Bean Validation)
- PostgreSQL (runtime via environment variables)
- H2 (in-memory test profile)
- Maven

## Current Structure (Section 1: Foundation)
```text
edu.sst.volunteershifthub
├── VolunteerShiftHubApplication.java
└── entity
    ├── OrganizerProfile.java
    └── VolunteerShift.java
```

### Entities
- **`OrganizerProfile`** (`organizer_profiles` table): generated `id`, `organizationName`, unique `email`, `mission`, and `causes` (`organizer_profile_causes` element collection).
- **`VolunteerShift`** (`volunteer_shifts` table): generated `id`, `title`, `description`, `causeTags` (`volunteer_shift_tags` element collection), and `@ManyToOne` `owner` (`organizer_id` foreign key to `OrganizerProfile`).

## Database & Environment Setup

1. Create the PostgreSQL database:
   ```sql
   CREATE DATABASE volunteer_shift_hub;
   ```

2. Set environment variables (see `.env.example`):
   ```powershell
   $env:DB_URL="jdbc:postgresql://localhost:5432/volunteer_shift_hub"
   $env:DB_USERNAME="postgres"
   $env:DB_PASSWORD="your_postgres_password"
   ```

3. Run the application or context test:
   ```powershell
   mvn spring-boot:run
   mvn test
   ```
