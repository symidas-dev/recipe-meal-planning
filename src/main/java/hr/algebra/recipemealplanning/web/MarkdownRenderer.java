package hr.algebra.recipemealplanning.web;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Enterprise Markdown to HTML Converter for culinary formulations.
 * Converts step-by-step instructions (ordered lists, unordered lists, bold, italics, code)
 * into semantic, styled HTML with precision styling and XSS protection.
 */
@Component("markdownRenderer")
public class MarkdownRenderer {

    private static final Pattern ORDERED_ITEM_PATTERN = Pattern.compile("^\\s*(\\d+)[.)]\\s+(.+)$");
    private static final Pattern UNORDERED_ITEM_PATTERN = Pattern.compile("^\\s*[-*+]\\s+(.+)$");
    private static final Pattern BOLD_PATTERN = Pattern.compile("\\*\\*(.+?)\\*\\*");
    private static final Pattern ITALIC_PATTERN = Pattern.compile("\\*(.+?)\\*");
    private static final Pattern INLINE_CODE_PATTERN = Pattern.compile("`(.+?)`");

    public String render(String rawMarkdown) {
        if (rawMarkdown == null || rawMarkdown.isBlank()) {
            return "<p class=\"text-slate-400 italic text-xs\">No instructions provided.</p>";
        }

        String[] lines = rawMarkdown.split("\\r?\\n");
        StringBuilder html = new StringBuilder();

        boolean inOrderedList = false;
        boolean inUnorderedList = false;

        for (String line : lines) {
            String trimmed = line.trim();

            if (trimmed.isEmpty()) {
                if (inOrderedList) {
                    html.append("</ol>\n");
                    inOrderedList = false;
                }
                if (inUnorderedList) {
                    html.append("</ul>\n");
                    inUnorderedList = false;
                }
                continue;
            }

            Matcher orderedMatcher = ORDERED_ITEM_PATTERN.matcher(line);
            if (orderedMatcher.matches()) {
                if (inUnorderedList) {
                    html.append("</ul>\n");
                    inUnorderedList = false;
                }
                if (!inOrderedList) {
                    html.append("<ol class=\"space-y-3 my-2 list-none p-0\">\n");
                    inOrderedList = true;
                }
                String stepNum = orderedMatcher.group(1);
                String stepText = formatInline(orderedMatcher.group(2));
                html.append("  <li class=\"flex items-start space-x-3 text-xs text-slate-700 leading-relaxed group\">\n")
                    .append("    <span class=\"flex-shrink-0 w-6 h-6 rounded-full bg-emerald-100 text-emerald-800 font-mono font-bold text-[11px] flex items-center justify-center border border-emerald-200 mt-0.5 group-hover:bg-emerald-600 group-hover:text-white transition\">")
                    .append(stepNum)
                    .append("</span>\n")
                    .append("    <span class=\"pt-0.5 flex-grow\">")
                    .append(stepText)
                    .append("</span>\n")
                    .append("  </li>\n");
                continue;
            }

            Matcher unorderedMatcher = UNORDERED_ITEM_PATTERN.matcher(line);
            if (unorderedMatcher.matches()) {
                if (inOrderedList) {
                    html.append("</ol>\n");
                    inOrderedList = false;
                }
                if (!inUnorderedList) {
                    html.append("<ul class=\"space-y-2 my-2 list-none p-0\">\n");
                    inUnorderedList = true;
                }
                String itemText = formatInline(unorderedMatcher.group(1));
                html.append("  <li class=\"flex items-start space-x-2.5 text-xs text-slate-700 leading-relaxed\">\n")
                    .append("    <span class=\"w-1.5 h-1.5 rounded-full bg-emerald-500 mt-1.5 flex-shrink-0\"></span>\n")
                    .append("    <span class=\"flex-grow\">")
                    .append(itemText)
                    .append("</span>\n")
                    .append("  </li>\n");
                continue;
            }

            // Regular paragraph line
            if (inOrderedList) {
                html.append("</ol>\n");
                inOrderedList = false;
            }
            if (inUnorderedList) {
                html.append("</ul>\n");
                inUnorderedList = false;
            }

            html.append("<p class=\"text-xs text-slate-700 leading-relaxed mb-2.5 font-sans\">")
                .append(formatInline(trimmed))
                .append("</p>\n");
        }

        if (inOrderedList) {
            html.append("</ol>\n");
        }
        if (inUnorderedList) {
            html.append("</ul>\n");
        }

        return html.toString();
    }

    private String formatInline(String text) {
        if (text == null) return "";
        // Sanitize basic HTML entities to avoid injection
        String sanitized = text.replace("&", "&amp;")
                               .replace("<", "&lt;")
                               .replace(">", "&gt;");

        // Bold: **text**
        sanitized = BOLD_PATTERN.matcher(sanitized).replaceAll("<strong class=\"font-semibold text-slate-900\">$1</strong>");

        // Italic: *text*
        sanitized = ITALIC_PATTERN.matcher(sanitized).replaceAll("<em class=\"italic text-slate-800\">$1</em>");

        // Inline Code / Values: `text`
        sanitized = INLINE_CODE_PATTERN.matcher(sanitized).replaceAll("<code class=\"font-mono text-[11px] bg-slate-100 px-1.5 py-0.5 rounded text-emerald-800 border border-slate-200\">$1</code>");

        return sanitized;
    }
}
