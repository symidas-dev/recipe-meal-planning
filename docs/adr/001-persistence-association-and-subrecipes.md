# ADR 001: Persistence Modeling for Ingredients, Recipes, Menus, and Temporal Planning

- **Status:** Accepted (updated 2026-12-07: pantry and sub-recipes retired to `archive/pantry` and `archive/subrecipes`)
- **Date:** 2026-10-13
- **Author:** Javier Liaño Rioz
- **Project Context:** P20 - Recipe and Meal Planning (Algebra Bernays University)

Note (2026-12-07): the `RawIngredient` (pantry) and `sub_recipe_id` (composite sub-recipes) branches of the model were removed and frozen in `archive/pantry` and `archive/subrecipes`; `RecipeIngredient` references a canonical `TheoreticalIngredient` directly.

---

## 1. Context and Problem Statement

The system requires managing culinary recipes, market raw ingredients, multi-course menu compositions, weekly meal scheduling, and aggregated grocery list generation.

From a relational persistence perspective using Spring Data JPA / Hibernate 7, four key architectural challenges arise:

1. **Attributes in the Recipe-Ingredient association:** A recipe does not merely reference an ingredient; it defines a specific numeric quantity and a physical measurement unit.
2. **Decoupling between Menus and Calendar Schedules:** A complete weekly plan (`WeeklyMenu`) and its scheduled slots (`MealSlot`) reference `Recipe` without owning it.
3. **Precomputed nutritional facts for $O(1)$ reads:** Recomputing nutrition across all ingredient lines on every HTTP read introduces unnecessary query latency and database load.

---

## 2. Considered Alternatives

### Option A: Direct `@ManyToMany` Relationship Without Intermediate Entities
- **Approach:** Link `Recipe` directly to `RawIngredient`, and `WeeklyPlan` directly to `Recipe`.
- **Drawbacks:** Unviable. Prevents attaching attributes (`amount`, `unit`, `servings` per dish) without violating relational normalization. Violates the explicit course requirement (*"The hard part: Modelling the association entity with attributes properly instead of a bare many-to-many"*).

### Option B: Merging Menus Directly into the Weekly Calendar
- **Approach:** Associate recipes directly with calendar slots (`CalendarEntry` -> `Recipe`), bypassing the `Menu` aggregate.
- **Drawbacks:** Prevents modeling multi-course meals served together in a single sitting, blocks per-course serving differentiation, and prevents users from saving curated menus into their personal library.

### Option C: Decoupled Architecture with Association Entities and Write-Time Precomputation (Selected)
- **Approach:**
  - `RecipeIngredient` as an intermediate association entity with attributes (`amount`, `unit`, `canonicalGrams`) and a non-null reference to `TheoreticalIngredient`.
  - `Menu` and `MenuCourse` as an autonomous aggregate grouping dishes with course-specific servings.
  - `CalendarEntry` as a temporal connector between `WeeklyPlan` and `Menu`.
  - Persistent precomputed nutritional summary columns on `Recipe` and `Menu` for $O(1)$ reads.

---

## 3. Decision Outcome

We adopt **Option C**. The entity relationship model is structured as follows:

```plantuml
@startuml
skinparam monochrome true
skinparam shadowing false

class Recipe
class RecipeIngredient
class TheoreticalIngredient
class WeeklyMenu
class MealSlot

Recipe "1" *-- "0..*" RecipeIngredient : composes >
RecipeIngredient "0..*" --> "1" TheoreticalIngredient : canonical reference >
WeeklyMenu "1" *-- "0..*" MealSlot : composes >
MealSlot "0..*" --> "1" Recipe : schedules >
@enduml
```

### 3.1. Invariant Rules
1. **Mandatory Canonical Ingredient:** Every `RecipeIngredient` instance must reference a `TheoreticalIngredient`, enforced by `NOT NULL` and foreign-key constraints in PostgreSQL.
2. **Write-Time Normalization:** `canonicalGrams` and `Recipe.nominalNutrition` are computed on write from each `TheoreticalIngredient`.

---

## 4. Consequences and Trade-offs

- **Positive:** Full compliance with course requirements and architectural evaluation criteria. Clean separation of concerns between gastronomic design and calendar scheduling.
- **Positive:** Constant-time read performance ($O(1)$) on recipe browsing and nutrition queries via persistent precomputed columns.
- **Negative:** Write-time precomputed summary updates add minor work on recipe saves.
- **Risk Mitigation:** JPA $N+1$ traversal on the paginated cookbook is bounded by
  `hibernate.default_batch_fetch_size` rather than by fetch joins; a fetch join over a collection
  with `Pageable` forces in-memory pagination. See ADR 005 for the measured statement counts.
