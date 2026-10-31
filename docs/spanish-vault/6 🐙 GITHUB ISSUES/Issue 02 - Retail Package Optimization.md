# Issue #2: [Feature] Retail Package Size Optimization and Pantry Surplus Calculation

- **Status:** Backlog / Secondary Feature (Enhancement)
- **Labels:** `enhancement`, `procurement`, `supermarket`, `future-scope`
- **Milestone:** Post-V1.0 Roadmap

---

## 1. Problem Description
The base grocery list calculates exact discrete units (e.g., needing 7 eggs requests 7 eggs). However, supermarkets sell retail goods in fixed bundle sizes (e.g., cartons of 6 or 12 eggs, 1 kg flour bags).

## 2. Proposed Solution
Implement a commercial packaging recommendation engine based on a `standardPackageSize` catalog attribute:
$$\text{packagesToBuy} = \left\lceil \frac{\text{weeklyNetDemand}}{\text{standardPackageSize}} \right\rceil$$

Calculate the grocery surplus (*surplus*):
$$\text{surplus} = (\text{packagesToBuy} \times \text{standardPackageSize}) - \text{weeklyNetDemand}$$

Automatically credit the leftover surplus into the user's pantry inventory for subsequent weeks.
