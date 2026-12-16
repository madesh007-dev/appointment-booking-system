# Test Plan

## Objective

Verify authentication, authorization, service listing, appointment booking, cancellation, status transitions, concurrency protection, responsive UI behavior, and database integration.

## Scope

### In scope
- Customer registration and login
- Invalid and duplicate registration
- JWT and role-based authorization
- Public and protected REST endpoints
- Active service listing
- Appointment booking and duplicate-slot prevention
- Past-date and outside-hours validation
- Cancellation cutoff
- Admin status transitions
- Simultaneous booking attempts
- Customer registration, login, logout, and navigation in Chromium

### Out of scope for Phase 8
- Final production deployment
- External hosting validation
- Cross-browser automation
- Postman collection execution
- Full screenshot capture

## Test Types
- JUnit 5 unit tests
- Mockito service tests
- REST Assured live API tests
- PowerShell live API assertions
- Playwright Chromium UI tests
- Manual database and integration verification

## Entry Criteria
- Java 21 and Maven available
- Backend running on port 8080
- MySQL database `appointment_booking` available
- React application running on port 5173
- Local environment configuration available

## Exit Criteria
- Automated suites report zero failures
- Fixed defects pass regression tests
- No uninvestigated defect is hidden
- Blocked or unexecuted scenarios are explicitly listed

## Execution Environment
- OS: Windows
- MySQL: 8.0.45
- Backend: Spring Boot 3.4.3, Java 21
- Frontend: React 18, Vite 6
- Browser: Chromium through Playwright
- Execution date: 2026-12-14
