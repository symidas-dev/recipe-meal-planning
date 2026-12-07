package hr.algebra.recipemealplanning.web;

import hr.algebra.recipemealplanning.domain.enums.MeasurementUnit;
import hr.algebra.recipemealplanning.dto.RecipeCreateCommand;
import hr.algebra.recipemealplanning.dto.RecipeItemCommand;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class RecipeWebForm {

    private Long id;

    @NotBlank(message = "{validation.recipeForm.title.blank}")
    @Size(min = 3, max = 150, message = "{validation.recipeForm.title.size}")
    private String title;

    private String instructions;

    private List<String> steps = new ArrayList<>();

    @NotNull(message = "{validation.recipeForm.servings.required}")
    @Min(value = 1, message = "{validation.recipeForm.servings.min}")
    @Max(value = 100, message = "{validation.recipeForm.servings.max}")
    private Integer referenceServings = 4;

    @NotNull(message = "{validation.recipeForm.prepTime.required}")
    @Min(value = 0, message = "{validation.recipeForm.prepTime.min}")
    private Integer prepTimeMinutes = 15;

    @NotNull(message = "{validation.recipeForm.cookTime.required}")
    @Min(value = 0, message = "{validation.recipeForm.cookTime.min}")
    private Integer cookTimeMinutes = 20;

    @Valid
    private List<RecipeItemWebForm> items = new ArrayList<>();

    public RecipeWebForm() {
    }
    public void setItems(List<RecipeItemWebForm> items) {
        this.items = items != null ? items : new ArrayList<>();
    }

    public void setSteps(List<String> steps) {
        this.steps = steps != null ? steps : new ArrayList<>();
    }

    public RecipeCreateCommand toCommand(List<RecipeItemCommand> items) {
        return new RecipeCreateCommand(title, instructions, referenceServings, prepTimeMinutes, cookTimeMinutes, items);
    }

    public RecipeCreateCommand toCommand(String normalizedInstructions, List<RecipeItemCommand> items) {
        return new RecipeCreateCommand(title, normalizedInstructions, referenceServings, prepTimeMinutes, cookTimeMinutes, items);
    }

    @Getter
    @Setter
    public static class RecipeItemWebForm {
        private Long theoreticalIngredientId;

        // Required only for rows that name an ingredient: the form always carries one
        // trailing blank row so the next line starts typing itself, and that row has no amount.
        @DecimalMin(value = "0.01", message = "{validation.recipeForm.item.amount.positive}")
        private BigDecimal displayAmount;

        @NotNull(message = "{validation.recipeForm.item.unit.required}")
        private MeasurementUnit displayUnit = MeasurementUnit.GRAM;

        public RecipeItemWebForm() {
        }

        public RecipeItemWebForm(Long theoreticalIngredientId, BigDecimal displayAmount, MeasurementUnit displayUnit) {
            this.theoreticalIngredientId = theoreticalIngredientId;
            this.displayAmount = displayAmount;
            this.displayUnit = displayUnit;
        }
    }
}
