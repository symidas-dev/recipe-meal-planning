package hr.algebra.recipemealplanning.domain.entity;

import hr.algebra.recipemealplanning.domain.model.NutritionalInformation;
import hr.algebra.recipemealplanning.domain.enums.DayOfWeek;
import hr.algebra.recipemealplanning.domain.enums.MealTime;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import lombok.Getter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Entity
@Table(
        name = "weekly_menus",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_weekly_menu_start_date",
                        columnNames = {"week_start_date"}
                )
        }
)
@Getter
public class WeeklyMenu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "week_start_date", nullable = false)
    private LocalDate weekStartDate;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "calories", column = @Column(name = "total_week_calories_nominal", nullable = false, precision = 8, scale = 2)),
            @AttributeOverride(name = "protein", column = @Column(name = "total_week_protein_nominal", nullable = false, precision = 8, scale = 2)),
            @AttributeOverride(name = "carbohydrates", column = @Column(name = "total_week_carbs_nominal", nullable = false, precision = 8, scale = 2)),
            @AttributeOverride(name = "fat", column = @Column(name = "total_week_fat_nominal", nullable = false, precision = 8, scale = 2))
    })
    private NutritionalInformation totalWeekNutritionNominal;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "calories", column = @Column(name = "total_week_calories_actual", nullable = false, precision = 8, scale = 2)),
            @AttributeOverride(name = "protein", column = @Column(name = "total_week_protein_actual", nullable = false, precision = 8, scale = 2)),
            @AttributeOverride(name = "carbohydrates", column = @Column(name = "total_week_carbs_actual", nullable = false, precision = 8, scale = 2)),
            @AttributeOverride(name = "fat", column = @Column(name = "total_week_fat_actual", nullable = false, precision = 8, scale = 2))
    })
    private NutritionalInformation totalWeekNutritionActual;

    @Column(name = "is_closed", nullable = false)
    private boolean isClosed = false;

    @OneToMany(mappedBy = "weeklyMenu", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MealSlot> slots = new ArrayList<>();

    @Version
    private Long version;

    protected WeeklyMenu() {
    }

    public WeeklyMenu(LocalDate weekStartDate) {
        this.weekStartDate = Objects.requireNonNull(weekStartDate, "weekStartDate must not be null");
        this.totalWeekNutritionNominal = NutritionalInformation.ZERO;
        this.totalWeekNutritionActual = NutritionalInformation.ZERO;
    }

    public void addSlot(MealSlot slot) {
        Objects.requireNonNull(slot, "slot must not be null");
        slots.add(slot);
        slot.bindToWeeklyMenu(this);
        recalculateWeeklyTotals();
    }

    public void removeSlot(MealSlot slot) {
        Objects.requireNonNull(slot, "slot must not be null");
        slots.remove(slot);
        slot.unbindWeeklyMenu();
        recalculateWeeklyTotals();
    }

    public void removeSlotMatching(DayOfWeek dayOfWeek, MealTime mealTime) {
        slots.removeIf(slot -> {
            boolean matches = slot.getDayOfWeek() == dayOfWeek && slot.getMealTime() == mealTime;
            if (matches) {
                slot.unbindWeeklyMenu();
            }
            return matches;
        });
        recalculateWeeklyTotals();
    }

    public void assignOrUpdateSlot(Recipe recipe, DayOfWeek dayOfWeek, MealTime mealTime, int servings) {
        for (MealSlot existingSlot : slots) {
            if (existingSlot.getDayOfWeek() == dayOfWeek && existingSlot.getMealTime() == mealTime) {
                existingSlot.reassignRecipe(recipe);
                existingSlot.adjustServings(servings);
                recalculateWeeklyTotals();
                return;
            }
        }
        addSlot(new MealSlot(recipe, dayOfWeek, mealTime, servings));
    }

    public void recalculateWeeklyTotals() {
        NutritionalInformation nominalAccumulator = NutritionalInformation.ZERO;
        NutritionalInformation actualAccumulator = NutritionalInformation.ZERO;
        for (MealSlot slot : slots) {
            if (slot.getRecipe() != null && slot.getRecipe().getNominalNutrition() != null) {
                nominalAccumulator = nominalAccumulator.add(slot.getRecipe().getNominalNutrition());
            }
            if (slot.getActualNutrition() != null) {
                actualAccumulator = actualAccumulator.add(slot.getActualNutrition());
            }
        }
        this.totalWeekNutritionNominal = nominalAccumulator;
        this.totalWeekNutritionActual = actualAccumulator;
    }

    public void updateWeeklyTotals(NutritionalInformation nominal, NutritionalInformation actual) {
        this.totalWeekNutritionNominal = Objects.requireNonNull(nominal, "nominal nutrition must not be null");
        this.totalWeekNutritionActual = Objects.requireNonNull(actual, "actual nutrition must not be null");
    }

    public void close() {
        this.isClosed = true;
    }

    public List<MealSlot> getSlots() {
        return Collections.unmodifiableList(slots);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof WeeklyMenu that)) return false;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
