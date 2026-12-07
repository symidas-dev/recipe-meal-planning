# Service package line coverage

Snapshot of `hr.algebra.recipemealplanning.service` produced by `./mvnw clean verify` (JaCoCo 0.8.16),
extracted from `target/site/jacoco/jacoco.csv`. The build fails if line coverage drops below 80 %.

Generated on 2026-12-07.

| Class | Lines covered | Lines missed | Line % |
| :--- | ---: | ---: | ---: |
| DailyNutritionCalculator | 12 | 1 | 92.3% |
| IngredientCatalogService | 6 | 0 | 100.0% |
| RecipeService | 104 | 8 | 92.9% |
| UserAccountService | 7 | 2 | 77.8% |
| WeeklyMenuService | 64 | 22 | 74.4% |
| **Package total** | **193** | **33** | **85.40%** |

Regenerate with:

```bash
./mvnw clean verify   # rewrites target/site/jacoco/jacoco.csv
docs/coverage/rebuild.sh
```
