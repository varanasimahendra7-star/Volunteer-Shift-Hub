# Volunteer Shift Hub

Spring Boot REST API for managing **Organizer Profiles** and **Volunteer Shift** listings using PostgreSQL and Spring Data JPA.

## Tech Stack
- Java 17+
- Spring Boot 3.4.3 (Spring Web MVC, Spring Data JPA, Validation)
- PostgreSQL (runtime) and H2 (integration tests)
- Maven

## Setup & Database

1. Create a PostgreSQL database:
   ```sql
   CREATE DATABASE volunteer_shift_hub;
   ```

2. Set the database environment variables (see `.env.example`):
   ```powershell
   $env:DB_URL="jdbc:postgresql://localhost:5432/volunteer_shift_hub"
   $env:DB_USERNAME="postgres"
   $env:DB_PASSWORD="your_postgres_password"
   ```

3. Run the app and tests:
   ```powershell
   mvn spring-boot:run
   mvn test
   ```

## Lab 03 Features

### 1. Request Validation
- **Profile name / Shift title**: required, nonblank, 2 to 100 characters after trimming.
- **Contact email**: required, valid email format, at most 254 characters.
- **Mission / Shift description**: required, nonblank, 5 to 1000 characters after trimming.
- **Causes / Cause tags**: array required on `POST`/`PUT`, 0 to 10 tags, each nonblank and 1 to 40 characters after trimming.
- **Owner ID**: required positive integer on listing creation/replacement.
- **PATCH semantics**:
  - Omitted fields remain unchanged; an empty `{}` body is a valid no-op.
  - Explicit `null` on editable fields (e.g., `{"mission": null}` or `{"causes": null}`) is rejected with `400 Bad Request`.
  - Sending `[]` for `causes` or `causeTags` clears existing tags.
- **Path & query validation**: positive IDs (`@Positive`), trimmed nonblank search `tag` (1 to 40 chars), `page` (default `0`, min `0`), and `size` (default `10`, range `1` to `100`).

### 2. Pagination (`OrganizerProfilePageResponse` / `VolunteerShiftPageResponse`)
All five collection endpoints paginate in PostgreSQL via Spring Data JPA (`Pageable`, sorted by `id` ascending) and return:
```json
{
  "content": [],
  "page": 0,
  "size": 10,
  "totalElements": 0,
  "totalPages": 0,
  "first": true,
  "last": true
}
```
Paginated routes:
- `GET /api/profiles`
- `GET /api/profiles/search?tag={tag}&page={page}&size={size}`
- `GET /api/listings`
- `GET /api/listings/search?tag={tag}&page={page}&size={size}`
- `GET /api/listings/by-owner/{ownerId}?page={page}&size={size}`

### 3. Custom Exceptions & Global Error Handling
- Custom exceptions in `edu.sst.volunteershifthub.exception`: `OrganizerProfileNotFoundException` (`404`), `VolunteerShiftNotFoundException` (`404`), `DuplicateOrganizerProfileEmailException` (`409`), and `InvalidRequestException` (`400`).
- `GlobalExceptionHandler` (`@RestControllerAdvice`) formats errors consistently as `ErrorResponse` (`status`, `message`, `path`, `errors`), maps field/parameter validation errors into `errors`, preserves framework HTTP codes (`405`, `415`, etc.), and logs unexpected exceptions while returning a safe `500` (`"Internal server error"` with `errors: {}`).

## Endpoints & Examples

```bash
# 1. Create River Cleanup Collective
curl -X POST http://localhost:8080/api/profiles \
  -H "Content-Type: application/json" \
  -d '{
    "organizationName": "River Cleanup Collective",
    "email": "river-team@example.test",
    "mission": "Organizes riverside cleanups",
    "causes": ["environment"]
  }'

# 2. Create Riverside sorting shift under profile 1
curl -X POST http://localhost:8080/api/listings \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Riverside sorting shift",
    "description": "Saturday 09:00 at the east entrance",
    "causeTags": ["cleanup"],
    "organizerId": 1
  }'

# 3. Search by tag with pagination and fetch shifts by owner
curl "http://localhost:8080/api/listings/search?tag=cleanup&page=0&size=10"
curl "http://localhost:8080/api/listings/by-owner/1?page=0&size=10"
```

## Postman Collection

Import [postman/Volunteer-Shift-Hub.postman_collection.json](postman/Volunteer-Shift-Hub.postman_collection.json) into Postman (`baseUrl` = `http://localhost:8080`) to test valid requests, pagination, `PATCH` rules (`{}`, `[]`, explicit `null`), and error responses (`400`, `404`, `405`, `409`).

## Verification

- Automated tests (`mvn test`) pass all test cases in `VolunteerShiftHubApplicationTests`, verifying Lab 02 CRUD, DTO validation rules, `PUT`/`PATCH` behavior, all five paginated routes (including empty and out-of-range pages), custom exceptions, malformed requests, `405`/`415` preservation, and `catchAll` `500` handling.
