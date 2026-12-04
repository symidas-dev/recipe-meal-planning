package hr.algebra.recipemealplanning.importer;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class OpenFoodFactsNutritionAdapterTest {

    @Test
    void acceptsShortProductNamesThatCoverTheIngredient() {
        assertThat(OpenFoodFactsNutritionAdapter.isPlausibleIngredient("olive oil", "Olive Oil")).isTrue();
        assertThat(OpenFoodFactsNutritionAdapter.isPlausibleIngredient("eggs", "Eggs")).isTrue();
        assertThat(OpenFoodFactsNutritionAdapter.isPlausibleIngredient("chicken breast", "Chicken Breast Fillets")).isTrue();
    }

    @Test
    void rejectsBrandedProductsThatOnlyMentionTheIngredient() {
        assertThat(OpenFoodFactsNutritionAdapter.isPlausibleIngredient("olive oil", "Oil Cured Olives, With Olive Oil")).isFalse();
        assertThat(OpenFoodFactsNutritionAdapter.isPlausibleIngredient("chicken", "Chicken flavour instant noodles")).isFalse();
    }
}
