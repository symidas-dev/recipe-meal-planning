package hr.algebra.recipemealplanning.ai;

import hr.algebra.recipemealplanning.domain.enums.MeasurementUnit;
import hr.algebra.recipemealplanning.dto.NormalizedIngredient;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("StubIngredientNormalizer - deterministic zero-network parsing")
class StubIngredientNormalizerTest {

    private final StubIngredientNormalizer stub = new StubIngredientNormalizer();

    private static final List<CatalogItem> CATALOG = List.of(
            new CatalogItem(1L, "Extra Virgin Olive Oil"),
            new CatalogItem(2L, "Whole Egg"),
            new CatalogItem(3L, "Potato"),
            new CatalogItem(13L, "Fine Sea Salt")
    );

    @Test
    @DisplayName("Normalizes Croatian tablespoons and olive oil to canonical catalog item")
    void normalizesCroatianLine() {
        List<NormalizedIngredient> result = stub.normalize(
                List.of("2 vel. žlice maslinovog ulja"), CATALOG);

        assertThat(result).hasSize(1);
        NormalizedIngredient item = result.getFirst();
        assertThat(item.matched()).isTrue();
        assertThat(item.quantity()).isEqualByComparingTo(new BigDecimal("2"));
        assertThat(item.unit()).isEqualTo(MeasurementUnit.TABLESPOON);
        assertThat(item.ingredientId()).isEqualTo(1L);
        assertThat(item.ingredientName()).isEqualTo("Extra Virgin Olive Oil");
    }

    @Test
    @DisplayName("Normalizes fractions, compact units, and bare count items")
    void normalizesFractionsAndCompactUnits() {
        List<NormalizedIngredient> result = stub.normalize(
                List.of("1/2 tsp fine sea salt", "500g potato", "3 whole eggs"), CATALOG);

        assertThat(result).hasSize(3);
        assertThat(result.get(0).quantity()).isEqualByComparingTo(new BigDecimal("0.5"));
        assertThat(result.get(0).unit()).isEqualTo(MeasurementUnit.TEASPOON);
        assertThat(result.get(0).ingredientId()).isEqualTo(13L);

        assertThat(result.get(1).quantity()).isEqualByComparingTo(new BigDecimal("500"));
        assertThat(result.get(1).unit()).isEqualTo(MeasurementUnit.GRAM);
        assertThat(result.get(1).ingredientId()).isEqualTo(3L);

        assertThat(result.get(2).quantity()).isEqualByComparingTo(new BigDecimal("3"));
        assertThat(result.get(2).unit()).isEqualTo(MeasurementUnit.UNIT);
        assertThat(result.get(2).ingredientId()).isEqualTo(2L);
    }

    @Test
    @DisplayName("Marks unknown ingredients or missing quantities as unmatched without inventing IDs")
    void marksUnknownAsUnmatched() {
        List<NormalizedIngredient> result = stub.normalize(
                List.of("200 g dragonfruit", "a pinch of magic"), CATALOG);

        assertThat(result).hasSize(2);
        assertThat(result).allSatisfy(item -> {
            assertThat(item.matched()).isFalse();
            assertThat(item.ingredientId()).isNull();
            assertThat(item.ingredientName()).isNull();
        });
    }
}
