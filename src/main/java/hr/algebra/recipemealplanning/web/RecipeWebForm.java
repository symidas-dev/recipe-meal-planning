package hr.algebra.recipemealplanning.web;

import hr.algebra.recipemealplanning.domain.enums.MeasurementUnit;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class RecipeWebForm {

    private Long id;

    @NotBlank(message = "{validation.recipeForm.title.blank}")
    @Size(min = 3, max = 150, message = "{validation.recipeForm.title.size}")
    private String title;

    @NotBlank(message = "{validation.recipeForm.instructions.blank}")
    private String instructions;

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

    @NotEmpty(message = "{validation.recipeForm.items.empty}")
    @Valid
    private List<RecipeItemWebForm> items = new ArrayList<>();

    public RecipeWebForm() {
        // default row for UI initialization
        items.add(new RecipeItemWebForm());
    }
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }


    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getInstructions() {
        return instructions;
    }

    public void setInstructions(String instructions) {
        this.instructions = instructions;
    }

    public Integer getReferenceServings() {
        return referenceServings;
    }

    public void setReferenceServings(Integer referenceServings) {
        this.referenceServings = referenceServings;
    }

    public Integer getPrepTimeMinutes() {
        return prepTimeMinutes;
    }

    public void setPrepTimeMinutes(Integer prepTimeMinutes) {
        this.prepTimeMinutes = prepTimeMinutes;
    }

    public Integer getCookTimeMinutes() {
        return cookTimeMinutes;
    }

    public void setCookTimeMinutes(Integer cookTimeMinutes) {
        this.cookTimeMinutes = cookTimeMinutes;
    }

    public List<RecipeItemWebForm> getItems() {
        return items;
    }

    public void setItems(List<RecipeItemWebForm> items) {
        this.items = items != null ? items : new ArrayList<>();
    }

    public static class RecipeItemWebForm {
        private Long theoreticalIngredientId;
        private Long subRecipeId;

        @NotNull(message = "{validation.recipeForm.item.amount.required}")
        @DecimalMin(value = "0.01", message = "{validation.recipeForm.item.amount.positive}")
        private BigDecimal displayAmount;

        @NotNull(message = "{validation.recipeForm.item.unit.required}")
        private MeasurementUnit displayUnit = MeasurementUnit.GRAM;

        public RecipeItemWebForm() {
        }

        public RecipeItemWebForm(Long theoreticalIngredientId, Long subRecipeId, BigDecimal displayAmount, MeasurementUnit displayUnit) {
            this.theoreticalIngredientId = theoreticalIngredientId;
            this.subRecipeId = subRecipeId;
            this.displayAmount = displayAmount;
            this.displayUnit = displayUnit;
        }

        public Long getTheoreticalIngredientId() {
            return theoreticalIngredientId;
        }

        public void setTheoreticalIngredientId(Long theoreticalIngredientId) {
            this.theoreticalIngredientId = theoreticalIngredientId;
        }

        public Long getSubRecipeId() {
            return subRecipeId;
        }

        public void setSubRecipeId(Long subRecipeId) {
            this.subRecipeId = subRecipeId;
        }

        public BigDecimal getDisplayAmount() {
            return displayAmount;
        }

        public void setDisplayAmount(BigDecimal displayAmount) {
            this.displayAmount = displayAmount;
        }

        public MeasurementUnit getDisplayUnit() {
            return displayUnit;
        }

        public void setDisplayUnit(MeasurementUnit displayUnit) {
            this.displayUnit = displayUnit;
        }
    }
}
