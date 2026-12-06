package hr.algebra.recipemealplanning.dto;

import java.util.List;

/**
 * Body of {@code POST /api/v1/ai/method-suggestions}: the same inputs the recipe form sends to the assistant.
 */
public record MethodSuggestionRequest(
        String title,
        Integer servings,
        List<String> ingredientLines,
        String instructions
) {
    public MethodSuggestionRequest {
        ingredientLines = ingredientLines == null ? List.of() : List.copyOf(ingredientLines);
    }
}
