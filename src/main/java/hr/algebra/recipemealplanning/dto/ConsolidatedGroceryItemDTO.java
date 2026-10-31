package hr.algebra.recipemealplanning.dto;

import hr.algebra.recipemealplanning.domain.enums.MeasurementUnit;

import java.math.BigDecimal;

public record ConsolidatedGroceryItemDTO(
        Long theoreticalIngredientId,
        String canonicalName,
        String taxonomyTag,
        BigDecimal grossGrams,
        BigDecimal pantryAvailableGrams,
        BigDecimal netGramsToBuy,
        BigDecimal recommendedPurchaseAmount,
        MeasurementUnit recommendedUnit,
        boolean fullyCoveredByPantry
) {
}
