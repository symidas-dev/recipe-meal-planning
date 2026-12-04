package hr.algebra.recipemealplanning.ai;

import java.util.List;

/** Drafts a cooking-mode method for a recipe the planner is composing. */
public interface RecipeMethodPort {

    MethodSuggestion suggest(String title, int servings, List<String> ingredientLines, String draftInstructions);
}
