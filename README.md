# Campus Equipment Lending — Lab 03

Spring Boot REST API (`edu.sst.campusequipmentlending`) extending Lab 02 with **Jakarta Bean Validation**, **database-backed pagination**, **custom exceptions**, and **centralized error handling** (`GlobalExceptionHandler` + `ErrorResponse`).

## Setup & Database Configuration

### Local Run (Default H2 File-Backed Relational DB)
```bash
./mvnw spring-boot:run
```
Records persist in `./data/campus_lending` across restarts.

### PostgreSQL Profile
```bash
export DB_URL=jdbc:postgresql://localhost:5432/campus_lending
export DB_USERNAME=<username>
export DB_PASSWORD=<password>
./mvnw spring-boot:run -Dspring-boot.run.profiles=postgres
```

### Run Automated Tests
```bash
./mvnw test
```

## Lab 03 Enhancements

### 1. Request & Parameter Validation
- `spring-boot-starter-validation` with `@Valid` on `POST`, `PUT`, and `PATCH` request bodies and `@Validated` on both controllers for path/query parameters (`id`, `ownerId`, `tag`, `page`, `size`).
- Enforced field rules (trimmed lengths):
  - `deskName` / `assetName`: required, nonblank, `2–100` chars after trimming.
  - `email`: required, valid email format, at most `254` chars, unique in DB.
  - `equipmentSummary` / `description`: required, nonblank, `5–1000` chars after trimming.
  - `supportedCategories` / `equipmentCategories`: required array, `0–10` tags, each nonblank and `1–40` chars after trimming.
  - `ownerId`: required positive integer on listing create/replace.
- `PATCH` preserves omitted fields, rejects explicit `null` on required fields/tag arrays (`400`), allows `[]` to clear tags, and accepts `{}` as a valid no-op.

### 2. Database-Level Pagination (`PageResponse` DTOs)
All five collection endpoints accept `page` (default `0`, min `0`) and `size` (default `10`, range `1–100`), sort consistently by generated `id` ascending, and return `LendingDeskProfilePageResponse` or `EquipmentItemPageResponse` with `content`, `page`, `size`, `totalElements`, `totalPages` (`0` when empty), `first`, and `last` (both `true` when `totalElements == 0`):
- `GET /api/profiles`
- `GET /api/profiles/search?tag=...`
- `GET /api/listings`
- `GET /api/listings/search?tag=...`
- `GET /api/listings/by-owner/{ownerId}` (returns `404` if `ownerId` does not exist)

### 3. Custom Exceptions & Centralized `GlobalExceptionHandler`
- `LendingDeskProfileNotFoundException` (`404`), `EquipmentItemNotFoundException` (`404`), `DuplicateLendingDeskProfileEmailException` (`409`), `InvalidRequestException` (`400`).
- `ErrorResponse` JSON shape: `{ "status": ..., "message": ..., "path": ..., "errors": { ... } }`.
- `GlobalExceptionHandler` handles domain errors, `MethodArgumentNotValidException`, `ConstraintViolationException` / `HandlerMethodValidationException`, malformed JSON / type mismatch / missing parameters (`400`), preserves `405`/`415`, and maps unexpected errors in `catchAll` to `500` `"Internal server error"` with `{}` errors while logging server-side.

## Verification & Postman Collection
- Integration test suite in `CampusEquipmentLendingApplicationTests` verifies all validation rules, pagination edge cases (empty & out-of-range), `404`, `409`, `400`, `405`, `415`, and `500` `catchAll`.
- Updated Postman collection: `postman/Campus_Equipment_Lending.postman_collection.json`.
