package hr.algebra.recipemealplanning.service;

import hr.algebra.recipemealplanning.domain.enums.DayOfWeek;
import hr.algebra.recipemealplanning.domain.enums.MealTime;
import hr.algebra.recipemealplanning.domain.model.NutritionalInformation;
import hr.algebra.recipemealplanning.dto.DailyNutritionDTO;
import hr.algebra.recipemealplanning.dto.MealSlotResponseDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class DailyNutritionCalculatorTest {

    private final DailyNutritionCalculator calculator = new DailyNutritionCalculator();

    private MealSlotResponseDTO slot(DayOfWeek day, MealTime mealTime, String kcal, String protein, String carbs, String fat) {
        return new MealSlotResponseDTO(
                1L,
                1L,
                "Recipe",
                day,
                mealTime,
                1,
                new NutritionalInformation(
                        new BigDecimal(kcal),
                        new BigDecimal(protein),
                        new BigDecimal(carbs),
                        new BigDecimal(fat)
                )
        );
    }

    @Test
    @DisplayName("Dos casillas del mismo día suman sus macros")
    void sumsSlotsOfTheSameDay() {
        List<DailyNutritionDTO> daily = calculator.totalsFor(List.of(
                slot(DayOfWeek.MONDAY, MealTime.LUNCH, "850.00", "28.00", "60.00", "40.00"),
                slot(DayOfWeek.MONDAY, MealTime.DINNER, "300.00", "12.00", "20.00", "10.00")
        ));

        DailyNutritionDTO monday = daily.get(0);
        assertThat(monday.day()).isEqualTo(DayOfWeek.MONDAY);
        assertThat(monday.nutrition().calories()).isEqualByComparingTo("1150.00");
        assertThat(monday.nutrition().protein()).isEqualByComparingTo("40.00");
        assertThat(monday.nutrition().carbohydrates()).isEqualByComparingTo("80.00");
        assertThat(monday.nutrition().fat()).isEqualByComparingTo("50.00");
    }

    @Test
    @DisplayName("Un día sin casillas devuelve ZERO")
    void dayWithoutSlotsIsZero() {
        List<DailyNutritionDTO> daily = calculator.totalsFor(List.of(
                slot(DayOfWeek.MONDAY, MealTime.LUNCH, "850.00", "28.00", "60.00", "40.00")
        ));

        DailyNutritionDTO tuesday = daily.get(1);
        assertThat(tuesday.day()).isEqualTo(DayOfWeek.TUESDAY);
        assertThat(tuesday.nutrition()).isEqualTo(NutritionalInformation.ZERO);
    }

    @Test
    @DisplayName("Siempre devuelve 7 días en el orden de DayOfWeek.values()")
    void returnsSevenDaysInEnumOrder() {
        List<DailyNutritionDTO> daily = calculator.totalsFor(List.of(
                slot(DayOfWeek.SUNDAY, MealTime.DINNER, "500.00", "20.00", "30.00", "15.00")
        ));

        assertThat(daily).hasSize(7);
        assertThat(daily).extracting(DailyNutritionDTO::day).containsExactly(DayOfWeek.values());
    }

    @Test
    @DisplayName("Lista vacía devuelve siete días a ZERO")
    void emptySlotsReturnZeroDays() {
        List<DailyNutritionDTO> daily = calculator.totalsFor(List.of());

        assertThat(daily).hasSize(7);
        assertThat(daily).allSatisfy(day -> assertThat(day.nutrition()).isEqualTo(NutritionalInformation.ZERO));
    }

    @Test
    @DisplayName("Slots nulos devuelven siete días a ZERO sin lanzar")
    void nullSlotsReturnZeroDays() {
        List<DailyNutritionDTO> daily = calculator.totalsFor(null);

        assertThat(daily).hasSize(7);
        assertThat(daily).allSatisfy(day -> assertThat(day.nutrition()).isEqualTo(NutritionalInformation.ZERO));
    }
}
