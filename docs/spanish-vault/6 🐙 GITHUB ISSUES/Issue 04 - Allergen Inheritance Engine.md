# Issue #4: [Feature] Allergen and Dietary Restriction Inheritance Engine

- **Status:** Backlog / Secondary Feature (Enhancement)
- **Labels:** `enhancement`, `safety`, `allergens`, `future-scope`
- **Milestone:** Post-V1.0 Roadmap

---

## 1. Problem Description
Users with specific intolerances (celiac disease, lactose intolerance, nut allergies) need to know whether a dish contains hidden trace allergens from its ingredients.

## 2. Proposed Solution
1. Tag `TheoreticalIngredient` with an allergen enum set: `GLUTEN`, `DAIRY`, `EGGS`, `NUTS`, `SOY`, `FISH`, etc.
2. The recipe compiler aggregates allergens across all `RecipeIngredient` rows.
3. If any leaf ingredient contains gluten, the parent recipe is automatically marked as `CONTAINS_GLUTEN`.
