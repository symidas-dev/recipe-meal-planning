package hr.algebra.recipemealplanning.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.Objects;

public record RecipeCreateCommand(
        @NotBlank(message = "{validation.recipe.title.blank}")
        @Size(min = 3, max = 150, message = "{validation.recipe.title.size}")
        String title,

        @NotBlank(message = "{validation.recipe.instructions.blank}")
        String instructions,

        @NotNull(message = "{validation.recipe.referenceServings.required}")
        @Min(value = 1, message = "{validation.recipe.referenceServings.min}")
        @Max(value = 100, message = "{validation.recipe.referenceServings.max}")
        Integer referenceServings,

        @NotNull(message = "{validation.recipe.prepTime.required}")
        @Min(value = 0, message = "{validation.recipe.prepTime.min}")
        Integer prepTimeMinutes,

        @NotNull(message = "{validation.recipe.cookTime.required}")
        @Min(value = 0, message = "{validation.recipe.cookTime.min}")
        Integer cookTimeMinutes,

        @NotEmpty(message = "{validation.recipe.items.empty}")
        @Valid
        List<RecipeItemCommand> items
) {
    public RecipeCreateCommand {
        Objects.requireNonNull(title, "title must not be null");
        Objects.requireNonNull(instructions, "instructions must not be null");
        Objects.requireNonNull(referenceServings, "referenceServings must not be null");
        Objects.requireNonNull(prepTimeMinutes, "prepTimeMinutes must not be null");
        Objects.requireNonNull(cookTimeMinutes, "cookTimeMinutes must not be null");
        Objects.requireNonNull(items, "items must not be null");
        items = List.copyOf(items);
    }
}
