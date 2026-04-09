# Frontend Reference Analysis

## Reference Priority

- Primary frontend reference: `E:\DA_SoLo\DA_ThamKhao\DATN-1\FE`
- Current target frontend: `E:\DA_SoLo\DA_BANMAYTINH\FE`
- Backend actually consumed by this frontend: `E:\DA_SoLo\DA_BANMAYTINH\BE`

Project C is still the main architectural reference. The frontend in this repository keeps the same overall family:

- Vue 3 + Vite + TypeScript
- `src/layouts`, `src/router`, `src/service`, `src/store`, `src/views`, `src/components`
- Naive UI + Pro Naive UI layout shell
- route guard + auth store + request interceptor pattern
- module-based pages using `index.vue`, detail form pages, table pages, and service files per module

## Reused Almost Directly From Project C

- `src/assets`
- `src/components/common`
- `src/components/ui` style and Naive UI composition pattern
- `src/layouts` shell structure
- `src/router` generation pattern using `routes.inner.ts`, `routes.static.ts`, route store, and menu generation
- `src/store` organization with separate auth, tab, router, app stores
- `src/service` folder split by domain module
- shared utility/helper folder strategy
- dark mode / language switch usage in login and shell

## Reused But Adjusted For The Current Project

### Global app shell

- `src/AppMain.vue`
  Removed client-only popups and kept admin-oriented shell bootstrap.
- `src/layouts/index.vue`
  Kept the reference layout structure, removed chat/cart/customer dependencies, and kept admin navigation behavior.
- `src/layouts/components/common/Logo.vue`
  Reworked branding to TechFlow Laptop with blue-black direction.

### Theme and branding

- `.env`
- `package.json`
- `src/store/app/theme.json`

Theme colors were changed from the original green-heavy reference to blue-black tones based on the provided logo direction:

- primary blue: `#0f6cbd`
- dark navy: `#06233f`

### Auth flow

- `src/constants/url.ts`
  Rewritten to match the current backend endpoints.
- `src/service/request.ts`
  Reworked request/response interceptor flow to use the current token format and refresh endpoint.
- `src/service/api/auth/auth.api.ts`
  Replaced social/customer auth flow with admin JSON login flow.
- `src/store/auth.ts`
  Kept the store pattern, mapped new backend auth payload, removed cart sync logic.
- `src/router/guard.ts`
  Kept guard structure, changed redirects to `login_admin` and current admin home path.
- `src/store/router/index.ts`
  Kept the route-store pattern, removed old server-driven route fetch and locked it to current static admin route generation.

### Dashboard

- `src/views/admin/dashboard/monitor/index.vue`
- `src/views/admin/dashboard/monitor/components/chart.vue`
- `src/views/admin/dashboard/monitor/components/chart3.vue`
- `src/service/api/admin/statistics/api.ts`

The dashboard still follows the project C module structure, but data is now mapped to the real BE statistics endpoints already implemented in this repository.

### Admin modules already aligned to current backend

- `customer`
- `staff`
- `inventory`
- `audit`
- `voucher`
- `promotion`

These modules keep the reference directory layout and page separation but were refactored to match the current backend field names and API behavior.

## Rewritten Or Simplified Because The Original Project C Logic No Longer Fits

### Login/register leftovers

- `src/views/build-in/login/components/Login/index.vue`
- `src/views/build-in/login/components/Register/index.vue`
- `src/views/build-in/login/components/Redirect.vue`

The old customer/social login flow was not reused. It was simplified into admin-safe wrappers so the copied reference files no longer pull unsupported OAuth/register behavior into the new project.

### Voucher

- `src/service/api/admin/discount/api.voucher.ts`
- `src/views/admin/discounts/voucher/index.vue`
- `src/views/admin/discounts/voucher/AddEditVoucher.vue`

Reason:

- Project C voucher FE expected fields like quantity, conditions, and richer customer-history endpoints.
- Current backend voucher module uses a simpler schema:
  - `name`
  - `startDate`
  - `endDate`
  - `typeVoucher`
  - `discountValue`
  - `maxValue`
  - `targetType`
  - `note`
  - `customerIds`

The module was rebuilt to fit that schema while keeping the same page/service/layout style.

### Promotion update flow

- `src/service/api/admin/discount/discountApi.ts`
- `src/views/admin/discounts/promotion/pages/Update.vue`

Reason:

- Project C promotion edit flow expected richer product detail projections.
- Current backend returns narrower applied/not-applied product projections.
- The update page was reworked so product assignment is driven by the current backend response instead of the old FE assumptions.

### Customer address helper

- `src/service/api/admin/users/customer/address.ts`

Reason:

- Project C had customer-address endpoints tied to a different API contract.
- Current BE admin shell does not yet expose the same customer-address flow.
- A safe compatibility wrapper was kept so copied POS files do not break the frontend build while the dedicated address flow remains unfinished.

## Deliberately Omitted Or Not Activated Yet

These pieces still exist in the copied reference tree in some form, but they are not part of the active admin shell because they do not match the current delivered backend scope:

- customer-facing storefront routes
- social login / OAuth redirect flow
- register/self-service customer auth flow
- chat-specific admin integrations
- shift/session flow from the reference
- old menu/settings screens that still depend on reference-only APIs
- unfinished POS-specific customer address flow

## Active Admin Frontend Structure

The current active admin FE follows this structure:

```text
src/
  layouts/
  router/
  service/
    api/
      auth/
      admin/
        users/
        statistics/
        inventory/
        audit/
        discount/
  store/
  utils/
  views/
    admin/
      dashboard/
      users/
        customer/
        staff/
      discounts/
        voucher/
        promotion/
      inventory/
      audit/
    build-in/
      login/
      not-found/
```

## Current Admin Scope Ready For FE

The current frontend is now aligned first for these admin modules:

- login / auth / refresh / logout
- dashboard
- customer management
- staff management
- voucher management
- promotion management
- inventory
- audit logs
- media upload support through existing customer/staff/product flows

## Remaining Gaps

Not fully activated in the current frontend shell yet:

- POS screen final integration
- customer-address flow for POS delivery
- payment module
- chat / ticket / warranty / supplier / settings modules
- full admin product CRUD menu integration

These can be added later while still staying in the same project C architecture family.
