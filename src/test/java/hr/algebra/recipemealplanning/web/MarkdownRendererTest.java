package hr.algebra.recipemealplanning.web;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MarkdownRendererTest {

    private final MarkdownRenderer renderer = new MarkdownRenderer();

    @Test
    @DisplayName("Renderiza lista numerada ordenada como pasos visuales con insignias de paso")
    void shouldRenderOrderedStepsWithNumberedBadges() {
        String markdown = """
                1. Pelar y cortar las patatas en láminas finas.
                2. Pochar a fuego lento con abundante aceite de oliva.
                3. Cuajar con los huevos batidos en sartén antiadherente.
                """;

        String html = renderer.render(markdown);

        assertThat(html)
                .contains("<ol>")
                .contains("<li>")
                .contains("Pelar y cortar las patatas")
                .contains("Pochar a fuego lento")
                .contains("Cuajar con los huevos batidos")
                .contains("</ol>");
    }

    @Test
    @DisplayName("Renderiza listas con viñetas y elementos en negrita e inline code")
    void shouldRenderUnorderedListAndInlineStyles() {
        String markdown = """
                - Usar **aceite de oliva virgen extra** para mejor sabor.
                - Temperatura recomendada de cocción: `180°C`.
                - Dejar reposar *5 minutos* antes de cortar.
                """;

        String html = renderer.render(markdown);

        assertThat(html)
                .contains("<ul>")
                .contains("<strong>aceite de oliva virgen extra</strong>")
                .contains("<code>180°C</code>")
                .contains("<em>5 minutos</em>")
                .contains("</ul>");
    }

    @Test
    @DisplayName("Maneja texto nulo o vacío de forma segura sin excepciones")
    void shouldHandleNullOrEmptySafely() {
        assertThat(renderer.render(null)).contains("No instructions provided.");
        assertThat(renderer.render("   ")).contains("No instructions provided.");
    }

    @Test
    @DisplayName("Escapa el HTML crudo: las instrucciones no pueden inyectar marcado")
    void escapesRawHtmlSoRecipeInstructionsCannotInjectMarkup() {
        String html = renderer.render("Paso 1\n\n<script>alert('x')</script>");

        assertThat(html)
                .contains("&lt;script&gt;")
                .doesNotContain("<script>");
    }
}
