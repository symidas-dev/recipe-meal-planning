package hr.algebra.recipemealplanning.dto;

import hr.algebra.recipemealplanning.domain.enums.DayOfWeek;
import hr.algebra.recipemealplanning.domain.model.NutritionalInformation;

public record DailyNutritionDTO(
        DayOfWeek day,
        NutritionalInformation nutrition
) {
}
