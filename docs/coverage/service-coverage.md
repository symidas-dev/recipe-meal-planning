# Service package line coverage

Snapshot of `hr.algebra.recipemealplanning.service` produced by `./mvnw clean verify` (JaCoCo 0.8.16),
extracted from `target/site/jacoco/jacoco.csv`. The build fails if line coverage drops below 80 %.

Generated on 2026-12-08.

| Class | Lines covered | Lines missed | Line % |
| :--- | ---: | ---: | ---: |
| DailyNutritionCalculator | 12 | 1 | 92.3% |
| GroceryListConsolidator | 36 | 1 | 97.3% |
| IngredientCatalogService | 14 | 0 | 100.0% |
| IngredientNormalizationService | 41 | 5 | 89.1% |
| NominalNutritionCalculator | 19 | 1 | 95.0% |
| RecipeScalingEngine | 32 | 1 | 97.0% |
| RecipeService | 81 | 0 | 100.0% |
| UserAccountService | 7 | 2 | 77.8% |
| WeeklyMenuService | 64 | 22 | 74.4% |
| **Package total** | **306** | **33** | **90.27%** |

Regenerate with:

```bash
./mvnw clean verify   # rewrites target/site/jacoco/jacoco.csv
docs/coverage/rebuild.sh
```
