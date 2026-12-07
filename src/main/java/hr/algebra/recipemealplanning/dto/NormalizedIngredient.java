package hr.algebra.recipemealplanning.dto;

import hr.algebra.recipemealplanning.domain.enums.MeasurementUnit;

import java.math.BigDecimal;

public record NormalizedIngredient(
        String rawText,
        BigDecimal quantity,
        MeasurementUnit unit,
        Long ingredientId,
        String ingredientName,
        boolean matched
) {
}
