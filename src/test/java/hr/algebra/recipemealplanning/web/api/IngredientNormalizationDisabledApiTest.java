package hr.algebra.recipemealplanning.web.api;

import hr.algebra.recipemealplanning.ai.AiProperties;
import hr.algebra.recipemealplanning.config.I18nConfiguration;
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

import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(IngredientNormalizationApiController.class)
@Import({SecurityConfiguration.class, I18nConfiguration.class, ApiExceptionHandler.class})
@EnableConfigurationProperties(AiProperties.class)
@TestPropertySource(properties = "app.ai.enabled=false")
@WithMockUser(username = "planner", roles = "PLANNER")
@DisplayName("POST /api/v1/ingredients/normalize - AI disabled")
class IngredientNormalizationDisabledApiTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IngredientNormalizationService ingredientNormalizationService;

    @Test
    @DisplayName("Returns 503 ProblemDetail without calling the normalizer when AI is disabled")
    void returnsServiceUnavailableWhenDisabled() throws Exception {
        mockMvc.perform(post("/api/v1/ingredients/normalize")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"lines\":[\"2 vel. žlice maslinovog ulja\"]}"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("The AI assistant is disabled."));

        verifyNoInteractions(ingredientNormalizationService);
    }
}
