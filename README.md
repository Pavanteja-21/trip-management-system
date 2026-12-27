# Trip Management System (TMS) — Backend API

A Spring Boot REST API for collaborative trip planning, day-by-day itineraries, email-based member invitations, shared expense tracking, settlements, travel document storage, and in-app notifications.

---

## Features

- **Authentication & Authorization**: Stateless JWT bearer authentication (`jjwt` 0.12.6), BCrypt password hashing, user registration, login, password change, and optional initial admin account bootstrap.
- **Admin User Management**: Endpoints under `/api/admin/users` to list, view, update, enable/disable, reset passwords for, and delete non-admin user accounts.
- **Trips & Membership**: Create, view, update, and delete trips with date validation (`endDate >= startDate`), automatic owner membership assignment, member listing, role updates (`EDITOR` / `VIEWER`), and member removal.
- **Email Invitations**: Trip owners can invite users by email with a proposed role. Tokens are generated with `SecureRandom`, stored only as SHA-256 hashes, expire after 48 hours (configurable), and are emailed via SMTP. Invitees can accept or reject using the raw token.
- **Itineraries & Activities**: Manage one itinerary per date per trip and ordered activities inside each itinerary, including time validation (`endTime > startTime`), location, estimated cost, and `displayOrder`.
- **Expenses & Balances**: Record shared expenses across trip members with validated per-member splits, categorize spending, and compute per-member net balances accounting for expenses paid, owed shares, and settlements.
- **Settlements**: Record payments between distinct trip members to settle balances.
- **Document Management**: Upload, list, download (as attachments), and delete trip documents stored on the local filesystem. Enforces MIME type allowlist and a configurable max size (default 10 MB).
- **In-App Notifications**: Automatically generated for invitation events (`INVITATION_RECEIVED`, `INVITATION_ACCEPTED`, `INVITATION_REJECTED`), with endpoints to list notifications and mark them as read.
- **Observability & API Docs**: Springdoc OpenAPI / Swagger UI (with `bearerAuth` JWT scheme) and Spring Boot Actuator (`health`, `info`).

---

## Tech Stack

| Layer | Technology |
| --- | --- |
| Language | Java 25 |
| Framework | Spring Boot 4.1.2 (Web MVC, Data JPA, Security, Validation, Mail, Actuator) |
| Database | MySQL 8.4 |
| Migrations | Flyway (`flyway-mysql`) |
| Auth | JWT (`io.jsonwebtoken` 0.12.6) + BCrypt |
| API Docs | Springdoc OpenAPI Starter WebMVC UI 3.2.1 |
| Build Tool | Maven (via `./mvnw`) |
| Boilerplate | Lombok |
| Containerization | Docker (multi-stage Eclipse Temurin 25 build) & Docker Compose |

---

## Project Structure

Source root: `src/main/java/in/strikes/tms/`

```text
in.strikes.tms
├── TmsApplication.java
├── auth/            # Login, JWT generation/validation filter, SecurityConfig, UserDetailsService
├── common/          # BaseEntity (created_at/updated_at), ApiErrorResponse, GlobalExceptionHandler, ResourceNotFoundException
├── config/          # AdminBootstrapConfiguration, OpenApiConfig, CacheConfig (commented out)
├── document/        # TripDocument upload/list/download/delete & local filesystem storage service
├── expense/         # Expense creation, split validation, and BalanceService
├── invitation/      # Secure token invitations, SHA-256 hashing, SMTP email sending
├── itinerary/       # Daily itineraries & ordered activities CRUD
├── notification/    # In-app notifications for invitation events
├── settlement/      # Member-to-member settlement recording
├── trip/            # Trip CRUD and TripMember role management
└── user/            # Registration, password change, AdminUserController, AdminBootstrapService
```

Resources (`src/main/resources/`):
- `application.properties` — App, datasource, Flyway, JWT, mail, document storage, and actuator configuration.
- `db/migration/V1__...sql` through `V6__...sql` — Flyway schema migrations.

---

## Database Schema

Schema changes are managed by Flyway with `spring.jpa.hibernate.ddl-auto=validate`.

| Migration | Summary |
| --- | --- |
| `V1__create_users_and_trips.sql` | Creates `users` and `trips` tables |
| `V2__create_trip_collaboration_and_itinerary.sql` | Creates `trip_members`, `invitations`, `itineraries`, `activities` tables and indexes |
| `V3__create_expenses_and_settlements.sql` | Creates `expenses`, `expense_splits`, `settlements` tables, check constraints, and indexes |
| `V4__add_invitation_token_hash.sql` | Adds unique `token_hash` column (`VARCHAR(64)`) to `invitations` |
| `V5__create_documents_table.sql` | Creates `documents` table, file size check constraint, and indexes |
| `V6__create_notification_table.sql` | Creates `notifications` table and index on `(recipient_id, is_read, created_at)` |

### Entity Relationships

```mermaid
erDiagram
    users ||--o{ trips : owns
    users ||--o{ trip_members : joins
    trips ||--o{ trip_members : has
    trips ||--o{ invitations : has
    users ||--o{ invitations : sends
    trips ||--o{ itineraries : has
    itineraries ||--o{ activities : contains
    trips ||--o{ expenses : tracks
    users ||--o{ expenses : pays
    expenses ||--o{ expense_splits : splits_into
    users ||--o{ expense_splits : owes
    trips ||--o{ settlements : records
    users ||--o{ settlements : payer
    users ||--o{ settlements : payee
    trips ||--o{ documents : attaches
    users ||--o{ documents : uploads
    users ||--o{ notifications : receives
    trips ||--o{ notifications : references
```

All entities extend `BaseEntity`, which automatically populates `created_at` and `updated_at` timestamps via JPA lifecycle callbacks (`@PrePersist` / `@PreUpdate`).

---

## Getting Started

### Prerequisites

- **Java 25** (for local Maven runs)
- **MySQL 8.4+** (or Docker)
- **Docker & Docker Compose** (recommended for containerized setup)

### Environment Variables

The application reads configuration from environment variables (and `.env` when using Docker Compose):

| Variable | Default | Description |
| --- | --- | --- |
| `PORT` | `8080` | Server HTTP port |
| `DB_URL` | `jdbc:mysql://localhost:3306/tms_db` | MySQL JDBC URL |
| `DB_USERNAME` | `root` | MySQL username |
| `DB_PASSWORD` | `root` | MySQL password (also used as `MYSQL_ROOT_PASSWORD` in Docker Compose) |
| `JWT_SECRET` | *(required)* | **Base64-encoded** HMAC secret key used to sign JWTs |
| `ADMIN_BOOTSTRAP_ENABLED` | `false` | Set to `true` to create an initial admin user on startup |
| `ADMIN_BOOTSRAP_EMAIL` | *(empty)* | Initial admin email *(note exact spelling in `application.properties`)* |
| `ADMIN_BOOTSTRAP_PASSOWRD` | *(empty)* | Initial admin password *(note exact spelling in `application.properties`)* |
| `ADMIN_BOOTSTRAP_FULL_NAME` | `Tms Admin` | Initial admin display name |
| `APP_BASE_URL` | `http://localhost:3000` | Base URL used in invitation email links |
| `DOCUMENT_STORAGE_DIR` | `uploads/documents` | Directory where uploaded documents are stored |
| `DOCUMENT_MAX_SIZE_BYTES` | `10485760` | Maximum upload size in bytes (10 MB) |

> **Security Note:** Generate a strong Base64-encoded `JWT_SECRET` (at least 256 bits for HS256), for example:
> ```bash
> openssl rand -base64 32
> ```
> SMTP is currently configured in `src/main/resources/application.properties` for a Mailtrap sandbox server. Replace or override `spring.mail.*` properties via environment variables before deploying to any shared or production environment.

### Option 1: Run with Docker Compose

1. Create a `.env` file in the project root with at least `DB_PASSWORD` and `JWT_SECRET` (plus optional admin bootstrap / app variables).
2. Start the stack:
   ```bash
   docker compose up --build
   ```
   - API: `http://localhost:8080`
   - MySQL: `localhost:3307` (mapped to container port `3306`, database `tms_db`)
   - Redis: `localhost:6379` (started by Compose, currently unused by the app)

### Option 2: Run Locally with Maven

1. Ensure MySQL is running and a database named `tms_db` exists.
2. Export the required environment variables (at minimum `JWT_SECRET`, and `DB_URL` / `DB_USERNAME` / `DB_PASSWORD` if different from defaults).
3. Run the application:
   ```bash
   ./mvnw spring-boot:run
   ```
4. Flyway runs migrations `V1`–`V6` automatically on startup.

---

## API Documentation & Health Endpoints

- **Swagger UI**: `http://localhost:8080/swagger-ui.html` (or `/swagger-ui/**`)
- **OpenAPI JSON**: `http://localhost:8080/v3/api-docs`
- **Health Check** (public): `GET /actuator/health` (`show-details=never`)
- **Info** (`ADMIN` role): `GET /actuator/info`

All protected endpoints expect the header:
```http
Authorization: Bearer <accessToken>
```

---

## API Reference

### Authentication & Account (`/auth`)

| Method | Endpoint | Auth | Description |
| --- | --- | --- | --- |
| `POST` | `/auth/register` | Public | Register a new `USER` account (`201 Created`) |
| `POST` | `/auth/login` | Public | Authenticate and receive a JWT (`accessToken`, `tokenType`, `expiresAt`) |
| `PATCH` | `/auth/change-password` | Bearer token* | Change the current user's password (`204 No Content`) |

*\*See [Known Notes & Issues](#known-notes--issues) regarding `/auth/**` matching in `SecurityConfig`.*

<details>
<summary>Example: Register & Login</summary>

```json
// POST /auth/register
{
  "fullName": "Alice Smith",
  "email": "alice@example.com",
  "password": "Password123!"
}

// POST /auth/login
{
  "email": "alice@example.com",
  "password": "Password123!"
}

// Response
{
  "accessToken": "<jwt>",
  "tokenType": "Bearer",
  "expiresAt": 3600
}
```
</details>

### Admin User Management (`/api/admin/users`)

Intended for `ADMIN` role (annotated with `@PreAuthorize("hasRole('ADMIN')")` — see [Known Notes & Issues](#known-notes--issues)).

| Method | Endpoint | Description |
| --- | --- | --- |
| `GET` | `/api/admin/users` | List all users |
| `GET` | `/api/admin/users/{id}` | Get user by ID |
| `PATCH` | `/api/admin/users/{id}` | Update a user's `fullName` and `email` |
| `PATCH` | `/api/admin/users/{id}/status` | Update status (`ACTIVE` / `DISABLED`) — blocked for `ADMIN` accounts |
| `PATCH` | `/api/admin/users/{id}/reset-password` | Reset a user's password — blocked for `ADMIN` accounts |
| `DELETE` | `/api/admin/users/{id}` | Delete a user — blocked for `ADMIN` accounts |

### Trips & Members (`/api/trips`)

| Method | Endpoint | Access | Description |
| --- | --- | --- | --- |
| `POST` | `/api/trips` | Authenticated | Create a trip and add creator as `OWNER` (`201 Created`) |
| `GET` | `/api/trips` | Authenticated | List all trips the current user is a member of |
| `GET` | `/api/trips/{tripId}` | Trip member | Get trip details |
| `PATCH` | `/api/trips/{tripId}` | Trip owner | Update title, description, destination, start/end dates |
| `DELETE` | `/api/trips/{tripId}` | Trip owner | Delete trip and its memberships (`204 No Content`) |
| `GET` | `/api/trips/{tripId}/members` | Trip member | List all trip members and their roles |
| `PATCH` | `/api/trips/{tripId}/members/{userId}/role` | Trip owner | Update member role (`EDITOR` or `VIEWER`; cannot assign/change `OWNER`) |
| `DELETE` | `/api/trips/{tripId}/members/{userId}` | Trip owner | Remove a non-owner member (`204 No Content`) |

### Invitations (`/api/trips/{tripId}/invitations`)

| Method | Endpoint | Access | Description |
| --- | --- | --- | --- |
| `POST` | `/api/trips/{tripId}/invitations` | Trip owner | Create invitation, send email with token, notify existing user |
| `POST` | `/api/trips/{tripId}/invitations/accept?token=<rawToken>` | Invitee | Accept a pending, unexpired invitation and join the trip |
| `POST` | `/api/trips/{tripId}/invitations/reject?token=<rawToken>` | Invitee | Decline a pending, unexpired invitation and notify trip owner |

### Itineraries & Activities (`/api/trips/{tripId}/itineraries`)

| Method | Endpoint | Access | Description |
| --- | --- | --- | --- |
| `POST` | `/api/trips/{tripId}/itineraries` | Trip member/owner | Create an itinerary for a unique date on the trip |
| `GET` | `/api/trips/{tripId}/itineraries` | Trip member/owner | List all itineraries ordered by date (with nested activities) |
| `GET` | `/api/trips/{tripId}/itineraries/{itineraryId}` | Trip member/owner | Get a single itinerary with its activities |
| `PUT` | `/api/trips/{tripId}/itineraries/{itineraryId}` | Trip member/owner | Update itinerary date and notes |
| `DELETE` | `/api/trips/{tripId}/itineraries/{itineraryId}` | Trip member/owner | Delete an itinerary (`204 No Content`) |
| `POST` | `/api/trips/{tripId}/itineraries/{itineraryId}/activities` | Trip member/owner | Add an activity to an itinerary |
| `GET` | `/api/trips/{tripId}/itineraries/{itineraryId}/activities` | Trip member/owner | List activities ordered by `displayOrder` |
| `PUT` | `/api/trips/{tripId}/itineraries/{itineraryId}/activities/{activityId}` | Trip member/owner | Update an activity |
| `DELETE` | `/api/trips/{tripId}/itineraries/{itineraryId}/activities/{activityId}` | Trip member/owner | Delete an activity *(see [Known Notes & Issues](#known-notes--issues))* |

### Expenses, Balances & Settlements (`/api/trips/{tripId}`)

| Method | Endpoint | Access | Description |
| --- | --- | --- | --- |
| `POST` | `/api/trips/{tripId}/expenses` | Trip member | Create an expense paid by the current user with member splits (`201 Created`) |
| `GET` | `/api/trips/{tripId}/balances` | Trip member | Calculate per-member net balances for the trip |
| `POST` | `/api/trips/{tripId}/settlements` | Trip member | Record a settlement from the current user to another trip member (`201 Created`) |

<details>
<summary>Example: Create Expense</summary>

```json
// POST /api/trips/1/expenses
{
  "title": "Hotel Booking",
  "description": "2 nights stay",
  "category": "ACCOMMODATION",
  "amount": 200.00,
  "expenseDate": "2026-08-10",
  "splits": [
    { "userId": 1, "shareAmount": 100.00 },
    { "userId": 2, "shareAmount": 100.00 }
  ]
}
```
</details>

**Net Balance Formula:**
```text
netBalance = totalPaid - totalShare + settlementsSent - settlementsReceived
```
A positive `netBalance` means the member is owed money; a negative value means they owe money.

### Documents (`/api/trips/{tripId}/documents`)

| Method | Endpoint | Access | Description |
| --- | --- | --- | --- |
| `POST` | `/api/trips/{tripId}/documents` | Trip member/owner | Upload a file (`multipart/form-data`, field name `file`) |
| `GET` | `/api/trips/{tripId}/documents` | Trip member/owner | List uploaded documents (newest first) |
| `GET` | `/api/trips/{tripId}/documents/{documentId}/download` | Trip member/owner | Download document as attachment |
| `DELETE` | `/api/trips/{tripId}/documents/{documentId}` | Owner or uploader | Delete stored file and DB record (`204 No Content`) |

**Allowed MIME types:** `application/pdf`, `image/jpeg`, `image/png`, `image/webp`, `text/plain`, `application/msword`, `application/vnd.openxmlformats-officedocument.wordprocessingml.document`.

### Notifications (`/api/notifications`)

| Method | Endpoint | Access | Description |
| --- | --- | --- | --- |
| `GET` | `/api/notifications` | Authenticated | List current user's notifications (newest first) |
| `PATCH` | `/api/notifications/{notificationId}/read` | Recipient | Mark a notification as read |

---

## Enums Reference

- **`Role`**: `USER`, `ADMIN`
- **`AccountStatus`**: `ACTIVE`, `DISABLED`
- **`TripStatus`**: `PLANNED` (default), `ACTIVE`, `COMPLETED`, `CANCELLED`
- **`TripMemberRole`**: `OWNER`, `EDITOR`, `VIEWER`
- **`InvitationStatus`**: `PENDING`, `ACCEPTED`, `REJECTED`, `EXPIRED`, `CANCELLED`
- **`ExpenseCategory`**: `ACCOMMODATION`, `TRANSPORT`, `FOOD`, `ACTIVITIES`, `SHOPPING`, `OTHER`
- **`NotificationType`**: `INVITATION_RECEIVED`, `INVITATION_ACCEPTED`, `INVITATION_REJECTED`

---

## Error Handling

`GlobalExceptionHandler` (`@RestControllerAdvice`) returns a consistent `ApiErrorResponse` JSON payload for validation errors, unreadable bodies, oversized uploads, and `ResponseStatusException`:

```json
{
  "timestamp": "2026-12-27T12:00:00",
  "status": 400,
  "error": "Validation Failed",
  "message": "Please correct the request fields",
  "path": "/api/trips",
  "validationErrors": {
    "title": "Trip title is required"
  }
}
```
