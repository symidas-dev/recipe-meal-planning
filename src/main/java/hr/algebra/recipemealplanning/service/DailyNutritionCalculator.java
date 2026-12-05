package hr.algebra.recipemealplanning.service;

import hr.algebra.recipemealplanning.domain.enums.DayOfWeek;
import hr.algebra.recipemealplanning.domain.model.NutritionalInformation;
import hr.algebra.recipemealplanning.dto.DailyNutritionDTO;
import hr.algebra.recipemealplanning.dto.MealSlotResponseDTO;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Component
public class DailyNutritionCalculator {

    public List<DailyNutritionDTO> totalsFor(List<MealSlotResponseDTO> slots) {
        Map<DayOfWeek, NutritionalInformation> totals = new EnumMap<>(DayOfWeek.class);

        if (slots != null) {
            for (MealSlotResponseDTO slot : slots) {
                if (slot == null || slot.dayOfWeek() == null) {
                    continue;
                }
                NutritionalInformation accumulated = totals.getOrDefault(slot.dayOfWeek(), NutritionalInformation.ZERO);
                totals.put(slot.dayOfWeek(), accumulated.add(slot.actualNutrition()));
            }
        }

        List<DailyNutritionDTO> daily = new ArrayList<>(DayOfWeek.values().length);
        for (DayOfWeek day : DayOfWeek.values()) {
            daily.add(new DailyNutritionDTO(day, totals.getOrDefault(day, NutritionalInformation.ZERO)));
        }
        return List.copyOf(daily);
    }
}
