package hr.algebra.recipemealplanning.web.api;

import hr.algebra.recipemealplanning.TestcontainersConfiguration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@DisplayName("API security: anonymous 401 problem+json, VIEWER 403")
class RecipeApiSecurityIntegrationTest {

    private static final String VALID_BODY = """
            {"title":"Test API","instructions":"x","referenceServings":2,
             "prepTimeMinutes":5,"cookTimeMinutes":5,
             "items":[{"theoreticalIngredientId":1,"displayAmount":100,"displayUnit":"GRAM"}]}
            """;

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("An anonymous API call is not redirected to the login page")
    void anonymousGetsProblemDocument() throws Exception {
        mockMvc.perform(get("/api/v1/recipes"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("\"status\":401")));
    }

    @Test
    @DisplayName("The browser UI still redirects an anonymous visitor to /login")
    void anonymousBrowserStillRedirects() throws Exception {
        mockMvc.perform(get("/recipes"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    @WithMockUser(username = "viewer", roles = "VIEWER")
    @DisplayName("A VIEWER cannot create recipes over the API")
    void viewerCannotCreate() throws Exception {
        mockMvc.perform(post("/api/v1/recipes").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
    }

    @Test
    @DisplayName("The OpenAPI document is served to an authenticated planner")
    @WithMockUser(username = "planner", roles = "PLANNER")
    void openApiDocumentListsTheApi() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("\"/api/v1/recipes\"")));
    }

    @Test
    @DisplayName("Thymeleaf form POST without CSRF token is rejected with 403")
    @WithMockUser(username = "planner", roles = "PLANNER")
    void thymeleafFormPostWithoutCsrfIsRejected() throws Exception {
        mockMvc.perform(post("/recipes"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("REST API POST without CSRF token reaches the controller")
    @WithMockUser(username = "planner", roles = "PLANNER")
    void apiPostWithoutCsrfReachesController() throws Exception {
        mockMvc.perform(post("/api/v1/recipes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }
}
