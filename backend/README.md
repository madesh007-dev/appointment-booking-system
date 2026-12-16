# Appointment Booking API

## Requirements

- Java 21
- Maven 3.9+
- MySQL 8.0.16+ (the schema uses enforced `CHECK` constraints)

## Database Setup

From the `backend` directory in PowerShell, apply the schema and sample services:

```powershell
Get-Content -Raw ..\database\schema.sql | mysql --user=$env:DB_USERNAME --password
Get-Content -Raw ..\database\sample-data.sql | mysql --user=$env:DB_USERNAME --password
```

The schema creates `appointment_booking` and the `CUSTOMER`/`ADMIN` roles. It does not create an administrator account or contain a default password.

## Configure and Run

Create a local-only `backend\.env.local` from `backend\.env.example`, then fill in its values. This filename is ignored by Git. Use a dedicated MySQL account and a random Base64-encoded JWT key of at least 32 bytes; do not send or commit secrets.

```powershell
Copy-Item .env.example .env.local
.\run-local.ps1
```

The API listens on port `8080`. `spring.jpa.hibernate.ddl-auto=validate` checks that the database schema exists and matches the mapped entities; it does not create or alter tables.

Apply `..\database\schema.sql` using a local MySQL administrator account. Create a separate `appointment_app` account and grant it only `SELECT`, `INSERT`, `UPDATE`, and `DELETE` on `appointment_booking.*`; use that account in `.env.local`.

To run the unit tests:

```powershell
mvn clean test
```

Live REST Assured tests require a running backend and local database; enable them explicitly:

```powershell
mvn "-Dapi.tests.enabled=true" "-Dtest=LiveApiTest" test
```

For Railway deployment setup and the current application status, see [`../docs/deployment.md`](../docs/deployment.md) and the [API reference](../docs/api-documentation.md).

## API Entry Points

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- Registration and login: `/api/auth/register`, `/api/auth/login`
- Public services and slots: `/api/services`, `/api/availability`
- Customer bookings and profile: `/api/appointments`, `/api/users/me`
- Administrator operations: `/api/admin/**`

Protected requests use `Authorization: Bearer <token>`. JWT expiry is one hour by default. Stateless logout means the client discards its token; a token already issued remains valid until expiry.

## Administrator Provisioning

Register the intended operator through the normal registration endpoint, then have a trusted database operator assign the `ADMIN` role. Do not expose role assignment through public registration or place passwords in SQL. The shared login endpoint issues the user's current roles.

## Booking Rules

- Business time zone: `Asia/Kolkata`; regular open days are Monday-Friday, 10:00-19:00.
- Administrators create non-overlapping availability windows inside those hours. Boundaries use 15-minute increments.
- Customer start times are generated every 15 minutes; the selected service's duration must fit in the window.
- New bookings are `PENDING_APPROVAL`; pending and approved appointments reserve time.
- Booking creation locks the availability row and checks interval overlap in a `READ_COMMITTED` transaction.
- Customers may cancel pending or approved bookings at least 24 hours before start. Administrators may transition pending bookings to approved, rejected, or cancelled, and approved bookings to cancelled or completed.

Exact endpoint payloads and status codes are documented in [`../docs/api-documentation.md`](../docs/api-documentation.md).
