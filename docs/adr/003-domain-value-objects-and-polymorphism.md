# ADR 003: Tactical DDD Domain Model, Embedded Value Objects, and LSP Nutritional Polymorphism

- **Status:** Accepted
- **Date:** 2026-10-18
- **Author:** Javier Liaño Rioz
- **Project Context:** P20 - Recipe and Meal Planning (Algebra Bernays University)

---

## 1. Context and Problem Statement

Nutritional computation in culinary applications frequently degenerates into an anemic domain model where nutritional macros (`calories`, `protein`, `carbohydrates`, `fat`) are scattered across database tables as redundant, primitive columns, duplicated in `TheoreticalIngredient`, `Recipe`, `RawIngredient`, `WeeklyMenu`, and `MealSlot`. 

Furthermore, culinary components that contribute to nutrition are heterogeneous:
1. Canonical atomic ingredients (`TheoreticalIngredient`).
2. Composite sub-recipes (`Recipe`).

Without an intentional design pattern, services require conditional type-checking (`instanceof`, discriminator flags) to compute nutrition, violating the Liskov Substitution Principle (LSP) and the Open-Closed Principle (OCP).

---

## 2. Considered Alternatives

### Option A: Flat Primitive Columns Across All Entities
- **Approach:** Add separate `BigDecimal calories`, `BigDecimal protein`, `BigDecimal carbs`, `BigDecimal fat` directly on each entity.
- **Drawbacks:** High code duplication, loss of value object invariants (e.g., non-negative macro totals, arithmetic operations like addition and scaling), and mutation risks.

### Option B: Polymorphic Database Inheritance (`@Inheritance(JOINED)`)
- **Approach:** Create a single abstract entity `NutritionalSource` from which both `TheoreticalIngredient` and `Recipe` inherit.
- **Drawbacks:** Relational mapping overhead, complex joins for simple catalog reads, and artificial coupling of unrelated lifecycle aggregates into a single database hierarchy.

### Option C: Embedded Value Objects and Interface-Based Polymorphism (Selected)
- **Approach:**
  - Encapsulate nutritional values in an immutable `@Embeddable` Value Object `NutritionalInformation` with domain methods (`add`, `scale`, `zero`).
  - Define a domain interface `NutritionalComponent` with method `NutritionalInformation computeNutritionForGrams(BigDecimal grams)`.
  - Implement `NutritionalComponent` in both `TheoreticalIngredient` and `Recipe`.

---

## 3. Decision Outcome

We adopt **Option C**.

```plantuml
@startuml
skinparam monochrome true
skinparam packageStyle rectangle
skinparam shadowing false
skinparam defaultFontName "Helvetica", Arial, sans-serif

interface NutritionalComponent <<Interface LSP>> {
    + computeNutritionForGrams(grams: BigDecimal): NutritionalInformation
    + getDisplayName(): String
}

class TheoreticalIngredient <<Aggregate Root>> {
    - nominalNutritionPer100g: NutritionalInformation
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

TheoreticalIngredient ..|> NutritionalComponent
Recipe ..|> NutritionalComponent

TheoreticalIngredient *-- NutritionalInformation : @Embedded
Recipe *-- NutritionalInformation : @Embedded
@enduml
```

### Invariants & Guarantees
1. **Encapsulation:** Macronutrient calculations and additions are strictly encapsulated within `NutritionalInformation`.
2. **Liskov Substitution:** Any algorithm requiring nutritional calculation consumes `NutritionalComponent` agnostically, enabling seamless composite sub-recipes.

---

## 4. Consequences and Trade-offs

- **Positive:** Eradicates anemic data models; centralizes rounding, null safety, and arithmetic invariants in one testable Value Object.
- **Positive:** Clean compliance with SOLID (LSP and OCP).
- **Negative:** Requires JPA `@AttributeOverrides` when multiple nutritional blocks exist in the same entity (e.g., `totalWeekNutritionNominal` vs `totalWeekNutritionActual` in `WeeklyMenu`).
