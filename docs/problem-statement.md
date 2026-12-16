# Problem Statement

## Context

Customers often need to contact a business directly to find an appointment time. This makes it difficult to compare services and availability, creates avoidable back-and-forth, and leaves customers without a dependable way to review or cancel their bookings. Staff also need a consistent place to manage services, schedules, and appointment requests.

## Problem

The system needs to coordinate customers, services, available time slots, and appointment state while protecting customer data and preventing two customers from securing the same slot. A booking must be validated against current availability at the time it is saved; checking availability earlier in the user journey is not sufficient to prevent a race between customers.

## Proposed Solution

Build a responsive web application with a React customer and administrator interface, a Java 21 Spring Boot REST API, and a MySQL relational database. Customers can register, authenticate, browse services, find and book available slots, and manage their appointments. Administrators can manage services and availability, find customer bookings, and manage appointment status.

The backend owns authorization and booking rules. Booking creation will revalidate the requested slot within a database transaction and use a database-level concurrency safeguard so simultaneous requests cannot create two active bookings for the same slot. The API will return clear validation and conflict responses, and the frontend will display those outcomes instead of assuming a booking succeeded.

## Project Goals

- Provide a clear, responsive booking experience on desktop and mobile.
- Enforce customer/admin permissions on the server for every protected operation.
- Keep user, service, availability, and appointment data consistent.
- Prevent duplicate and conflicting bookings, including simultaneous requests.
- Make the application verifiable through focused automated tests and documented API examples.
- Document which capabilities have actually been implemented, tested, and deployed; do not report planned work as completed.

## Out of Scope Until Explicitly Added

- Online payments, refunds, and invoicing.
- Email or SMS delivery.
- Multiple business locations or staff calendars.
- External calendar synchronization.
- Social login or third-party identity providers.

These features can be considered later without being prerequisites for the initial booking workflow.
