package hr.algebra.recipemealplanning.domain.service;

import hr.algebra.recipemealplanning.domain.entity.Recipe;
import hr.algebra.recipemealplanning.domain.entity.RecipeIngredient;
import hr.algebra.recipemealplanning.domain.entity.TheoreticalIngredient;
import hr.algebra.recipemealplanning.domain.entity.WeeklyMenu;
import hr.algebra.recipemealplanning.domain.enums.MeasurementUnit;
import hr.algebra.recipemealplanning.dto.ConsolidatedGroceryItemDTO;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Deterministic domain consolidation pipeline for weekly grocery shopping.
 * Implements the 3-phase aggregation algorithm over the gross weekly demand:
 * 1. Flatten slots and scale ingredients by actual slot servings.
 * 2. Group by TheoreticalIngredient and aggregate gross canonical mass.
 * 3. Convert the aggregated mass to a purchase unit (kilos from 1 kg up, grams below).
 */
@Service
public class GroceryListConsolidator {

    private static final BigDecimal GRAMS_PER_KILOGRAM = BigDecimal.valueOf(1000);

    public List<ConsolidatedGroceryItemDTO> consolidate(WeeklyMenu menu) {
        Objects.requireNonNull(menu, "menu must not be null");

        // Phase 1 & 2: Flatten weekly meal slots and sum gross mass per theoretical ingredient
        Map<TheoreticalIngredient, BigDecimal> grossMassMap = new HashMap<>();

        menu.getSlots().forEach(slot -> {
            Recipe recipe = slot.getRecipe();
            if (recipe == null || recipe.getReferenceServings() <= 0) {
                return;
            }
            BigDecimal scaleFactor = BigDecimal.valueOf(slot.getServings())
                    .divide(BigDecimal.valueOf(recipe.getReferenceServings()), 6, RoundingMode.HALF_UP);

            extractIngredientsRecursively(recipe, scaleFactor, grossMassMap);
        });

        // Phase 3: Convert the gross demand per ingredient to its purchase unit
        List<ConsolidatedGroceryItemDTO> result = new ArrayList<>();

        for (Map.Entry<TheoreticalIngredient, BigDecimal> entry : grossMassMap.entrySet()) {
            TheoreticalIngredient ingredient = entry.getKey();
            BigDecimal grossGrams = entry.getValue().setScale(2, RoundingMode.HALF_UP);

            BigDecimal recommendedAmount;
            MeasurementUnit recommendedUnit;

            if (grossGrams.compareTo(GRAMS_PER_KILOGRAM) >= 0) {
                recommendedAmount = grossGrams.divide(GRAMS_PER_KILOGRAM, 2, RoundingMode.HALF_UP);
                recommendedUnit = MeasurementUnit.KILOGRAM;
            } else {
                recommendedAmount = grossGrams.setScale(1, RoundingMode.HALF_UP);
                recommendedUnit = MeasurementUnit.GRAM;
            }

            result.add(new ConsolidatedGroceryItemDTO(
                    ingredient.getId(),
                    ingredient.getCanonicalName(),
                    ingredient.getTaxonomyTag(),
                    grossGrams,
                    recommendedAmount,
                    recommendedUnit
            ));
        }

        // Sort by aisle (taxonomy tag) then alphabetically inside the aisle
        result.sort(Comparator
                .comparing(ConsolidatedGroceryItemDTO::taxonomyTag)
                .thenComparing(ConsolidatedGroceryItemDTO::canonicalName));

        return result;
    }

    private void extractIngredientsRecursively(
            Recipe recipe,
            BigDecimal scaleFactor,
            Map<TheoreticalIngredient, BigDecimal> grossMassMap) {

        for (RecipeIngredient line : recipe.getIngredients()) {
            if (line.getTheoreticalIngredient() != null) {
                TheoreticalIngredient theoretical = line.getTheoreticalIngredient();
                BigDecimal scaledGrams = line.getCanonicalGrams().multiply(scaleFactor);
                grossMassMap.merge(theoretical, scaledGrams, BigDecimal::add);
            } else if (line.getSubRecipe() != null) {
                Recipe sub = line.getSubRecipe();
                if (sub.getReferenceServings() > 0) {
                    BigDecimal subScale = line.getDisplayAmount()
                            .divide(BigDecimal.valueOf(sub.getReferenceServings()), 6, RoundingMode.HALF_UP)
                            .multiply(scaleFactor);
                    extractIngredientsRecursively(sub, subScale, grossMassMap);
                }
            }
        }
    }
}
