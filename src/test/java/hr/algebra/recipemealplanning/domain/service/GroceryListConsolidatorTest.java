package hr.algebra.recipemealplanning.domain.service;

import hr.algebra.recipemealplanning.domain.entity.RawIngredient;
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
        @DisplayName("Should aggregate duplicate ingredients across slots, deduct pantry stock, and apply CEILING to discrete units")
        void shouldConsolidateWeeklyGroceryListDeterministically() {
                // Arrange
                TheoreticalIngredient egg = new TheoreticalIngredient(
                                "Huevo de gallina",
                                "Huevos y derivados",
                                BigDecimal.ONE,
                                new NutritionalInformation(BigDecimal.valueOf(143), BigDecimal.valueOf(12.6),
                                                BigDecimal.valueOf(0.8), BigDecimal.valueOf(9.5)));
                ReflectionTestUtils.setField(egg, "id", 2L);

                TheoreticalIngredient potato = new TheoreticalIngredient(
                                "Patata",
                                "Tubérculos",
                                BigDecimal.ONE,
                                new NutritionalInformation(BigDecimal.valueOf(77), BigDecimal.valueOf(2.0),
                                                BigDecimal.valueOf(17.0), BigDecimal.valueOf(0.1)));
                ReflectionTestUtils.setField(potato, "id", 3L);
                Recipe tortilla = new Recipe("Tortilla Española", "Instrucciones", 4, 15, 30);
                ReflectionTestUtils.setField(tortilla, "id", 101L);

                RecipeIngredient eggLine = RecipeIngredient.ofCanonical(egg, BigDecimal.valueOf(5),
                                MeasurementUnit.UNIT, BigDecimal.valueOf(300));
                RecipeIngredient potatoLine = RecipeIngredient.ofCanonical(potato, BigDecimal.valueOf(600),
                                MeasurementUnit.GRAM, BigDecimal.valueOf(600));
                tortilla.addIngredient(eggLine);
                tortilla.addIngredient(potatoLine);

                // Weekly Menu with 2 slots:
                // Slot 1: Monday Lunch, 4 servings (scale factor 1.0)
                // Slot 2: Tuesday Dinner, 2 servings (scale factor 0.5)
                WeeklyMenu menu = new WeeklyMenu(LocalDate.of(2026, 11, 2));
                ReflectionTestUtils.setField(menu, "id", 1L);
                menu.assignOrUpdateSlot(tortilla, DayOfWeek.MONDAY, MealTime.LUNCH, 4);
                menu.assignOrUpdateSlot(tortilla, DayOfWeek.TUESDAY, MealTime.DINNER, 2);

                // Pantry stock:
                // Egg: 120g available, avg unit weight 60g (2 eggs in pantry)
                RawIngredient eggPantry = new RawIngredient(
                                egg, "Huevos Matines", "8412345678905", LocalDate.now(),
                                BigDecimal.valueOf(600),
                                new NutritionalInformation(BigDecimal.valueOf(143), BigDecimal.valueOf(12.6),
                                                BigDecimal.valueOf(0.8), BigDecimal.valueOf(9.5)),
                                hr.algebra.recipemealplanning.domain.enums.InventoryStatus.ACTIVE);
                ReflectionTestUtils.setField(eggPantry, "id", 201L);
                ReflectionTestUtils.setField(eggPantry, "remainingGrams", BigDecimal.valueOf(120));
                ReflectionTestUtils.setField(eggPantry, "averageUnitWeightGrams", BigDecimal.valueOf(60));

                // Potato: 1000g available (Gross needed: 600 * 1.5 = 900g -> fully covered!)
                RawIngredient potatoPantry = new RawIngredient(
                                potato, "Patata Monalisa", "8423456789012", LocalDate.now(),
                                BigDecimal.valueOf(2000),
                                new NutritionalInformation(BigDecimal.valueOf(77), BigDecimal.valueOf(2.0),
                                                BigDecimal.valueOf(17.0), BigDecimal.valueOf(0.1)),
                                hr.algebra.recipemealplanning.domain.enums.InventoryStatus.ACTIVE);
                ReflectionTestUtils.setField(potatoPantry, "id", 202L);
                ReflectionTestUtils.setField(potatoPantry, "remainingGrams", BigDecimal.valueOf(1000));
                List<RawIngredient> pantryBatches = List.of(eggPantry, potatoPantry);

                // Act
                List<ConsolidatedGroceryItemDTO> consolidated = consolidator.consolidate(menu, pantryBatches);

                // Assert
                assertThat(consolidated).hasSize(2);

                // Egg: gross = 300 * 1.5 = 450g. Net = 450 - 120 = 330g.
                // Discrete count = 330 / 60 = 5.5 eggs -> CEILING(5.5) = 6 eggs!
                ConsolidatedGroceryItemDTO eggItem = consolidated.stream()
                                .filter(i -> i.theoreticalIngredientId().equals(2L))
                                .findFirst()
                                .orElseThrow();
                assertThat(eggItem.grossGrams()).isEqualByComparingTo("450.00");
                assertThat(eggItem.pantryAvailableGrams()).isEqualByComparingTo("120.00");
                assertThat(eggItem.netGramsToBuy()).isEqualByComparingTo("330.00");
                assertThat(eggItem.recommendedPurchaseAmount()).isEqualByComparingTo("6");
                assertThat(eggItem.recommendedUnit()).isEqualTo(MeasurementUnit.UNIT);

                // Potato: gross = 600 * 1.5 = 900g. Stock = 1000g -> fully covered!
                ConsolidatedGroceryItemDTO potatoItem = consolidated.stream()
                                .filter(i -> i.theoreticalIngredientId().equals(3L))
                                .findFirst()
                                .orElseThrow();
                assertThat(potatoItem.grossGrams()).isEqualByComparingTo("900.00");
                assertThat(potatoItem.pantryAvailableGrams()).isEqualByComparingTo("1000.00");
                assertThat(potatoItem.netGramsToBuy()).isEqualByComparingTo("0.00");
                assertThat(potatoItem.fullyCoveredByPantry()).isTrue();
        }
}
