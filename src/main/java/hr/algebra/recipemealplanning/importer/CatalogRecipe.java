package hr.algebra.recipemealplanning.importer;

import java.util.List;

public record CatalogRecipe(
        String externalId,
        String title,
        String instructions,
        int referenceServings,
        int prepTimeMinutes,
        int cookTimeMinutes,
        String imageUrl,
        List<CatalogIngredient> ingredients
) {
    public CatalogRecipe {
        ingredients = ingredients == null ? List.of() : List.copyOf(ingredients);
    }
}
