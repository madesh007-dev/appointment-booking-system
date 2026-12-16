# Database ER Diagram

The diagram shows the initial normalized relational model. Appointments store UTC timestamps; the application interprets and validates business hours in `Asia/Kolkata`.

```mermaid
erDiagram
    USERS {
        BIGINT id PK
        VARCHAR full_name
        VARCHAR email UK
        VARCHAR password_hash
        BOOLEAN enabled
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    ROLES {
        BIGINT id PK
        VARCHAR name UK
        TIMESTAMP created_at
    }

    USER_ROLES {
        BIGINT user_id PK, FK
        BIGINT role_id PK, FK
        TIMESTAMP assigned_at
    }

    SERVICES {
        BIGINT id PK
        VARCHAR name
        TEXT description
        INT duration_minutes
        DECIMAL price
        BOOLEAN active
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    AVAILABILITY {
        BIGINT id PK
        DATETIME starts_at_utc
        DATETIME ends_at_utc
        BIGINT created_by FK
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    APPOINTMENTS {
        BIGINT id PK
        BIGINT customer_id FK
        BIGINT service_id FK
        BIGINT availability_id FK
        DATETIME starts_at_utc
        DATETIME ends_at_utc
        VARCHAR status
        VARCHAR customer_notes
        TIMESTAMP created_at
        TIMESTAMP updated_at
    }

    USERS ||--o{ USER_ROLES : assigned
    ROLES ||--o{ USER_ROLES : grants
    USERS o|--o{ AVAILABILITY : creates
    USERS ||--o{ APPOINTMENTS : books
    SERVICES ||--o{ APPOINTMENTS : selected_for
    AVAILABILITY ||--o{ APPOINTMENTS : contains
```

## Integrity and Booking Concurrency

- `users.email`, `roles.name`, and an availability window are unique.
- `user_roles` uses a composite primary key so the same role cannot be assigned twice to a user.
- Foreign keys prevent deleting a user, service, or availability window while referenced by an appointment.
- Appointment checks constrain timestamps and allowed status values. The non-unique interval index supports overlap queries while allowing a cancelled or rejected appointment's time to be booked again.
- Booking creation must run in a transaction, lock the selected `availability` row (`SELECT ... FOR UPDATE`), confirm the requested interval is inside the window, and reject any overlapping appointment whose status is `PENDING_APPROVAL` or `APPROVED`. All bookings in a window use the same lock, serializing concurrent attempts; this is what prevents duplicate and overlapping active bookings.
- Availability windows for the shared calendar must not overlap. Their creation/update service validates this rule. The booking service also verifies the requested service duration fits within the selected window and the configured business hours.
- The database stores UTC `DATETIME` values by convention. The application converts local business times using the configured `Asia/Kolkata` zone before persistence and presentation.
