package hr.algebra.recipemealplanning.domain.enums;

public enum MealTime {
    BREAKFAST,
    MID_MORNING_SNACK,
    LUNCH,
    AFTERNOON_SNACK,
    DINNER;

    public String displayLabel() {
        return switch (this) {
            case BREAKFAST -> "Breakfast";
            case MID_MORNING_SNACK -> "Mid-Morning";
            case LUNCH -> "Lunch";
            case AFTERNOON_SNACK -> "Afternoon";
            case DINNER -> "Dinner";
        };
    }
}
