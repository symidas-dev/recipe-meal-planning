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
        boolean fullyCoveredByPantry,
        int stockCoveragePercentage,
        String stockTrafficLight
) {
    public ConsolidatedGroceryItemDTO(
            Long theoreticalIngredientId,
            String canonicalName,
            String taxonomyTag,
            BigDecimal grossGrams,
            BigDecimal pantryAvailableGrams,
            BigDecimal netGramsToBuy,
            BigDecimal recommendedPurchaseAmount,
            MeasurementUnit recommendedUnit,
            boolean fullyCoveredByPantry) {
        this(
                theoreticalIngredientId,
                canonicalName,
                taxonomyTag,
                grossGrams,
                pantryAvailableGrams,
                netGramsToBuy,
                recommendedPurchaseAmount,
                recommendedUnit,
                fullyCoveredByPantry,
                calculateCoveragePct(pantryAvailableGrams, grossGrams),
                determineTrafficLight(pantryAvailableGrams, grossGrams, fullyCoveredByPantry)
        );
    }

    private static int calculateCoveragePct(BigDecimal available, BigDecimal gross) {
        if (gross == null || gross.compareTo(BigDecimal.ZERO) <= 0) {
            return 100;
        }
        if (available == null || available.compareTo(BigDecimal.ZERO) <= 0) {
            return 0;
        }
        double ratio = (available.doubleValue() / gross.doubleValue()) * 100.0;
        return (int) Math.min(100, Math.max(0, Math.round(ratio)));
    }

    private static String determineTrafficLight(BigDecimal available, BigDecimal gross, boolean fullyCovered) {
        int pct = calculateCoveragePct(available, gross);
        if (pct < 20) {
            return "RED";       // < 20%: Crítico / Casi agotado o sin existencias
        } else if (pct < 70) {
            return "YELLOW";    // 20% - 69%: Stock parcial
        } else {
            return "GREEN";     // >= 70%: Abastecido
        }
    }
}
