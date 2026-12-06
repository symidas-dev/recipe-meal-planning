package hr.algebra.recipemealplanning.web;

import hr.algebra.recipemealplanning.ai.AiProperties;
import hr.algebra.recipemealplanning.ai.MethodSuggestion;
import hr.algebra.recipemealplanning.ai.RecipeMethodPort;
import hr.algebra.recipemealplanning.domain.entity.TheoreticalIngredient;
import hr.algebra.recipemealplanning.domain.enums.MeasurementUnit;
import hr.algebra.recipemealplanning.domain.model.NutritionalInformation;
import hr.algebra.recipemealplanning.dto.RecipeIngredientResponseDTO;
import hr.algebra.recipemealplanning.dto.RecipeResponseDTO;
import hr.algebra.recipemealplanning.repository.TheoreticalIngredientRepository;
import hr.algebra.recipemealplanning.service.RecipeService;
import hr.algebra.recipemealplanning.config.I18nConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.verify;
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
@DisplayName("POST /recipes/ai/method - asistente de método")
class RecipeAiAssistantWebTest {

    private static final String TITLE = "Tortilla de patatas tradicional";
    private static final String DRAFT = "pelar patatas, cortar, pochar con cebolla, batir huevos, mezclar, cuajar";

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

    @BeforeEach
    void setUp() {
        TheoreticalIngredient potato = new TheoreticalIngredient(
                "Patata agria",
                "tuber",
                new BigDecimal("1.00"),
                new NutritionalInformation(
                        new BigDecimal("77.00"),
                        new BigDecimal("2.00"),
                        new BigDecimal("17.00"),
                        new BigDecimal("0.10")));
        ReflectionTestUtils.setField(potato, "id", 1L);

        when(theoreticalIngredientRepository.findAllById(ArgumentMatchers.<Long>anyIterable()))
                .thenReturn(List.of(potato));
        when(theoreticalIngredientRepository.findAll()).thenReturn(List.of(potato));
        when(recipeService.listActiveCookbook(any(Pageable.class))).thenReturn(new PageImpl<>(List.of()));
    }

    @Test
    @DisplayName("PLANNER recibe pasos y tiempos del puerto")
    void plannerReceivesSuggestion() throws Exception {
        when(recipeMethodPort.suggest(TITLE, 4, List.of("500 GRAM Patata agria"), DRAFT))
                .thenReturn(new MethodSuggestion(
                        List.of("Pelar las patatas y cortarlas en rodajas finas.", "Pochar la cebolla a fuego lento 15 minutos."),
                        20,
                        30));

        mockMvc.perform(post("/recipes/ai/method").with(csrf())
                        .param("title", TITLE)
                        .param("referenceServings", "4")
                        .param("instructions", DRAFT)
                        .param("items[0].theoreticalIngredientId", "1")
                        .param("items[0].displayAmount", "500.00")
                        .param("items[0].displayUnit", "GRAM"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$.steps.length()").value(2))
                .andExpect(jsonPath("$.steps[0]").value("Pelar las patatas y cortarlas en rodajas finas."))
                .andExpect(jsonPath("$.prepMinutes").value(20))
                .andExpect(jsonPath("$.cookMinutes").value(30));

        verify(recipeMethodPort).suggest(TITLE, 4, List.of("500 GRAM Patata agria"), DRAFT);
    }

    @Test
    @WithMockUser(username = "viewer", roles = "VIEWER")
    @DisplayName("VIEWER no puede pedir el borrador")
    void viewerIsForbidden() throws Exception {
        mockMvc.perform(post("/recipes/ai/method").with(csrf())
                        .param("title", TITLE)
                        .param("items[0].theoreticalIngredientId", "1")
                        .param("items[0].displayAmount", "500.00"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Fallo del puente responde 502 con mensaje exacto")
    void bridgeFailureReturnsBadGateway() throws Exception {
        when(recipeMethodPort.suggest(any(), anyInt(), any(), any()))
                .thenThrow(new IllegalStateException("HTTP 500 from AI bridge"));

        mockMvc.perform(post("/recipes/ai/method").with(csrf())
                        .param("title", TITLE)
                        .param("instructions", DRAFT)
                        .param("items[0].theoreticalIngredientId", "1")
                        .param("items[0].displayAmount", "500.00")
                        .param("items[0].displayUnit", "GRAM"))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.message").value("The AI bridge could not draft the method. Try again."));
    }

    @Test
    @DisplayName("Sin ingredientes responde 400 y no llama al puerto")
    void missingIngredientsIsBadRequest() throws Exception {
        mockMvc.perform(post("/recipes/ai/method").with(csrf())
                        .param("title", TITLE)
                        .param("instructions", DRAFT))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Add at least one ingredient before asking the assistant."));

        verify(recipeMethodPort, org.mockito.Mockito.never()).suggest(any(), anyInt(), any(), any());
    }

    @Test
    @DisplayName("Sin título responde 400")
    void missingTitleIsBadRequest() throws Exception {
        mockMvc.perform(post("/recipes/ai/method").with(csrf())
                        .param("title", "   ")
                        .param("items[0].theoreticalIngredientId", "1")
                        .param("items[0].displayAmount", "500.00"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Add a recipe title before asking the assistant."));
    }

    @Test
    @DisplayName("El formulario de creación ofrece el asistente")
    void creationFormShowsAssistant() throws Exception {
        mockMvc.perform(get("/recipes/new"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("id=\"ai-suggest-btn\"")));
    }

    @Test
    @DisplayName("El formulario de edición también ofrece el asistente")
    void editFormShowsAssistant() throws Exception {
        when(recipeService.getRecipeTechnicalSheet(1L)).thenReturn(sampleRecipeResponse());

        mockMvc.perform(get("/recipes/1/edit"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("id=\"ai-suggest-btn\"")));
    }

    private RecipeResponseDTO sampleRecipeResponse() {
        return new RecipeResponseDTO(
                1L,
                TITLE,
                "Cortar patatas y pochar.",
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
                List.of(new RecipeIngredientResponseDTO(
                        10L,
                        "Patata agria",
                        new BigDecimal("500.00"),
                        MeasurementUnit.GRAM,
                        new BigDecimal("500.00"),
                        1L,
                        null)));
    }
}
