# Requirements and Features

## Functional Requirements

### Authentication and Authorization

- A visitor can register with validated account details and a securely hashed password.
- A registered user can log in and receive an authentication token, and can log out by ending the client session and discarding the token.
- The application distinguishes `CUSTOMER` and `ADMIN` roles.
- Protected API operations require valid authentication; administrative operations require the `ADMIN` role.
- Registration must not allow a visitor to assign themselves the administrator role.
- Invalid input and authentication failures return appropriate client errors without exposing credentials or sensitive implementation details.

### Services

- Visitors and customers can browse active services and read service details.
- Administrators can create, update, activate/deactivate, and delete services, subject to existing booking references and referential integrity.
- Service input is validated, including required text and non-negative price and positive duration where those fields apply.

### Availability and Booking

- Customers can retrieve available dates and slots for a selected service.
- Availability is managed by administrators and is constrained by configured business hours and service duration.
- A customer can book an available slot and receive a confirmation containing the booking reference and appointment details.
- Booking creation rejects past dates, unavailable slots, invalid services, and conflicting bookings.
- Availability is checked again atomically when saving a booking. A database constraint or equivalent transactional locking strategy is required to prevent concurrent duplicate bookings.
- Customers can list their upcoming appointments and appointment history, and cancel only appointments they are authorized to manage.
- Appointment state changes follow an explicit transition policy; invalid transitions are rejected.

### Administration

- Administrators can view dashboard booking statistics.
- Administrators can search and view appointments, including relevant customer and service details.
- Administrators can update appointment status only through permitted transitions.
- Administrators can manage service availability and customer records within the authorization policy.

### API and Data

- The API uses JSON, resource-oriented REST endpoints, and suitable HTTP status codes.
- Request and response DTOs separate the external API contract from persistence entities.
- Input validation and centralized error responses are used consistently.
- The normalized relational model includes users, roles, services, availability, and appointments with appropriate foreign keys, uniqueness guarantees, timestamps, and indexes.
- API documentation is published through OpenAPI/Swagger, with a Postman collection for the primary workflows.

## Non-Functional Requirements

- **Security:** Hash passwords with a recognized password-hashing algorithm; keep JWT signing secrets and database credentials outside source control; validate tokens and enforce least-privilege access.
- **Consistency:** Use database transactions and integrity constraints for booking and status changes.
- **Usability:** Provide responsive layouts, accessible labels, loading and empty states, inline validation, and actionable success/error feedback.
- **Maintainability:** Keep controller, service, repository, DTO, security, and exception-handling responsibilities separated; avoid Lombok.
- **Testability:** Unit-test business rules and integration-test API authorization and booking behavior. Exercise the key customer and admin journeys in browser automation.
- **Observability:** Log operational failures with useful context while excluding passwords, tokens, and unnecessary personal data.
- **Portability:** Document local setup, required environment variables, database initialization, and verification commands.

## Acceptance Criteria

1. A customer can register and authenticate, and cannot access administrator-only operations.
2. An administrator can authenticate and manage services, availability, and appointments.
3. A customer can find and book an available future slot and see the resulting booking.
4. A slot cannot be booked twice, including when two booking requests race.
5. Invalid, past, unavailable, unauthorized, and invalid-transition requests fail with documented responses.
6. Customers can view and cancel their own eligible bookings; administrators can manage bookings according to the agreed transition policy.
7. Automated test results, screenshots, deployment state, and external repository links are reported only after those activities are actually performed.

## Confirmed Scheduling Decisions

- One shared business calendar; the initial version does not assign appointments to individual staff.
- Each service defines its appointment duration.
- Candidate appointment start times are generated on a 15-minute cadence within administrator-configured availability windows.
- A new customer booking starts as pending and requires administrator approval. Pending and approved appointments both reserve their time.
- Business time zone: `Asia/Kolkata`.
- Regular business hours: Monday-Friday, 10:00-19:00 local time. Specific availability windows are administered within these hours; weekends are closed unless the policy is changed.
- Customers may cancel up to 24 hours before the appointment. Administrators may manage appointment status according to the transition policy.

These are the confirmed initial policy values and should be revisited if the business requirements change.
