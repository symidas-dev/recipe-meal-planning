package hr.algebra.recipemealplanning.web;

import hr.algebra.recipemealplanning.ai.AiProperties;
import hr.algebra.recipemealplanning.domain.enums.MeasurementUnit;
import hr.algebra.recipemealplanning.domain.model.NutritionalInformation;
import hr.algebra.recipemealplanning.dto.RecipeCreateCommand;
import hr.algebra.recipemealplanning.dto.RecipeIngredientResponseDTO;
import hr.algebra.recipemealplanning.dto.RecipeResponseDTO;
import hr.algebra.recipemealplanning.dto.ScaledRecipeDTO;
import hr.algebra.recipemealplanning.repository.TheoreticalIngredientRepository;
import hr.algebra.recipemealplanning.service.IngredientCatalogService;
import hr.algebra.recipemealplanning.service.IngredientNormalizationService;
import hr.algebra.recipemealplanning.service.RecipeService;
import hr.algebra.recipemealplanning.config.I18nConfiguration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.security.test.context.support.WithMockUser;
import org.mockito.ArgumentCaptor;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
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

@WebMvcTest(RecipeWebController.class)
@Import({SecurityConfiguration.class, I18nConfiguration.class})
@EnableConfigurationProperties(AiProperties.class)
@WithMockUser(username = "planner", roles = "PLANNER")
class RecipeWebControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @MockitoBean
        private RecipeService recipeService;

        @MockitoBean
        private TheoreticalIngredientRepository theoreticalIngredientRepository;

        @MockitoBean
        private IngredientCatalogService ingredientCatalogService;

        @MockitoBean
        private IngredientNormalizationService ingredientNormalizationService;

        private RecipeResponseDTO sampleRecipeResponse() {
                return new RecipeResponseDTO(
                                1L,
                                "Tortilla de patatas tradicional",
                                "Cortar patatas y cebolla, pochar a fuego lento y cuajar con huevo.",
                                4,
                                20,
                                15,
                                new NutritionalInformation(
                                                new BigDecimal("850.00"),
                                                new BigDecimal("28.00"),
                                                new BigDecimal("60.00"),
                                                new BigDecimal("55.00")),
                                false,
                                null,
                                List.of(
                                                new RecipeIngredientResponseDTO(
                                                                10L,
                                                                "Patata agria",
                                                                new BigDecimal("500.00"),
                                                                MeasurementUnit.GRAM,
                                                                new BigDecimal("500.00"),
                                                                1L)));
        }

        @Nested
        @DisplayName("GET / y GET /recipes - Catálogo de Recetas")
        class CatalogTests {

                @Test
                @DisplayName("GET / redirige a /menu")
                void shouldRedirectRootToWeeklyMenu() throws Exception {
                        mockMvc.perform(get("/"))
                                        .andExpect(status().is3xxRedirection())
                                        .andExpect(redirectedUrl("/menu"));
                }

                @Test
                @DisplayName("GET /recipes lista recetas activas paginadas")
                void shouldListRecipes() throws Exception {
                        RecipeResponseDTO recipe = sampleRecipeResponse();
                        when(recipeService.listActiveCookbook(any(Pageable.class)))
                                        .thenReturn(new PageImpl<>(List.of(recipe)));

                        mockMvc.perform(get("/recipes"))
                                        .andExpect(status().isOk())
                                        .andExpect(view().name("recipes/list"))
                                        .andExpect(model().attributeExists("recipesPage"))
                                        .andExpect(model().attributeExists("recipes"))
                                        .andExpect(model().attribute("activeNav", "recipes"));
                }

                @Test
                @DisplayName("GET /recipes muestra estado vacío cuando no hay recetas")
                void shouldHandleEmptyCookbook() throws Exception {
                        when(recipeService.listActiveCookbook(any(Pageable.class)))
                                        .thenReturn(new PageImpl<>(List.of()));

                        mockMvc.perform(get("/recipes"))
                                        .andExpect(status().isOk())
                                        .andExpect(view().name("recipes/list"))
                                        .andExpect(model().attribute("recipes", List.of()));
                }
        }

        @Nested
        @DisplayName("GET /recipes/{id} - Ficha Técnica y Escalado")
        class TechnicalSheetTests {

                @Test
                @DisplayName("GET /recipes/{id} muestra ficha técnica base")
                void shouldShowTechnicalSheet() throws Exception {
                        RecipeResponseDTO recipe = sampleRecipeResponse();
                        when(recipeService.getRecipeTechnicalSheet(1L)).thenReturn(recipe);

                        mockMvc.perform(get("/recipes/1"))
                                        .andExpect(status().isOk())
                                        .andExpect(view().name("recipes/detail"))
                                        .andExpect(model().attribute("recipe", recipe))
                                        .andExpect(model().attribute("servings", 4));
                }

                @Test
                @DisplayName("GET /recipes/{id}?servings=8 escala dinámicamente en servidor")
                void shouldShowScaledRecipe() throws Exception {
                        RecipeResponseDTO recipe = sampleRecipeResponse();
                        ScaledRecipeDTO scaled = new ScaledRecipeDTO(
                                        1L,
                                        "Tortilla de patatas tradicional",
                                        4,
                                        8,
                                        new BigDecimal("2.0000"),
                                        20,
                                        15,
                                        new NutritionalInformation(
                                                        new BigDecimal("1700.00"),
                                                        new BigDecimal("56.00"),
                                                        new BigDecimal("120.00"),
                                                        new BigDecimal("110.00")),
                                        List.of());

                        when(recipeService.getRecipeTechnicalSheet(1L)).thenReturn(recipe);
                        when(recipeService.scaleRecipeForHeadcount(1L, 8)).thenReturn(scaled);

                        mockMvc.perform(get("/recipes/1").param("servings", "8"))
                                        .andExpect(status().isOk())
                                        .andExpect(view().name("recipes/detail"))
                                        .andExpect(model().attribute("recipe", recipe))
                                        .andExpect(model().attribute("scaledRecipe", scaled))
                                        .andExpect(model().attribute("servings", 8));
                }

                @Test
                @DisplayName("GET /recipes/{id} expone backUrl resuelto desde el Referer")
                void shouldExposeBackUrlFromReferer() throws Exception {
                        when(recipeService.getRecipeTechnicalSheet(1L)).thenReturn(sampleRecipeResponse());

                        mockMvc.perform(get("/recipes/1").header(HttpHeaders.REFERER,
                                        "http://localhost/recipes?page=1"))
                                        .andExpect(status().isOk())
                                        .andExpect(model().attribute("backUrl", "/recipes?page=1"));
                }
        }

        @Nested
        @DisplayName("GET /recipes/new y POST /recipes - Formulario y Creación")
        class CreateRecipeTests {

                @Test
                @DisplayName("GET /recipes/new carga formulario vacío con catálogo de ingredientes")
                void shouldLoadNewRecipeForm() throws Exception {
                        when(theoreticalIngredientRepository.findAll()).thenReturn(List.of());
                        when(recipeService.listActiveCookbook(any(Pageable.class)))
                                        .thenReturn(new PageImpl<>(List.of()));

                        mockMvc.perform(get("/recipes/new"))
                                        .andExpect(status().isOk())
                                        .andExpect(view().name("recipes/form"))
                                        .andExpect(model().attributeExists("recipeForm"))
                                        .andExpect(model().attributeExists("availableIngredients"))
                                        .andExpect(model().attributeExists("ingredientOptions"))
                                        .andExpect(content().string(containsString("ingredient-search-input")))
                                        .andExpect(content().string(containsString("items[0].theoreticalIngredientId")))
                                        .andExpect(content().string(not(containsString("items[1].theoreticalIngredientId"))));
                }

                @Test
                @DisplayName("GET /recipes/new localiza los ingredientes según el idioma activo")
                void shouldLocalizeIngredientOptionsByLocale() throws Exception {
                        var oliveOil = org.mockito.Mockito.mock(hr.algebra.recipemealplanning.domain.entity.TheoreticalIngredient.class);
                        when(oliveOil.getId()).thenReturn(1L);
                        when(oliveOil.getDisplayName()).thenReturn("Extra Virgin Olive Oil");
                        var custom = org.mockito.Mockito.mock(hr.algebra.recipemealplanning.domain.entity.TheoreticalIngredient.class);
                        when(custom.getId()).thenReturn(999L);
                        when(custom.getDisplayName()).thenReturn("Custom Secret Spice");
                        when(theoreticalIngredientRepository.findAll()).thenReturn(List.of(oliveOil, custom));

                        mockMvc.perform(get("/recipes/new").locale(java.util.Locale.forLanguageTag("es")))
                                        .andExpect(status().isOk())
                                        .andExpect(content().string(containsString("Aceite de oliva virgen extra")))
                                        .andExpect(content().string(containsString("Custom Secret Spice")));

                        mockMvc.perform(get("/recipes/new").locale(java.util.Locale.forLanguageTag("hr")))
                                        .andExpect(status().isOk())
                                        .andExpect(model().attribute("ingredientNamesById",
                                                        org.hamcrest.Matchers.hasEntry(1L, "Ekstra djevičansko maslinovo ulje")))
                                        .andExpect(content().string(containsString("Custom Secret Spice")));
                }

                @Test
                @DisplayName("POST /recipes con datos válidos registra y redirige con Flash Message (POST-Redirect-GET)")
                void shouldCreateRecipeSuccessfully() throws Exception {
                        RecipeResponseDTO created = sampleRecipeResponse();
                        when(recipeService.registerNewRecipe(any(RecipeCreateCommand.class))).thenReturn(created);

                        mockMvc.perform(post("/recipes").with(csrf())
                                        .param("title", "Tortilla de patatas tradicional")
                                        .param("instructions", "Cortar patatas y pochar")
                                        .param("referenceServings", "4")
                                        .param("prepTimeMinutes", "20")
                                        .param("cookTimeMinutes", "15")
                                        .param("items[0].theoreticalIngredientId", "1")
                                        .param("items[0].displayAmount", "500.00")
                                        .param("items[0].displayUnit", "GRAM"))
                                        .andExpect(status().is3xxRedirection())
                                        .andExpect(redirectedUrl("/recipes/1"))
                                        .andExpect(flash().attributeExists("successMessage"));
                }

                @Test
                @DisplayName("POST /recipes con errores de Bean Validation re-renderiza formulario con 200 OK")
                void shouldRejectInvalidRecipeSubmission() throws Exception {
                        when(theoreticalIngredientRepository.findAll()).thenReturn(List.of());
                        when(recipeService.listActiveCookbook(any(Pageable.class)))
                                        .thenReturn(new PageImpl<>(List.of()));

                        mockMvc.perform(post("/recipes").with(csrf())
                                        .param("title", "") // blank error
                                        .param("referenceServings", "0"))
                                        .andExpect(status().isOk())
                                        .andExpect(view().name("recipes/form"))
                                        .andExpect(model().hasErrors());
                }

                @Test
                @DisplayName("POST /recipes ignora la última fila en blanco que envía el navegador")
                void shouldIgnoreTrailingBlankIngredientRow() throws Exception {
                        when(recipeService.registerNewRecipe(any(RecipeCreateCommand.class)))
                                        .thenReturn(sampleRecipeResponse());

                        mockMvc.perform(post("/recipes").with(csrf())
                                        .param("title", "Tortilla de patatas tradicional")
                                        .param("instructions", "Cortar patatas y pochar")
                                        .param("referenceServings", "4")
                                        .param("prepTimeMinutes", "20")
                                        .param("cookTimeMinutes", "15")
                                        .param("items[0].theoreticalIngredientId", "1")
                                        .param("items[0].displayAmount", "500.00")
                                        .param("items[0].displayUnit", "GRAM")
                                        .param("items[1].theoreticalIngredientId", "")
                                        .param("items[1].displayAmount", "")
                                        .param("items[1].displayUnit", "GRAM"))
                                        .andExpect(status().is3xxRedirection())
                                        .andExpect(redirectedUrl("/recipes/1"));

                        ArgumentCaptor<RecipeCreateCommand> command = ArgumentCaptor.forClass(RecipeCreateCommand.class);
                        verify(recipeService).registerNewRecipe(command.capture());
                        assertThat(command.getValue().items()).hasSize(1);
                }

                @Test
                @DisplayName("POST /recipes sin ningún ingrediente vuelve al formulario con el aviso visible")
                void shouldRejectRecipeWithoutIngredients() throws Exception {
                        when(theoreticalIngredientRepository.findAll()).thenReturn(List.of());
                        when(recipeService.listActiveCookbook(any(Pageable.class)))
                                        .thenReturn(new PageImpl<>(List.of()));

                        mockMvc.perform(post("/recipes").with(csrf())
                                        .param("title", "Tortilla de patatas tradicional")
                                        .param("instructions", "Cortar patatas y pochar")
                                        .param("referenceServings", "4")
                                        .param("prepTimeMinutes", "20")
                                        .param("cookTimeMinutes", "15")
                                        .param("items[0].theoreticalIngredientId", "")
                                        .param("items[0].displayAmount", "")
                                        .param("items[0].displayUnit", "GRAM"))
                                        .andExpect(status().isOk())
                                        .andExpect(view().name("recipes/form"))
                                        .andExpect(model().attributeHasFieldErrors("recipeForm"))
                                        .andExpect(content().string(containsString("At least one ingredient is required")));

                        verify(recipeService, never()).registerNewRecipe(any());
                }

                @Test
                @DisplayName("POST /recipes reporta una fila con cantidad pero sin ingrediente en vez de descartarla")
                void shouldReportAmountWithoutIngredient() throws Exception {
                        when(theoreticalIngredientRepository.findAll()).thenReturn(List.of());
                        when(recipeService.listActiveCookbook(any(Pageable.class)))
                                        .thenReturn(new PageImpl<>(List.of()));

                        mockMvc.perform(post("/recipes").with(csrf())
                                        .param("title", "Tortilla de patatas tradicional")
                                        .param("instructions", "Cortar patatas y pochar")
                                        .param("referenceServings", "4")
                                        .param("prepTimeMinutes", "20")
                                        .param("cookTimeMinutes", "15")
                                        .param("items[0].theoreticalIngredientId", "")
                                        .param("items[0].displayAmount", "100.00")
                                        .param("items[0].displayUnit", "GRAM"))
                                        .andExpect(status().isOk())
                                        .andExpect(view().name("recipes/form"))
                                        .andExpect(model().attributeHasFieldErrors("recipeForm",
                                                        "items[0].theoreticalIngredientId"));

                        verify(recipeService, never()).registerNewRecipe(any());
                }
        }

        @Nested
        @DisplayName("GET /recipes/{id}/edit y POST /recipes/{id} - Edición de Recetas")
        class EditRecipeTests {

                @Test
                @DisplayName("GET /recipes/{id}/edit carga formulario precargado para edición")
                void shouldLoadEditRecipeForm() throws Exception {
                        RecipeResponseDTO recipe = sampleRecipeResponse();
                        var ingredient = org.mockito.Mockito.mock(hr.algebra.recipemealplanning.domain.entity.TheoreticalIngredient.class);
                        when(ingredient.getId()).thenReturn(10L);
                        when(ingredient.getDisplayName()).thenReturn("Patata agria");
                        when(recipeService.getRecipeTechnicalSheet(1L)).thenReturn(recipe);
                        when(theoreticalIngredientRepository.findAll()).thenReturn(List.of(ingredient));
                        when(recipeService.listActiveCookbook(any(Pageable.class)))
                                        .thenReturn(new PageImpl<>(List.of()));

                        mockMvc.perform(get("/recipes/1/edit"))
                                        .andExpect(status().isOk())
                                        .andExpect(view().name("recipes/form"))
                                        .andExpect(model().attributeExists("recipeForm"))
                                        .andExpect(model().attribute("isEdit", true))
                                        .andExpect(model().attribute("recipeId", 1L))
                                        .andExpect(content().string(containsString("ingredient-search-input")))
                                        .andExpect(content().string(containsString("Patata agria")));
                }

                @Test
                @DisplayName("POST /recipes/{id} actualiza la receta y redirige a la ficha técnica")
                void shouldUpdateRecipeSuccessfully() throws Exception {
                        RecipeResponseDTO updated = sampleRecipeResponse();
                        when(recipeService.updateRecipe(eq(1L), any(RecipeCreateCommand.class))).thenReturn(updated);

                        mockMvc.perform(post("/recipes/1").with(csrf())
                                        .param("title", "Tortilla de patatas actualizada")
                                        .param("instructions", "Nuevas instrucciones")
                                        .param("referenceServings", "4")
                                        .param("prepTimeMinutes", "25")
                                        .param("cookTimeMinutes", "20")
                                        .param("items[0].theoreticalIngredientId", "1")
                                        .param("items[0].displayAmount", "600.00")
                                        .param("items[0].displayUnit", "GRAM"))
                                        .andExpect(status().is3xxRedirection())
                                        .andExpect(redirectedUrl("/recipes/1"))
                                        .andExpect(flash().attributeExists("successMessage"));

                        verify(recipeService).updateRecipe(eq(1L), any(RecipeCreateCommand.class));
                }
        }

        @Nested
        @DisplayName("POST /recipes/{id}/archive - Baja Lógica")
        class ArchiveRecipeTests {

                @Test
                @DisplayName("POST /recipes/{id}/archive archiva la receta y redirige a /recipes con flash message")
                void shouldArchiveRecipe() throws Exception {
                        doNothing().when(recipeService).archiveRecipeFromCookbook(1L);

                        mockMvc.perform(post("/recipes/1/archive").with(csrf()))
                                        .andExpect(status().is3xxRedirection())
                                        .andExpect(redirectedUrl("/recipes"))
                                        .andExpect(flash().attributeExists("successMessage"));

                        verify(recipeService).archiveRecipeFromCookbook(1L);
                }
        }

        @Nested
        @DisplayName("Autorización - Rol VIEWER es de solo lectura")
        class RoleEnforcementTests {

                @Test
                @WithMockUser(username = "viewer", roles = "VIEWER")
                @DisplayName("POST /recipes con rol VIEWER responde 403")
                void viewerCannotCreateRecipe() throws Exception {
                        mockMvc.perform(post("/recipes").with(csrf())
                                        .param("title", "Intento")
                                        .param("instructions", "Sin permiso")
                                        .param("referenceServings", "2"))
                                        .andExpect(status().isForbidden());
                }
        }
}
