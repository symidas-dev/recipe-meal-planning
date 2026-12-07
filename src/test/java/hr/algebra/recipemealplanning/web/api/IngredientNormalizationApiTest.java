package hr.algebra.recipemealplanning.web.api;

import hr.algebra.recipemealplanning.ai.AiProperties;
import hr.algebra.recipemealplanning.config.I18nConfiguration;
import hr.algebra.recipemealplanning.domain.enums.MeasurementUnit;
import hr.algebra.recipemealplanning.dto.NormalizedIngredient;
import hr.algebra.recipemealplanning.service.IngredientNormalizationService;
import hr.algebra.recipemealplanning.web.SecurityConfiguration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(IngredientNormalizationApiController.class)
@Import({SecurityConfiguration.class, I18nConfiguration.class, ApiExceptionHandler.class})
@EnableConfigurationProperties(AiProperties.class)
@TestPropertySource(properties = "app.ai.enabled=true")
@WithMockUser(username = "planner", roles = "PLANNER")
@DisplayName("POST /api/v1/ingredients/normalize - REST API")
class IngredientNormalizationApiTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IngredientNormalizationService ingredientNormalizationService;

    @Test
    @DisplayName("Returns 200 OK with normalized ingredients")
    void normalizesLines() throws Exception {
        when(ingredientNormalizationService.normalizeLines(List.of("2 vel. žlice maslinovog ulja")))
                .thenReturn(List.of(new NormalizedIngredient(
                        "2 vel. žlice maslinovog ulja",
                        new BigDecimal("2"),
                        MeasurementUnit.TABLESPOON,
                        1L,
                        "Extra Virgin Olive Oil",
                        true)));

        mockMvc.perform(post("/api/v1/ingredients/normalize").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"lines\":[\"2 vel. žlice maslinovog ulja\"]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ingredients[0].quantity").value(2))
                .andExpect(jsonPath("$.ingredients[0].unit").value("TABLESPOON"))
                .andExpect(jsonPath("$.ingredients[0].ingredientId").value(1))
                .andExpect(jsonPath("$.ingredients[0].matched").value(true));
    }

    @Test
    @DisplayName("Empty lines array returns 400 ProblemDetail")
    void emptyLinesReturns400() throws Exception {
        mockMvc.perform(post("/api/v1/ingredients/normalize").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"lines\":[]}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    @DisplayName("All-blank lines return 422 ProblemDetail")
    void allBlankLinesReturns422() throws Exception {
        mockMvc.perform(post("/api/v1/ingredients/normalize").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"lines\":[\"  \", \"\"]}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    @DisplayName("Provider failure returns 502 ProblemDetail")
    void bridgeFailureReturns502() throws Exception {
        when(ingredientNormalizationService.normalizeLines(List.of("2 eggs")))
                .thenThrow(new IllegalStateException("AI bridge down"));

        mockMvc.perform(post("/api/v1/ingredients/normalize").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"lines\":[\"2 eggs\"]}"))
                .andExpect(status().isBadGateway())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    @WithMockUser(username = "viewer", roles = "VIEWER")
    @DisplayName("VIEWER receives 403 Forbidden")
    void viewerForbidden() throws Exception {
        mockMvc.perform(post("/api/v1/ingredients/normalize").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"lines\":[\"2 eggs\"]}"))
                .andExpect(status().isForbidden());
    }
}
