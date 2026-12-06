package hr.algebra.recipemealplanning.web;

import hr.algebra.recipemealplanning.ai.AiProperties;
import hr.algebra.recipemealplanning.ai.RecipeMethodPort;
import hr.algebra.recipemealplanning.repository.TheoreticalIngredientRepository;
import hr.algebra.recipemealplanning.service.RecipeService;
import hr.algebra.recipemealplanning.config.I18nConfiguration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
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
@TestPropertySource(properties = "app.ai.enabled=false")
@WithMockUser(username = "planner", roles = "PLANNER")
@DisplayName("Asistente IA desactivado")
class RecipeAiDisabledWebTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RecipeService recipeService;

    @MockitoBean
    private TheoreticalIngredientRepository theoreticalIngredientRepository;

    @MockitoBean
    private MarkdownRenderer markdownRenderer;

    @MockitoBean
    private RecipeMethodPort recipeMethodPort;

    @Test
    @DisplayName("POST /recipes/ai/method responde 503 sin llamar al puente")
    void endpointReturnsServiceUnavailable() throws Exception {
        mockMvc.perform(post("/recipes/ai/method").with(csrf())
                        .param("title", "Tortilla de patatas tradicional")
                        .param("items[0].theoreticalIngredientId", "1")
                        .param("items[0].displayAmount", "500.00"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message").value("The AI assistant is disabled."));

        verifyNoInteractions(recipeMethodPort);
    }

    @Test
    @DisplayName("El formulario de creación no renderiza la tarjeta del asistente")
    void creationFormHasNoAssistantCard() throws Exception {
        when(theoreticalIngredientRepository.findAll()).thenReturn(List.of());
        when(recipeService.listActiveCookbook(any(Pageable.class))).thenReturn(new PageImpl<>(List.of()));

        mockMvc.perform(get("/recipes/new"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString("id=\"ai-suggest-btn\""))));
    }
}
