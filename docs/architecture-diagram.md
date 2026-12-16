# Application Architecture

## Component Diagram

```mermaid
flowchart LR
    Browser["Customer / Admin browser"]
    UI["React application<br/>React Router, Axios, HTML/CSS"]
    API["Spring Boot REST API"]
    Security["Spring Security<br/>JWT authentication + role authorization"]
    Controller["Controllers<br/>request validation + DTO mapping"]
    Service["Services<br/>booking rules + transactions"]
    Repo["Spring Data JPA repositories"]
    DB[("MySQL")]
    Docs["OpenAPI / Swagger"]

    Browser --> UI
    UI -->|"HTTPS JSON requests<br/>Bearer token for protected calls"| API
    API --> Security
    Security --> Controller
    Controller --> Service
    Service --> Repo
    Repo -->|"Hibernate / JPA"| DB
    API -. "API contract" .-> Docs
```

## Request and Booking Flow

1. The React application sends a request to the REST API. Protected requests include the JWT in the `Authorization: Bearer` header.
2. Spring Security validates the token and checks the caller's role before a protected controller operation is allowed.
3. The controller validates the request shape and delegates business behavior to a service.
4. For a booking, the service verifies the customer, service, requested time, and current availability, then saves the appointment within a transaction.
5. The booking transaction locks the selected availability window, verifies that the requested appointment fits in it, and checks for overlapping pending or approved appointments. The lock makes competing bookings against that window serialize; the API maps a conflict to a documented response.
6. Repositories persist and retrieve data through JPA/Hibernate. The controller returns a DTO; the frontend displays the confirmed result or a specific error.

## Backend Responsibilities

- **Controller:** HTTP contract, authorization boundary, request/response mapping.
- **Service:** business rules, ownership checks, status transition checks, transaction boundaries.
- **Repository:** typed persistence queries and database interaction.
- **Entity:** persisted relationships and integrity-relevant fields.
- **DTO:** validated API inputs and stable response shapes.
- **Security:** password hashing, JWT processing, and role-based authorization.
- **Exception handling:** consistent error payloads and HTTP status mapping.

## Deployment Shape

The initial deployment target is a static React frontend, a separately hosted Spring Boot API, and a managed MySQL database. The browser communicates with the API over HTTPS. Environment-specific endpoints and credentials are configured outside committed source files. A specific hosting provider, public URL, GitHub repository, and demonstration recording remain pending and require actual account access and deployment verification.

## Design Constraints

- The backend is the source of truth for availability, authorization, and appointment state.
- The frontend must not be trusted to enforce booking rules or roles.
- The booking write path must remain safe under concurrent requests for the same availability window.
- Database and API details (including final uniqueness strategy, indexes, and state transitions) will be finalized in the database and backend phases after the scheduling decisions are confirmed.
