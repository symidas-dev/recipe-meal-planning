package hr.algebra.recipemealplanning.ai;

import hr.algebra.recipemealplanning.domain.enums.MeasurementUnit;
import hr.algebra.recipemealplanning.dto.NormalizedIngredient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

/**
 * Minimal deterministic, zero-network ingredient normalizer active when {@code app.ai.stub=true}.
 */
@Component
@ConditionalOnProperty(name = "app.ai.stub", havingValue = "true")
public class StubIngredientNormalizer implements IngredientNormalizerPort {

    @Override
    public List<NormalizedIngredient> normalize(List<String> rawLines, List<CatalogItem> catalog) {
        if (rawLines == null || rawLines.isEmpty()) {
            return List.of();
        }
        List<CatalogItem> safeCatalog = catalog == null ? List.of() : catalog;
        return rawLines.stream().map(line -> parseLine(line, safeCatalog)).toList();
    }

    private NormalizedIngredient parseLine(String rawLine, List<CatalogItem> catalog) {
        String[] parts = rawLine == null ? new String[0] : rawLine.strip().split("\\s+", 3);
        if (parts.length < 3) {
            return unmatched(rawLine);
        }
        BigDecimal quantity = parsePositiveNumber(parts[0]);
        MeasurementUnit unit = parseUnit(parts[1]);
        String needle = parts[2].strip().toLowerCase(Locale.ROOT);
        if (quantity == null || unit == null || needle.isEmpty()) {
            return unmatched(rawLine);
        }
        return catalog.stream()
                .filter(item -> item.name() != null && matches(item.name(), needle))
                .findFirst()
                .map(item -> new NormalizedIngredient(rawLine, quantity, unit, item.id(), item.name(), true))
                .orElseGet(() -> unmatched(rawLine));
    }

    private static NormalizedIngredient unmatched(String rawLine) {
        return new NormalizedIngredient(rawLine, null, null, null, null, false);
    }

    private static BigDecimal parsePositiveNumber(String token) {
        try {
            BigDecimal value = new BigDecimal(token.replace(',', '.'));
            return value.compareTo(BigDecimal.ZERO) > 0 ? value : null;
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private static MeasurementUnit parseUnit(String token) {
        return switch (token.toLowerCase(Locale.ROOT)) {
            case "g", "gram", "grams" -> MeasurementUnit.GRAM;
            case "kg", "kilogram", "kilograms" -> MeasurementUnit.KILOGRAM;
            case "ml", "milliliter", "milliliters" -> MeasurementUnit.MILLILITER;
            case "l", "liter", "liters" -> MeasurementUnit.LITER;
            case "tsp", "teaspoon", "teaspoons" -> MeasurementUnit.TEASPOON;
            case "tbsp", "tablespoon", "tablespoons" -> MeasurementUnit.TABLESPOON;
            case "unit", "units", "pcs" -> MeasurementUnit.UNIT;
            default -> null;
        };
    }

    private static boolean matches(String catalogName, String needle) {
        String canonical = catalogName.toLowerCase(Locale.ROOT);
        return canonical.equals(needle) || canonical.contains(needle) || needle.contains(canonical);
    }
}
