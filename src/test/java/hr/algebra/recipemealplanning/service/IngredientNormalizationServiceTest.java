package hr.algebra.recipemealplanning.service;

import hr.algebra.recipemealplanning.ai.CatalogItem;
import hr.algebra.recipemealplanning.ai.IngredientNormalizerPort;
import hr.algebra.recipemealplanning.domain.entity.TheoreticalIngredient;
import hr.algebra.recipemealplanning.domain.enums.MeasurementUnit;
import hr.algebra.recipemealplanning.domain.model.NutritionalInformation;
import hr.algebra.recipemealplanning.dto.NormalizedIngredient;
import hr.algebra.recipemealplanning.repository.TheoreticalIngredientRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("IngredientNormalizationService - catalog loading and output validation")
class IngredientNormalizationServiceTest {

    @Mock
    private TheoreticalIngredientRepository theoreticalIngredientRepository;

    @Mock
    private IngredientNormalizerPort ingredientNormalizerPort;

    @InjectMocks
    private IngredientNormalizationService service;

    @Test
    @DisplayName("Loads active catalog, delegates to port, and re-validates catalog IDs")
    void normalizesAndValidatesAgainstActiveCatalog() {
        TheoreticalIngredient oliveOil = ingredient(1L, "Extra Virgin Olive Oil");
        when(theoreticalIngredientRepository.findByIsActiveTrueOrderByCanonicalNameAsc())
                .thenReturn(List.of(oliveOil));

        List<CatalogItem> expectedCatalog = List.of(new CatalogItem(1L, "Extra Virgin Olive Oil"));
        when(ingredientNormalizerPort.normalize(
                eq(List.of("2 vel. žlice maslinovog ulja", "100 g unicorn dust")),
                eq(expectedCatalog)))
                .thenReturn(List.of(
                        new NormalizedIngredient("2 vel. žlice maslinovog ulja", new BigDecimal("2"),
                                MeasurementUnit.TABLESPOON, 1L, "wrong name", true),
                        new NormalizedIngredient("100 g unicorn dust", new BigDecimal("100"),
                                MeasurementUnit.GRAM, 999L, "Unicorn Dust", true)));

        List<NormalizedIngredient> result = service.normalizeRawText(
                "2 vel. žlice maslinovog ulja\n\n100 g unicorn dust");

        assertThat(result).hasSize(2);
        assertThat(result.get(0).matched()).isTrue();
        assertThat(result.get(0).ingredientId()).isEqualTo(1L);
        assertThat(result.get(0).ingredientName()).isEqualTo("Extra Virgin Olive Oil");

        assertThat(result.get(1).matched()).isFalse();
        assertThat(result.get(1).ingredientId()).isNull();
        assertThat(result.get(1).ingredientName()).isNull();
    }

    @Test
    @DisplayName("Rejects blank input without calling the port")
    void rejectsBlankInput() {
        assertThatThrownBy(() -> service.normalizeRawText("   \n  "))
                .isInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(ingredientNormalizerPort);
    }

    @Test
    @DisplayName("Preserves extracted subset when port filters out non-ingredient lines")
    void preservesExtractedSubset() {
        TheoreticalIngredient oliveOil = ingredient(1L, "Extra Virgin Olive Oil");
        when(theoreticalIngredientRepository.findByIsActiveTrueOrderByCanonicalNameAsc())
                .thenReturn(List.of(oliveOil));

        when(ingredientNormalizerPort.normalize(
                eq(List.of("Header", "50 ml olive oil", "Footer")),
                eq(List.of(new CatalogItem(1L, "Extra Virgin Olive Oil")))))
                .thenReturn(List.of(new NormalizedIngredient(
                        "50 ml olive oil", new BigDecimal("50"), MeasurementUnit.MILLILITER, 1L, "Extra Virgin Olive Oil", true)));

        List<NormalizedIngredient> result = service.normalizeRawText("Header\n50 ml olive oil\nFooter");
        assertThat(result).hasSize(1);
        assertThat(result.getFirst().rawText()).isEqualTo("50 ml olive oil");
        assertThat(result.getFirst().matched()).isTrue();
    }

    @Test
    @DisplayName("Deduplicates repeated matched ingredient IDs while keeping first occurrence")
    void deduplicatesMatchedIngredientIds() {
        TheoreticalIngredient oliveOil = ingredient(1L, "Extra Virgin Olive Oil");
        when(theoreticalIngredientRepository.findByIsActiveTrueOrderByCanonicalNameAsc())
                .thenReturn(List.of(oliveOil));

        when(ingredientNormalizerPort.normalize(
                eq(List.of("50 ml olive oil", "1 tbsp olive oil")),
                eq(List.of(new CatalogItem(1L, "Extra Virgin Olive Oil")))))
                .thenReturn(List.of(
                        new NormalizedIngredient("50 ml olive oil", new BigDecimal("50"), MeasurementUnit.MILLILITER, 1L, "Extra Virgin Olive Oil", true),
                        new NormalizedIngredient("1 tbsp olive oil", new BigDecimal("1"), MeasurementUnit.TABLESPOON, 1L, "Extra Virgin Olive Oil", true)));

        List<NormalizedIngredient> result = service.normalizeRawText("50 ml olive oil\n1 tbsp olive oil");
        assertThat(result).hasSize(1);
        assertThat(result.getFirst().quantity()).isEqualByComparingTo(new BigDecimal("50"));
    }

    private static TheoreticalIngredient ingredient(Long id, String name) {
        TheoreticalIngredient entity = new TheoreticalIngredient(
                name, "Oils & Fats", new BigDecimal("0.92"),
                new NutritionalInformation(BigDecimal.TEN, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ONE));
        ReflectionTestUtils.setField(entity, "id", id);
        return entity;
    }
}
