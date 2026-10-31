# Issue #1: [Feature] Domestic Pantry Tracking and Net Grocery List Deduction

- **Status:** Backlog / Secondary Feature (Enhancement)
- **Labels:** `enhancement`, `domain`, `pantry`, `future-scope`
- **Milestone:** Post-V1.0 Roadmap

---

## 1. Problem Description
Currently, the weekly grocery list generator calculates the **gross demand** requested by all planned recipes in a week.
If a user already has 400g of tomato sauce or 6 eggs at home, the shopping list still asks them to buy the full amount.

## 2. Proposed Solution
Introduce a `PantryItem` aggregate linked to the user:
- Fields: `id`, `user`, `rawIngredient`, `amount`, `unit`.
- When compiling the shopping list, calculate the **net demand**:
  $$\text{netShoppingDemand} = \max\Big(0, \; \text{weeklyGrossDemand} - \text{pantryStock}\Big)$$
- If $\text{pantryStock} \ge \text{weeklyGrossDemand}$, mark the grocery item as *"On-hand / Covered"*.

## 3. Potential Integration with LO7 (Quartz)
Can serve as the trigger for a scheduled Quartz job that monitors on-hand stock and notifies users when essential ingredients fall below minimum thresholds or are close to expiry.
