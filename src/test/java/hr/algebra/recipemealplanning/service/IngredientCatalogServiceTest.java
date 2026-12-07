package hr.algebra.recipemealplanning.service;

import hr.algebra.recipemealplanning.domain.entity.TheoreticalIngredient;
import hr.algebra.recipemealplanning.domain.model.NutritionalInformation;
import hr.algebra.recipemealplanning.repository.TheoreticalIngredientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IngredientCatalogServiceTest {

    @Mock
    private TheoreticalIngredientRepository ingredientRepository;

    private IngredientCatalogService ingredientCatalogService;

    @BeforeEach
    void setUp() {
        ingredientCatalogService = new IngredientCatalogService(ingredientRepository);
    }

    private static TheoreticalIngredient ingredient() {
        return new TheoreticalIngredient(
                "Sal Marina", "en:sea-salt", new BigDecimal("1.20"),
                new NutritionalInformation(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO));
    }

    @Test
    @DisplayName("Un ingrediente desactivado vuelve al catálogo activo y el método devuelve true")
    void shouldReactivateInactiveIngredient() {
        TheoreticalIngredient salt = ingredient();
        salt.deactivate();
        when(ingredientRepository.findById(7L)).thenReturn(Optional.of(salt));

        assertThat(ingredientCatalogService.toggleActive(7L)).isTrue();
        assertThat(salt.isActive()).isTrue();
    }

    @Test
    @DisplayName("Un ingrediente activo se retira del catálogo y el método devuelve false")
    void shouldDeactivateActiveIngredient() {
        TheoreticalIngredient salt = ingredient();
        when(ingredientRepository.findById(7L)).thenReturn(Optional.of(salt));

        assertThat(ingredientCatalogService.toggleActive(7L)).isFalse();
        assertThat(salt.isActive()).isFalse();
    }

    @Test
    @DisplayName("Un identificador inexistente se rechaza en lugar de crear un ingrediente vacío")
    void shouldRejectUnknownIngredient() {
        when(ingredientRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> ingredientCatalogService.toggleActive(404L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("404");
    }

    @Test
    @DisplayName("quickCreate creates a new active Custom ingredient when missing")
    void quickCreateCreatesNewIngredient() {
        when(ingredientRepository.findByCanonicalName("Alcachofa")).thenReturn(Optional.empty());
        when(ingredientRepository.save(any(TheoreticalIngredient.class))).thenAnswer(inv -> inv.getArgument(0));

        TheoreticalIngredient created = ingredientCatalogService.quickCreate("  Alcachofa  ");

        assertThat(created.getCanonicalName()).isEqualTo("Alcachofa");
        assertThat(created.getTaxonomyTag()).isEqualTo("Custom");
        assertThat(created.isActive()).isTrue();
    }

    @Test
    @DisplayName("quickCreate reactivates and returns existing ingredient")
    void quickCreateReturnsExisting() {
        TheoreticalIngredient existing = ingredient();
        existing.deactivate();
        when(ingredientRepository.findByCanonicalName("Sal Marina")).thenReturn(Optional.of(existing));

        TheoreticalIngredient result = ingredientCatalogService.quickCreate("Sal Marina");

        assertThat(result).isSameAs(existing);
        assertThat(result.isActive()).isTrue();
    }

    @Test
    @DisplayName("quickCreate rejects blank or too-short names")
    void quickCreateRejectsBlank() {
        assertThatThrownBy(() -> ingredientCatalogService.quickCreate(" "))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
