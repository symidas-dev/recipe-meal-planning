package hr.algebra.recipemealplanning.ai;

import hr.algebra.recipemealplanning.domain.enums.MeasurementUnit;
import hr.algebra.recipemealplanning.dto.NormalizedIngredient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Deterministic, zero-network ingredient normalizer active when {@code app.ai.stub=true}.
 */
@Component
@ConditionalOnProperty(name = "app.ai.stub", havingValue = "true")
public class StubIngredientNormalizer implements IngredientNormalizerPort {

    private static final Pattern LEADING_MIXED_FRACTION = Pattern.compile("^(\\d+)\\s+(\\d+)/(\\d+)\\s*(.*)$");
    private static final Pattern LEADING_FRACTION = Pattern.compile("^(\\d+)/(\\d+)\\s*(.*)$");
    private static final Pattern LEADING_NUMBER = Pattern.compile("^(\\d+(?:[.,]\\d+)?)\\s*(.*)$");

    private static final Map<String, MeasurementUnit> UNIT_PREFIXES = buildUnitPrefixes();
    private static final Map<String, String> MULTILINGUAL_ALIASES = buildAliases();

    @Override
    public List<NormalizedIngredient> normalize(List<String> rawLines, List<CatalogItem> catalog) {
        if (rawLines == null || rawLines.isEmpty()) {
            return List.of();
        }
        List<CatalogItem> safeCatalog = catalog == null ? List.of() : catalog;
        List<NormalizedIngredient> result = new ArrayList<>(rawLines.size());
        for (String line : rawLines) {
            result.add(parseLine(line, safeCatalog));
        }
        return result;
    }

    private NormalizedIngredient parseLine(String rawLine, List<CatalogItem> catalog) {
        if (rawLine == null || rawLine.isBlank()) {
            return unmatched(rawLine);
        }
        String trimmed = rawLine.strip();
        QuantityParse qty = parseLeadingQuantity(trimmed);
        if (qty == null || qty.quantity().compareTo(BigDecimal.ZERO) <= 0) {
            return unmatched(rawLine);
        }

        UnitParse unitParse = parseLeadingUnit(qty.remainder());
        String ingredientText = stripConnectors(unitParse.remainder());
        CatalogItem match = findCatalogMatch(ingredientText, catalog);
        if (match == null) {
            return unmatched(rawLine);
        }

        return new NormalizedIngredient(
                rawLine,
                qty.quantity(),
                unitParse.unit(),
                match.id(),
                match.name(),
                true);
    }

    private static NormalizedIngredient unmatched(String rawLine) {
        return new NormalizedIngredient(rawLine, null, null, null, null, false);
    }

    private static QuantityParse parseLeadingQuantity(String text) {
        Matcher mixed = LEADING_MIXED_FRACTION.matcher(text);
        if (mixed.matches()) {
            BigDecimal whole = new BigDecimal(mixed.group(1));
            BigDecimal num = new BigDecimal(mixed.group(2));
            BigDecimal den = new BigDecimal(mixed.group(3));
            if (den.compareTo(BigDecimal.ZERO) == 0) {
                return null;
            }
            BigDecimal value = whole.add(num.divide(den, 4, RoundingMode.HALF_UP)).stripTrailingZeros();
            return new QuantityParse(value, mixed.group(4).strip());
        }

        Matcher fraction = LEADING_FRACTION.matcher(text);
        if (fraction.matches()) {
            BigDecimal num = new BigDecimal(fraction.group(1));
            BigDecimal den = new BigDecimal(fraction.group(2));
            if (den.compareTo(BigDecimal.ZERO) == 0) {
                return null;
            }
            BigDecimal value = num.divide(den, 4, RoundingMode.HALF_UP).stripTrailingZeros();
            return new QuantityParse(value, fraction.group(3).strip());
        }

        Matcher number = LEADING_NUMBER.matcher(text);
        if (number.matches()) {
            BigDecimal value = new BigDecimal(number.group(1).replace(',', '.'));
            return new QuantityParse(value, number.group(2).strip());
        }

        return null;
    }

    private static UnitParse parseLeadingUnit(String remainder) {
        String normalized = normalizeText(remainder);
        for (Map.Entry<String, MeasurementUnit> entry : UNIT_PREFIXES.entrySet()) {
            String token = entry.getKey();
            if (normalized.equals(token)) {
                return new UnitParse(entry.getValue(), "");
            }
            if (normalized.startsWith(token + " ")) {
                String originalRest = remainder.strip().substring(Math.min(token.length(), remainder.strip().length())).strip();
                return new UnitParse(entry.getValue(), originalRest);
            }
        }
        return new UnitParse(MeasurementUnit.UNIT, remainder);
    }

    private static String stripConnectors(String text) {
        String cleaned = normalizeText(text);
        cleaned = cleaned.replaceFirst("^(of|de|del|od|s|sa)\\s+", "");
        return cleaned.strip();
    }

    private static CatalogItem findCatalogMatch(String ingredientText, List<CatalogItem> catalog) {
        if (ingredientText.isBlank() || catalog.isEmpty()) {
            return null;
        }
        String normalizedInput = normalizeText(ingredientText);

        // 1. Direct exact or substring match against canonical catalog names
        for (CatalogItem item : catalog) {
            String canonical = normalizeText(item.name());
            if (normalizedInput.equals(canonical)
                    || normalizedInput.contains(canonical)
                    || (normalizedInput.length() >= 4 && canonical.contains(normalizedInput))) {
                return item;
            }
        }

        // 2. Known multilingual culinary synonyms mapped to canonical catalog names
        for (Map.Entry<String, String> alias : MULTILINGUAL_ALIASES.entrySet()) {
            if (normalizedInput.contains(alias.getKey())) {
                String target = alias.getValue();
                for (CatalogItem item : catalog) {
                    if (normalizeText(item.name()).contains(target)) {
                        return item;
                    }
                }
            }
        }
        return null;
    }

    private static String normalizeText(String input) {
        if (input == null) {
            return "";
        }
        String decomposed = Normalizer.normalize(input, Normalizer.Form.NFD);
        return decomposed.replaceAll("\\p{M}+", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("\\s+", " ")
                .strip();
    }

    private static Map<String, MeasurementUnit> buildUnitPrefixes() {
        // Ordered longest-first so multi-word and longer tokens win over single-letter tokens like "g" or "l"
        Map<String, MeasurementUnit> map = new LinkedHashMap<>();
        map.put("cucharadas soperas", MeasurementUnit.TABLESPOON);
        map.put("cucharada sopera", MeasurementUnit.TABLESPOON);
        map.put("velike zlice", MeasurementUnit.TABLESPOON);
        map.put("velika zlica", MeasurementUnit.TABLESPOON);
        map.put("vel. zlice", MeasurementUnit.TABLESPOON);
        map.put("vel. zlica", MeasurementUnit.TABLESPOON);
        map.put("tablespoons", MeasurementUnit.TABLESPOON);
        map.put("tablespoon", MeasurementUnit.TABLESPOON);
        map.put("cucharadas", MeasurementUnit.TABLESPOON);
        map.put("cucharada", MeasurementUnit.TABLESPOON);
        map.put("zlice", MeasurementUnit.TABLESPOON);
        map.put("zlica", MeasurementUnit.TABLESPOON);
        map.put("tbsp", MeasurementUnit.TABLESPOON);

        map.put("male zlice", MeasurementUnit.TEASPOON);
        map.put("mala zlica", MeasurementUnit.TEASPOON);
        map.put("cucharaditas", MeasurementUnit.TEASPOON);
        map.put("cucharadita", MeasurementUnit.TEASPOON);
        map.put("teaspoons", MeasurementUnit.TEASPOON);
        map.put("teaspoon", MeasurementUnit.TEASPOON);
        map.put("zlicice", MeasurementUnit.TEASPOON);
        map.put("zlicica", MeasurementUnit.TEASPOON);
        map.put("tsp", MeasurementUnit.TEASPOON);

        map.put("kilograms", MeasurementUnit.KILOGRAM);
        map.put("kilogramos", MeasurementUnit.KILOGRAM);
        map.put("kilograma", MeasurementUnit.KILOGRAM);
        map.put("kilogram", MeasurementUnit.KILOGRAM);
        map.put("kilogramo", MeasurementUnit.KILOGRAM);
        map.put("kg", MeasurementUnit.KILOGRAM);

        map.put("milliliters", MeasurementUnit.MILLILITER);
        map.put("milliliter", MeasurementUnit.MILLILITER);
        map.put("mililitros", MeasurementUnit.MILLILITER);
        map.put("mililitro", MeasurementUnit.MILLILITER);
        map.put("ml", MeasurementUnit.MILLILITER);

        map.put("liters", MeasurementUnit.LITER);
        map.put("liter", MeasurementUnit.LITER);
        map.put("litros", MeasurementUnit.LITER);
        map.put("litro", MeasurementUnit.LITER);
        map.put("l", MeasurementUnit.LITER);

        map.put("grams", MeasurementUnit.GRAM);
        map.put("gramos", MeasurementUnit.GRAM);
        map.put("grama", MeasurementUnit.GRAM);
        map.put("gramo", MeasurementUnit.GRAM);
        map.put("gram", MeasurementUnit.GRAM);
        map.put("gr", MeasurementUnit.GRAM);
        map.put("g", MeasurementUnit.GRAM);

        map.put("unidades", MeasurementUnit.UNIT);
        map.put("unidad", MeasurementUnit.UNIT);
        map.put("komada", MeasurementUnit.UNIT);
        map.put("units", MeasurementUnit.UNIT);
        map.put("unit", MeasurementUnit.UNIT);
        map.put("kom", MeasurementUnit.UNIT);
        map.put("pcs", MeasurementUnit.UNIT);
        return map;
    }

    private static Map<String, String> buildAliases() {
        Map<String, String> aliases = new LinkedHashMap<>();
        aliases.put("maslinov", "olive oil");
        aliases.put("aceite de oliva", "olive oil");
        aliases.put("olive oil", "olive oil");
        aliases.put("jaja", "whole egg");
        aliases.put("jaje", "whole egg");
        aliases.put("huevo", "whole egg");
        aliases.put("egg", "whole egg");
        aliases.put("krumpir", "potato");
        aliases.put("patata", "potato");
        aliases.put("potato", "potato");
        aliases.put("luk", "yellow onion");
        aliases.put("cebolla", "yellow onion");
        aliases.put("onion", "yellow onion");
        aliases.put("pilec", "chicken breast");
        aliases.put("pechuga", "chicken breast");
        aliases.put("chicken", "chicken breast");
        aliases.put("riza", "basmati rice");
        aliases.put("arroz", "basmati rice");
        aliases.put("rice", "basmati rice");
        aliases.put("mrkv", "carrot");
        aliases.put("zanahoria", "carrot");
        aliases.put("carrot", "carrot");
        aliases.put("mlijek", "whole milk");
        aliases.put("leche", "whole milk");
        aliases.put("milk", "whole milk");
        aliases.put("brasn", "bread flour");
        aliases.put("harina", "bread flour");
        aliases.put("flour", "bread flour");
        aliases.put("cesnjak", "garlic");
        aliases.put("ajo", "garlic");
        aliases.put("garlic", "garlic");
        aliases.put("rajcic", "plum tomato");
        aliases.put("tomate", "plum tomato");
        aliases.put("tomato", "plum tomato");
        aliases.put("leca", "lentils");
        aliases.put("lenteja", "lentils");
        aliases.put("lentil", "lentils");
        aliases.put("sol", "sea salt");
        aliases.put("sal", "sea salt");
        aliases.put("salt", "sea salt");
        aliases.put("zob", "rolled whole oats");
        aliases.put("avena", "rolled whole oats");
        aliases.put("oat", "rolled whole oats");
        return aliases;
    }

    private record QuantityParse(BigDecimal quantity, String remainder) {
    }

    private record UnitParse(MeasurementUnit unit, String remainder) {
    }
}
