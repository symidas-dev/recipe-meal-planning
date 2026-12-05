# Product

<!-- impeccable:product-schema 1 -->

## Platform

web

## Stack

Spring Boot 4.1 + Thymeleaf server-rendered pages, Tailwind CDN with the project's inline `tailwind.config` (`src/main/resources/templates/components/head.html`), Alpine.js for client state, Postgres + Flyway. Design-system CSS lives in `src/main/resources/static/css/app.css`.

## Users

One cook planning a week of meals for a household, at a desk or on a phone. Roles exist for access control only: `ADMIN` and `PLANNER` write, `VIEWER` reads.

## Product Purpose

Plan seven days of meals from a recipe catalog, compare planned intake against a calorie goal, and derive a shopping list net of pantry stock. Success: the week can be planned and shopped from one board without leaving the page.

## Positioning

Nutrition is carried by the same slots that generate the shopping list, so what is cooked, what is eaten, and what must be bought never disagree. Imported recipes (TheMealDB) and imported per-100 g nutrition (Open Food Facts) are provenance-stamped, not hand-entered.

## Operating Context

- Single household scale; one active weekly board per week start date, closable once the week is done.
- The weekly board is a 7 days × 5 meal slots grid (`BREAKFAST`, `MID_MORNING_SNACK`, `LUNCH`, `AFTERNOON_SNACK`, `DINNER`).
- Pantry batches are FIFO and deduct from planned demand before a purchase amount is recommended.
- The daily calorie goal is a client-side planning input (Alpine, default 2000 kcal), not persisted state.
- Recipes carry nutrition per batch yield; servings scale a slot, not the recipe.

## Capabilities and Constraints

- Nutrition figures must name their period: slot, day, or week. A week total is never labelled "Daily Values".
- Domain data is never hardcoded: recipes and nutrition come from public APIs behind ports/adapters.
- No migration is added for a display-only concern; a new column requires a new Flyway migration.
- Element visibility by role uses `thymeleaf-extras-springsecurity6` `sec:authorize`, guarded both in layout chrome and page-local CTAs.
- CSRF tokens are sent by rendered forms; the AI-method fetch path posts `FormData` and relies on Tomcat `max-part-count` / `max-http-form-post-size`.

## Brand Commitments

Incumbent voice and identity, binding for refinements: "Atelier Culinaire" — recipe-book English, sentence case, no marketing sentences. Typeface Archivo only. Palette stone + culinary (`--brand`, `--saffron`). Controls name their action.

## Evidence on Hand

- Design tokens: `src/main/resources/static/css/app.css` (`:root` variables, `.btn*`, `.surface`, `.panel`, `.field-label`, `.input`, `.card*`).
- Tailwind theme extension: `src/main/resources/templates/components/head.html`.
- Static mockups: `docs/figma/desktop/`, `docs/figma/mobile/`, `docs/figma/weekly-board.html`, `docs/figma/menu-board.html`.
- No testimonials, press, case studies, or user photography exist. Do not fabricate them.

## Product Principles

1. Every number states its period and unit; a mislabelled total is a defect, not a copy tweak.
2. One source per fact: the slots produce both nutrition and the shopping list.
3. Keep the week legible at a glance on a phone; the grid may scroll, the page never does.
4. Adding a data source is an adapter, not an edit to the consuming service.
5. Display concerns stay in templates and client state; persistence is earned, not assumed.
