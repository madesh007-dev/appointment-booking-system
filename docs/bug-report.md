# Bug Report

Execution date: 2026-12-14

| Defect ID | Area | Symptom | Root Cause | Resolution | Regression Result |
|---|---|---|---|---|---|
| DEF-001 | CORS/integration | Browser blocked `/api/services` calls | Frontend origin `127.0.0.1:5173` was absent from backend CORS configuration | Added both `localhost:5173` and `127.0.0.1:5173` to ignored local configuration | Fixed; browser API calls pass |
| DEF-002 | Database setup | `/api/services` returned an empty list | Initial sample-data script had not been executed | Executed `database/sample-data.sql` through the existing app account; no credentials changed | Fixed; three services returned |
| DEF-003 | Local configuration | Backend rejected `JWT_SECRET` | Secret was malformed or not valid Base64 | Replaced the local ignored secret with a generated 64-byte Base64 key | Fixed; backend started |
| DEF-004 | Playwright test | Dashboard heading assertion failed | Test looked for a heading containing `Your daybook`, but the heading is user-specific | Asserted the `YOUR DAYBOOK` label and the `/Good to see you,/` heading instead | Fixed; test passed |
| DEF-005 | Playwright test | Logout locator timed out | Test used `getByRole("link")`, while logout is a button | Changed locator to `getByRole("button", { name: "Log out" })` | Fixed; test passed |

## Open Defects

No confirmed open application defects remain.

## Blocked/Unexecuted Items
- Full Playwright appointment-booking and cancellation workflow is not yet automated.
- Full Playwright admin create/update/delete workflow is not yet automated.
- Postman collection execution is pending Phase 9 documentation.
- Cross-browser testing is not included in the current local run.
