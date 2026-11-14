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

    @NotBlank(message = "Title is required")
    @Size(min = 3, max = 150, message = "Title must be between 3 and 150 characters")
    private String title;

    @NotBlank(message = "Instructions are required")
    private String instructions;

    @NotNull(message = "Reference servings is required")
    @Min(value = 1, message = "Servings must be at least 1")
    @Max(value = 100, message = "Servings cannot exceed 100")
    private Integer referenceServings = 4;

    @NotNull(message = "Prep time is required")
    @Min(value = 0, message = "Prep time cannot be negative")
    private Integer prepTimeMinutes = 15;

    @NotNull(message = "Cook time is required")
    @Min(value = 0, message = "Cook time cannot be negative")
    private Integer cookTimeMinutes = 20;

    @NotEmpty(message = "At least one ingredient is required")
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

        @NotNull(message = "Amount is required")
        @DecimalMin(value = "0.01", message = "Amount must be strictly positive")
        private BigDecimal displayAmount;

        @NotNull(message = "Unit is required")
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
