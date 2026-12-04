package hr.algebra.recipemealplanning.importer;

/** Ingredient line as the public catalog writes it: free text name plus free text measure. */
public record CatalogIngredient(String name, String measure) {
}
