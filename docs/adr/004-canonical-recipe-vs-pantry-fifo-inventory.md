# ADR 004: Decoupling Canonical Recipe Contracts from Physical Pantry Inventory (FIFO Resolution)

- **Status:** Superseded (2026-12-07) — pantry removed from the product; kept as the record of the discarded design.
- **Date:** 2026-10-22
- **Author:** Javier Liaño Rioz
- **Project Context:** P20 - Recipe and Meal Planning (Algebra Bernays University)

---

## 1. Context and Problem Statement

A naive recipe and meal planning system binds recipe ingredients directly to supermarket products. In reality:
1. A recipe is a theoretical gastronomic specification (e.g., *"600g Potatoes"*, *"150g Onions"*).
2. The user's kitchen contains real physical batches bought at specific dates, with specific barcodes (GS1 EAN-13), brands, and actual nutritional variations.
3. Multiple physical batches expire or get consumed sequentially.

Directly coupling recipes to physical stock destroys recipe portability, prevents sharing recipes across users, and corrupts historical meal records when pantry stock is depleted.

---

## 2. Considered Alternatives

### Option A: Direct Binding of Recipes to Physical Supermarket Batches
- **Drawbacks:** When a user finishes a bag of potatoes, any recipe referencing that batch becomes broken or requires database mutation. Prevents standard recipe templates.

### Option B: Double Layer with Ontological Inversion and FIFO Queue (Selected)
- **Approach:**
  - Introduce `TheoreticalIngredient` as an abstract canonical food specification (*"Potato"*, *"Chicken breast"*). Recipes reference exclusively `TheoreticalIngredient`.
  - Introduce `RawIngredient` to represent physical grocery batches in the user's pantry, classified under a `TheoreticalIngredient`.
  - Introduce `InventoryStatus` (`ACTIVE`, `QUEUED`, `SPENT`) with a First-In, First-Out (FIFO) consumption queue managed in `PantryInventoryService`.

---

## 3. Decision Outcome

We adopt **Option B**.

```plantuml
@startuml
skinparam monochrome true
skinparam packageStyle rectangle
skinparam shadowing false
skinparam defaultFontName "Helvetica", Arial, sans-serif

package "Cookbook Specification" {
    class Recipe
    class RecipeIngredient
}

package "Canonical Ontology" {
    class TheoreticalIngredient
}

package "Household Physical Inventory" {
    class RawIngredient {
        - barcodeEan13: String
        - purchaseDate: LocalDate
        - remainingGrams: BigDecimal
        - status: InventoryStatus
    }
    enum InventoryStatus {
        ACTIVE
        QUEUED
        SPENT
    }
}

Recipe *-- RecipeIngredient
RecipeIngredient --> TheoreticalIngredient : conceptual target >
RawIngredient --> TheoreticalIngredient : classified under >
RawIngredient --> InventoryStatus
@enduml
```

### Invariants & Guarantees
1. **Recipe Immutability:** Recipes remain 100% independent of household inventory state.
2. **Deterministic Consumption:** Real pantry stock is consumed strictly in FIFO order based on `purchaseDate`.

---

## 4. Consequences and Trade-offs

- **Positive:** Full decoupling of conceptual design from household physical logistics.
- **Positive:** Enables real barcode scanning (GS1 EAN-13) and Open Food Facts API mapping without polluting the canonical recipe model.
- **Negative:** Requires an intermediate resolution step in `WeeklyMenu` when resolving actual nutritional intake against physical pantry batches.
