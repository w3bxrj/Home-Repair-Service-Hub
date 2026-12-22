# Home Repair Service Hub (Lab 02)

Spring Boot REST API foundation for **Home Repair Service Hub** (`edu.sst.homerepairservicehub`).
Lab 02 implements two JPA-persisted modules—`CustomerProfile` and `RepairRequest`—using separate DTOs for create, replace, patch, and response operations.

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
│   ├── CustomerProfileController.java   # /api/profiles
│   └── RepairRequestController.java     # /api/listings
├── dto
│   ├── CustomerProfileCreateRequest.java
│   ├── CustomerProfileReplaceRequest.java
│   ├── CustomerProfilePatchRequest.java
│   ├── CustomerProfileResponse.java
│   ├── RepairRequestCreateRequest.java
│   ├── RepairRequestReplaceRequest.java
│   ├── RepairRequestPatchRequest.java
│   └── RepairRequestResponse.java
├── entity
│   ├── CustomerProfile.java
│   └── RepairRequest.java
├── repository
│   ├── CustomerProfileRepository.java
│   └── RepairRequestRepository.java
└── service
    ├── CustomerProfileService.java
    └── RepairRequestService.java
```

---

## Setup & Database Instructions

1. **Create the PostgreSQL database** (in `psql` or pgAdmin):
   ```sql
   CREATE DATABASE homerepairdb;
   ```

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
   > **Note**: Avoid committing real database passwords to a public repository. You can override credentials via environment variables such as `SPRING_DATASOURCE_USERNAME` and `SPRING_DATASOURCE_PASSWORD`.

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

4. **Compile check**:
   ```powershell
   .\mvnw.cmd compile
   ```

---

## API Endpoints

### Customer Profiles (`/api/profiles`)

| Method | Endpoint | Java Method | Success | Description |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/api/profiles` | `create` | `201 Created` | Create a new customer profile (unique email, case-insensitive) |
| `GET` | `/api/profiles` | `findAll` | `200 OK` | List all customer profiles |
| `GET` | `/api/profiles/{id}` | `findById` | `200 OK` | Get a single profile by ID |
| `PUT` | `/api/profiles/{id}` | `replace` | `200 OK` | Replace the full editable state of a profile |
| `PATCH` | `/api/profiles/{id}` | `patch` | `200 OK` | Partially update only supplied non-null fields |
| `GET` | `/api/profiles/search?tag=...` | `searchByTag` | `200 OK` | Case-insensitive exact tag search (distinct records) |

### Repair Requests (`/api/listings`)

| Method | Endpoint | Java Method | Success | Description |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/api/listings` | `create` | `201 Created` | Create a repair request linked to an existing owner profile |
| `GET` | `/api/listings` | `findAll` | `200 OK` | List all repair requests |
| `GET` | `/api/listings/{id}` | `findById` | `200 OK` | Get a single repair request by ID |
| `PUT` | `/api/listings/{id}` | `replace` | `200 OK` | Replace the full editable state of a repair request |
| `PATCH` | `/api/listings/{id}` | `patch` | `200 OK` | Partially update only supplied non-null fields |
| `GET` | `/api/listings/search?tag=...` | `searchByTag` | `200 OK` | Case-insensitive exact tag search (distinct records) |
| `GET` | `/api/listings/by-owner/{ownerId}` | `findByOwnerId` | `200 OK` | Verify owner exists (`404` otherwise) and return their listings |

### HTTP Status Codes

- `201 Created` — resource created
- `200 OK` — read or update succeeded (empty searches/lists return `[]`)
- `400 Bad Request` — invalid input (blank fields, blank tags, empty tag set, invalid email format on `POST`/`PUT`/`PATCH`, length exceeding column limits, missing/blank `tag` query param)
- `404 Not Found` — missing profile, missing listing, or unknown owner
- `409 Conflict` — duplicate contact email (case-insensitive)

---

## Endpoint Examples

### 1. Create Customer Profile (`POST /api/profiles`)

Request:
```json
{
  "name": "Sam Patel",
  "email": "sam@example.test",
  "description": "Customer in North District",
  "tags": ["north-district"]
}
```

Response (`201 Created`):
```json
{
  "id": 1,
  "name": "Sam Patel",
  "email": "sam@example.test",
  "description": "Customer in North District",
  "tags": ["north-district"]
}
```

### 2. Create Repair Request (`POST /api/listings`)

Request:
```json
{
  "title": "Leaking kitchen tap",
  "description": "Kitchen tap leaks at the base",
  "tags": ["plumbing"],
  "ownerId": 1
}
```

Response (`201 Created`):
```json
{
  "id": 1,
  "title": "Leaking kitchen tap",
  "description": "Kitchen tap leaks at the base",
  "tags": ["plumbing"],
  "ownerId": 1
}
```

### 3. Search by Tag (case-insensitive)

- `GET /api/profiles/search?tag=NORTH-DISTRICT` → returns matching `CustomerProfileResponse[]`
- `GET /api/listings/search?tag=PlUmBiNg` → returns matching `RepairRequestResponse[]`
- `GET /api/listings/search?tag=electrical` → returns `[]` (`200 OK`)

### 4. Owner Lookup

- `GET /api/listings/by-owner/1` → returns listings owned by profile `1` (`200 OK`)
- `GET /api/listings/by-owner/999` → `404 Not Found`

### 5. Partial Update (`PATCH /api/listings/1`)

Request:
```json
{
  "title": "Leaking kitchen tap - urgent"
}
```

Response (`200 OK`):
```json
{
  "id": 1,
  "title": "Leaking kitchen tap - urgent",
  "description": "Kitchen tap leaks at the base",
  "tags": ["plumbing"],
  "ownerId": 1
}
```

### 6. Full Replace (`PUT /api/listings/1`)

Request:
```json
{
  "title": "Replaced kitchen tap",
  "description": "Kitchen tap replaced at the sink base",
  "tags": ["plumbing", "kitchen"],
  "ownerId": 1
}
```

---

## DTO & Update Design Decisions

- **Entity isolation**: JPA entities (`CustomerProfile`, `RepairRequest`) stay inside the persistence and service layers. Controllers only accept `*CreateRequest`, `*ReplaceRequest`, and `*PatchRequest` DTOs and return `*Response` DTOs (implemented as Java 17 `record`s).
- **Generated IDs preserved**: Request DTOs omit `id`. Updates mutate the managed entity fetched by path `{id}`, preserving the generated ID.
- **Input validation**: Request DTOs enforce `@NotBlank`, `@NotEmpty`, `@Email` (on create, replace, and patch), and `@Size` limits matching the JPA schema (`255` chars for names, emails, titles, tags, and profile descriptions; `500` chars for repair request descriptions).
- **Unique contact email**: Checked case-insensitively with `CustomerProfileRepository.findByEmailIgnoreCase`. On `PUT`/`PATCH`, keeping the profile's own email is allowed; colliding with another profile returns `409 Conflict`.
- **PUT vs. PATCH semantics**:
  - `PUT` (`replace`) requires the complete editable state and overwrites all editable fields.
  - `PATCH` (`patch`) updates only fields whose deserialized value is non-null.
- **Explicit `null` handling in `PATCH`**: Because Java records cannot distinguish between an omitted JSON property and an explicit `null` value without an extra wrapper (like `Optional`/`JsonNullable`), **both omitted fields and explicit `null` values leave the existing stored value unchanged**. Sending a non-null blank string (e.g. `"title": "   "`) or an empty tag set (`"tags": []`) is rejected with `400 Bad Request`.
- **Tag normalization & JPQL queries**: Tags are stored in `@ElementCollection` join tables as a `LinkedHashSet<String>` with surrounding whitespace trimmed. Repository tag search uses bound JPQL parameters with `SELECT DISTINCT ... JOIN ... t WHERE LOWER(t) = LOWER(:tag)` so complete tags match case-insensitively and each record is returned at most once.
- **Owner validation**: `RepairRequestService` checks that `ownerId` exists in `CustomerProfileRepository` before `create`, `replace`, `patch` (when `ownerId` is supplied), and `findByOwnerId`, returning `404 Not Found` if missing.
- **Transactional boundaries**: Services use Spring's `@Transactional` (`readOnly = true` for reads) so lazy `@ElementCollection` tags and `@ManyToOne` owner references are safely mapped to DTOs before leaving the service layer.

---

## Verification Checklist & Results

A ready-to-import Postman collection is included in [`postman_collection.json`](./postman_collection.json) (3 folders, 30 requests).

All scenarios below were verified live against the packaged Spring Boot JAR and PostgreSQL 19.0 (including a full stop-and-restart persistence check) on a clean temporary database, and `.\mvnw.cmd test` passes.

| Scenario | Request | Expected | Observed | Result |
| :--- | :--- | :--- | :--- | :--- |
| List profiles (empty) | `GET /api/profiles` | `200 OK` (`[]`) | `200 OK` (`[]`) | Pass |
| List listings (empty) | `GET /api/listings` | `200 OK` (`[]`) | `200 OK` (`[]`) | Pass |
| Create customer profile (Sam Patel) | `POST /api/profiles` | `201 Created` | `201 Created` (`id: 1`) | Pass |
| Duplicate email (case-insensitive, `POST`) | `POST /api/profiles` (`SAM@example.test`) | `409 Conflict` | `409 Conflict` | Pass |
| Invalid email only (`POST`) | `POST /api/profiles` (`email: "not-an-email"`) | `400 Bad Request` | `400 Bad Request` | Pass |
| Invalid profile input (blank fields) | `POST /api/profiles` (blank fields, `tags: []`) | `400 Bad Request` | `400 Bad Request` | Pass |
| Create second profile (Priya Nair) | `POST /api/profiles` | `201 Created` | `201 Created` (`id: 2`) | Pass |
| Get profile by ID | `GET /api/profiles/1` | `200 OK` | `200 OK` | Pass |
| Missing profile ID | `GET /api/profiles/999` | `404 Not Found` | `404 Not Found` | Pass |
| Invalid email only (`PUT`) | `PUT /api/profiles/1` (`email: "not-an-email"`) | `400 Bad Request` | `400 Bad Request` | Pass |
| Duplicate email (`PUT`, other profile) | `PUT /api/profiles/1` (`PRIYA@example.test`) | `409 Conflict` | `409 Conflict` | Pass |
| Full replace profile (`PUT`, own email kept) | `PUT /api/profiles/1` | `200 OK` | `200 OK` (`id: 1`, 2 tags) | Pass |
| Partial update profile (`PATCH`, single field) | `PATCH /api/profiles/1` (`description` only) | `200 OK` | `200 OK` (other fields preserved) | Pass |
| Partial update profile (explicit `null`) | `PATCH /api/profiles/1` (`description: null`) | `200 OK` | `200 OK` (existing value preserved) | Pass |
| Partial update profile (blank name) | `PATCH /api/profiles/1` (`name: "   "`) | `400 Bad Request` | `400 Bad Request` | Pass |
| Partial update profile (empty tags) | `PATCH /api/profiles/1` (`tags: []`) | `400 Bad Request` | `400 Bad Request` | Pass |
| Duplicate email (`PATCH`, other profile) | `PATCH /api/profiles/1` (`priya@example.test`) | `409 Conflict` | `409 Conflict` | Pass |
| Mixed-case profile tag search | `GET /api/profiles/search?tag=NORTH-DISTRICT` | `200 OK` | `200 OK` (1 match) | Pass |
| Profile tag search (no match) | `GET /api/profiles/search?tag=south-district` | `200 OK` (`[]`) | `200 OK` (`[]`) | Pass |
| Blank profile tag search | `GET /api/profiles/search?tag=` | `400 Bad Request` | `400 Bad Request` | Pass |
| Create repair request (Leaking kitchen tap) | `POST /api/listings` | `201 Created` | `201 Created` (`id: 1`, `ownerId: 1`) | Pass |
| Listing description > 500 chars | `POST /api/listings` (501-char description) | `400 Bad Request` | `400 Bad Request` | Pass |
| Create listing with unknown owner | `POST /api/listings` (`ownerId: 999`) | `404 Not Found` | `404 Not Found` | Pass |
| List all listings | `GET /api/listings` | `200 OK` | `200 OK` (1 item) | Pass |
| Get listing by ID | `GET /api/listings/1` | `200 OK` | `200 OK` | Pass |
| Missing listing ID | `GET /api/listings/999` | `404 Not Found` | `404 Not Found` | Pass |
| Mixed-case listing tag search (`DISTINCT`) | `GET /api/listings/search?tag=PlUmBiNg` | `200 OK` | `200 OK` (1 distinct record for `plumbing` + `PLUMBING`) | Pass |
| Listing tag search (no match) | `GET /api/listings/search?tag=electrical` | `200 OK` (`[]`) | `200 OK` (`[]`) | Pass |
| Blank listing tag search | `GET /api/listings/search?tag=` | `400 Bad Request` | `400 Bad Request` | Pass |
| Listings by existing owner (Sam) | `GET /api/listings/by-owner/1` | `200 OK` | `200 OK` (1 item) | Pass |
| Listings by existing owner with 0 listings | `GET /api/listings/by-owner/2` | `200 OK` (`[]`) | `200 OK` (`[]`) | Pass |
| Listings by unknown owner | `GET /api/listings/by-owner/999` | `404 Not Found` | `404 Not Found` | Pass |
| Full replace listing (`PUT`) | `PUT /api/listings/1` | `200 OK` | `200 OK` (`id: 1`, 2 tags) | Pass |
| Partial update listing (`PATCH`, title only) | `PATCH /api/listings/1` (`title` only) | `200 OK` | `200 OK` (other fields preserved) | Pass |
| Partial update listing (explicit `null`) | `PATCH /api/listings/1` (`description: null`) | `200 OK` | `200 OK` (existing value preserved) | Pass |
| Partial update listing (blank title) | `PATCH /api/listings/1` (`title: "   "`) | `400 Bad Request` | `400 Bad Request` | Pass |
| Partial update listing (empty tags) | `PATCH /api/listings/1` (`tags: []`) | `400 Bad Request` | `400 Bad Request` | Pass |
| Persistence across restart | Stop JAR → start JAR → `GET /api/profiles` & `GET /api/listings` | `200 OK` (data intact) | `200 OK` (both profiles & updated listing intact) | Pass |

---

## Out of Scope for Lab 02

Provider accounts, quotes, bookings, private addresses, job tracking, authentication, pagination, and a global error handler belong to later labs.
