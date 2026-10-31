# Issue #7: [Feature] Crowdsourced Community Food Catalog and Public Recipe Discovery

- **Status:** Backlog / Secondary Feature (Community & Data Sharing)
- **Labels:** `enhancement`, `community`, `catalog-sharing`, `future-scope`
- **Milestone:** Post-V1.0 Roadmap

---

## 1. Problem Description
In the current project scope (v1.0), the database relies on seed demo data and manually curated records. When individual users author new ingredients or novel recipes, that knowledge remains isolated in their local database without benefiting other households.

## 2. Proposed Solution
Implement a federated / crowdsourced food database and public sharing model:
1. **Public vs Private Visibility:**
   - Recipes and custom ingredients have a `visibility` flag (`PRIVATE`, `COMMUNITY_PENDING`, `PUBLIC`).
2. **Community Food Catalog:**
   - When a user registers a new commercial product (verified via OCR or manual review), it becomes searchable for all other users in their weekly meal planners.
   - Similar to community databases like *Open Food Facts*, avoiding duplicate data entry across distinct users.
3. **Recipe Forking / Import:**
   - A user can browse public recipes created by other community members and import them directly into their personal `WeeklyMenu`.
