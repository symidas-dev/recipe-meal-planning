package hr.algebra.recipemealplanning.domain.service;

import hr.algebra.recipemealplanning.domain.entity.Recipe;
import hr.algebra.recipemealplanning.domain.entity.RecipeIngredient;
import hr.algebra.recipemealplanning.domain.entity.TheoreticalIngredient;
import hr.algebra.recipemealplanning.domain.entity.WeeklyMenu;
import hr.algebra.recipemealplanning.domain.enums.DayOfWeek;
import hr.algebra.recipemealplanning.domain.enums.MealTime;
import hr.algebra.recipemealplanning.domain.enums.MeasurementUnit;
import hr.algebra.recipemealplanning.domain.model.NutritionalInformation;
import hr.algebra.recipemealplanning.dto.ConsolidatedGroceryItemDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class GroceryListConsolidatorTest {

    private final GroceryListConsolidator consolidator = new GroceryListConsolidator();

    @Test
    @DisplayName("Should scale each slot by its own servings and sum ingredients repeated across slots")
    void shouldScaleSlotsAndSumRepeatedIngredients() {
        // Arrange: tortilla for 4 servings holds 600 g potato and 5 eggs worth 300 g.
        TheoreticalIngredient egg = ingredient(2L, "Huevo de gallina", "Huevos y derivados");
        TheoreticalIngredient potato = ingredient(3L, "Patata", "Tubérculos");

        Recipe tortilla = new Recipe("Tortilla Española", "Instrucciones", 4, 15, 30);
        ReflectionTestUtils.setField(tortilla, "id", 101L);
        tortilla.addIngredient(RecipeIngredient.ofCanonical(egg, BigDecimal.valueOf(5),
                MeasurementUnit.UNIT, BigDecimal.valueOf(300)));
        tortilla.addIngredient(RecipeIngredient.ofCanonical(potato, BigDecimal.valueOf(600),
                MeasurementUnit.GRAM, BigDecimal.valueOf(600)));

        // Slot 1 scales by 4/4 = 1.0, slot 2 by 2/4 = 0.5, so the weekly demand is 1.5x the recipe.
        WeeklyMenu menu = new WeeklyMenu(LocalDate.of(2026, 11, 2));
        ReflectionTestUtils.setField(menu, "id", 1L);
        menu.assignOrUpdateSlot(tortilla, DayOfWeek.MONDAY, MealTime.LUNCH, 4);
        menu.assignOrUpdateSlot(tortilla, DayOfWeek.TUESDAY, MealTime.DINNER, 2);

        // Act
        List<ConsolidatedGroceryItemDTO> consolidated = consolidator.consolidate(menu);

        // Assert
        assertThat(consolidated).hasSize(2);
        assertThat(item(consolidated, 2L).grossGrams()).isEqualByComparingTo("450.00");
        assertThat(item(consolidated, 3L).grossGrams()).isEqualByComparingTo("900.00");
    }

    @Test
    @DisplayName("Should convert the weekly demand to kilos from 1 kg up and keep grams below")
    void shouldConvertDemandToPurchaseUnit() {
        // Arrange
        TheoreticalIngredient rice = ingredient(10L, "Arroz bomba", "Cereales y granos");
        TheoreticalIngredient salt = ingredient(11L, "Sal marina", "Condimentos");

        Recipe paella = new Recipe("Paella", "Instrucciones", 2, 20, 40);
        ReflectionTestUtils.setField(paella, "id", 102L);
        paella.addIngredient(RecipeIngredient.ofCanonical(rice, BigDecimal.valueOf(600),
                MeasurementUnit.GRAM, BigDecimal.valueOf(600)));
        paella.addIngredient(RecipeIngredient.ofCanonical(salt, BigDecimal.valueOf(2),
                MeasurementUnit.GRAM, BigDecimal.valueOf(2)));

        WeeklyMenu menu = new WeeklyMenu(LocalDate.of(2026, 11, 2));
        ReflectionTestUtils.setField(menu, "id", 2L);
        menu.assignOrUpdateSlot(paella, DayOfWeek.WEDNESDAY, MealTime.LUNCH, 4);

        // Act
        List<ConsolidatedGroceryItemDTO> consolidated = consolidator.consolidate(menu);

        // Assert: 600 g * 2 = 1200 g crosses the kilo threshold, salt stays in grams.
        ConsolidatedGroceryItemDTO riceItem = item(consolidated, 10L);
        assertThat(riceItem.grossGrams()).isEqualByComparingTo("1200.00");
        assertThat(riceItem.recommendedPurchaseAmount()).isEqualByComparingTo("1.20");
        assertThat(riceItem.recommendedUnit()).isEqualTo(MeasurementUnit.KILOGRAM);

        ConsolidatedGroceryItemDTO saltItem = item(consolidated, 11L);
        assertThat(saltItem.grossGrams()).isEqualByComparingTo("4.00");
        assertThat(saltItem.recommendedPurchaseAmount()).isEqualByComparingTo("4.0");
        assertThat(saltItem.recommendedUnit()).isEqualTo(MeasurementUnit.GRAM);
    }

    @Test
    @DisplayName("Should order the list by taxonomy aisle and then by canonical name")
    void shouldOrderByTaxonomyTagThenCanonicalName() {
        // Arrange
        TheoreticalIngredient rice = ingredient(20L, "Arroz bomba", "Cereales y granos");
        TheoreticalIngredient oats = ingredient(21L, "Avena", "Cereales y granos");
        TheoreticalIngredient potato = ingredient(22L, "Patata", "Tubérculos");

        Recipe bowl = new Recipe("Bol de cereales", "Instrucciones", 1, 5, 10);
        ReflectionTestUtils.setField(bowl, "id", 103L);
        bowl.addIngredient(RecipeIngredient.ofCanonical(potato, BigDecimal.valueOf(200),
                MeasurementUnit.GRAM, BigDecimal.valueOf(200)));
        bowl.addIngredient(RecipeIngredient.ofCanonical(rice, BigDecimal.valueOf(100),
                MeasurementUnit.GRAM, BigDecimal.valueOf(100)));
        bowl.addIngredient(RecipeIngredient.ofCanonical(oats, BigDecimal.valueOf(50),
                MeasurementUnit.GRAM, BigDecimal.valueOf(50)));

        WeeklyMenu menu = new WeeklyMenu(LocalDate.of(2026, 11, 2));
        ReflectionTestUtils.setField(menu, "id", 3L);
        menu.assignOrUpdateSlot(bowl, DayOfWeek.FRIDAY, MealTime.BREAKFAST, 1);

        // Act
        List<ConsolidatedGroceryItemDTO> consolidated = consolidator.consolidate(menu);

        // Assert
        assertThat(consolidated)
                .extracting(ConsolidatedGroceryItemDTO::canonicalName)
                .containsExactly("Arroz bomba", "Avena", "Patata");
    }

    private static TheoreticalIngredient ingredient(Long id, String canonicalName, String taxonomyTag) {
        TheoreticalIngredient ingredient = new TheoreticalIngredient(
                canonicalName,
                taxonomyTag,
                BigDecimal.ONE,
                new NutritionalInformation(BigDecimal.valueOf(100), BigDecimal.ONE,
                        BigDecimal.ONE, BigDecimal.ONE));
        ReflectionTestUtils.setField(ingredient, "id", id);
        return ingredient;
    }

    private static ConsolidatedGroceryItemDTO item(List<ConsolidatedGroceryItemDTO> consolidated, Long id) {
        return consolidated.stream()
                .filter(i -> i.theoreticalIngredientId().equals(id))
                .findFirst()
                .orElseThrow();
    }
}
