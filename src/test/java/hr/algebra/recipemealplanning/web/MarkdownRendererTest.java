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
                .contains("<ol")
                .contains("Pelar y cortar las patatas")
                .contains(">1</span>")
                .contains(">2</span>")
                .contains(">3</span>")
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
                .contains("<ul")
                .contains("<strong class=\"font-semibold text-slate-900\">aceite de oliva virgen extra</strong>")
                .contains("<code class=\"font-mono text-[11px] bg-slate-100 px-1.5 py-0.5 rounded text-emerald-800 border border-slate-200\">180°C</code>")
                .contains("<em class=\"italic text-slate-800\">5 minutos</em>")
                .contains("</ul>");
    }

    @Test
    @DisplayName("Maneja texto nulo o vacío de forma segura sin excepciones")
    void shouldHandleNullOrEmptySafely() {
        assertThat(renderer.render(null)).contains("No instructions provided.");
        assertThat(renderer.render("   ")).contains("No instructions provided.");
    }
}
