package hr.algebra.recipemealplanning.web;

import hr.algebra.recipemealplanning.domain.entity.RawIngredient;
import hr.algebra.recipemealplanning.domain.entity.TheoreticalIngredient;
import hr.algebra.recipemealplanning.domain.enums.InventoryStatus;
import hr.algebra.recipemealplanning.domain.model.NutritionalInformation;
import hr.algebra.recipemealplanning.repository.RawIngredientRepository;
import hr.algebra.recipemealplanning.repository.TheoreticalIngredientRepository;
import hr.algebra.recipemealplanning.service.PantryService;
import hr.algebra.recipemealplanning.config.I18nConfiguration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(PantryWebController.class)
@Import({SecurityConfiguration.class, I18nConfiguration.class})
@WithMockUser(username = "planner", roles = "PLANNER")
class PantryWebControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RawIngredientRepository rawIngredientRepository;

    @MockitoBean
    private TheoreticalIngredientRepository theoreticalIngredientRepository;

    @MockitoBean
    private PantryService pantryService;

    private TheoreticalIngredient rice() {
        return new TheoreticalIngredient(
                "Basmati rice",
                "GRAIN",
                new BigDecimal("0.85"),
                new NutritionalInformation(
                        new BigDecimal("365.00"),
                        new BigDecimal("7.10"),
                        new BigDecimal("80.00"),
                        new BigDecimal("0.90"))
        );
    }

    @Test
    @DisplayName("GET /pantry/new renders the intake form with active canonical ingredients")
    void shouldRenderIntakeForm() throws Exception {
        when(theoreticalIngredientRepository.findByIsActiveTrueOrderByCanonicalNameAsc())
                .thenReturn(List.of(rice()));

        mockMvc.perform(get("/pantry/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("pantry/form"))
                .andExpect(model().attribute("activeNav", "pantry"))
                .andExpect(model().attributeExists("batchForm", "activeIngredients"))
                .andExpect(content().string(containsString("Add a physical batch")))
                .andExpect(content().string(containsString("Basmati rice")));
    }

    @Test
    @DisplayName("POST /pantry/new stores the batch and redirects to the inventory")
    void shouldStoreBatchAndRedirect() throws Exception {
        when(pantryService.addBatch(any())).thenReturn(new RawIngredient(
                rice(),
                "SOS Basmati",
                null,
                LocalDate.of(2026, 11, 1),
                new BigDecimal("1000.00"),
                rice().getNominalNutritionPer100g(),
                InventoryStatus.ACTIVE));

        mockMvc.perform(post("/pantry/new")
                        .with(csrf())
                        .param("theoreticalIngredientId", "6")
                        .param("brandName", "SOS Basmati")
                        .param("barcodeEan13", "")
                        .param("purchaseDate", "2026-11-01")
                        .param("initialGrams", "1000.00"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/pantry"))
                .andExpect(flash().attribute("successMessage", "Batch added to the pantry."));

        verify(pantryService).addBatch(any());
    }

    @Test
    @DisplayName("POST /pantry/new with binding errors re-renders the form without persisting")
    void shouldRejectInvalidForm() throws Exception {
        when(theoreticalIngredientRepository.findByIsActiveTrueOrderByCanonicalNameAsc())
                .thenReturn(List.of(rice()));

        mockMvc.perform(post("/pantry/new")
                        .with(csrf())
                        .param("theoreticalIngredientId", "")
                        .param("brandName", "")
                        .param("purchaseDate", "2026-11-01")
                        .param("initialGrams", "0"))
                .andExpect(status().isOk())
                .andExpect(view().name("pantry/form"))
                .andExpect(model().attributeHasFieldErrors("batchForm", "theoreticalIngredientId", "brandName", "initialGrams"));

        verify(pantryService, never()).addBatch(any());
    }

    @Test
    @DisplayName("POST /pantry/new rejects an EAN-13 with an invalid check digit")
    void shouldRejectInvalidCheckDigit() throws Exception {
        when(theoreticalIngredientRepository.findByIsActiveTrueOrderByCanonicalNameAsc())
                .thenReturn(List.of(rice()));

        mockMvc.perform(post("/pantry/new")
                        .with(csrf())
                        .param("theoreticalIngredientId", "6")
                        .param("brandName", "SOS Basmati")
                        .param("barcodeEan13", "1234567890123")
                        .param("purchaseDate", "2026-11-01")
                        .param("initialGrams", "1000.00"))
                .andExpect(status().isOk())
                .andExpect(view().name("pantry/form"))
                .andExpect(model().attributeHasFieldErrors("batchForm", "barcodeEan13"));

        verify(pantryService, never()).addBatch(any());
    }

    @Test
    @DisplayName("A service-side rejection keeps the entered values and shows the reason")
    void shouldShowServiceError() throws Exception {
        when(theoreticalIngredientRepository.findByIsActiveTrueOrderByCanonicalNameAsc())
                .thenReturn(List.of(rice()));
        when(pantryService.addBatch(any())).thenThrow(new IllegalArgumentException("Canonical ingredient is inactive: Basmati rice"));

        mockMvc.perform(post("/pantry/new")
                        .with(csrf())
                        .param("theoreticalIngredientId", "6")
                        .param("brandName", "SOS Basmati")
                        .param("purchaseDate", "2026-11-01")
                        .param("initialGrams", "1000.00"))
                .andExpect(status().isOk())
                .andExpect(view().name("pantry/form"))
                .andExpect(model().attribute("errorMessage", "Canonical ingredient is inactive: Basmati rice"));
    }

    @Test
    @WithMockUser(username = "viewer", roles = "VIEWER")
    @DisplayName("VIEWER can read the inventory but not open or post the intake form")
    void shouldForbidViewerWrites() throws Exception {
        when(rawIngredientRepository.findAllWithTheoretical()).thenReturn(List.of());

        mockMvc.perform(get("/pantry"))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("Add batch"))));

        mockMvc.perform(get("/pantry/new"))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/pantry/new")
                        .with(csrf())
                        .param("theoreticalIngredientId", "6")
                        .param("brandName", "SOS Basmati")
                        .param("purchaseDate", "2026-11-01")
                        .param("initialGrams", "1000.00"))
                .andExpect(status().isForbidden());

        verify(pantryService, never()).addBatch(any());
    }
}
