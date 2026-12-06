package hr.algebra.recipemealplanning.web;

import hr.algebra.recipemealplanning.domain.enums.DayOfWeek;
import hr.algebra.recipemealplanning.domain.enums.MealTime;
import hr.algebra.recipemealplanning.domain.model.NutritionalInformation;
import hr.algebra.recipemealplanning.dto.MealSlotResponseDTO;
import hr.algebra.recipemealplanning.dto.WeeklyMenuResponseDTO;
import hr.algebra.recipemealplanning.service.DailyNutritionCalculator;
import hr.algebra.recipemealplanning.service.RecipeService;
import hr.algebra.recipemealplanning.service.WeeklyMenuService;
import hr.algebra.recipemealplanning.config.I18nConfiguration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(WeeklyMenuWebController.class)
@Import({SecurityConfiguration.class, DailyNutritionCalculator.class, I18nConfiguration.class})
@WithMockUser(username = "planner", roles = "PLANNER")
class WeeklyMenuWebControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WeeklyMenuService weeklyMenuService;

    @MockitoBean
    private RecipeService recipeService;

    private WeeklyMenuResponseDTO sampleWeeklyMenuResponse() {
        return new WeeklyMenuResponseDTO(
                1L,
                LocalDate.of(2026, 11, 2),
                new NutritionalInformation(
                        new BigDecimal("2100.00"),
                        new BigDecimal("95.00"),
                        new BigDecimal("230.00"),
                        new BigDecimal("70.00")
                ),
                new NutritionalInformation(
                        new BigDecimal("2100.00"),
                        new BigDecimal("95.00"),
                        new BigDecimal("230.00"),
                        new BigDecimal("70.00")
                ),
                false,
                List.of(
                        new MealSlotResponseDTO(
                                100L,
                                1L,
                                "Tortilla de patatas tradicional",
                                DayOfWeek.MONDAY,
                                MealTime.LUNCH,
                                2,
                                new NutritionalInformation(
                                        new BigDecimal("850.00"),
                                        new BigDecimal("28.00"),
                                        new BigDecimal("60.00"),
                                        new BigDecimal("55.00")
                                )
                        ),
                        new MealSlotResponseDTO(
                                101L,
                                2L,
                                "Sopa de verduras",
                                DayOfWeek.MONDAY,
                                MealTime.DINNER,
                                1,
                                new NutritionalInformation(
                                        new BigDecimal("300.00"),
                                        new BigDecimal("12.00"),
                                        new BigDecimal("20.00"),
                                        new BigDecimal("10.00")
                                )
                        )
                )
        );
    }

    @Nested
    @DisplayName("GET /menu - Pizarra Semanal de la Nevera")
    class ViewBoardTests {

        @Test
        @DisplayName("GET /menu carga la pizarra semanal en curso o la crea si no existe")
        void shouldLoadOrInitializeCurrentWeekBoard() throws Exception {
            WeeklyMenuResponseDTO menu = sampleWeeklyMenuResponse();
            when(weeklyMenuService.findWeeklyBoardByDate(any(LocalDate.class)))
                    .thenReturn(Optional.of(menu));
            when(recipeService.listActiveCookbook(any(Pageable.class)))
                    .thenReturn(new PageImpl<>(List.of()));
            when(weeklyMenuService.generateWeeklyGroceryList(menu.id()))
                    .thenReturn(List.of());

            mockMvc.perform(get("/menu"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("menu/board"))
                    .andExpect(model().attribute("menu", menu))
                    .andExpect(model().attributeExists("availableRecipes"))
                    .andExpect(model().attributeExists("groceryList"))
                    .andExpect(model().attributeExists("dailyTotals"))
                    .andExpect(content().string(containsString("Day total")))
                    .andExpect(content().string(containsString("1,150 kcal")))
                    .andExpect(content().string(containsString("Week totals")));
        }

        @Test
        @DisplayName("GET /menu muestra 0 kcal en días sin casillas")
        void shouldRenderZeroDayTotalsForEmptyDays() throws Exception {
            WeeklyMenuResponseDTO menu = sampleWeeklyMenuResponse();
            when(weeklyMenuService.findWeeklyBoardByDate(any(LocalDate.class)))
                    .thenReturn(Optional.of(menu));
            when(recipeService.listActiveCookbook(any(Pageable.class)))
                    .thenReturn(new PageImpl<>(List.of()));
            when(weeklyMenuService.generateWeeklyGroceryList(menu.id()))
                    .thenReturn(List.of());

            mockMvc.perform(get("/menu"))
                    .andExpect(status().isOk())
                    .andExpect(content().string(containsString("P 0 · C 0 · F 0")));
        }

        @Test
        @DisplayName("GET /menu con fecha ?date=2026-11-09 carga la semana específica")
        void shouldLoadSpecificWeekBoard() throws Exception {
            WeeklyMenuResponseDTO menu = sampleWeeklyMenuResponse();
            when(weeklyMenuService.findWeeklyBoardByDate(LocalDate.of(2026, 11, 9)))
                    .thenReturn(Optional.of(menu));
            when(recipeService.listActiveCookbook(any(Pageable.class)))
                    .thenReturn(new PageImpl<>(List.of()));
            when(weeklyMenuService.generateWeeklyGroceryList(menu.id()))
                    .thenReturn(List.of());

            mockMvc.perform(get("/menu").param("date", "2026-11-09"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("menu/board"))
                    .andExpect(model().attribute("menu", menu))
                    .andExpect(model().attributeExists("groceryList"));
        }
    }

    @Nested
    @DisplayName("POST /menu/{id}/slot - Asignación y Actualización de Casilla")
    class AssignSlotTests {

        @Test
        @DisplayName("POST /menu/{id}/slot asigna plato a casilla y redirige con Flash Message")
        void shouldAssignMealSlot() throws Exception {
            WeeklyMenuResponseDTO updatedMenu = sampleWeeklyMenuResponse();
            when(weeklyMenuService.assignMealToSlot(
                    eq(1L),
                    eq(DayOfWeek.MONDAY),
                    eq(MealTime.LUNCH),
                    eq(1L),
                    eq(2)
            )).thenReturn(updatedMenu);

            mockMvc.perform(post("/menu/1/slot").with(csrf())
                            .param("dayOfWeek", "MONDAY")
                            .param("mealTime", "LUNCH")
                            .param("recipeId", "1")
                            .param("servings", "2"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/menu?date=2026-11-02"))
                    .andExpect(flash().attributeExists("successMessage"));
        }
    }

    @Nested
    @DisplayName("POST /menu/{id}/slot (AJAX) - Fragmento del grid con totales por día")
    class AjaxSlotTests {

        @Test
        @DisplayName("El fragmento devuelto por AJAX incluye la fila Day total")
        void shouldReturnGridFragmentWithDayTotals() throws Exception {
            WeeklyMenuResponseDTO updatedMenu = sampleWeeklyMenuResponse();
            when(weeklyMenuService.assignMealToSlot(eq(1L), eq(DayOfWeek.TUESDAY), eq(MealTime.LUNCH), eq(1L), eq(2)))
                    .thenReturn(updatedMenu);
            when(recipeService.listActiveCookbook(any(Pageable.class)))
                    .thenReturn(new PageImpl<>(List.of()));
            when(weeklyMenuService.generateWeeklyGroceryList(1L))
                    .thenReturn(List.of());

            mockMvc.perform(post("/menu/1/slot").with(csrf())
                            .header("X-Requested-With", "XMLHttpRequest")
                            .param("dayOfWeek", "TUESDAY")
                            .param("mealTime", "LUNCH")
                            .param("recipeId", "1")
                            .param("servings", "2"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("menu/board"))
                    .andExpect(content().string(containsString("id=\"calendar-grid-fragment\"")))
                    .andExpect(content().string(containsString("Day total")));
        }
    }

    @Nested
    @DisplayName("POST /menu/{id}/slot/clear - Limpieza de Casilla")
    class ClearSlotTests {

        @Test
        @DisplayName("POST /menu/{id}/slot/clear elimina asignación y redirige con Flash Message")
        void shouldClearMealSlot() throws Exception {
            WeeklyMenuResponseDTO menu = sampleWeeklyMenuResponse();
            when(weeklyMenuService.getWeeklyBoardById(1L)).thenReturn(menu);
            doNothing().when(weeklyMenuService).clearMealSlot(1L, DayOfWeek.MONDAY, MealTime.LUNCH);

            mockMvc.perform(post("/menu/1/slot/clear").with(csrf())
                            .param("dayOfWeek", "MONDAY")
                            .param("mealTime", "LUNCH"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/menu?date=2026-11-02"))
                    .andExpect(flash().attributeExists("successMessage"));

            verify(weeklyMenuService).clearMealSlot(1L, DayOfWeek.MONDAY, MealTime.LUNCH);
        }
    }

    @Nested
    @DisplayName("POST /menu/{id}/close - Cierre de Semana")
    class CloseBoardTests {

        @Test
        @DisplayName("POST /menu/{id}/close cierra la semana e impide mutaciones futuras")
        void shouldCloseWeeklyBoard() throws Exception {
            WeeklyMenuResponseDTO menu = sampleWeeklyMenuResponse();
            when(weeklyMenuService.getWeeklyBoardById(1L)).thenReturn(menu);
            doNothing().when(weeklyMenuService).closeWeeklyBoard(1L);

            mockMvc.perform(post("/menu/1/close").with(csrf()))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/menu?date=2026-11-02"))
                    .andExpect(flash().attributeExists("successMessage"));

            verify(weeklyMenuService).closeWeeklyBoard(1L);
        }
    }

    @Nested
    @WithMockUser(username = "viewer", roles = "VIEWER")
    @DisplayName("GET /menu - Vista de lectura para VIEWER")
    class ViewerReadTests {

        @Test
        @DisplayName("VIEWER recibe la vista de lectura sin herramientas de planificación")
        void shouldRenderReadingViewForViewer() throws Exception {
            WeeklyMenuResponseDTO menu = sampleWeeklyMenuResponse();
            when(weeklyMenuService.findWeeklyBoardByDate(any(LocalDate.class))).thenReturn(Optional.of(menu));

            mockMvc.perform(get("/menu"))
                    .andExpect(status().isOk())
                    .andExpect(view().name("menu/weekly-read"))
                    .andExpect(model().attributeExists("slotsByDay"))
                    .andExpect(content().string(containsString("Tortilla de patatas tradicional")))
                    .andExpect(content().string(containsString("Lunch · 2 servings")))
                    .andExpect(content().string(containsString("1,150 kcal")))
                    .andExpect(content().string(containsString("Nothing planned.")))
                    .andExpect(content().string(not(containsString("Add Meal"))))
                    .andExpect(content().string(not(containsString("Shopping List"))))
                    .andExpect(content().string(not(containsString("calendar-grid-fragment"))));
        }
    }
}
