package hr.algebra.recipemealplanning.ai;

import hr.algebra.recipemealplanning.domain.enums.MeasurementUnit;
import hr.algebra.recipemealplanning.dto.NormalizedIngredient;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("StubIngredientNormalizer - minimal deterministic offline stub")
class StubIngredientNormalizerTest {

    private final StubIngredientNormalizer stub = new StubIngredientNormalizer();

    private static final List<CatalogItem> CATALOG = List.of(
            new CatalogItem(1L, "Extra Virgin Olive Oil"),
            new CatalogItem(2L, "Whole Egg"),
            new CatalogItem(3L, "Potato"),
            new CatalogItem(13L, "Fine Sea Salt")
    );

    @Test
    @DisplayName("Normalizes <quantity> <unit> <name> lines against catalog deterministically")
    void normalizesQuantityUnitNameLines() {
        List<NormalizedIngredient> result = stub.normalize(
                List.of("2 tbsp olive oil", "0.5 tsp fine sea salt", "500 g potato", "3 unit whole egg"),
                CATALOG);

        assertThat(result).hasSize(4);

        assertThat(result.get(0).matched()).isTrue();
        assertThat(result.get(0).quantity()).isEqualByComparingTo(new BigDecimal("2"));
        assertThat(result.get(0).unit()).isEqualTo(MeasurementUnit.TABLESPOON);
        assertThat(result.get(0).ingredientId()).isEqualTo(1L);
        assertThat(result.get(0).ingredientName()).isEqualTo("Extra Virgin Olive Oil");

        assertThat(result.get(1).matched()).isTrue();
        assertThat(result.get(1).quantity()).isEqualByComparingTo(new BigDecimal("0.5"));
        assertThat(result.get(1).unit()).isEqualTo(MeasurementUnit.TEASPOON);
        assertThat(result.get(1).ingredientId()).isEqualTo(13L);

        assertThat(result.get(2).matched()).isTrue();
        assertThat(result.get(2).quantity()).isEqualByComparingTo(new BigDecimal("500"));
        assertThat(result.get(2).unit()).isEqualTo(MeasurementUnit.GRAM);
        assertThat(result.get(2).ingredientId()).isEqualTo(3L);

        assertThat(result.get(3).matched()).isTrue();
        assertThat(result.get(3).quantity()).isEqualByComparingTo(new BigDecimal("3"));
        assertThat(result.get(3).unit()).isEqualTo(MeasurementUnit.UNIT);
        assertThat(result.get(3).ingredientId()).isEqualTo(2L);
    }

    @Test
    @DisplayName("Marks unknown ingredients, invalid units, or missing quantities as unmatched")
    void marksInvalidOrUnknownAsUnmatched() {
        List<NormalizedIngredient> result = stub.normalize(
                List.of("200 g dragonfruit", "a pinch of magic", "0 g potato", "2 cup potato", ""),
                CATALOG);

        assertThat(result).hasSize(5);
        assertThat(result).allSatisfy(item -> {
            assertThat(item.matched()).isFalse();
            assertThat(item.ingredientId()).isNull();
            assertThat(item.ingredientName()).isNull();
        });
    }

    @Test
    @DisplayName("Returns empty list for null or empty input")
    void handlesEmptyInput() {
        assertThat(stub.normalize(null, CATALOG)).isEmpty();
        assertThat(stub.normalize(List.of(), CATALOG)).isEmpty();
    }
}
