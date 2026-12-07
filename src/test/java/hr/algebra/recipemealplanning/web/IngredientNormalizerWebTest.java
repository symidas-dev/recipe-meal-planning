package hr.algebra.recipemealplanning.web;

import hr.algebra.recipemealplanning.ai.AiProperties;
import hr.algebra.recipemealplanning.config.I18nConfiguration;
import hr.algebra.recipemealplanning.domain.entity.TheoreticalIngredient;
import hr.algebra.recipemealplanning.domain.enums.MeasurementUnit;
import hr.algebra.recipemealplanning.domain.model.NutritionalInformation;
import hr.algebra.recipemealplanning.dto.NormalizedIngredient;
import hr.algebra.recipemealplanning.repository.TheoreticalIngredientRepository;
import hr.algebra.recipemealplanning.service.IngredientCatalogService;
import hr.algebra.recipemealplanning.service.IngredientNormalizationService;
import hr.algebra.recipemealplanning.service.RecipeService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RecipeWebController.class)
@Import({SecurityConfiguration.class, I18nConfiguration.class})
@EnableConfigurationProperties(AiProperties.class)
@TestPropertySource(properties = "app.ai.enabled=true")
@WithMockUser(username = "planner", roles = "PLANNER")
@DisplayName("POST /recipes/ai/ingredients - web ingredient normalizer")
class IngredientNormalizerWebTest {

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

    @Test
    @DisplayName("PLANNER normalizes pasted ingredient lines via web endpoint")
    void plannerNormalizesIngredients() throws Exception {
        String raw = "2 vel. žlice maslinovog ulja\n100 g unknown spice";
        when(ingredientNormalizationService.normalizeRawText(raw)).thenReturn(List.of(
                new NormalizedIngredient("2 vel. žlice maslinovog ulja", new BigDecimal("2"),
                        MeasurementUnit.TABLESPOON, 1L, "Extra Virgin Olive Oil", true),
                new NormalizedIngredient("100 g unknown spice", null, null, null, null, false)));

        mockMvc.perform(post("/recipes/ai/ingredients").with(csrf())
                        .param("rawText", raw))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ingredients.length()").value(2))
                .andExpect(jsonPath("$.ingredients[0].matched").value(true))
                .andExpect(jsonPath("$.ingredients[0].ingredientId").value(1))
                .andExpect(jsonPath("$.ingredients[0].unit").value("TABLESPOON"))
                .andExpect(jsonPath("$.ingredients[1].matched").value(false));
    }

    @Test
    @DisplayName("Blank rawText returns 400 Bad Request")
    void blankRawTextReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/recipes/ai/ingredients").with(csrf())
                        .param("rawText", "   "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").isNotEmpty());

        verifyNoInteractions(ingredientNormalizationService);
    }

    @Test
    @DisplayName("Bridge exception returns 502 Bad Gateway")
    void bridgeFailureReturnsBadGateway() throws Exception {
        when(ingredientNormalizationService.normalizeRawText("2 eggs"))
                .thenThrow(new IllegalStateException("timeout"));

        mockMvc.perform(post("/recipes/ai/ingredients").with(csrf())
                        .param("rawText", "2 eggs"))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    @WithMockUser(username = "viewer", roles = "VIEWER")
    @DisplayName("VIEWER receives 403 Forbidden")
    void viewerIsForbidden() throws Exception {
        mockMvc.perform(post("/recipes/ai/ingredients").with(csrf())
                        .param("rawText", "2 eggs"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Recipe creation form renders paste textarea and extract button")
    void creationFormRendersNormalizerControls() throws Exception {
        when(theoreticalIngredientRepository.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/recipes/new"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("id=\"ai-ingredients-input\"")))
                .andExpect(content().string(containsString("id=\"ai-extract-btn\"")));
    }

    @Test
    @DisplayName("PLANNER can quick-create a missing ingredient from the recipe form")
    void plannerQuickCreatesIngredient() throws Exception {
        TheoreticalIngredient created = new TheoreticalIngredient(
                "Alcachofa", "Custom", new BigDecimal("1.00"),
                new NutritionalInformation(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO));
        ReflectionTestUtils.setField(created, "id", 99L);
        when(ingredientCatalogService.quickCreate("Alcachofa")).thenReturn(created);

        mockMvc.perform(post("/recipes/ingredients/quick").with(csrf())
                        .param("name", "Alcachofa"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(99))
                .andExpect(jsonPath("$.name").value("Alcachofa"));
    }

    @Test
    @DisplayName("Quick-create rejects blank name with 400")
    void quickCreateRejectsBlank() throws Exception {
        mockMvc.perform(post("/recipes/ingredients/quick").with(csrf())
                        .param("name", "  "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    @WithMockUser(username = "viewer", roles = "VIEWER")
    @DisplayName("VIEWER cannot quick-create an ingredient")
    void viewerCannotQuickCreate() throws Exception {
        mockMvc.perform(post("/recipes/ingredients/quick").with(csrf())
                        .param("name", "Alcachofa"))
                .andExpect(status().isForbidden());
    }
}
