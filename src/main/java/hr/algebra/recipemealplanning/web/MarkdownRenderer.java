package hr.algebra.recipemealplanning.web;

import org.commonmark.node.Node;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;
import org.springframework.stereotype.Component;

/** Renders recipe instructions; raw HTML in the input is escaped, never passed through. */
@Component("markdownRenderer")
public class MarkdownRenderer {

    private static final Parser PARSER = Parser.builder().build();
    private static final HtmlRenderer RENDERER = HtmlRenderer.builder().escapeHtml(true).build();

    public String render(String rawMarkdown) {
        if (rawMarkdown == null || rawMarkdown.isBlank()) {
            return "<p class=\"text-slate-400 italic text-xs\">No instructions provided.</p>";
        }
        Node document = PARSER.parse(rawMarkdown);
        return RENDERER.render(document);
    }
}
