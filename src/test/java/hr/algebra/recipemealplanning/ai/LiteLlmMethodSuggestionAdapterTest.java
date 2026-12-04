package hr.algebra.recipemealplanning.ai;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("LiteLlmMethodSuggestionAdapter.parseContent - contrato del borrador IA")
class LiteLlmMethodSuggestionAdapterTest {

    @Test
    @DisplayName("El cuerpo enviado al puente lleva modelo, presupuesto de tokens y formato JSON")
    void buildsWireBody() {
        String body = LiteLlmMethodSuggestionAdapter.requestBody(
                "pool/auto", 4000, "Tortilla de patatas", 4, List.of("500 GRAM Potato"), "pelar patatas");

        JsonNode json = JsonMapper.builder().build().readTree(body);

        assertThat(json.path("model").asString()).isEqualTo("pool/auto");
        // reasoning tokens count against max_tokens: a small budget truncates reasoning routes
        assertThat(json.path("max_tokens").asInt()).isEqualTo(4000);
        assertThat(json.path("response_format").path("type").asString()).isEqualTo("json_object");
        assertThat(json.path("messages").size()).isEqualTo(2);
        assertThat(json.path("messages").path(0).path("role").asString()).isEqualTo("system");
        assertThat(json.path("messages").path(1).path("content").asString())
                .contains("Title: Tortilla de patatas")
                .contains("- 500 GRAM Potato")
                .contains("Draft description:\npelar patatas");
    }

    @Test
    @DisplayName("JSON válido entre fences produce pasos y tiempos")
    void parsesFencedJson() {
        String raw = """
                ```json
                {"prepMinutes": 20, "cookMinutes": 30, "steps": ["Pelar las patatas en rodajas finas.", "Pochar la cebolla a fuego lento 15 minutos."]}
                ```""";

        MethodSuggestion suggestion = LiteLlmMethodSuggestionAdapter.parseContent(raw);

        assertThat(suggestion.steps())
                .containsExactly("Pelar las patatas en rodajas finas.", "Pochar la cebolla a fuego lento 15 minutos.");
        assertThat(suggestion.prepMinutes()).isEqualTo(20);
        assertThat(suggestion.cookMinutes()).isEqualTo(30);
    }

    @Test
    @DisplayName("Elimina numeración, viñetas, negritas y backticks de cada paso")
    void normalizesStepDecorations() {
        String raw = """
                {"prepMinutes": 10, "cookMinutes": 5, "steps": ["1.   Batir   los huevos  ", "- **Pochar** la cebolla", "3) Retirar `del fuego`"]}""";

        MethodSuggestion suggestion = LiteLlmMethodSuggestionAdapter.parseContent(raw);

        assertThat(suggestion.steps())
                .containsExactly("Batir los huevos", "Pochar la cebolla", "Retirar del fuego");
    }

    @Test
    @DisplayName("Texto que no es JSON lanza IllegalStateException")
    void rejectsProse() {
        assertThatThrownBy(() -> LiteLlmMethodSuggestionAdapter.parseContent("Aquí tienes los pasos, paso a paso."))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("AI bridge returned an unusable draft");
    }

    @Test
    @DisplayName("Lista de pasos vacía lanza IllegalStateException")
    void rejectsEmptySteps() {
        assertThatThrownBy(() -> LiteLlmMethodSuggestionAdapter.parseContent(
                "{\"prepMinutes\": 10, \"cookMinutes\": 10, \"steps\": [\"  \", \"\"]}"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("AI bridge returned an unusable draft");
    }

    @Test
    @DisplayName("Tiempos ausentes o no numéricos lanzan IllegalStateException")
    void rejectsMissingTimes() {
        assertThatThrownBy(() -> LiteLlmMethodSuggestionAdapter.parseContent(
                "{\"cookMinutes\": 10, \"steps\": [\"Pelar las patatas\"]}"))
                .isInstanceOf(IllegalStateException.class);

        assertThatThrownBy(() -> LiteLlmMethodSuggestionAdapter.parseContent(
                "{\"prepMinutes\": \"veinte\", \"cookMinutes\": 10, \"steps\": [\"Pelar las patatas\"]}"))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    @DisplayName("Acepta tiempos como texto (\"20\", \"15 min\")")
    void acceptsTextTimes() {
        MethodSuggestion suggestion = LiteLlmMethodSuggestionAdapter.parseContent(
                "{\"prepMinutes\": \"20\", \"cookMinutes\": \"15 min\", \"steps\": [\"Pelar las patatas\"]}");

        assertThat(suggestion.prepMinutes()).isEqualTo(20);
        assertThat(suggestion.cookMinutes()).isEqualTo(15);
    }

    @Test
    @DisplayName("Tolera prosa alrededor del objeto JSON")
    void toleratesProseAroundJson() {
        MethodSuggestion suggestion = LiteLlmMethodSuggestionAdapter.parseContent(
                "Here is the JSON you asked for:\n{\"prepMinutes\": 5, \"cookMinutes\": 5, \"steps\": [\"Pelar las patatas\"]}\nEnjoy.");

        assertThat(suggestion.steps()).containsExactly("Pelar las patatas");
    }

    @Test
    @DisplayName("Un borrador truncado por max_tokens se reporta como finish_reason=length")
    void reportsTruncatedDraft() {
        String truncated = """
                {"choices":[{"finish_reason":"length","message":{"content":""}}]}""";
        assertThatThrownBy(() -> LiteLlmMethodSuggestionAdapter.contentOf(truncated))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("finish_reason=length");

        String usable = """
                {"choices":[{"finish_reason":"stop","message":{"content":"{\\"steps\\":[\\"x\\"]}"}}]}""";
        assertThat(LiteLlmMethodSuggestionAdapter.contentOf(usable)).contains("steps");
    }

    @Test
    @DisplayName("Los tiempos se recortan al rango [0, 600]")
    void clampsTimes() {
        MethodSuggestion tooLong = LiteLlmMethodSuggestionAdapter.parseContent(
                "{\"prepMinutes\": 900, \"cookMinutes\": 720, \"steps\": [\"Pelar las patatas\"]}");
        assertThat(tooLong.prepMinutes()).isEqualTo(600);
        assertThat(tooLong.cookMinutes()).isEqualTo(600);

        MethodSuggestion negative = LiteLlmMethodSuggestionAdapter.parseContent(
                "{\"prepMinutes\": -5, \"cookMinutes\": 0, \"steps\": [\"Pelar las patatas\"]}");
        assertThat(negative.prepMinutes()).isZero();
        assertThat(negative.cookMinutes()).isZero();
    }
}
