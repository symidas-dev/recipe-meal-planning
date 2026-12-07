# ADR 003: Tactical DDD Domain Model and Embedded Value Objects

- **Status:** Accepted (updated 2026-12-07: `NutritionalComponent` polymorphism retired with sub-recipes to `archive/subrecipes`)
- **Date:** 2026-10-18
- **Author:** Javier Liaño Rioz
- **Project Context:** P20 - Recipe and Meal Planning (Algebra Bernays University)

Note (2026-12-07): `NutritionalComponent` was introduced solely to treat `TheoreticalIngredient` and composite sub-recipes (`Recipe`) polymorphically. After archiving sub-recipes on `archive/subrecipes`, `RecipeIngredient` references `TheoreticalIngredient` directly and `NutritionalComponent` was removed from the codebase.

---

## 1. Context and Problem Statement

Nutritional computation in culinary applications frequently degenerates into an anemic domain model where nutritional macros (`calories`, `protein`, `carbohydrates`, `fat`) are scattered across database tables as redundant, primitive columns, duplicated in `TheoreticalIngredient`, `Recipe`, `WeeklyMenu`, and `MealSlot`. 

Without an intentional Value Object pattern, arithmetic (addition, scaling, rounding, non-negativity) leaks into application services. (Historically, `NutritionalComponent` also provided LSP polymorphism between `TheoreticalIngredient` and composite sub-recipes before sub-recipes were archived.)

---

## 2. Considered Alternatives

### Option A: Flat Primitive Columns Across All Entities
- **Approach:** Add separate `BigDecimal calories`, `BigDecimal protein`, `BigDecimal carbs`, `BigDecimal fat` directly on each entity.
- **Drawbacks:** High code duplication, loss of value object invariants (e.g., non-negative macro totals, arithmetic operations like addition and scaling), and mutation risks.

### Option B: Polymorphic Database Inheritance (`@Inheritance(JOINED)`)
- **Approach:** Create a single abstract entity `NutritionalSource` from which both `TheoreticalIngredient` and `Recipe` inherit.
- **Drawbacks:** Relational mapping overhead, complex joins for simple catalog reads, and artificial coupling of unrelated lifecycle aggregates into a single database hierarchy.

### Option C: Embedded Value Objects (Selected)
- **Approach:**
  - Encapsulate nutritional values in an immutable `@Embeddable` Value Object `NutritionalInformation` with domain methods (`plus`, `multiply`, `ZERO`).
  - Keep `computeNutritionForGrams(BigDecimal grams)` directly on `TheoreticalIngredient`.

---

## 3. Decision Outcome

We adopt **Option C**.

```plantuml
@startuml
skinparam monochrome true
skinparam packageStyle rectangle
skinparam shadowing false
skinparam defaultFontName "Helvetica", Arial, sans-serif

class TheoreticalIngredient <<Aggregate Root>> {
    - nominalNutritionPer100g: NutritionalInformation
    + computeNutritionForGrams(grams: BigDecimal): NutritionalInformation
    + getDisplayName(): String
}

class Recipe <<Aggregate Root>> {
    - nominalNutrition: NutritionalInformation
}

class NutritionalInformation <<(V, #EEEEEE) Value Object>> {
    - calories: BigDecimal
    - protein: BigDecimal
    - carbohydrates: BigDecimal
    - fat: BigDecimal
    + plus(other: NutritionalInformation): NutritionalInformation
    + multiply(factor: BigDecimal): NutritionalInformation
}

TheoreticalIngredient *-- NutritionalInformation : @Embedded
Recipe *-- NutritionalInformation : @Embedded
@enduml
```

### Invariants & Guarantees
1. **Encapsulation:** Macronutrient calculations and additions are strictly encapsulated within `NutritionalInformation`.
2. **Single Nutritional Source:** Each `RecipeIngredient` delegates directly to `TheoreticalIngredient.computeNutritionForGrams(canonicalGrams)`.

---

## 4. Consequences and Trade-offs

- **Positive:** Eradicates anemic data models; centralizes rounding, null safety, and arithmetic invariants in one testable Value Object.
- **Negative:** Requires JPA `@AttributeOverrides` when multiple nutritional blocks exist in the same entity (e.g., `totalWeekNutritionNominal` vs `totalWeekNutritionActual` in `WeeklyMenu`).
