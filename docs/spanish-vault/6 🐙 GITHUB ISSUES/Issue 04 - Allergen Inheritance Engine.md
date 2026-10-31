# Issue #4: [Feature] Allergen and Dietary Restriction Inheritance Engine

- **Status:** Backlog / Secondary Feature (Enhancement)
- **Labels:** `enhancement`, `safety`, `allergens`, `future-scope`
- **Milestone:** Post-V1.0 Roadmap

---

## 1. Problem Description
Users with specific intolerances (celiac disease, lactose intolerance, nut allergies) need to know whether a composite dish contains hidden trace allergens inherited through deep sub-recipe trees.

## 2. Proposed Solution
1. Tag `RawIngredient` with an allergen enum set: `GLUTEN`, `DAIRY`, `EGGS`, `NUTS`, `SOY`, `FISH`, etc.
2. The recipe compiler recursively aggregates allergens across all child `RecipeIngredient` rows and composite sub-recipes.
3. If any leaf ingredient contains gluten, the parent recipe is automatically marked as `CONTAINS_GLUTEN`.
