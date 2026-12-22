# Volunteer Shift Hub — Spring Boot Lab 02

A directory of community organizers and the volunteer shifts they list, capturing assignment and meeting details in each shift description.

> **Lab 02 Scope:** This submission implements the two persisted modules (`OrganizerProfile` and `VolunteerShift`), their JPA relationship, DTO-based REST APIs, validation, and error status codes (`201`, `200`, `400`, `404`, `409`). Event publishing, capacity enforcement, volunteer sign-ups, cancellations, authentication, pagination, and a global error handler belong to later labs.

---

## Tech Stack

- **Java:** 25 (LTS)
- **Spring Boot:** 4.1.2 (`spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`)
- **Database:** PostgreSQL 17
- **Build Tool:** Maven Wrapper (`mvnw` / `mvnw.cmd` — Maven 3.10.0)
- **Testing:** JUnit 5, Spring Boot Test, MockMvc

---

## Project Architecture

Base package: `edu.sst.volunteershifthub`  
Entry point: `VolunteerShiftHubApplication`

| Layer | `OrganizerProfile` Module | `VolunteerShift` Module |
|---|---|---|
| **Entity** | `entity.OrganizerProfile` | `entity.VolunteerShift` |
| **DTOs** | `dto.OrganizerProfileCreateRequest`, `ReplaceRequest`, `PatchRequest`, `Response` | `dto.VolunteerShiftCreateRequest`, `ReplaceRequest`, `PatchRequest`, `Response` |
| **Repository** | `repository.OrganizerProfileRepository` | `repository.VolunteerShiftRepository` |
| **Service** | `service.OrganizerProfileService` | `service.VolunteerShiftService` |
| **Controller** | `controller.OrganizerProfileController` (`/api/profiles`) | `controller.VolunteerShiftController` (`/api/listings`) |

### Database Schema

- **`organizer_profiles`** — `id` (BIGSERIAL PK), `organization_name`, `email` (UNIQUE, stored normalized lowercase), `mission`
- **`organizer_profile_causes`** — `organizer_profile_id` (FK), `tag`, `tag_order`
- **`volunteer_shifts`** — `id` (BIGSERIAL PK), `shift_title`, `description`, `owner_id` (FK -> `organizer_profiles.id`, NOT NULL)
- **`volunteer_shift_cause_tags`** — `volunteer_shift_id` (FK), `tag`, `tag_order`

---

## Setup & Database Configuration

### Prerequisites

- **JDK 25** (`java -version`)
- **PostgreSQL 17** (either locally installed **or** via Docker Desktop)

### Option A: Start PostgreSQL with Docker Compose (Recommended — Windows 11, macOS, Linux)

```bash
docker compose up -d
```

This creates PostgreSQL with:
- Database: `volunteer_shift_hub`
- Username: `volunteer_hub`
- Password: `volunteer_hub`
- Port: `5432` (persisted in Docker volume `postgres_data`)

### Option B: Local PostgreSQL Installation

Create the role and both databases (app + test):

```sql
CREATE ROLE volunteer_hub LOGIN PASSWORD 'volunteer_hub';
CREATE DATABASE volunteer_shift_hub OWNER volunteer_hub;
CREATE DATABASE volunteer_shift_hub_test OWNER volunteer_hub;
```

You can override defaults using environment variables:

| Variable | Default |
|---|---|
| `SERVER_PORT` | `8080` |
| `DB_URL` | `jdbc:postgresql://localhost:5432/volunteer_shift_hub` |
| `DB_USERNAME` | `volunteer_hub` |
| `DB_PASSWORD` | `volunteer_hub` |
| `JPA_DDL_AUTO` | `update` |

---

## Running & Testing

### Windows 11 (PowerShell)

```powershell
# Run automated integration and contract tests (requires volunteer_shift_hub_test DB)
.\mvnw.cmd test

# Start the application
.\mvnw.cmd spring-boot:run

# Optional: override DB settings
$env:DB_URL="jdbc:postgresql://localhost:5432/volunteer_shift_hub"
$env:DB_USERNAME="volunteer_hub"
$env:DB_PASSWORD="volunteer_hub"
.\mvnw.cmd spring-boot:run
```

### macOS / Linux (Bash / Zsh)

```bash
# Run automated integration and contract tests
./mvnw test

# Start the application
./mvnw spring-boot:run
```

---

## API Endpoints

### `OrganizerProfileController` — `/api/profiles`

| HTTP | Path | Java Method | Success | Error Codes |
|---|---|---|---|---|
| `POST` | `/api/profiles` | `create` | `201 Created` | `400`, `409` |
| `GET` | `/api/profiles` | `findAll` | `200 OK` | — |
| `GET` | `/api/profiles/{id}` | `findById` | `200 OK` | `400`, `404` |
| `PUT` | `/api/profiles/{id}` | `replace` | `200 OK` | `400`, `404`, `409` |
| `PATCH` | `/api/profiles/{id}` | `patch` | `200 OK` | `400`, `404`, `409` |
| `GET` | `/api/profiles/search?tag=...` | `searchByTag` | `200 OK` | `400` |

### `VolunteerShiftController` — `/api/listings`

| HTTP | Path | Java Method | Success | Error Codes |
|---|---|---|---|---|
| `POST` | `/api/listings` | `create` | `201 Created` | `400`, `404` |
| `GET` | `/api/listings` | `findAll` | `200 OK` | — |
| `GET` | `/api/listings/{id}` | `findById` | `200 OK` | `400`, `404` |
| `PUT` | `/api/listings/{id}` | `replace` | `200 OK` | `400`, `404` |
| `PATCH` | `/api/listings/{id}` | `patch` | `200 OK` | `400`, `404` |
| `GET` | `/api/listings/search?tag=...` | `searchByTag` | `200 OK` | `400` |
| `GET` | `/api/listings/by-owner/{ownerId}` | `findByOwnerId` | `200 OK` | `400`, `404` |

Empty list or tag search results always return `200 OK` with `[]`.

---

## Sample Walkthrough (From Lab 02 Brief)

### 1. Create `River Cleanup Collective` (`OrganizerProfile`)

```bash
curl -i -X POST http://localhost:8080/api/profiles \
  -H "Content-Type: application/json" \
  -d '{"organizationName": "River Cleanup Collective", "email": "river-team@example.test", "mission": "Organizes riverside cleanups", "causes": ["environment"]}'
```

### 2. Create `Riverside sorting shift` (`VolunteerShift`) under that profile

```bash
curl -i -X POST http://localhost:8080/api/listings \
  -H "Content-Type: application/json" \
  -d '{"shiftTitle": "Riverside sorting shift", "description": "Saturday 09:00 at the east entrance", "causeTags": ["cleanup"], "ownerId": 1}'
```

### 3. Mixed-Case Tag Search

```bash
curl "http://localhost:8080/api/profiles/search?tag=EnViRoNmEnT"
curl "http://localhost:8080/api/listings/search?tag=ClEaNuP"
```

### 4. Retrieve Listings by Owner

```bash
curl http://localhost:8080/api/listings/by-owner/1
```

### 5. Partial Update (`PATCH`) Preserving Unspecified Fields

```bash
curl -X PATCH http://localhost:8080/api/profiles/1 \
  -H "Content-Type: application/json" \
  -d '{"mission": "Organizes monthly riverside cleanups and habitat care"}'
```

> On **Windows 11 PowerShell**, use `curl.exe` instead of `curl` (since `curl` is an alias for `Invoke-WebRequest`), or use the included Postman collection.

---

## DTO & Update Design Decisions

1. **Strict Layer Separation:** Controllers only accept `*CreateRequest`, `*ReplaceRequest`, and `*PatchRequest` DTOs and return `*Response` DTOs. JPA entity classes (`OrganizerProfile` and `VolunteerShift`) never appear in controller signatures or JSON responses.
2. **Generated IDs Preserved:** Request DTOs intentionally omit `id`. Updates mutate the managed entity fetched by ID, so generated IDs cannot be overwritten by clients.
3. **Unique Case-Insensitive Emails:** Emails are trimmed, lowercased, checked with `findByEmailIgnoreCase`, and backed by a database `UNIQUE` constraint. Conflicting creates or updates return `409 Conflict`, while keeping a profile's own email on `PUT`/`PATCH` succeeds.
4. **PUT vs. PATCH & Explicit `null` Handling:**
   - `PUT` requires the complete editable state and replaces all mutable fields.
   - `PATCH` tracks field presence explicitly via `@JsonSetter(..., nulls = Nulls.SET)`. **Omitted fields are preserved unchanged.** **Explicit `null` values** (for any string field, list field, `ownerId`, or list element) are explicitly detected and rejected with **`400 Bad Request`**. Sending an empty JSON object `{}` leaves the record unchanged and returns `200 OK`.
5. **Exact Case-Insensitive Tag Search:** Both repositories implement `findDistinctByTag` using bound JPQL parameters (`LOWER(t) = LOWER(:tag)`) and `DISTINCT` so partial substrings do not match and duplicate matches are never returned.
6. **Owner Verification:** `VolunteerShiftService` verifies the referenced `OrganizerProfile` exists on `create`, `replace`, `patch`, and `findByOwnerId`, returning `404 Not Found` if missing (and `200 OK` with `[]` if an existing owner has no listings yet).
7. **Error Statuses Without Global Error Handler:** Uses `ResponseStatusException` directly in the service layer plus Bean Validation (`@Valid`) so exact HTTP statuses (`400`, `404`, `409`) are returned without adding a `@RestControllerAdvice` global error handler (which is outside Lab 02 scope).

---

## Postman Collection

Import `postman/volunteer-shift-hub-lab02.postman_collection.json` into Postman.  
It includes automated tests covering creation, duplicate email conflict (`409`), CRUD, mixed-case tag search, empty results (`[]`), `PATCH` preserving omitted fields, explicit `null` rejection (`400`), `PUT` full replacement, missing records/owners (`404`), and invalid input (`400`).

---

## Verification Results

All automated tests run against PostgreSQL (`volunteer_shift_hub_test`):

- `OrganizerProfileIntegrationTest`: Full CRUD, DTO response fields, mixed-case exact tag search, partial/unknown tag returning `[]`, `PATCH` preservation & explicit `null` rejection, `PUT` replacement, case-insensitive duplicate email (`409`), missing ID (`404`), invalid input (`400`).
- `VolunteerShiftIntegrationTest`: Full sample walkthrough, existing owner with zero listings (`[]`), mixed-case tag search, `PATCH` preservation & explicit `null` rejection, `PUT` replacement including changing owner, missing owner (`404`), missing listing (`404`), invalid input (`400`).
- `Lab02ContractVerificationTest`: Verifies exact class names, `@RequestMapping` routes, controller/service/repository method names and return types, all 8 DTOs, and zero entity leaks in controller signatures.
- **Restart Persistence:** Verified against PostgreSQL across application shutdown and restart (`records persisted`).

---

## Pushing to GitHub & Lab 02 Submission Checklist

> Note: `.gitignore` excludes `*.pdf` and `target/` so local assignment PDFs and build artifacts are not accidentally pushed to GitHub.

```bash
git init
git add .
git commit -m "Complete Volunteer Shift Hub Lab 02"
git branch -M main
git remote add origin <YOUR_GITHUB_REPO_URL>
git push -u origin main

# Copy the full 40-character commit hash for the Lab 02 submission form:
git rev-parse HEAD
```
