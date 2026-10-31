package hr.algebra.recipemealplanning.domain.service;

import hr.algebra.recipemealplanning.domain.entity.RawIngredient;
import hr.algebra.recipemealplanning.domain.entity.Recipe;
import hr.algebra.recipemealplanning.domain.entity.RecipeIngredient;
import hr.algebra.recipemealplanning.domain.entity.TheoreticalIngredient;
import hr.algebra.recipemealplanning.domain.entity.WeeklyMenu;
import hr.algebra.recipemealplanning.domain.enums.InventoryStatus;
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
 * Implements the 4-phase aggregation algorithm:
 * 1. Flatten slots and scale ingredients by actual slot servings.
 * 2. Group by TheoreticalIngredient and aggregate gross canonical mass.
 * 3. Deduct available household pantry stock (ACTIVE and QUEUED batches).
 * 4. Apply CEILING rule to discrete items and group by taxonomy tag.
 */
@Service
public class GroceryListConsolidator {

    public List<ConsolidatedGroceryItemDTO> consolidate(WeeklyMenu menu, List<RawIngredient> allPantryBatches) {
        Objects.requireNonNull(menu, "menu must not be null");
        Objects.requireNonNull(allPantryBatches, "allPantryBatches must not be null");

        // Phase 1 & 2: Flatten weekly meal slots and sum gross mass per theoretical ingredient
        Map<TheoreticalIngredient, BigDecimal> grossMassMap = new HashMap<>();
        Map<TheoreticalIngredient, Boolean> discretePreferenceMap = new HashMap<>();

        menu.getSlots().forEach(slot -> {
            Recipe recipe = slot.getRecipe();
            if (recipe == null || recipe.getReferenceServings() <= 0) {
                return;
            }
            BigDecimal scaleFactor = BigDecimal.valueOf(slot.getServings())
                    .divide(BigDecimal.valueOf(recipe.getReferenceServings()), 6, RoundingMode.HALF_UP);

            extractIngredientsRecursively(recipe, scaleFactor, grossMassMap, discretePreferenceMap);
        });

        // Map pantry available mass and average unit weight by theoretical ingredient
        Map<Long, BigDecimal> pantryAvailableMap = new HashMap<>();
        Map<Long, BigDecimal> pantryAvgUnitWeightMap = new HashMap<>();

        for (RawIngredient batch : allPantryBatches) {
            if (batch.getStatus() == InventoryStatus.ACTIVE || batch.getStatus() == InventoryStatus.QUEUED) {
                TheoreticalIngredient theoretical = batch.getTheoreticalIngredient();
                if (theoretical != null) {
                    Long id = theoretical.getId();
                    BigDecimal currentStock = pantryAvailableMap.getOrDefault(id, BigDecimal.ZERO);
                    pantryAvailableMap.put(id, currentStock.add(batch.getRemainingGrams()));

                    if (batch.getAverageUnitWeightGrams() != null && batch.getAverageUnitWeightGrams().compareTo(BigDecimal.ZERO) > 0) {
                        pantryAvgUnitWeightMap.putIfAbsent(id, batch.getAverageUnitWeightGrams());
                    }
                }
            }
        }

        // Phase 3 & 4: Deduct pantry stock, apply CEILING discretization, and build DTOs
        List<ConsolidatedGroceryItemDTO> result = new ArrayList<>();

        for (Map.Entry<TheoreticalIngredient, BigDecimal> entry : grossMassMap.entrySet()) {
            TheoreticalIngredient ingredient = entry.getKey();
            BigDecimal grossGrams = entry.getValue().setScale(2, RoundingMode.HALF_UP);
            BigDecimal availableGrams = pantryAvailableMap.getOrDefault(ingredient.getId(), BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);

            BigDecimal netGramsToBuy = grossGrams.subtract(availableGrams);
            boolean fullyCovered = netGramsToBuy.compareTo(BigDecimal.ZERO) <= 0;
            if (fullyCovered) {
                netGramsToBuy = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
            }

            BigDecimal recommendedAmount;
            MeasurementUnit recommendedUnit;

            boolean prefersDiscrete = discretePreferenceMap.getOrDefault(ingredient, false);
            BigDecimal avgUnitWeight = pantryAvgUnitWeightMap.get(ingredient.getId());

            if (prefersDiscrete && avgUnitWeight != null && avgUnitWeight.compareTo(BigDecimal.ZERO) > 0) {
                // Apply CEILING to discrete units
                BigDecimal count = netGramsToBuy.divide(avgUnitWeight, 4, RoundingMode.HALF_UP);
                recommendedAmount = BigDecimal.valueOf(Math.ceil(count.doubleValue())).setScale(0, RoundingMode.UNNECESSARY);
                recommendedUnit = MeasurementUnit.UNIT;
            } else if (netGramsToBuy.compareTo(BigDecimal.valueOf(1000)) >= 0) {
                recommendedAmount = netGramsToBuy.divide(BigDecimal.valueOf(1000), 2, RoundingMode.HALF_UP);
                recommendedUnit = MeasurementUnit.KILOGRAM;
            } else {
                recommendedAmount = netGramsToBuy.setScale(1, RoundingMode.HALF_UP);
                recommendedUnit = MeasurementUnit.GRAM;
            }

            result.add(new ConsolidatedGroceryItemDTO(
                    ingredient.getId(),
                    ingredient.getCanonicalName(),
                    ingredient.getTaxonomyTag(),
                    grossGrams,
                    availableGrams,
                    netGramsToBuy,
                    recommendedAmount,
                    recommendedUnit,
                    fullyCovered
            ));
        }

        // Sort by: items to buy first (fullyCovered ASC), then by taxonomy aisle, then alphabetical
        result.sort(Comparator
                .comparing(ConsolidatedGroceryItemDTO::fullyCoveredByPantry)
                .thenComparing(ConsolidatedGroceryItemDTO::taxonomyTag)
                .thenComparing(ConsolidatedGroceryItemDTO::canonicalName));

        return result;
    }

    private void extractIngredientsRecursively(
            Recipe recipe,
            BigDecimal scaleFactor,
            Map<TheoreticalIngredient, BigDecimal> grossMassMap,
            Map<TheoreticalIngredient, Boolean> discretePreferenceMap) {

        for (RecipeIngredient line : recipe.getIngredients()) {
            if (line.getTheoreticalIngredient() != null) {
                TheoreticalIngredient theoretical = line.getTheoreticalIngredient();
                BigDecimal scaledGrams = line.getCanonicalGrams().multiply(scaleFactor);
                grossMassMap.merge(theoretical, scaledGrams, BigDecimal::add);

                if (line.getDisplayUnit() == MeasurementUnit.UNIT) {
                    discretePreferenceMap.put(theoretical, true);
                }
            } else if (line.getSubRecipe() != null) {
                Recipe sub = line.getSubRecipe();
                if (sub.getReferenceServings() > 0) {
                    BigDecimal subScale = line.getDisplayAmount()
                            .divide(BigDecimal.valueOf(sub.getReferenceServings()), 6, RoundingMode.HALF_UP)
                            .multiply(scaleFactor);
                    extractIngredientsRecursively(sub, subScale, grossMassMap, discretePreferenceMap);
                }
            }
        }
    }
}
