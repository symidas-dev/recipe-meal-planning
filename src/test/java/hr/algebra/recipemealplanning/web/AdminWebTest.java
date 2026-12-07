package hr.algebra.recipemealplanning.web;

import hr.algebra.recipemealplanning.domain.entity.TheoreticalIngredient;
import hr.algebra.recipemealplanning.domain.model.NutritionalInformation;
import hr.algebra.recipemealplanning.repository.TheoreticalIngredientRepository;
import hr.algebra.recipemealplanning.service.IngredientCatalogService;
import hr.algebra.recipemealplanning.config.I18nConfiguration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Sort;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(AdminWebController.class)
@Import({SecurityConfiguration.class, I18nConfiguration.class})
class AdminWebTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IngredientCatalogService catalogService;

    @MockitoBean
    private TheoreticalIngredientRepository ingredientRepository;

    @Test
    @WithMockUser(username = "viewer", roles = "VIEWER")
    @DisplayName("un VIEWER no puede abrir el catalogo canonico (403)")
    void viewerCannotOpenCatalog() throws Exception {
        mockMvc.perform(get("/admin/ingredients"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    @DisplayName("un ADMIN abre el catalogo canonico")
    void adminOpensCatalog() throws Exception {
        when(ingredientRepository.findAll(any(Sort.class))).thenReturn(List.of(new TheoreticalIngredient(
                "Harina de trigo",
                "CATEGORY",
                new BigDecimal("0.53"),
                new NutritionalInformation(
                        new BigDecimal("364.00"),
                        new BigDecimal("10.00"),
                        new BigDecimal("76.00"),
                        new BigDecimal("1.00")))));

        mockMvc.perform(get("/admin/ingredients"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/ingredients"))
                .andExpect(model().attributeExists("ingredients"))
                .andExpect(content().string(containsString("Canonical catalog")))
                .andExpect(content().string(containsString("Harina de trigo")))
                .andExpect(content().string(containsString("Deactivate")));
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    @DisplayName("un ADMIN conmuta el estado de un ingrediente y vuelve al catalogo")
    void adminTogglesIngredient() throws Exception {
        when(catalogService.toggleActive(1L)).thenReturn(true);

        mockMvc.perform(post("/admin/ingredients/1/toggle").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/ingredients"));

        verify(catalogService).toggleActive(1L);
    }
}
