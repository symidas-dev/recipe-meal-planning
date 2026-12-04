package hr.algebra.recipemealplanning.importer;

import hr.algebra.recipemealplanning.domain.model.NutritionalInformation;

import java.util.Optional;

/** Inbound port: approximate per-100g nutrition for a free-text food name. */
public interface IngredientNutritionPort {

    Optional<NutritionalInformation> lookupPer100g(String ingredientName);
}
