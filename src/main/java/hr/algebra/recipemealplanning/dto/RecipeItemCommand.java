package hr.algebra.recipemealplanning.dto;

import hr.algebra.recipemealplanning.domain.enums.MeasurementUnit;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.Objects;

public record RecipeItemCommand(
        @NotNull(message = "{validation.recipeForm.items.missingTarget}")
        Long theoreticalIngredientId,
        @NotNull(message = "{validation.recipeItem.amount.required}")
        @DecimalMin(value = "0.01", message = "{validation.recipeItem.amount.positive}")
        BigDecimal displayAmount,
        @NotNull(message = "{validation.recipeItem.unit.required}")
        MeasurementUnit displayUnit
) {
    public RecipeItemCommand {
        Objects.requireNonNull(theoreticalIngredientId, "theoreticalIngredientId must not be null");
    }

    public static RecipeItemCommand ofCanonical(Long theoreticalIngredientId, BigDecimal displayAmount, MeasurementUnit displayUnit) {
        return new RecipeItemCommand(theoreticalIngredientId, displayAmount, displayUnit);
    }
}
