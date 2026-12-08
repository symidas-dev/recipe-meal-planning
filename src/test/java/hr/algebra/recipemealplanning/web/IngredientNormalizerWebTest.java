package hr.algebra.recipemealplanning.web;

import hr.algebra.recipemealplanning.config.I18nConfiguration;
import hr.algebra.recipemealplanning.repository.TheoreticalIngredientRepository;
import hr.algebra.recipemealplanning.service.RecipeService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RecipeWebController.class)
@Import({SecurityConfiguration.class, I18nConfiguration.class})
@TestPropertySource(properties = "app.ai.enabled=true")
@WithMockUser(username = "planner", roles = "PLANNER")
@DisplayName("GET /recipes/new - recipe form API wiring")
class IngredientNormalizerWebTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RecipeService recipeService;

    @MockitoBean
    private TheoreticalIngredientRepository theoreticalIngredientRepository;

    @Test
    @DisplayName("Recipe creation form renders normalizer controls wired directly to REST API endpoints")
    void creationFormRendersNormalizerControls() throws Exception {
        when(theoreticalIngredientRepository.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/recipes/new"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("id=\"ai-ingredients-input\"")))
                .andExpect(content().string(containsString("id=\"ai-extract-btn\"")))
                .andExpect(content().string(containsString("/api/v1/ingredients/normalize")))
                .andExpect(content().string(containsString("/api/v1/ingredients")))
                .andExpect(content().string(not(containsString("/recipes/ai/ingredients"))))
                .andExpect(content().string(not(containsString("/recipes/ingredients/quick"))));
    }
}
