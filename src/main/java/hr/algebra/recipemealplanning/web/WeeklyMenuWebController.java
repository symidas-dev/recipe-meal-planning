package hr.algebra.recipemealplanning.web;

import hr.algebra.recipemealplanning.domain.enums.DayOfWeek;
import hr.algebra.recipemealplanning.domain.enums.MealTime;
import hr.algebra.recipemealplanning.dto.MealSlotResponseDTO;
import hr.algebra.recipemealplanning.dto.WeeklyMenuResponseDTO;
import hr.algebra.recipemealplanning.service.DailyNutritionCalculator;
import hr.algebra.recipemealplanning.service.RecipeService;
import hr.algebra.recipemealplanning.service.WeeklyMenuService;
import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

@Controller
@RequestMapping("/menu")
public class WeeklyMenuWebController {

    private final WeeklyMenuService weeklyMenuService;
    private final RecipeService recipeService;
    private final DailyNutritionCalculator dailyNutritionCalculator;

    public WeeklyMenuWebController(
            WeeklyMenuService weeklyMenuService,
            RecipeService recipeService,
            DailyNutritionCalculator dailyNutritionCalculator) {
        this.weeklyMenuService = Objects.requireNonNull(weeklyMenuService, "weeklyMenuService must not be null");
        this.recipeService = Objects.requireNonNull(recipeService, "recipeService must not be null");
        this.dailyNutritionCalculator = Objects.requireNonNull(dailyNutritionCalculator, "dailyNutritionCalculator must not be null");
    }

    @ModelAttribute("activeNav")
    public String activeNav() {
        return "menu";
    }

    @GetMapping
    public String showFridgeBoard(
            @RequestParam(name = "date", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            Model model,
            Authentication authentication) {

        LocalDate targetDate = (date != null) ? date : LocalDate.now();
        WeeklyMenuResponseDTO menu = weeklyMenuService.findWeeklyBoardByDate(targetDate)
                .orElseGet(() -> weeklyMenuService.createWeeklyBoardForWeek(targetDate));

        boolean planner = canPlan(authentication);

        model.addAttribute("menu", menu);
        model.addAttribute("targetDate", targetDate);
        model.addAttribute("daysOfWeek", DayOfWeek.values());
        model.addAttribute("mealTimes", MealTime.values());
        model.addAttribute("dailyTotals", dailyNutritionCalculator.totalsFor(menu.slots()));

        if (planner) {
            model.addAttribute("availableRecipes", recipeService
                    .listActiveCookbook(PageRequest.of(0, 100))
                    .getContent());
            model.addAttribute("groceryList", weeklyMenuService.generateWeeklyGroceryList(menu.id()));
            return "menu/board";
        }

        model.addAttribute("slotsByDay", slotsByDay(menu.slots()));
        model.addAttribute("todayDay", todayDayOf(menu.weekStartDate()));
        return "menu/weekly-read";
    }

    @PreAuthorize("hasAnyRole('PLANNER','ADMIN')")
    @PostMapping("/create")
    public String createBoardForDate(
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            RedirectAttributes redirectAttributes) {

        WeeklyMenuResponseDTO created = weeklyMenuService.createWeeklyBoardForWeek(date);
        redirectAttributes.addFlashAttribute("successMessage", "Weekly board created for week of " + created.weekStartDate());
        return "redirect:/menu?date=" + created.weekStartDate();
    }

    @PreAuthorize("hasAnyRole('PLANNER','ADMIN')")
    @PostMapping("/{id}/slot")
    public String assignSlot(
            @PathVariable("id") Long id,
            @RequestParam("dayOfWeek") DayOfWeek dayOfWeek,
            @RequestParam("mealTime") MealTime mealTime,
            @RequestParam("recipeId") Long recipeId,
            @RequestParam(name = "servings", defaultValue = "2") int servings,
            @RequestHeader(value = "X-Requested-With", required = false) String requestedWith,
            Model model,
            RedirectAttributes redirectAttributes) {

        WeeklyMenuResponseDTO updated = weeklyMenuService.assignMealToSlot(id, dayOfWeek, mealTime, recipeId, servings);

        if ("XMLHttpRequest".equalsIgnoreCase(requestedWith)) {
            populateBoardModel(model, updated);
            return "menu/board";
        }

        redirectAttributes.addFlashAttribute("successMessage", "Meal assigned to " + dayOfWeek + " " + mealTime);
        return "redirect:/menu?date=" + updated.weekStartDate();
    }

    @PreAuthorize("hasAnyRole('PLANNER','ADMIN')")
    @PostMapping("/{id}/slot/clear")
    public String clearSlot(
            @PathVariable("id") Long id,
            @RequestParam("dayOfWeek") DayOfWeek dayOfWeek,
            @RequestParam("mealTime") MealTime mealTime,
            @RequestHeader(value = "X-Requested-With", required = false) String requestedWith,
            Model model,
            RedirectAttributes redirectAttributes) {

        weeklyMenuService.clearMealSlot(id, dayOfWeek, mealTime);
        WeeklyMenuResponseDTO updated = weeklyMenuService.getWeeklyBoardById(id);

        if ("XMLHttpRequest".equalsIgnoreCase(requestedWith)) {
            populateBoardModel(model, updated);
            return "menu/board";
        }

        redirectAttributes.addFlashAttribute("successMessage", "Meal cleared from " + dayOfWeek + " " + mealTime);
        return "redirect:/menu?date=" + updated.weekStartDate();
    }

    private void populateBoardModel(Model model, WeeklyMenuResponseDTO menu) {
        model.addAttribute("menu", menu);
        model.addAttribute("targetDate", menu.weekStartDate());
        model.addAttribute("availableRecipes", recipeService.listActiveCookbook(PageRequest.of(0, 100)).getContent());
        model.addAttribute("groceryList", weeklyMenuService.generateWeeklyGroceryList(menu.id()));
        model.addAttribute("daysOfWeek", DayOfWeek.values());
        model.addAttribute("mealTimes", MealTime.values());
        model.addAttribute("dailyTotals", dailyNutritionCalculator.totalsFor(menu.slots()));
    }

    @PreAuthorize("hasAnyRole('PLANNER','ADMIN')")
    @PostMapping("/{id}/close")
    public String closeBoard(
            @PathVariable("id") Long id,
            RedirectAttributes redirectAttributes) {

        WeeklyMenuResponseDTO menu = weeklyMenuService.getWeeklyBoardById(id);
        weeklyMenuService.closeWeeklyBoard(id);
        redirectAttributes.addFlashAttribute("successMessage", "Weekly board closed successfully.");
        return "redirect:/menu?date=" + menu.weekStartDate();
    }

    private static boolean canPlan(Authentication authentication) {
        return authentication != null && authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(authority -> "ROLE_PLANNER".equals(authority) || "ROLE_ADMIN".equals(authority));
    }

    private static Map<DayOfWeek, List<MealSlotResponseDTO>> slotsByDay(List<MealSlotResponseDTO> slots) {
        Map<DayOfWeek, List<MealSlotResponseDTO>> byDay = new EnumMap<>(DayOfWeek.class);
        for (DayOfWeek day : DayOfWeek.values()) {
            byDay.put(day, new ArrayList<>());
        }
        for (MealSlotResponseDTO slot : slots) {
            if (slot != null && slot.dayOfWeek() != null) {
                byDay.get(slot.dayOfWeek()).add(slot);
            }
        }
        byDay.values().forEach(daySlots -> daySlots.sort(Comparator.comparing(MealSlotResponseDTO::mealTime)));
        return Map.copyOf(byDay);
    }

    private static DayOfWeek todayDayOf(LocalDate weekStartDate) {
        LocalDate today = LocalDate.now();
        if (today.isBefore(weekStartDate) || !today.isBefore(weekStartDate.plusDays(7))) {
            return null;
        }
        return DayOfWeek.valueOf(today.getDayOfWeek().name());
    }
}
