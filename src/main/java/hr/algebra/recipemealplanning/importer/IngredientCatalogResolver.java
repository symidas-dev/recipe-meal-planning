package hr.algebra.recipemealplanning.importer;

import hr.algebra.recipemealplanning.domain.entity.TheoreticalIngredient;
import hr.algebra.recipemealplanning.domain.model.NutritionalInformation;
import hr.algebra.recipemealplanning.repository.TheoreticalIngredientRepository;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.Optional;

/**
 * Maps free-text catalog ingredients onto the canonical ingredient catalog.
 * Names already known are reused; new ones take their per-100g values from the nutrition API.
 * When the API has no plausible match the ingredient is created with zero nutrition and shows
 * as "pending" in the UI, so recipe lines are never dropped.
 */
@Component
public class IngredientCatalogResolver {

    public record ResolvedIngredient(TheoreticalIngredient ingredient, BigDecimal amount,
                                     hr.algebra.recipemealplanning.domain.enums.MeasurementUnit unit) {
    }

    private final TheoreticalIngredientRepository ingredientRepository;
    private final IngredientMeasureParser measureParser;
    private final IngredientNutritionPort nutritionPort;

    public IngredientCatalogResolver(TheoreticalIngredientRepository ingredientRepository,
                                     IngredientMeasureParser measureParser,
                                     IngredientNutritionPort nutritionPort) {
        this.ingredientRepository = ingredientRepository;
        this.measureParser = measureParser;
        this.nutritionPort = nutritionPort;
    }

    public ResolvedIngredient resolve(CatalogIngredient catalogIngredient) {
        ParsedMeasure measure = measureParser.parse(catalogIngredient.measure());
        TheoreticalIngredient ingredient = findExisting(catalogIngredient.name())
                .orElseGet(() -> create(catalogIngredient.name()));
        return new ResolvedIngredient(ingredient, measure.amount(), measure.unit());
    }

    private Optional<TheoreticalIngredient> findExisting(String rawName) {
        return ingredientRepository.findByCanonicalName(canonicalNameOf(rawName));
    }

    private TheoreticalIngredient create(String rawName) {
        String canonicalName = canonicalNameOf(rawName);
        NutritionalInformation nutrition = nutritionPort.lookupPer100g(rawName)
                .orElse(NutritionalInformation.ZERO);
        return ingredientRepository.save(new TheoreticalIngredient(
                canonicalName,
                "Imported",
                BigDecimal.ONE,
                nutrition
        ));
    }

    private String canonicalNameOf(String rawName) {
        String cleaned = rawName == null ? "" : rawName
                .replaceAll("\\([^)]*\\)", " ")
                .replaceAll("\\s+", " ")
                .strip();
        if (cleaned.isEmpty()) {
            cleaned = "Imported ingredient";
        }
        cleaned = cleaned.toLowerCase(Locale.ROOT);
        cleaned = Character.toUpperCase(cleaned.charAt(0)) + cleaned.substring(1);
        if (cleaned.length() > 150) {
            cleaned = cleaned.substring(0, 150).strip();
        }
        return cleaned;
    }
}
