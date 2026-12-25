# Frontend Integration Todo

## Baseline Verification

- [x] Remote `develop` contains frontend and backend merge commit `1353719`.
- [x] Old `3c802ab` integration commit is ancestor of current `develop`.
- [x] `frontend` tree diff from `origin/integracion-frontend` to `origin/develop` is empty.
- [x] Created branch `feature/frontend-integration-foundation` from `develop`.
- [x] `npm ci` succeeds in `frontend`.
- [x] Baseline `npm run build` succeeds.

## Phase 1: API Foundation

### Task 1: Create typed API client and environment configuration

**Acceptance criteria:**
- [x] `VITE_API_BASE_URL` has local default `http://localhost:8080`.
- [x] Fetch wrapper adds bearer token and JSON headers.
- [x] RFC 7807 `ProblemResponse` is parsed and exposed.
- [ ] 401 and 403 trigger centralized handling (auth provider next).

**Verification:**
- [x] Frontend build passes.
- [ ] Unit/manual check of success and RFC 7807 error paths.

**Dependencies:** None

**Files likely touched:**
- `frontend/src/shared/api/*`
- `frontend/.env.example`
- `frontend/vite.config.ts` or env typings

**Estimated scope:** M

### Task 2: Replace demo auth provider

**Acceptance criteria:**
- [x] Login calls `POST /api/v1/auth/login`.
- [x] `/api/v1/auth/me` supplies session validation on stored login.
- [x] Access token drives protected API calls.
- [x] Demo organization and role switching are removed from authenticated UI.

**Verification:**
- [ ] Browser login with demo admin and agent succeeds (manual browser step pending).
- [ ] Inactive/invalid credentials show backend errors (login parser implemented).
- [ ] Direct protected route redirects when unauthenticated (route implemented).

**Dependencies:** Task 1

**Files likely touched:**
- `frontend/src/app/TenantAuthProvider.tsx`
- `frontend/src/features/auth/*`
- `frontend/src/shared/types/crm.types.ts`

**Estimated scope:** M

### Task 3: Add route guard and auth UI

**Acceptance criteria:**
- [x] Login route exists.
- [x] Protected routes require auth.
- [x] Admin-only settings route denies AGENT.
- [x] Logout clears session.

**Verification:**
- [ ] Browser test ADMIN and AGENT role behavior (guard implemented).
- [ ] Browser test unauthenticated redirect (guard implemented).

**Dependencies:** Task 2

**Files likely touched:**
- `frontend/src/features/auth/*`
- `frontend/src/app/*`
- `frontend/src/shared/components/*`

**Estimated scope:** M

### Task 4: Align frontend CRM types

**Acceptance criteria:**
- [x] Contact API numeric IDs align with backend `number | Long`.
- [x] Added backend `Company` contract while demo `Organization` remains for unmigrated pages.
- [x] `client` maps to backend `CUSTOMER` and `lead` to `LEAD`.
- [x] Tags use `{id,name}` in contact API types.

**Verification:**
- [x] TypeScript build passes.
- [x] Contact API avoids incompatible string ID assumptions.

**Dependencies:** Task 1

**Files likely touched:**
- `frontend/src/shared/types/crm.types.ts`
- Contact consumer components

**Estimated scope:** S

## Phase 2: Contacts Vertical Slice

### Task 5: Implement contacts API module

**Acceptance criteria:**
- [x] List, get, create, update and soft-delete methods exist.
- [x] Add/remove tag methods exist.
- [x] Query params match backend contract.
- [x] Response types include `PageResponse` and tags.

**Verification:**
- [x] Frontend build passes.
- [x] API methods match Swagger endpoint paths.

**Dependencies:** Tasks 1, 4

**Files likely touched:**
- `frontend/src/shared/api/contacts.ts`
- `frontend/src/shared/types/crm.types.ts`

**Estimated scope:** M

### Task 6: Connect contact table

**Acceptance criteria:**
- [x] Leads and customers load from `/api/v1/contacts`.
- [x] Search, type and stage filters use API params.
- [ ] Tag and assignee filter API params remain for follow-up.
- [x] Pagination and sort render real state.
- [x] Loading and empty states exist.

**Verification:**
- [x] List API smoke test: 1 contact returned from backend.
- [ ] Browser filter/pagination smoke test pending.

**Dependencies:** Tasks 2, 5

**Files likely touched:**
- `frontend/src/features/contacts/ContactsPage.tsx`
- `frontend/src/app/TenantAuthProvider.tsx`

**Estimated scope:** L

### Task 7: Connect funnel/tag/user filter options

**Acceptance criteria:**
- [ ] Funnel options come from `/api/v1/funnel-stages`.
- [ ] Tag options come from `/api/v1/tags`.
- [ ] Assignee options come from `/api/v1/users` for visible roles.

**Verification:**
- [ ] Filters reflect backend tenant data.
- [ ] Cross-company seed data is invisible.

**Dependencies:** Task 6

**Files likely touched:**
- `frontend/src/features/contacts/ContactsPage.tsx`
- New configuration API modules

**Estimated scope:** M

### Task 8: Implement create/edit contact flow

**Acceptance criteria:**
- [x] Create and edit call backend endpoints.
- [x] Stage/tag/assignee IDs use backend numeric IDs.
- [x] Field validation and API errors are visible.
- [x] Successful save refreshes contact list/detail.
- [x] Soft-delete action included in contact modal.

**Verification:**
- [x] API create smoke test: `Frontend Smoke` created.
- [ ] Browser create/edit smoke test pending.
- [x] ApiError parser exposes RFC 7807 conflict details.

**Dependencies:** Task 6

**Files likely touched:**
- Contact form/detail components
- Contacts API module

**Estimated scope:** L

### Task 9: Implement tags and assignment UI

**Acceptance criteria:**
- [ ] Add/remove tags call BE-12 endpoints.
- [ ] Duplicate add is handled safely/idempotently.
- [ ] Assignment update uses existing contact PATCH contract.
- [ ] Tags render as `{id,name}` objects.

**Verification:**
- [ ] Browser add/remove smoke test.
- [ ] Cross-tenant tag request shows not-found error.

**Dependencies:** Tasks 6, 7

**Files likely touched:**
- Contact detail/form components
- Contacts API module

**Estimated scope:** M

## Checkpoint: Contact Integration

- [x] Login and auth browser smoke: login redirected to `/inbox`, no CORS errors after fix.
- [x] Contact list browser smoke: real `Frontend Smoke` row visible.
- [x] Contact create browser smoke: `Browser Smoke` created.
- [x] Contact edit browser smoke: `Browser Smoke` updated to `Browser Updated`.
- [ ] Contact delete browser refresh verified after hot reload fix pending final browser rerun.
- [x] Frontend build passes.
- [x] No Supabase runtime path remains in contact flow.

## Backend-Blocked Frontend Modules

- [ ] FE-06/FE-07 require BE-15/BE-17.
- [ ] FE-08 requires BE-18/BE-19.
- [ ] FE-09 requires BE-20.
- [ ] FE-11 requires BE-21/BE-22.
- [ ] FE-13 remains blocked until contact → inbox → task flow endpoints exist.

## Repository Verification

- [x] PR #56 merged as `c742984`.
- [x] PR #57 CORS fix merged.
- [x] PR #58 delete-refresh fix opened/merged.
- [x] Backend CORS preflight test: 8/8 auth integration tests PASS.
- [x] Frontend production build PASS.

## Phase 3: Remaining Modules

- [ ] Task 10: Inbox/conversations after BE-15/BE-17.
- [ ] Task 11: Tasks after BE-18/BE-19.
- [ ] Task 12: Dashboard after BE-20.
- [ ] Task 13: Settings users/funnel/tags.
- [ ] Task 14: Saved views/export/error/loading system.

## Definition of Done

- [ ] Frontend uses real API rather than demo state for integrated modules.
- [ ] Backend auth token is attached consistently.
- [ ] Tenant/company data is not leaked or switched manually.
- [ ] Loading/empty/error states exist.
- [ ] TypeScript build passes.
- [ ] Core browser smoke flow passes.
