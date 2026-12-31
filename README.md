# Event Ticket Platform

A full-stack event ticketing platform built with **Spring Boot 3 (Java 21)**, **React 19 + Vite + TypeScript**, **PostgreSQL**, **Redis**, and **Keycloak (OAuth2 / OIDC)**. Supports event creation and management for organizers, public event discovery and ticket purchasing for attendees with generated QR codes, Redis caching for published event details, and ticket validation (QR scan or manual ID) for staff.

---

## Table of Contents

- [Features](#features)
- [Architecture](#architecture)
- [Tech Stack](#tech-stack)
- [Project Structure](#project-structure)
- [Domain Model](#domain-model)
- [API Reference](#api-reference)
- [Ticket Lifecycle](#ticket-lifecycle)
- [Caching (Redis)](#caching-redis)
- [Getting Started](#getting-started)
- [Keycloak Configuration](#keycloak-configuration)
- [Error Handling](#error-handling)
- [Useful Commands](#useful-commands)

---

## Features

- **Authentication, RBAC & Auto-Provisioning**
  - OAuth2 / OIDC login via Keycloak with stateless JWT authentication (`Bearer` tokens).
  - Role extraction from Keycloak's `realm_access.roles` claim via `JwtAuthenticationConverter` (organizer endpoints restricted to `ROLE_ORGANIZER`).
  - Automatic user provisioning on first authenticated request via `UserProvisioningFilter`.
- **Caching**
  - Redis Cache-Aside caching for public event details (`GET /api/v1/published-events/{eventId}`) with JSON serialization, 10-minute TTL, and automatic eviction on update/delete.
- **Organizers**
  - Create, list (paginated), view, update (including syncing/adding/removing ticket types), and delete events.
  - Supports multiple ticket types per event with price, description, and optional `totalAvailable` limit.
- **Attendees**
  - Browse and search published events without logging in.
  - Purchase tickets with pessimistic locking (`PESSIMISTIC_WRITE`) to prevent overselling.
  - View purchased tickets and render PNG QR codes generated server-side with ZXing.
- **Staff**
  - Validate tickets via **QR scan** (`qr_codes.id`) or **manual entry** (`tickets.id`).
  - Automatically flags already-validated tickets as `INVALID` to prevent reuse.

---

## Architecture

```mermaid
flowchart LR
    Browser["Browser (localhost:5173)"] --> Frontend["Frontend (React + Vite)"]
    Browser -->|"OIDC Login / Token"| Keycloak["Keycloak (localhost:9090)"]
    Frontend -->|"/api/* proxy"| Backend["Backend (Spring Boot :8080)"]
    Backend -->|"JWKS validation"| Keycloak
    Backend --> Redis["Redis 7 (:6379)"]
    Backend --> DB["PostgreSQL 17 (:5432)"]
```

- All frontend API calls use relative `/api/v1/*` paths, proxied by Vite (`frontend/vite.config.ts`) to `http://backend:8080` inside Docker Compose (or `http://localhost:8080` locally).
- CORS is also configured in `SecurityConfig` for `http://localhost:5173`.
- Public `GET /api/v1/published-events/**` routes are accessible without authentication; `/api/v1/events/**` requires `ROLE_ORGANIZER` (except `POST /api/v1/events/*/ticket-types/*/tickets`, which allows any authenticated user to purchase tickets); all other endpoints require a valid Keycloak JWT.

---

## Tech Stack

### Backend (`backend/`)
- **Java 21**, **Spring Boot 3.4.3**
- **Spring Web** & **Spring Validation** (Jakarta Bean Validation)
- **Spring Data JPA** + **PostgreSQL 17** (+ H2 runtime dependency)
- **Spring Data Redis** + **Redis 7** for DTO caching (`@Cacheable` / `@CacheEvict`)
- **Spring Security** & **OAuth2 Resource Server** (JWT)
- **MapStruct 1.6.3** + **Lombok** (`lombok-mapstruct-binding`)
- **ZXing 3.5.3** (`core` + `javase`) for PNG QR code generation
- **JPA Auditing** (`@EnableJpaAuditing` in `JpaAuditingConfig`)

### Frontend (`frontend/`)
- **React 19**, **TypeScript**, **Vite 6**
- **React Router 7**
- **Tailwind CSS v4** & **Radix UI** components
- **react-oidc-context** / **oidc-client-ts**
- **@yudiel/react-qr-scanner** for live QR code scanning

### Infrastructure
- **Docker Compose** (PostgreSQL 17, Redis 7, Keycloak, Spring Boot backend, Vite frontend with bind mounts)

---

## Project Structure

```text
ticket-platform/
├── docker-compose.yml              # Full stack orchestration (db, keycloak, backend, frontend)
├── backend/
│   ├── Dockerfile                  # Multi-stage Java 21 build & runtime image
│   ├── pom.xml                     # Maven dependencies & MapStruct/Lombok config
│   └── src/main/
│       ├── resources/
│       │   └── application.properties
│       └── java/com/example/ticket_platform/
│           ├── config/             # SecurityConfig, JwtAuthenticationConverter,
│           │                       # JpaAuditingConfig, QrCodeConfig, RedisConfig
│           ├── controller/         # EventController, PublishedEventController,
│           │                       # TicketTypeController, TicketController,
│           │                       # TicketValidationController, GlobalExceptionHandler
│           ├── domain/
│           │   ├── *Request.java   # Domain request records (Create/Update Event & TicketType)
│           │   ├── dtos/           # Validated request/response DTO records & ErrorDto
│           │   └── entities/       # JPA entities & status/method enums
│           ├── exceptions/         # EventTicketException & domain-specific subclasses
│           ├── filter/             # UserProvisioningFilter (Keycloak JWT -> DB sync)
│           ├── mappers/            # MapStruct mappers (Event, Ticket, TicketValidation)
│           ├── repository/         # Spring Data JPA repositories
│           └── services/           # Service interfaces, PublishedEventCacheService & impl/ classes
└── frontend/
    ├── Dockerfile                  # Node 22 Vite dev server container
    ├── URLS.md                     # Detailed frontend routes & API reference
    ├── vite.config.ts              # /api proxy configuration
    └── src/
        ├── components/             # ProtectedRoute & UI components
        ├── domain/                 # TypeScript domain interfaces & enums
        ├── hooks/                  # Role & auth helper hooks
        ├── lib/                    # API client (api.ts)
        └── pages/                  # Attendee, Organizer, and Staff pages
```

---

## Domain Model

```mermaid
erDiagram
    USER ||--o{ EVENT : organizes
    USER }o--o{ EVENT : attends
    USER }o--o{ EVENT : staffs
    USER ||--o{ TICKET : purchases
    EVENT ||--o{ TICKET_TYPE : defines
    TICKET_TYPE ||--o{ TICKET : issues
    TICKET ||--o{ QR_CODE : has
    TICKET ||--o{ TICKET_VALIDATION : records
```

- All entities use `UUID` primary keys and JPA auditing (`createdAt`, `updatedAt`).
- `User` and `QrCode` implement `Persistable<UUID>` so manually assigned UUIDs (from Keycloak `sub` claim and QR image generation) persist cleanly with a single `INSERT`.
- `Event.ticketTypes` uses `cascade = CascadeType.ALL, orphanRemoval = true` so creating, updating, and deleting an event manages its ticket types automatically.

---

## API Reference

### Public Endpoints (No Auth)
| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/v1/published-events?q={query}&page={page}&size={size}` | List or search `PUBLISHED` events (paginated) |
| `GET` | `/api/v1/published-events/{eventId}` | Get published event details and ticket types |

### Organizer Events (Bearer JWT)
| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/v1/events` | Create an event with ticket types (`201 Created`) |
| `GET` | `/api/v1/events?page={page}&size={size}` | List events owned by the authenticated organizer |
| `GET` | `/api/v1/events/{eventId}` | Get details of an organizer's event |
| `PUT` | `/api/v1/events/{eventId}` | Update event and sync ticket types (create/update/delete) |
| `DELETE` | `/api/v1/events/{eventId}` | Delete an organizer's event (`204 No Content`) |

### Tickets & QR Codes (Bearer JWT)
| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/v1/events/{eventId}/ticket-types/{ticketTypeId}/tickets` | Purchase a ticket (`204 No Content`) |
| `GET` | `/api/v1/tickets?page={page}&size={size}` | List authenticated user's tickets |
| `GET` | `/api/v1/tickets/{ticketId}` | Get ticket details |
| `GET` | `/api/v1/tickets/{ticketId}/qr-codes` | Retrieve ticket QR code image (`image/png`) |

### Ticket Validation (Bearer JWT)
| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/v1/ticket-validations` | Validate by `QR_SCAN` (`qr_codes.id`) or `MANUAL` (`tickets.id`) |

---

## Ticket Lifecycle

1. **Purchase**: Attendee purchases a ticket at `/events/:eventId/purchase/:ticketTypeId`. The backend locks the `TicketType`, verifies availability, saves a `Ticket` (`status = PURCHASED`), and generates an `ACTIVE` `QrCode` PNG encoded with the QR code's `UUID`.
2. **View Ticket & QR Code**: Attendee opens `/dashboard/tickets` → `/dashboard/tickets/:id` to view details and the PNG QR code.
3. **Validate**: Staff user opens `/dashboard/validate-qr` (automatic redirect from `/dashboard` for Staff role) and validates via:
   - **`QR_SCAN`** (sends `qr_codes.id`), or
   - **`MANUAL`** (sends `tickets.id`).
4. **Result**:
   - First validation records `TicketValidation` with **`VALID`**.
   - Subsequent validations record **`INVALID`** (prevents ticket reuse).
   - Unknown IDs return **`404 Not Found`**.

---

## Caching (Redis)

The platform uses the **Cache-Aside** pattern with **Redis 7** to speed up read-heavy public event detail lookups while keeping writes consistent with PostgreSQL:

- **Cached**: `publishedEventDetails::<eventId>` (`GetPublishedEventDetailsResponseDto`, serialized as readable JSON with `JavaTimeModule` and a **10-minute TTL**; `null` results are not cached).
- **Evicted**: `EventController.updateEvent` and `EventController.deleteEvent` call `PublishedEventCacheService.evictPublishedEventDetails(eventId)` (`@CacheEvict`) so updates and deletions immediately invalidate stale cache entries.
- **Not cached**: Ticket purchases (`PESSIMISTIC_WRITE` lock) and ticket validations always hit PostgreSQL directly to guarantee consistency.

Inspect cache entries live with:

```bash
docker compose exec redis redis-cli KEYS "*"
docker compose exec redis redis-cli GET "publishedEventDetails::<EVENT_ID>"
docker compose exec redis redis-cli TTL "publishedEventDetails::<EVENT_ID>"
```

---

## Getting Started

### Prerequisites
- Docker & Docker Compose

### Run the Full Stack

```bash
docker compose up -d
```

Services will be available at:
| Service | URL |
| :--- | :--- |
| Frontend (React/Vite) | `http://localhost:5173` |
| Backend API (Spring Boot) | `http://localhost:8080` |
| Keycloak Admin Console | `http://localhost:9090` (`admin` / `admin`) |
| PostgreSQL 17 | `localhost:5432` (`ticket_platform` / `postgres`) |

---

## Keycloak Configuration

In the Keycloak Admin Console (`http://localhost:9090`):

1. Create/select the realm **`event-ticket-platform`** (switch from `master` in the top-left realm dropdown).
2. Create a public OIDC client with:
   - **Client ID**: `event-ticket-platform-app`
   - **Client authentication**: `OFF`
   - **Standard flow**: `ON`
   - **Valid redirect URIs**: `http://localhost:5173/*`
   - **Web origins**: `http://localhost:5173` (or `+`)
3. Configure realm roles and users for **Organizer**, **Attendee**, and **Staff**.

---

## Error Handling

All API errors return `{ "error": "..." }` (`ErrorDto`) via `GlobalExceptionHandler`:

| Exception | HTTP Status |
| :--- | :--- |
| `MethodArgumentNotValidException` / `ConstraintViolationException` | `400 Bad Request` |
| `EventUpdateException` / `TicketsSoldOutException` | `400 Bad Request` |
| `UserNotFoundException` / `EventNotFoundException` | `404 Not Found` |
| `TicketTypeNotFoundException` / `TicketNotFoundException` / `QrCodeNotFoundException` | `404 Not Found` |
| `QrCodeGenerationException` / unhandled `Exception` | `500 Internal Server Error` |

---

## Useful Commands

```bash
# Start all services
docker compose up -d

# Restart backend after Java or application.properties changes (bind-mounted)
docker compose restart backend

# Clean and compile backend inside Docker
docker compose exec backend ./mvnw clean test-compile

# Rebuild images after changing pom.xml, package.json, or Dockerfiles
docker compose up -d --build

# Follow backend logs
docker compose logs -f backend

# Stop services WITHOUT deleting database or Keycloak volumes
docker compose down
```

> **Note**: Avoid running `docker compose down -v` unless you intentionally want to wipe the `postgres-data` and `keycloak-data` volumes.
