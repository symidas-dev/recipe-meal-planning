package hr.algebra.recipemealplanning.ai;

import hr.algebra.recipemealplanning.domain.enums.MeasurementUnit;
import hr.algebra.recipemealplanning.dto.NormalizedIngredient;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("LiteLlmIngredientNormalizerAdapter - wire contract and strict catalog validation")
class LiteLlmIngredientNormalizerAdapterTest {

    private static final List<CatalogItem> CATALOG = List.of(
            new CatalogItem(1L, "Extra Virgin Olive Oil"),
            new CatalogItem(3L, "Potato"),
            new CatalogItem(12L, "olive oil")
    );

    @Test
    @DisplayName("Builds wire body with active catalog JSON, unit enum, and worked example")
    void buildsWireBody() {
        String body = LiteLlmIngredientNormalizerAdapter.requestBody(
                "pool/auto", 4000, List.of("2 vel. žlice maslinovog ulja"), CATALOG);

        JsonNode json = JsonMapper.builder().build().readTree(body);
        assertThat(json.path("model").asString()).isEqualTo("pool/auto");
        assertThat(json.path("max_tokens").asInt()).isEqualTo(4000);
        assertThat(json.path("response_format").path("type").asString()).isEqualTo("json_object");

        String systemPrompt = json.path("messages").path(0).path("content").asString();
        assertThat(systemPrompt)
                .contains("\"Extra Virgin Olive Oil\"")
                .contains("GRAM, KILOGRAM, MILLILITER, LITER, TEASPOON, TABLESPOON, UNIT")
                .contains("2 vel. žlice maslinovog ulja");
        assertThat(json.path("messages").path(1).path("content").asString())
                .contains("1. 2 vel. žlice maslinovog ulja");
    }

    @Test
    @DisplayName("Parses valid JSON and fenced JSON while normalizing catalog name")
    void parsesFencedJson() {
        String raw = """
                ```json
                {"ingredients":[{"rawText":"2 vel. žlice maslinovog ulja","quantity":2,"unit":"TABLESPOON","ingredientId":1,"ingredientName":"olive oil","matched":true}]}
                ```""";

        List<NormalizedIngredient> result = LiteLlmIngredientNormalizerAdapter.parseAndValidate(
                raw, List.of("2 vel. žlice maslinovog ulja"), CATALOG);

        assertThat(result).hasSize(1);
        NormalizedIngredient item = result.getFirst();
        assertThat(item.matched()).isTrue();
        assertThat(item.quantity()).isEqualByComparingTo(new BigDecimal("2"));
        assertThat(item.unit()).isEqualTo(MeasurementUnit.TABLESPOON);
        assertThat(item.ingredientId()).isEqualTo(1L);
        assertThat(item.ingredientName()).isEqualTo("Extra Virgin Olive Oil");
    }

    @Test
    @DisplayName("Demotes hallucinated catalog IDs, invalid units, and non-positive quantities to unmatched")
    void demotesInvalidEntriesToUnmatched() {
        String raw = """
                {"ingredients":[
                  {"rawText":"line 1","quantity":2,"unit":"TABLESPOON","ingredientId":999,"ingredientName":"Truffle Oil","matched":true},
                  {"rawText":"line 2","quantity":1,"unit":"CUP","ingredientId":3,"ingredientName":"Potato","matched":true},
                  {"rawText":"line 3","quantity":0,"unit":"GRAM","ingredientId":3,"ingredientName":"Potato","matched":true},
                  {"rawText":"line 4","quantity":null,"unit":null,"ingredientId":null,"ingredientName":null,"matched":false}
                ]}""";

        List<NormalizedIngredient> result = LiteLlmIngredientNormalizerAdapter.parseAndValidate(
                raw, List.of("line 1", "line 2", "line 3", "line 4"), CATALOG);

        assertThat(result).hasSize(4);
        assertThat(result).allSatisfy(item -> {
            assertThat(item.matched()).isFalse();
            assertThat(item.ingredientId()).isNull();
            assertThat(item.ingredientName()).isNull();
        });
    }

    @Test
    @DisplayName("Rejects non-JSON prose payload")
    void rejectsProse() {
        assertThatThrownBy(() -> LiteLlmIngredientNormalizerAdapter.parseAndValidate(
                "Sorry, I cannot parse that.", List.of("2 eggs"), CATALOG))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    @DisplayName("Allows LLM to omit non-ingredient noise lines from noisy webpage pastes")
    void skipsNonIngredientLinesWhenOmittedByLlm() {
        String raw = """
                {"ingredients":[
                  {"rawText":"50 ml de aceite de oliva virgen extra","quantity":50,"unit":"MILLILITER","ingredientId":1,"ingredientName":"Extra Virgin Olive Oil","matched":true},
                  {"rawText":"1 hoja de laurel","quantity":1,"unit":"UNIT","ingredientId":null,"ingredientName":null,"matched":false}
                ]}""";

        List<NormalizedIngredient> result = LiteLlmIngredientNormalizerAdapter.parseAndValidate(
                raw,
                List.of("Nav link", "Recipe Title", "50 ml de aceite de oliva virgen extra", "1 hoja de laurel", "Footer"),
                CATALOG);

        assertThat(result).hasSize(2);
        assertThat(result.get(0).rawText()).isEqualTo("50 ml de aceite de oliva virgen extra");
        assertThat(result.get(0).matched()).isTrue();
        assertThat(result.get(1).rawText()).isEqualTo("1 hoja de laurel");
        assertThat(result.get(1).matched()).isFalse();
    }
}
