package hr.algebra.recipemealplanning.web.api;

import hr.algebra.recipemealplanning.config.I18nConfiguration;
import hr.algebra.recipemealplanning.domain.entity.TheoreticalIngredient;
import hr.algebra.recipemealplanning.domain.model.NutritionalInformation;
import hr.algebra.recipemealplanning.service.IngredientCatalogService;
import hr.algebra.recipemealplanning.web.SecurityConfiguration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(IngredientApiController.class)
@Import({SecurityConfiguration.class, I18nConfiguration.class, ApiExceptionHandler.class})
@WithMockUser(username = "planner", roles = "PLANNER")
@DisplayName("POST /api/v1/ingredients - REST API")
class IngredientApiTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IngredientCatalogService ingredientCatalogService;

    @Test
    @DisplayName("PLANNER can quick-create a missing ingredient")
    void plannerQuickCreatesIngredient() throws Exception {
        TheoreticalIngredient created = new TheoreticalIngredient(
                "Alcachofa", "Custom", new BigDecimal("1.00"),
                new NutritionalInformation(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO));
        ReflectionTestUtils.setField(created, "id", 99L);
        when(ingredientCatalogService.quickCreate("Alcachofa")).thenReturn(created);

        mockMvc.perform(post("/api/v1/ingredients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Alcachofa\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(99))
                .andExpect(jsonPath("$.name").value("Alcachofa"));
    }

    @Test
    @DisplayName("Blank name returns 400 ProblemDetail")
    void blankNameReturnsBadRequest() throws Exception {
        when(ingredientCatalogService.quickCreate("  "))
                .thenThrow(new IllegalArgumentException("Ingredient name must be between 2 and 150 characters."));

        mockMvc.perform(post("/api/v1/ingredients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"  \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Ingredient name must be between 2 and 150 characters."));
    }

    @Test
    @WithMockUser(username = "viewer", roles = "VIEWER")
    @DisplayName("VIEWER receives 403 ProblemDetail")
    void viewerIsForbidden() throws Exception {
        mockMvc.perform(post("/api/v1/ingredients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Alcachofa\"}"))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }
}
