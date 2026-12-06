package hr.algebra.recipemealplanning.service;

import hr.algebra.recipemealplanning.domain.entity.RawIngredient;
import hr.algebra.recipemealplanning.domain.entity.Recipe;
import hr.algebra.recipemealplanning.domain.entity.WeeklyMenu;
import hr.algebra.recipemealplanning.domain.enums.DayOfWeek;
import hr.algebra.recipemealplanning.domain.enums.MealTime;
import hr.algebra.recipemealplanning.domain.service.GroceryListConsolidator;
import hr.algebra.recipemealplanning.dto.ConsolidatedGroceryItemDTO;
import hr.algebra.recipemealplanning.dto.MealSlotResponseDTO;
import hr.algebra.recipemealplanning.dto.WeeklyMenuResponseDTO;
import hr.algebra.recipemealplanning.repository.RawIngredientRepository;
import hr.algebra.recipemealplanning.repository.RecipeRepository;
import hr.algebra.recipemealplanning.repository.WeeklyMenuRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor
public class WeeklyMenuService {

    private final WeeklyMenuRepository weeklyMenuRepository;
    private final RecipeRepository recipeRepository;
    private final RawIngredientRepository rawIngredientRepository;
    private final GroceryListConsolidator groceryListConsolidator;

    public WeeklyMenuResponseDTO createWeeklyBoardForWeek(LocalDate targetDateInWeek) {
        Objects.requireNonNull(targetDateInWeek, "targetDateInWeek must not be null");

        LocalDate mondayOfWeek = targetDateInWeek.with(TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY));

        if (weeklyMenuRepository.findByWeekStartDate(mondayOfWeek).isPresent()) {
            throw new IllegalStateException("A weekly menu board already exists for week starting on: " + mondayOfWeek);
        }

        WeeklyMenu newWeeklyBoard = weeklyMenuRepository.save(new WeeklyMenu(mondayOfWeek));
        return mapToResponseDTO(newWeeklyBoard);
    }

    /**
     * Idempotent counterpart of {@link #createWeeklyBoardForWeek}: scheduling must never fail because the
     * planner opened the same week first.
     */
    public WeeklyMenuResponseDTO ensureWeeklyBoardForWeek(LocalDate targetDateInWeek) {
        Objects.requireNonNull(targetDateInWeek, "targetDateInWeek must not be null");
        LocalDate mondayOfWeek = targetDateInWeek.with(TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY));

        return weeklyMenuRepository.findByWeekStartDate(mondayOfWeek)
                .map(this::mapToResponseDTO)
                .orElseGet(() -> mapToResponseDTO(weeklyMenuRepository.save(new WeeklyMenu(mondayOfWeek))));
    }

    /**
     * Closes every board whose week started before the given Monday. Uses the entity directly: the public
     * {@link #closeWeeklyBoard(Long)} is role-protected and a scheduled job has no SecurityContext.
     */
    public int closeBoardsEndedBefore(LocalDate mondayExclusive) {
        Objects.requireNonNull(mondayExclusive, "mondayExclusive must not be null");

        List<WeeklyMenu> openBoards = weeklyMenuRepository.findOpenBoardsStartingBefore(mondayExclusive);
        openBoards.forEach(WeeklyMenu::close);
        weeklyMenuRepository.saveAll(openBoards);
        return openBoards.size();
    }

    /**
     * Deletes closed boards older than the cutoff, entity by entity so the session cascade removes their slots.
     */
    public int purgeClosedBoardsOlderThan(LocalDate cutoff) {
        Objects.requireNonNull(cutoff, "cutoff must not be null");

        List<WeeklyMenu> closedBoards = weeklyMenuRepository.findClosedBoardsStartingBefore(cutoff);
        if (closedBoards.isEmpty()) {
            return 0;
        }
        weeklyMenuRepository.deleteAll(closedBoards);
        return closedBoards.size();
    }

    @Transactional(readOnly = true)
    public Optional<WeeklyMenuResponseDTO> findWeeklyBoardByDate(LocalDate targetDateInWeek) {
        Objects.requireNonNull(targetDateInWeek, "targetDateInWeek must not be null");
        LocalDate mondayOfWeek = targetDateInWeek.with(TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY));
        return weeklyMenuRepository.findByWeekStartDate(mondayOfWeek)
                .map(this::mapToResponseDTO);
    }

    @Transactional(readOnly = true)
    public WeeklyMenuResponseDTO getWeeklyBoardById(Long weeklyMenuId) {
        Objects.requireNonNull(weeklyMenuId, "weeklyMenuId must not be null");
        WeeklyMenu weeklyMenu = weeklyMenuRepository.findMenuWithCalendarSlots(weeklyMenuId)
                .orElseThrow(() -> new IllegalArgumentException("Weekly menu board not found with id: " + weeklyMenuId));
        return mapToResponseDTO(weeklyMenu);
    }

    @PreAuthorize("hasAnyRole('PLANNER','ADMIN')")
    public WeeklyMenuResponseDTO assignMealToSlot(
            Long weeklyMenuId,
            DayOfWeek dayOfWeek,
            MealTime mealTime,
            Long recipeId,
            int servings) {
        Objects.requireNonNull(weeklyMenuId, "weeklyMenuId must not be null");
        Objects.requireNonNull(dayOfWeek, "dayOfWeek must not be null");
        Objects.requireNonNull(mealTime, "mealTime must not be null");
        Objects.requireNonNull(recipeId, "recipeId must not be null");

        WeeklyMenu weeklyMenu = weeklyMenuRepository.findMenuWithCalendarSlots(weeklyMenuId)
                .orElseThrow(() -> new IllegalArgumentException("Weekly menu board not found with id: " + weeklyMenuId));

        if (weeklyMenu.isClosed()) {
            throw new IllegalStateException("Cannot modify a closed weekly menu board");
        }

        Recipe recipe = recipeRepository.findById(recipeId)
                .orElseThrow(() -> new IllegalArgumentException("Recipe not found with id: " + recipeId));

        weeklyMenu.assignOrUpdateSlot(recipe, dayOfWeek, mealTime, servings);

        WeeklyMenu savedMenu = weeklyMenuRepository.save(weeklyMenu);
        return mapToResponseDTO(savedMenu);
    }

    @PreAuthorize("hasAnyRole('PLANNER','ADMIN')")
    public void clearMealSlot(Long weeklyMenuId, DayOfWeek dayOfWeek, MealTime mealTime) {
        Objects.requireNonNull(weeklyMenuId, "weeklyMenuId must not be null");
        Objects.requireNonNull(dayOfWeek, "dayOfWeek must not be null");
        Objects.requireNonNull(mealTime, "mealTime must not be null");

        WeeklyMenu weeklyMenu = weeklyMenuRepository.findMenuWithCalendarSlots(weeklyMenuId)
                .orElseThrow(() -> new IllegalArgumentException("Weekly menu board not found with id: " + weeklyMenuId));

        if (weeklyMenu.isClosed()) {
            throw new IllegalStateException("Cannot modify a closed weekly menu board");
        }

        weeklyMenu.removeSlotMatching(dayOfWeek, mealTime);

        weeklyMenuRepository.save(weeklyMenu);
    }

    @PreAuthorize("hasAnyRole('PLANNER','ADMIN')")
    public void closeWeeklyBoard(Long weeklyMenuId) {
        Objects.requireNonNull(weeklyMenuId, "weeklyMenuId must not be null");

        WeeklyMenu weeklyMenu = weeklyMenuRepository.findById(weeklyMenuId)
                .orElseThrow(() -> new IllegalArgumentException("Weekly menu board not found with id: " + weeklyMenuId));

        weeklyMenu.close();
        weeklyMenuRepository.save(weeklyMenu);
    }

    @Transactional(readOnly = true)
    public Page<WeeklyMenuResponseDTO> listActiveWeeklyBoards(Pageable pageable) {
        Objects.requireNonNull(pageable, "pageable must not be null");
        return weeklyMenuRepository.findByIsClosedFalse(pageable)
                .map(this::mapToResponseDTO);
    }
    @Transactional(readOnly = true)
    public List<ConsolidatedGroceryItemDTO> generateWeeklyGroceryList(Long weeklyMenuId) {
        Objects.requireNonNull(weeklyMenuId, "weeklyMenuId must not be null");
        WeeklyMenu menu = weeklyMenuRepository.findMenuWithCalendarSlots(weeklyMenuId)
                .orElseThrow(() -> new IllegalArgumentException("Weekly menu not found: " + weeklyMenuId));

        // Initialize recipe ingredient associations within transaction to prevent LazyInitializationException
        menu.getSlots().forEach(slot -> {
            if (slot.getRecipe() != null) {
                recipeRepository.findRecipeWithIngredients(slot.getRecipe().getId()).ifPresent(slot::reassignRecipe);
            }
        });

        List<RawIngredient> pantryBatches = rawIngredientRepository.findAllWithTheoretical();
        return groceryListConsolidator.consolidate(menu, pantryBatches);
    }

    private WeeklyMenuResponseDTO mapToResponseDTO(WeeklyMenu menu) {
        List<MealSlotResponseDTO> slotDTOs = menu.getSlots().stream()
                .map(slot -> new MealSlotResponseDTO(
                        slot.getId(),
                        slot.getRecipe().getId(),
                        slot.getRecipe().getTitle(),
                        slot.getDayOfWeek(),
                        slot.getMealTime(),
                        slot.getServings(),
                        slot.getActualNutrition()
                ))
                .toList();

        return new WeeklyMenuResponseDTO(
                menu.getId(),
                menu.getWeekStartDate(),
                menu.getTotalWeekNutritionNominal(),
                menu.getTotalWeekNutritionActual(),
                menu.isClosed(),
                slotDTOs
        );
    }
}
