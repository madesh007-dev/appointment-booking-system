# Daybook Appointment Booking System

A full-stack appointment booking application with customer and administrator workflows. Customers browse services, check availability, request appointments, review their bookings, and cancel eligible appointments. Administrators manage services, availability, customers, and appointment status.

## Features

- Customer registration and JWT login
- Role-based customer and administrator access
- Service catalog with descriptions, durations, and prices
- Business-hours availability and appointment slots
- Transactional booking with serialized slot checks and conflict rejection
- Customer appointment list, history, and cancellation cutoff
- Administrator dashboard, service management, customer listing, availability, and appointment status management
- Responsive React interface
- Swagger/OpenAPI, Postman collection, JUnit/Mockito, REST Assured, and Playwright coverage

## Technology

- Frontend: React 18, JavaScript, Vite, Axios, React Router
- Backend: Java 21, Spring Boot 3.4, Spring Web, Spring Data JPA, Spring Security, Hibernate, Maven, JWT
- Database: MySQL 8
- Tests: JUnit 5, Mockito, REST Assured, Playwright

## Repository Layout

```text
appointment-booking-system/
├── automation/
│   ├── api-tests/                 # Live REST Assured tests (in backend test source)
│   └── ui-tests/                  # Playwright tests and screenshot script
├── backend/                       # Spring Boot API
├── database/                      # MySQL schema and sample data
├── docs/                          # Requirements, architecture, API, test reports, screenshots
├── frontend/                      # React/Vite application
├── postman/                       # Postman collection
└── README.md
```

## Prerequisites

- Java 21
- Maven 3.9+
- Node.js 20+
- MySQL 8

## Database Setup

1. Execute `database/schema.sql` in MySQL Workbench or with the MySQL client. This creates the `appointment_booking` database, tables, constraints, and customer/admin role rows.
2. Execute `database/sample-data.sql` to insert the example services.
3. Configure an application MySQL account with access to this database using your local MySQL administration process. Do not put database credentials in source control.

The schema intentionally does not create database users or set passwords.

## Local Environment

### Backend

Copy `backend/.env.example` to the ignored `backend/.env.local`, then set the local database values and a fresh Base64-encoded JWT secret of at least 32 bytes. Keep the file private and do not commit it.

Start the backend:

```powershell
cd backend
.\run-local.ps1
```

The API starts at `http://localhost:8080`. Hibernate validates the database schema at startup; it does not create tables automatically.

### Frontend

Copy `frontend/.env.example` to `frontend/.env.local` only if you need to override the default API base URL. Then run:

```powershell
cd frontend
npm ci
npm run dev
```

The Vite development server normally runs at `http://localhost:5173`.

## Administrator Access

Public registration creates customer accounts only. To provision an administrator, first register the account, then assign the existing `ADMIN` role using an authorized, private database administration process. Never expose a database password, JWT secret, or production administrator credentials in this repository.

## API Documentation

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- Human-readable API reference: [`docs/api-documentation.md`](docs/api-documentation.md)
- Postman collection: [`postman/appointment-booking-collection.json`](postman/appointment-booking-collection.json)

## Testing

Backend unit/regression tests:

```powershell
cd backend
mvn clean test
```

Live REST Assured tests require the backend, MySQL, and sample services to be running:

```powershell
cd backend
mvn -Dapi.tests.enabled=true -Dtest=LiveApiTest test
```

Frontend production build:

```powershell
cd frontend
npm ci
npm run build
```

Playwright UI tests require the frontend and backend to be running:

```powershell
cd automation/ui-tests
npm ci
npx playwright install chromium
npm test
```

Capture actual local UI screenshots:

```powershell
cd automation/ui-tests
npm run screenshots
```

See [`docs/test-plan.md`](docs/test-plan.md), [`docs/test-cases.xlsx`](docs/test-cases.xlsx), and [`docs/test-execution-report.html`](docs/test-execution-report.html) for test evidence. Live API tests are opt-in so a normal Maven build does not require an already-running API server.

## Business Rules

- Time zone: `Asia/Kolkata`
- Business days: Monday-Friday
- Business hours: 10:00-19:00
- Slot increments: 15 minutes
- Customer cancellations must be at least 24 hours before the appointment
- Pending and approved appointments reserve their time

## Current Delivery Status

Completed locally: application implementation, MySQL integration, unit and live API testing, Playwright smoke tests, API documentation, Postman collection, test reports, and actual UI screenshots.

Completed: public GitHub publication at [madesh007-dev/appointment-booking-system](https://github.com/madesh007-dev/appointment-booking-system).

Not represented as complete: production deployment, cross-browser testing, and demonstration video. See [`docs/deployment.md`](docs/deployment.md) for the deployment setup; production hosting still requires account setup, configuration, and live verification.

## Security Notes

- Never commit `.env.local`, passwords, signing keys, or live tokens.
- Use a unique random JWT secret in each environment.
- Use TLS and managed secret storage in a production deployment.
- Provision administrator access only through a trusted process.
- Local test accounts and test records are for development only.
