package hr.algebra.recipemealplanning.ai;

import hr.algebra.recipemealplanning.dto.NormalizedIngredient;

import java.util.List;

public interface IngredientNormalizerPort {

    List<NormalizedIngredient> normalize(List<String> rawLines, List<CatalogItem> catalog);
}
