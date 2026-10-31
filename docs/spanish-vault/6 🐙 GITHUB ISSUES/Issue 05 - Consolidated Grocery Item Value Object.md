# Issue #5: [Design] Consolidated Grocery Item Output Value Object

- **Status:** Backlog / Internal Design Note
- **Labels:** `design`, `shopping-list`, `value-object`, `future-scope`
- **Milestone:** Milestone 2 (Shopping List Generation Engine)

---

## 1. Context & Purpose
When the weekly shopping list engine traverses the planned `WeeklyMenu` and aggregates ingredients, it requires a clean, immutable output structure (DTO / Value Object) to represent each consolidated grocery line without cluttering or modifying persistent JPA entities.

## 2. Proposed Immutable Value Object
Define an immutable record when implementing the shopping list calculation service:
```java
public record GroceryItem(
        RawIngredient ingredient,
        MeasuredQuantity totalQuantity
) { }
```

## 3. Operational Rules
- It is not an `@Entity` and has no database table.
- Instantiated strictly in memory by `ShoppingListService`.
- Groups duplicate raw ingredients across multiple recipes and applies `CEILING` rounding to discrete units (`UNIT`).
