# Campus Equipment Lending — Lab 02

Spring Boot REST API (`edu.sst.campusequipmentlending`) managing **LendingDeskProfile** and **EquipmentItem** resources with relational JPA persistence and separate create/replace/patch/response DTOs.

## Setup & Database Configuration

### Local Run (Default H2 File-Backed Relational DB)
```bash
./mvnw spring-boot:run
```
Data persists in `./data/campus_lending` across application restarts.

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

## Endpoints

### LendingDeskProfile (`/api/profiles`)
- `POST /api/profiles` (`create`) — `201 Created`, `400 Bad Request`, `409 Conflict`
- `GET /api/profiles` (`findAll`) — `200 OK`
- `GET /api/profiles/{id}` (`findById`) — `200 OK`, `404 Not Found`
- `PUT /api/profiles/{id}` (`replace`) — `200 OK`, `400`/`404`/`409`
- `PATCH /api/profiles/{id}` (`patch`) — `200 OK`, `400`/`404`/`409`
- `GET /api/profiles/search?tag=...` (`searchByTag`) — `200 OK` (case-insensitive distinct match)

### EquipmentItem (`/api/listings`)
- `POST /api/listings` (`create`) — `201 Created`, `400 Bad Request`, `404 Not Found` (missing owner)
- `GET /api/listings` (`findAll`) — `200 OK`
- `GET /api/listings/{id}` (`findById`) — `200 OK`, `404 Not Found`
- `PUT /api/listings/{id}` (`replace`) — `200 OK`, `400`/`404`
- `PATCH /api/listings/{id}` (`patch`) — `200 OK`, `400`/`404`
- `GET /api/listings/search?tag=...` (`searchByTag`) — `200 OK`
- `GET /api/listings/by-owner/{ownerId}` (`findByOwnerId`) — `200 OK`, `404 Not Found` (if owner missing)

## DTO Decisions & `PATCH` Null Policy
- **Profile DTOs:** `deskName`, `email`, `equipmentSummary`, `supportedCategories` (`List<String>`).
- **Listing DTOs:** `assetName`, `description`, `equipmentCategories` (`List<String>`), `ownerId`.
- **PATCH handling:** Omitted fields stay unchanged. Explicit `null` on any required detail (`deskName`, `email`, `equipmentSummary`, `assetName`, `description`, `ownerId`) or tag array is rejected with `400 Bad Request`; passing `[]` clears tags.

## Verification & Postman
- Integration tests in `CampusEquipmentLendingApplicationTests` verify full CRUD, `PUT` vs `PATCH`, mixed-case tag search, empty results, missing owner/record (`404`), invalid input (`400`), and duplicate email (`409`).
- Live HTTP and restart persistence verified locally.
- Postman collection: `postman/Campus_Equipment_Lending.postman_collection.json`.
