# Home Repair Service Hub (Lab 03)

Spring Boot REST API for **Home Repair Service Hub** (`edu.sst.homerepairservicehub`).
Lab 03 extends Lab 02 (`CustomerProfile` and `RepairRequest`) with strict Bean Validation (including trimmed lengths and explicit-`null` rejection in `PATCH`), database-backed pagination, custom domain exceptions, and centralized `ErrorResponse` handling via `@RestControllerAdvice`.

---

## Tech Stack

- **Java**: 17
- **Spring Boot**: 4.2.0 (`spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`)
- **Database**: PostgreSQL
- **Build Tool**: Maven Wrapper (`mvnw` / `mvnw.cmd`)

---

## Project Structure

```text
edu.sst.homerepairservicehub
├── HomeRepairServiceHubApplication.java
├── controller
│   ├── CustomerProfileController.java      # /api/profiles
│   └── RepairRequestController.java        # /api/listings
├── dto
│   ├── CustomerProfileCreateRequest.java
│   ├── CustomerProfileReplaceRequest.java
│   ├── CustomerProfilePatchRequest.java
│   ├── CustomerProfileResponse.java
│   ├── CustomerProfilePageResponse.java
│   ├── RepairRequestCreateRequest.java
│   ├── RepairRequestReplaceRequest.java
│   ├── RepairRequestPatchRequest.java
│   ├── RepairRequestResponse.java
│   ├── RepairRequestPageResponse.java
│   └── ErrorResponse.java
├── entity
│   ├── CustomerProfile.java
│   └── RepairRequest.java
├── exception
│   ├── CustomerProfileNotFoundException.java
│   ├── RepairRequestNotFoundException.java
│   ├── DuplicateCustomerProfileEmailException.java
│   ├── InvalidRequestException.java
│   └── GlobalExceptionHandler.java
├── repository
│   ├── CustomerProfileRepository.java
│   └── RepairRequestRepository.java
└── service
    ├── CustomerProfileService.java
    └── RepairRequestService.java
```

Tests (`src/test/java/edu/sst/homerepairservicehub`):
- `HomerepairservicehubApplicationTests.java` — Spring context load check
- `GlobalExceptionHandlerTest.java` — `@WebMvcTest` simulating an unexpected `RuntimeException` to verify `catchAll` returns a safe `500` `ErrorResponse`

---

## Setup & Database Instructions

1. **Create the PostgreSQL database** (in `psql` or pgAdmin):
   ```sql
   CREATE DATABASE homerepairdb;
   ```
   > **Upgrading from Lab 02?** If `customer_profiles` or `repair_requests` already existed, ensure both `description` columns allow 1000 characters:
   > ```sql
   > ALTER TABLE customer_profiles ALTER COLUMN description TYPE varchar(1000);
   > ALTER TABLE repair_requests ALTER COLUMN description TYPE varchar(1000);
   > ```

2. **Configure `src/main/resources/application.properties`**:
   ```properties
   spring.application.name=Home Repair Service Hub

   spring.datasource.url=jdbc:postgresql://localhost:5432/homerepairdb
   spring.datasource.username=postgres
   spring.datasource.password=<your-postgres-password>

   spring.jpa.hibernate.ddl-auto=update
   spring.jpa.show-sql=true
   spring.jpa.properties.hibernate.format_sql=true
   ```
   > **Note**: Avoid committing real database passwords. Override credentials locally with `SPRING_DATASOURCE_USERNAME` / `SPRING_DATASOURCE_PASSWORD` if preferred.

3. **Run the application**:
   ```powershell
   # Windows
   .\mvnw.cmd spring-boot:run
   ```
   ```bash
   # macOS / Linux
   ./mvnw spring-boot:run
   ```
   The API starts on `http://localhost:8080`.

4. **Run tests**:
   ```powershell
   .\mvnw.cmd test
   ```

---

## Validation Rules (Lab 03)

| Field | Rule |
| :--- | :--- |
| `name` / `title` | Required (on create/replace), nonblank, **2 to 100 characters after trimming** |
| `email` | Required (on create/replace), valid email format, **at most 254 characters** |
| `description` (profile & listing) | Required (on create/replace), nonblank, **5 to 1000 characters after trimming** |
| `tags` | Array required (on create/replace, non-null), **0 to 10 tags**, each nonblank **1 to 40 characters after trimming** (`[]` allowed) |
| `ownerId` | Required for listing create/replace, **positive integer** (`@Positive`) |
| `{id}` / `{ownerId}` path variables | Positive integer (`@Positive`) |
| `page` query param | Default `0`, minimum `0` (no upper limit; out-of-range returns `200` with empty `content`) |
| `size` query param | Default `10`, range `1` to `100` |
| `tag` search query param | Required, trimmed, nonblank, **1 to 40 characters** |

### `PATCH` Semantics
Both `CustomerProfilePatchRequest` and `RepairRequestPatchRequest` track field presence (`*Provided` flags) during JSON deserialization:
- **Omitted field** → existing stored value is preserved (`{}` is a valid `200 OK` no-op).
- **Explicit `null`** (e.g. `{"name": null}`, `{"tags": null}`, `{"ownerId": null}`) → rejected with `400 Bad Request`.
- **`"tags": []`** → clears all existing tags (`200 OK`).

---

## API Endpoints

### Customer Profiles (`/api/profiles`)

| Method | Endpoint | Java Method | Success | Return DTO |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/api/profiles` | `create` | `201 Created` | `CustomerProfileResponse` |
| `GET` | `/api/profiles?page=0&size=10` | `findAll` | `200 OK` | `CustomerProfilePageResponse` |
| `GET` | `/api/profiles/{id}` | `findById` | `200 OK` | `CustomerProfileResponse` |
| `PUT` | `/api/profiles/{id}` | `replace` | `200 OK` | `CustomerProfileResponse` |
| `PATCH` | `/api/profiles/{id}` | `patch` | `200 OK` | `CustomerProfileResponse` |
| `GET` | `/api/profiles/search?tag=...&page=0&size=10` | `searchByTag` | `200 OK` | `CustomerProfilePageResponse` |

### Repair Requests (`/api/listings`)

| Method | Endpoint | Java Method | Success | Return DTO |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/api/listings` | `create` | `201 Created` | `RepairRequestResponse` |
| `GET` | `/api/listings?page=0&size=10` | `findAll` | `200 OK` | `RepairRequestPageResponse` |
| `GET` | `/api/listings/{id}` | `findById` | `200 OK` | `RepairRequestResponse` |
| `PUT` | `/api/listings/{id}` | `replace` | `200 OK` | `RepairRequestResponse` |
| `PATCH` | `/api/listings/{id}` | `patch` | `200 OK` | `RepairRequestResponse` |
| `GET` | `/api/listings/search?tag=...&page=0&size=10` | `searchByTag` | `200 OK` | `RepairRequestPageResponse` |
| `GET` | `/api/listings/by-owner/{ownerId}?page=0&size=10` | `findByOwnerId` | `200 OK` | `RepairRequestPageResponse` |

---

## Pagination Response Shape

All five collection routes filter in the database before pagination, use `COUNT(DISTINCT ...)` for tag searches, sort by **generated ID ascending**, and return:

```json
{
  "content": [
    {
      "id": 1,
      "title": "Leaking kitchen tap",
      "description": "Kitchen tap leaks at the base",
      "tags": ["plumbing"],
      "ownerId": 1
    }
  ],
  "page": 0,
  "size": 10,
  "totalElements": 1,
  "totalPages": 1,
  "first": true,
  "last": true
}
```

- When there are no matching records (`totalElements: 0`), `totalPages` is `0` and **both `first` and `last` are `true`** (even if `page > 0`).
- For an out-of-range page with existing records, `content` is `[]`, `totalElements`/`totalPages` stay accurate, `first` is `false`, and `last` is `true`.

---

## Error Handling (`GlobalExceptionHandler`)

All errors return `edu.sst.homerepairservicehub.dto.ErrorResponse`:

```json
{
  "status": 400,
  "message": "Validation failed",
  "path": "/api/profiles",
  "errors": {
    "name": "Name must be between 2 and 100 characters"
  }
}
```

| Handler Method | Exception(s) | HTTP Status |
| :--- | :--- | :--- |
| `handleCustomerProfileNotFound` | `CustomerProfileNotFoundException` | `404 Not Found` |
| `handleRepairRequestNotFound` | `RepairRequestNotFoundException` | `404 Not Found` |
| `handleDuplicateCustomerProfileEmail` | `DuplicateCustomerProfileEmailException` (also translated from DB `DataIntegrityViolationException`) | `409 Conflict` |
| `handleInvalidRequest` | `InvalidRequestException` | `400 Bad Request` |
| `handleBodyValidation` | `MethodArgumentNotValidException` | `400 Bad Request` (field map in `errors`) |
| `handleParameterValidation` | `ConstraintViolationException`, `HandlerMethodValidationException` | `400 Bad Request` (param map in `errors`) |
| `handleMalformedRequest` | `HttpMessageNotReadableException`, `MethodArgumentTypeMismatchException`, `MissingServletRequestParameterException` | `400 Bad Request` |
| `handleMethodNotSupported` | `HttpRequestMethodNotSupportedException` | `405 Method Not Allowed` |
| `handleMediaTypeNotSupported` | `HttpMediaTypeNotSupportedException` | `415 Unsupported Media Type` |
| `handleNoResourceFound` | `NoResourceFoundException` | `404 Not Found` |
| `catchAll` | `Exception` (logged server-side; message `"Internal server error"`, `errors: {}`) | `500 Internal Server Error` |

---

## Verification Checklist & Results

A ready-to-import Postman collection is included in [`postman_collection.json`](./postman_collection.json) (3 folders, 45 requests).

All 48 live API checks passed against the packaged JAR and a clean temporary PostgreSQL 19.0 database, and automated tests (`HomerepairservicehubApplicationTests` + `GlobalExceptionHandlerTest`) pass via `.\mvnw.cmd test`.

| Area | Tested Cases | Expected | Observed | Result |
| :--- | :--- | :--- | :--- | :--- |
| Empty pagination | `GET /api/profiles` (`page=0`, `page=3`) | `200`, `content: []`, `totalPages: 0`, `first: true`, `last: true` | Matches | Pass |
| DTO validation (`POST`) | Trimmed `name` len 1, trimmed `description` len 4, bad email, email > 254, `tags: null`, 11 tags, 41-char tag, `[null]` tag, `ownerId: 0` | `400` + `ErrorResponse` | `400` with `errors` | Pass |
| Valid creates | Sam Patel (trimmed name, 1000-char desc), Priya (`tags: []`), Arjun, 2 `plumbing` listings | `201 Created` | `201 Created` | Pass |
| Duplicate email | `POST /api/profiles` (`SAM@example.test`) | `409 Conflict` | `409` + `ErrorResponse` | Pass |
| Pagination & sorting | `page=0&size=2`, `page=1&size=2`, out-of-range `page=5` & `by-owner/1?page=200` | `200`, ID asc, accurate totals, empty `content` on out-of-range | Matches | Pass |
| Distinct tag search | Mixed-case `NORTH-DISTRICT` (with spaces) & `PlUmBiNg` across duplicate-cased tags, no match, 40-char trimmed tag | `200`, accurate distinct `totalElements` | Matches | Pass |
| `PATCH` semantics | `{}` no-op (`200`), explicit `name: null` / `description: null` / `tags: null` / `ownerId: null` (`400`), trimmed desc len 4 (`400`), `tags: []` clears tags (`200`) | Matches | Matches | Pass |
| Invalid IDs/paging/tag | `id=0`, `id=-5`, `id=abc`, `page=-1`, `size=0`, `size=101`, `size=abc`, missing `?tag`, 41-char `?tag` | `400` + `ErrorResponse` | `400` + `ErrorResponse` | Pass |
| Malformed & framework | Malformed JSON (`400`), `DELETE /api/profiles/1` (`405`), `POST text/plain` (`415`), `/api/unknown-route` (`404`), missing listing & unknown `ownerId` (`404`) | Matches | Matches | Pass |
| `catchAll` safe `500` | `GlobalExceptionHandlerTest` (`@WebMvcTest` throwing `RuntimeException("Simulated DB crash")`) | `500`, `message: "Internal server error"`, `errors: {}` | Pass via `.\mvnw.cmd test` | Pass |
