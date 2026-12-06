package hr.algebra.recipemealplanning.web.api;

import hr.algebra.recipemealplanning.config.I18nConfiguration;
import hr.algebra.recipemealplanning.domain.exception.ResourceNotFoundException;
import hr.algebra.recipemealplanning.domain.model.NutritionalInformation;
import hr.algebra.recipemealplanning.dto.RecipeResponseDTO;
import hr.algebra.recipemealplanning.service.RecipeService;
import hr.algebra.recipemealplanning.web.SecurityConfiguration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RecipeApiController.class)
@Import({SecurityConfiguration.class, I18nConfiguration.class, ApiExceptionHandler.class})
@WithMockUser(username = "planner", roles = "PLANNER")
@DisplayName("GET/POST/PUT/DELETE /api/v1/recipes")
class RecipeApiTest {

    private static final String VALID_BODY = """
            {"title":"Tortilla","instructions":"Cortar y cuajar","referenceServings":4,
             "prepTimeMinutes":15,"cookTimeMinutes":20,
             "items":[{"theoreticalIngredientId":1,"displayAmount":500,"displayUnit":"GRAM"}]}
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RecipeService recipeService;

    private RecipeResponseDTO recipe() {
        return new RecipeResponseDTO(
                7L,
                "Tortilla",
                "Cortar y cuajar",
                4,
                15,
                20,
                new NutritionalInformation(
                        new BigDecimal("850.00"),
                        new BigDecimal("28.00"),
                        new BigDecimal("60.00"),
                        new BigDecimal("55.00")),
                false,
                null,
                List.of());
    }

    @Test
    @DisplayName("GET applies the 12-item default page and returns the envelope, not Spring's Page internals")
    void listReturnsPageEnvelope() throws Exception {
        when(recipeService.listActiveCookbook(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(recipe()), PageRequest.of(0, 12), 1));

        mockMvc.perform(get("/api/v1/recipes"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(12))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].title").value("Tortilla"));

        verify(recipeService).listActiveCookbook(argThat(pageable -> pageable.getPageSize() == 12));
    }

    @Test
    @DisplayName("GET /{id} of a missing recipe answers 404 problem+json")
    void missingRecipeIsNotFound() throws Exception {
        when(recipeService.getRecipeTechnicalSheet(99L))
                .thenThrow(new ResourceNotFoundException("Recipe not found with id: 99"));

        mockMvc.perform(get("/api/v1/recipes/99"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Recipe not found with id: 99"));
    }

    @Test
    @DisplayName("POST creates, answers 201 and points Location at the new recipe")
    void createReturnsCreatedAndLocation() throws Exception {
        when(recipeService.registerNewRecipe(any())).thenReturn(recipe());

        mockMvc.perform(post("/api/v1/recipes").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(header().string(HttpHeaders.LOCATION, "http://localhost/api/v1/recipes/7"))
                .andExpect(jsonPath("$.id").value(7));
    }

    @Test
    @DisplayName("POST with a readable but invalid body answers 422 with the field errors")
    void invalidBodyIsUnprocessable() throws Exception {
        mockMvc.perform(post("/api/v1/recipes").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"\",\"instructions\":\"\",\"referenceServings\":0,"
                                + "\"prepTimeMinutes\":0,\"cookTimeMinutes\":0,\"items\":[]}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.errors.title").exists())
                .andExpect(jsonPath("$.errors.items").exists());
    }

    @Test
    @DisplayName("POST with a broken payload answers 400")
    void malformedJsonIsBadRequest() throws Exception {
        mockMvc.perform(post("/api/v1/recipes").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{not json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @DisplayName("PUT delegates to the same command as the HTML form")
    void updateDelegates() throws Exception {
        when(recipeService.updateRecipe(eq(7L), any())).thenReturn(recipe());

        mockMvc.perform(put("/api/v1/recipes/7").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7));
    }

    @Test
    @DisplayName("DELETE archives the recipe and answers 204")
    void deleteArchives() throws Exception {
        mockMvc.perform(delete("/api/v1/recipes/7").with(csrf()))
                .andExpect(status().isNoContent());

        verify(recipeService).archiveRecipeFromCookbook(7L);
    }

    @Test
    @DisplayName("A denied authorization inside the handler answers 403 problem+json")
    void authorizationDeniedIsForbidden() throws Exception {
        when(recipeService.getRecipeTechnicalSheet(7L))
                .thenThrow(new AuthorizationDeniedException("Access Denied"));

        mockMvc.perform(get("/api/v1/recipes/7"))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }
}
