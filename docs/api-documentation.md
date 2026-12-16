# REST API Documentation

Base URL: `http://localhost:8080`

Interactive Swagger/OpenAPI: `http://localhost:8080/swagger-ui.html`

OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## Authentication

### Register customer
- `POST /api/auth/register`
- Authentication: Not required
- Body:
  ```json
  {
    "fullName": "Test Customer",
    "email": "customer@example.test",
    "password": "CustomerAa1"
  }
  ```
- Success: `201 Created`
- Errors: `400 Bad Request`, `409 Conflict`

### Login
- `POST /api/auth/login`
- Authentication: Not required
- Body:
  ```json
  {
    "email": "customer@example.test",
    "password": "CustomerAa1"
  }
  ```
- Success: `200 OK` with bearer JWT
- Errors: `401 Unauthorized`

Send authenticated requests with `Authorization: Bearer <token>`.

## Users

### Get profile
- `GET /api/users/me`
- Authentication: Customer
- Success: `200 OK`
- Errors: `401 Unauthorized`

## Services

### List active services
- `GET /api/services`
- Authentication: Not required
- Success: `200 OK`

### Get active service
- `GET /api/services/{id}`
- Authentication: Not required
- Success: `200 OK`
- Errors: `404 Not Found`

## Availability

### Get available slots
- `GET /api/availability?serviceId={id}&date=YYYY-MM-DD`
- Authentication: Not required
- Success: `200 OK`
- Errors: `400 Bad Request`, `404 Not Found`

### Create availability
- `POST /api/admin/availability`
- Authentication: Administrator
- Body:
  ```json
  {
    "startsAt": "2026-12-18T10:00:00",
    "endsAt": "2026-12-18T12:00:00"
  }
  ```
- Success: `201 Created`
- Errors: `400 Bad Request`, `409 Conflict`, `403 Forbidden`

### List availability
- `GET /api/admin/availability?date=YYYY-MM-DD`
- Authentication: Administrator
- Success: `200 OK`

### Delete availability
- `DELETE /api/admin/availability/{id}`
- Authentication: Administrator
- Success: `204 No Content`

## Appointments

### Book appointment
- `POST /api/appointments`
- Authentication: Customer
- Body:
  ```json
  {
    "serviceId": 1,
    "availabilityId": 1,
    "startsAt": "2026-12-18T10:00:00",
    "customerNotes": "Optional note"
  }
  ```
- Success: `201 Created`
- Errors: `400 Bad Request`, `404 Not Found`, `409 Conflict`

### List own appointments
- `GET /api/appointments?range=upcoming`
- Alternative range: `history`
- Authentication: Customer
- Success: `200 OK`

### Get own appointment
- `GET /api/appointments/{id}`
- Authentication: Customer
- Success: `200 OK`
- Errors: `404 Not Found`

### Cancel own appointment
- `POST /api/appointments/{id}/cancel`
- Authentication: Customer
- Success: `200 OK`
- Errors: `404 Not Found`, `409 Conflict`

## Administration

### Dashboard statistics
- `GET /api/admin/dashboard`
- Authentication: Administrator
- Success: `200 OK`

### Search appointments
- `GET /api/admin/appointments?email={email}&date=YYYY-MM-DD`
- Authentication: Administrator
- Success: `200 OK`

### Update appointment status
- `PATCH /api/admin/appointments/{id}/status`
- Authentication: Administrator
- Body:
  ```json
  {
    "status": "APPROVED"
  }
  ```
- Valid transitions are enforced by the backend.
- Success: `200 OK`
- Errors: `400 Bad Request`, `404 Not Found`, `409 Conflict`

### List customers
- `GET /api/admin/customers`
- Authentication: Administrator
- Success: `200 OK`

### List all services
- `GET /api/admin/services`
- Authentication: Administrator
- Success: `200 OK`

### Create service
- `POST /api/admin/services`
- Authentication: Administrator
- Success: `201 Created`
- Errors: `400 Bad Request`

### Update service
- `PUT /api/admin/services/{id}`
- Authentication: Administrator
- Success: `200 OK`
- Errors: `400 Bad Request`, `404 Not Found`

### Deactivate service
- `DELETE /api/admin/services/{id}`
- Authentication: Administrator
- Success: `204 No Content`
- Errors: `404 Not Found`
