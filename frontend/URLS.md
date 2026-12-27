# Frontend URLs & API Reference

## 1. Frontend Routes (`src/main.tsx`)

Base URL (dev): `http://localhost:5173`

| Path | Page Component | Auth Required |
| :--- | :--- | :--- |
| `/` | `AttendeeLandingPage` | No |
| `/login` | `LoginPage` | No |
| `/callback` | `CallbackPage` | No |
| `/events/:id` | `PublishedEventsPage` | No |
| `/organizers` | `OrganizersLandingPage` | No |
| `/events/:eventId/purchase/:ticketTypeId` | `PurchaseTicketPage` | Yes |
| `/dashboard` | `DashboardPage` | Yes |
| `/dashboard/events` | `DashboardListEventsPage` | Yes |
| `/dashboard/events/create` | `DashboardManageEventPage` | Yes |
| `/dashboard/events/update/:id` | `DashboardManageEventPage` | Yes |
| `/dashboard/tickets` | `DashboardListTickets` | Yes |
| `/dashboard/tickets/:id` | `DashboardViewTicketPage` | Yes |
| `/dashboard/validate-qr` | `DashboardValidateQrPage` | Yes |

---

## 2. Backend API Endpoints (`src/lib/api.ts`)

All `/api/*` requests are proxied by Vite (`vite.config.ts`) to `VITE_API_PROXY_TARGET` (default `http://localhost:8080`, or `http://backend:8080` in Docker Compose).

### Organizer Events
| Method | Endpoint | Function | Auth | Response |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/events` | `createEvent` | Bearer JWT | `void` (`201 Created`) |
| `PUT` | `/api/v1/events/{id}` | `updateEvent` | Bearer JWT | `void` |
| `GET` | `/api/v1/events?page={page}&size=2` | `listEvents` | Bearer JWT | `SpringBootPagination<EventSummary>` |
| `GET` | `/api/v1/events/{id}` | `getEvent` | Bearer JWT | `EventDetails` |
| `DELETE` | `/api/v1/events/{id}` | `deleteEvent` | Bearer JWT | `void` |

### Published Events (Public)
| Method | Endpoint | Function | Auth | Response |
| :--- | :--- | :--- | :--- | :--- |
| `GET` | `/api/v1/published-events?page={page}&size=4` | `listPublishedEvents` | No | `SpringBootPagination<PublishedEventSummary>` |
| `GET` | `/api/v1/published-events?q={query}&page={page}&size=4` | `searchPublishedEvents` | No | `SpringBootPagination<PublishedEventSummary>` |
| `GET` | `/api/v1/published-events/{id}` | `getPublishedEvent` | No | `PublishedEventDetails` |

### Tickets & QR Codes
| Method | Endpoint | Function | Auth | Response |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/events/{eventId}/ticket-types/{ticketTypeId}/tickets` | `purchaseTicket` | Bearer JWT | `void` |
| `GET` | `/api/v1/tickets?page={page}&size=8` | `listTickets` | Bearer JWT | `SpringBootPagination<TicketSummary>` |
| `GET` | `/api/v1/tickets/{id}` | `getTicket` | Bearer JWT | `TicketDetails` |
| `GET` | `/api/v1/tickets/{id}/qr-codes` | `getTicketQr` | Bearer JWT | `Blob` (image) |

### Ticket Validation
| Method | Endpoint | Function | Auth | Response |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/ticket-validations` | `validateTicket` | Bearer JWT | `TicketValidationResponse` |

---

## 3. OIDC / Keycloak Configuration (`src/main.tsx`)

| Setting | Value |
| :--- | :--- |
| `authority` | `http://localhost:9090/realms/event-ticket-platform` |
| `client_id` | `event-ticket-platform-app` |
| `redirect_uri` | `http://localhost:5173/callback` |
