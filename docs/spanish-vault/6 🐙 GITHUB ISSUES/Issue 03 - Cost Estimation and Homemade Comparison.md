# Issue #3: [Feature] Dynamic Recipe Cost Estimation and Homemade vs Store-Bought Comparison

- **Status:** Backlog / Secondary Feature (Enhancement)
- **Labels:** `enhancement`, `budgeting`, `trade-off`, `future-scope`
- **Milestone:** Post-V1.0 Roadmap

---

## 1. Problem Description
Users often face culinary trade-offs between time and cost. For example:
- Making homemade tomato sauce using fresh tomatoes, onions, garlic, and olive oil takes active preparation time (~45 min) but may cost less or taste better.
- Buying a commercial jar of fried tomato sauce saves time (~0 min prep) but costs more per 100g.

## 2. Proposed Solution
1. Add an optional `averagePricePerKgOrUnit` field to `RawIngredient`.
2. Compute the total estimated recipe cost:
   $$\text{estimatedCost} = \sum (\text{ingredientAmount} \times \text{unitPrice})$$
3. When comparing a homemade preparation (e.g., Homemade Tomato Sauce vs. Store-bought Jar), display a comparison card:
   - **Homemade:** Preparation Time: 45 min | Estimated Cost: 1.20 €
   - **Store-bought:** Preparation Time: 2 min | Estimated Cost: 2.10 €
