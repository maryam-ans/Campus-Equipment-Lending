# Campus Equipment Lending

Spring Boot REST API for the campus equipment lending assignment.

## Requirements

- Java 17
- Maven (or the included Maven wrapper)
- PostgreSQL

## Database setup

Create the PostgreSQL database:

```sql
CREATE DATABASE campus_equipment_lending;
```

Set these environment variables before starting the application:

| Variable | Default | Purpose |
|---|---|---|
| `DB_HOST` | `localhost` | PostgreSQL host |
| `DB_PORT` | `5432` | PostgreSQL port |
| `DB_NAME` | `campus_equipment_lending` | Database name |
| `DB_USERNAME` | `campus_lending` | Database user |
| `DB_PASSWORD` | empty | Database password |

Example:

```bash
export DB_HOST=localhost
export DB_PORT=5432
export DB_NAME=campus_equipment_lending
export DB_USERNAME=campus_lending
export DB_PASSWORD='your-password'
```

Do not commit a real database password.

## Run the application

```bash
./mvnw spring-boot:run
```

On Windows:

```bat
mvnw.cmd spring-boot:run
```

The API starts at `http://localhost:8080`.

## Run tests

```bash
./mvnw test
```

Tests use H2 and do not require PostgreSQL.

## API endpoints

### Lending desk profiles

| Method | Path | Status |
|---|---|---|
| POST | `/api/profiles` | 201 |
| GET | `/api/profiles` | 200 |
| GET | `/api/profiles/{id}` | 200 |
| PUT | `/api/profiles/{id}` | 200 |
| PATCH | `/api/profiles/{id}` | 200 |
| GET | `/api/profiles/search?tag={tag}` | 200 |

### Equipment listings

| Method | Path | Status |
|---|---|---|
| POST | `/api/listings` | 201 |
| GET | `/api/listings` | 200 |
| GET | `/api/listings/{id}` | 200 |
| PUT | `/api/listings/{id}` | 200 |
| PATCH | `/api/listings/{id}` | 200 |
| GET | `/api/listings/search?tag={tag}` | 200 |
| GET | `/api/listings/by-owner/{ownerId}` | 200 |

Missing records and owners return 404. Duplicate emails return 409. Invalid input returns 400. Searches with no matches return `[]`.

## Sample profile request

```json
{
  "deskName": "Media Lab Lending Desk",
  "contactEmail": "media-desk@example.test",
  "equipmentSummary": "Camera and audio equipment",
  "supportedCategories": ["media"]
}
```

## Sample profile response

```json
{
  "id": 1,
  "deskName": "Media Lab Lending Desk",
  "contactEmail": "media-desk@example.test",
  "equipmentSummary": "Camera and audio equipment",
  "supportedCategories": ["media"]
}
```

## Sample listing request

```json
{
  "assetTag": "CAM-014",
  "assetName": "Camera",
  "description": "Mirrorless camera kit with battery and bag",
  "categories": ["camera"],
  "ownerId": 1
}
```

## DTO design and PATCH behavior

Create, replace, patch, and response DTOs are separate records. Create and replace DTOs validate required fields. Replace (`PUT`) replaces the complete editable state and requires all fields. Patch (`PATCH`) updates only fields that are not `null`. This means an explicitly supplied JSON `null` is ignored and does not clear a field. An empty category array is a supplied value and replaces categories with an empty set.

## Sample data

The application initializer creates:

- Profile: Media Lab Lending Desk, `media-desk@example.test`, category `media`
- Listing: asset `CAM-014`, category `camera`, owned by the Media Lab Lending Desk

Data is stored in PostgreSQL, so it remains after application restarts.

## JWT authentication

Set `JWT_SECRET` to a long random secret in production. Set `JWT_EXPIRATION_MS` to control token lifetime in milliseconds.

Public registration creates STUDENT accounts only. Configure a STAFF account securely with:

| Variable | Default |
|---|---|
| `STAFF_EMAIL` | `staff@example.test` |
| `STAFF_PASSWORD` | `ChangeMe123!` |

The staff account is created by the application initializer when it does not exist. Use environment variables and a strong password in real deployments.

Send the login token to protected endpoints:

```http
Authorization: Bearer <jwt>
```

## Authentication endpoints

| Method | Path | Access |
|---|---|---|
| POST | `/api/auth/register` | Public |
| POST | `/api/auth/login` | Public |

## Loan endpoints

| Method | Path | Access |
|---|---|---|
| POST | `/api/loans` | STUDENT |
| GET | `/api/loans/my` | STUDENT |
| GET | `/api/loans/{id}` | STUDENT owner or STAFF |
| PATCH | `/api/loans/{id}/cancel` | STUDENT owner |
| GET | `/api/loans/pending` | STAFF |
| PATCH | `/api/loans/{id}/approve` | STAFF |
| PATCH | `/api/loans/{id}/decline` | STAFF |
| PATCH | `/api/loans/{id}/pickup` | STAFF |
| PATCH | `/api/loans/{id}/return` | STAFF |

Staff aliases are also available under `/api/staff/loans/{pending|id/approve|id/decline|id/pickup|id/return}`.

## Equipment availability

Students can filter available inventory:

```http
GET /api/listings/available?startDate=2027-03-01&endDate=2027-03-03&category=camera
```

Available means the item is active and has no inclusive overlap with APPROVED or CHECKED_OUT loans.

## Notifications

| Method | Path | Access |
|---|---|---|
| GET | `/api/notifications` | STUDENT |
| PATCH | `/api/notifications/{id}/read` | STUDENT owner |

## Status transitions

```text
PENDING -> APPROVED
PENDING -> DECLINED
PENDING -> CANCELLED
APPROVED -> CHECKED_OUT
APPROVED -> CANCELLED
CHECKED_OUT -> RETURNED
```

## Concurrency

Approval starts a database transaction and pessimistically locks the equipment row. It checks inclusive overlaps with APPROVED and CHECKED_OUT loans. PENDING loans are ignored. The overlap rule is:

```text
existing.startDate <= requested.endDate
AND existing.endDate >= requested.startDate
```

Pickup separately locks the item and rejects the operation if it is still physically represented by another CHECKED_OUT loan.

## Demo flow

1. Start the application.
2. Login with the configured staff account.
3. Create a lending desk profile and camera listing.
4. Register a student account.
5. Login as the student and submit a loan.
6. Login as staff and approve the loan.
7. Student retrieves `/api/notifications`.
8. Staff records pickup.
9. Staff records return.
10. Student retrieves `/api/loans/my`.
