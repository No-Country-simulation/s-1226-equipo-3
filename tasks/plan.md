# Implementation Plan: Frontend to Backend Integration

## Overview

Replace demo/Supabase frontend data with the real Spring Boot API, starting with authentication and contacts. Integration will proceed vertically: API client and auth, then real contact listing, filters and pagination, then contact creation/detail, and eventually inbox/tasks/dashboard/settings.

## Current State

- Backend `develop` contains auth, users, funnel stages, tags, contacts and BE-12 tag operations.
- Old branch `origin/integracion-frontend` commit `3c802ab` is already in `develop` by ancestry; frontend tree comparison against `develop` is unchanged.
- Frontend baseline build passes after `npm ci` (`npm run build`, Vite build success).
- Frontend is still demo-backed by `TenantAuthProvider`, `demoData.ts`, organization/role switchers and local state.
- Frontend retains a Supabase dependency and `@supabase/supabase-js` client, but no source file currently uses the client.
- Existing project already tracks FE-01 through FE-14.
- Implementation started in new branch `feature/frontend-integration-foundation`.

## Architecture Decisions

- Add a typed API client under `frontend/src/shared/api/`.
- Store the access token outside demo tenant state, preferably in secure in-memory state plus refresh strategy.
- Keep login response and RFC 7807 error handling explicit.
- Replace `Organization` demo switching with one real company from `/api/v1/auth/me`.
- Align frontend numeric IDs and backend enum values:
  - `UserRole`: `ADMIN | AGENT`
  - `ContactType`: `LEAD | CUSTOMER`
  - Organization: `Company`
- Integrate contacts before other modules: read list first, then create/update/detail.
- Keep demo components runnable only as fallback during migration, not as production path.

## Task List

### Phase 1: API Foundation

- [ ] Task 1: Create typed API client and environment configuration.
- [ ] Task 2: Replace demo auth provider with real login/session state.
- [ ] Task 3: Add login screen/route guard and 401/403 handling.
- [ ] Task 4: Align CRM frontend types with backend contracts.

### Checkpoint: Foundation

- [ ] Backend login works from frontend.
- [ ] `/api/v1/auth/me` returns company and user.
- [ ] Refresh and logout are not silently simulated.
- [ ] No hardcoded demo organization or role switch remains on authenticated routes.

### Phase 2: Contacts Vertical Slice

- [ ] Task 5: Implement contacts API module for list/get/create/update/delete.
- [ ] Task 6: Connect contact table to real pagination and backend filters.
- [ ] Task 7: Connect funnel/tag/user filter options to backend endpoints.
- [ ] Task 8: Implement create/edit contact flow with field-level validation.
- [ ] Task 9: Implement contact detail and tag add/remove operations.

### Checkpoint: Contacts

- [ ] Leads and customers load from backend.
- [ ] Search, type, stage, tag and assignee filters work.
- [ ] Pagination and sort work.
- [ ] Cross-tenant and validation errors display correctly.
- [ ] Tag add/remove and assignment refresh current contact.

### Phase 3: Remaining Modules

- [ ] Task 10: Connect inbox/conversations when BE-15/BE-17 are available.
- [ ] Task 11: Connect tasks when BE-18/BE-19 are available.
- [ ] Task 12: Connect dashboard after BE-20.
- [ ] Task 13: Connect settings for users/funnel/tags.
- [ ] Task 14: Add loading, empty, error and toast states consistently.

### Checkpoint: Complete

- [ ] Frontend build succeeds.
- [ ] Core login → contacts → create/edit/filter flow passes browser verification.
- [ ] No Supabase runtime dependency remains.
- [ ] Responsive and admin/agent role behavior verified.

## Risks and Mitigations

| Risk | Impact | Mitigation |
|---|---|---|
| Demo types do not match backend enums | High | Define API DTOs separately, map once in API module |
| Refresh token contract is incomplete | High | Do not claim refresh support until backend contract is complete |
| Supabase package remains accidentally used | Medium | Remove dependency and verify imports/build |
| Tenant switching remains in UI | High | Replace with real company context, no organization switcher |
| Contact route is not enough for full migration | Medium | Use contacts as vertical proof slice, then reuse client/auth patterns |

## Open Questions

- Should refresh/logout remain P1 and be omitted from initial integration?
- Should initial contact migration include create/edit or only list/detail?
- Are Vite env variables and CORS allowed locally on ports 5173 and 8080?
