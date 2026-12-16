# Deployment Guide

## Status

The application has been integrated and verified locally. Production resources have **not** been created and no live deployment is claimed.

This guide describes a Railway Free-plan deployment using:

1. A Railway MySQL service
2. A Spring Boot backend service
3. A static Railway Website for the Vite frontend

Railway's current Free plan includes $5 monthly resource usage and no required credit card. Container services sleep when idle and stop when the usage credit is exhausted; static Websites are free. Check current plan details before creating resources:

- [Railway Free plan](https://docs.railway.com/pricing/free-plan)
- [Railway MySQL](https://docs.railway.com/databases/mysql)
- [Railway Spring Boot guide](https://railway.com/guides/spring-boot)
- [Railway Websites](https://docs.railway.com/websites)
- [Railway monorepo deployments](https://docs.railway.com/deployments/monorepo)

Do not upgrade the workspace plan or attach a paid service unless you explicitly choose to do so. Free container services may cold-start after idle periods.

## Before You Start

- Sign in to Railway and connect the public GitHub repository `madesh007-dev/appointment-booking-system`.
- Create one Railway project on the Free plan.
- Do not paste credentials, JWT keys, or database URLs into GitHub, chat, source files, or screenshots. Enter secrets only into Railway's service Variables UI.
- Deploy all three services in the same Railway project so the backend can use Railway's private database hostname.

## 1. Create MySQL

Add a MySQL database service. Before its first deployment, configure its database name as `appointment_booking` if the template exposes this setting. The app expects the schema and database to be named `appointment_booking`.

Use the MySQL service's own variable reference values for connectivity:

- `MYSQLHOST`
- `MYSQLPORT`
- `MYSQLUSER`
- `MYSQLPASSWORD`
- `MYSQLDATABASE`

Keep the database private. Do not enable a public TCP proxy for routine application traffic.

### Initialize schema and sample services

Run `database/schema.sql` and `database/sample-data.sql` once against this Railway database using an authorized database administration workflow. Do not run these against the local or production DB interchangeably.

The schema creates `appointment_booking` and the tables; the sample script inserts three example services. The scripts do not create a database login or set passwords. Verify that the schema and `roles`, `users`, `user_roles`, `services`, `availability`, and `appointments` tables exist before deploying the backend.

Use only a trusted Railway database console or Railway CLI connection flow. If you use an external connection, enable public TCP access only temporarily, restrict exposure where supported, then disable it after initialization. Never add the database password to a command committed in project files.

## 2. Deploy the Backend

Create a service from the GitHub repository and set its root directory to `/backend`. Use Railway's Java/Railpack build detection; it detects the Maven project.

Set these service variables in Railway (values shown as references are Railway expressions, not literal secret values):

| Variable | Value |
|---|---|
| `DB_URL` | `jdbc:mysql://${{MySQL.MYSQLHOST}}:${{MySQL.MYSQLPORT}}/${{MySQL.MYSQLDATABASE}}?serverTimezone=UTC` |
| `DB_USERNAME` | `${{MySQL.MYSQLUSER}}` |
| `DB_PASSWORD` | `${{MySQL.MYSQLPASSWORD}}` |
| `JWT_SECRET` | A fresh Base64-encoded random key of at least 32 bytes |
| `APP_CORS_ALLOWED_ORIGINS` | `https://<frontend-domain>` |

Replace `MySQL` with the exact database service name if you named it differently. Confirm the referenced database name resolves to `appointment_booking`.

Railway provides the listening port through `PORT`; the backend now prefers that value and falls back to `SERVER_PORT` or `8080` for local runs. Generate a public HTTPS domain for the backend. The backend health check can use `GET /api/services`, which also confirms database connectivity.

To generate a JWT key locally in PowerShell (do not commit or share the output):

```powershell
$bytes = New-Object byte[] 64
$rng = New-Object Security.Cryptography.RNGCryptoServiceProvider
$rng.GetBytes($bytes)
$rng.Dispose()
[Convert]::ToBase64String($bytes)
```

Enter the generated value directly in Railway's backend Variables UI.

## 3. Deploy the Frontend Website

Create a Railway **Website** service from the same GitHub repository and set its root directory to `/frontend`.

- Build command: `npm ci && npm run build`
- Output directory: `dist`
- Set `VITE_API_BASE_URL` to `https://<backend-domain>/api`
- Enable SPA fallback to `index.html` if Railway does not detect it automatically.
- Generate an HTTPS domain for the Website.

After obtaining the Website domain, set the backend's `APP_CORS_ALLOWED_ORIGINS` to that exact origin (scheme and hostname, no path), then redeploy the backend if needed.

## 4. Production Admin Provisioning

Customer registration does not grant administrator access. Register the intended administrator through the application, then use an authorized, private database administration session to associate that user's ID with the existing `ADMIN` role. Do not add a public admin-registration endpoint or store a plaintext password in SQL.

## 5. Verification Checklist

Do not call deployment complete until all checks pass:

- [ ] Backend deployment reports healthy; `GET https://<backend-domain>/api/services` returns the seeded services.
- [ ] `GET https://<backend-domain>/swagger-ui.html` loads.
- [ ] Frontend HTTPS domain loads and service listing is populated.
- [ ] Browser developer console shows no CORS, mixed-content, or API failures.
- [ ] Register a new customer and sign in.
- [ ] Create an availability window as admin, then book a slot as customer.
- [ ] Verify pending confirmation and admin approval.
- [ ] Verify duplicate slot returns a conflict and does not create a second booking.
- [ ] Verify customer cancellation behavior and role-based admin access.
- [ ] Confirm database connectivity survives service restart and data persists.
- [ ] Review Railway usage so the Free-plan limit is not exceeded.

## Rollback and Data Safety

- MySQL on the Free plan is a single-node database. Set up and test backups before using real customer data.
- Do not expose MySQL publicly except for a temporary, restricted setup operation; close public access immediately afterward.
- Never test destructive database operations against production.
- If a deployment fails, inspect Railway deployment logs without copying secrets into chat or public issue trackers.

## Required User Actions

The repository owner must create/connect the Railway project, add the database and application services, enter secrets privately, and run schema initialization. Once the service domains are available, provide only the public frontend and backend URLs for verification; do not send account credentials or secret environment values.
