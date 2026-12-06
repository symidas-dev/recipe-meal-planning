# Service package line coverage

Snapshot of `hr.algebra.recipemealplanning.service` produced by `./mvnw clean verify` (JaCoCo 0.8.16),
extracted from `target/site/jacoco/jacoco.csv`. The build fails if line coverage drops below 80 %.

Generated on 2026-12-06.

| Class | Lines covered | Lines missed | Line % |
| :--- | ---: | ---: | ---: |
| DailyNutritionCalculator | 12 | 1 | 92.3% |
| IngredientCatalogService | 6 | 0 | 100.0% |
| PantryService | 29 | 1 | 96.7% |
| RecipeService | 104 | 8 | 92.9% |
| UserAccountService | 7 | 2 | 77.8% |
| WeeklyMenuService | 64 | 23 | 73.6% |
| **Package total** | **222** | **35** | **86.38%** |

Regenerate with:

```bash
./mvnw clean verify   # rewrites target/site/jacoco/jacoco.csv
docs/coverage/rebuild.sh
```
