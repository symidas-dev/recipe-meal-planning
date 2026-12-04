package hr.algebra.recipemealplanning.importer;

import hr.algebra.recipemealplanning.domain.enums.MeasurementUnit;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Turns catalog measures ("1 1/2 cups", "200g", "2 tbsp") into a quantity the domain can consume.
 * Unrecognized measures fall back to a unit count rather than dropping the line.
 */
@Component
public class IngredientMeasureParser {

    private static final Pattern MIXED_NUMBER = Pattern.compile("^\\s*(\\d+)\\s+(\\d+)/(\\d+)");
    private static final Pattern FRACTION_NUMBER = Pattern.compile("^\\s*(\\d+)/(\\d+)");
    private static final Pattern DECIMAL_NUMBER = Pattern.compile("^\\s*(\\d+(?:[.,]\\d+)?)");

    private static final BigDecimal OUNCE_GRAMS = new BigDecimal("28.35");
    private static final BigDecimal POUND_GRAMS = new BigDecimal("453.59");
    private static final BigDecimal CUP_MILLILITERS = new BigDecimal("236.59");

    public ParsedMeasure parse(String rawMeasure) {
        String text = rawMeasure == null ? "" : rawMeasure
                .replace("\u00BD", " 1/2 ")
                .replace("\u00BC", " 1/4 ")
                .replace("\u00BE", " 3/4 ")
                .trim();

        BigDecimal amount = BigDecimal.ONE;
        Matcher mixed = MIXED_NUMBER.matcher(text);
        Matcher fraction = FRACTION_NUMBER.matcher(text);
        Matcher decimal = DECIMAL_NUMBER.matcher(text);
        String remainder = text;

        if (mixed.find()) {
            BigDecimal whole = new BigDecimal(mixed.group(1));
            amount = whole.add(new BigDecimal(mixed.group(2)).divide(new BigDecimal(mixed.group(3)), 4, RoundingMode.HALF_UP));
            remainder = text.substring(mixed.end());
        } else if (fraction.find()) {
            amount = new BigDecimal(fraction.group(1)).divide(new BigDecimal(fraction.group(2)), 4, RoundingMode.HALF_UP);
            remainder = text.substring(fraction.end());
        } else if (decimal.find()) {
            amount = new BigDecimal(decimal.group(1).replace(',', '.'));
            remainder = text.substring(decimal.end());
        }

        String unitText = remainder.toLowerCase().strip();
        MeasurementUnit unit = MeasurementUnit.UNIT;

        if (containsAny(unitText, "tablespoon", "tbsp", "tbs")) {
            unit = MeasurementUnit.TABLESPOON;
        } else if (containsAny(unitText, "teaspoon", "tsp")) {
            unit = MeasurementUnit.TEASPOON;
        } else if (containsAny(unitText, "kilogram", "kg")) {
            unit = MeasurementUnit.KILOGRAM;
        } else if (containsAny(unitText, "milliliter", "millilitre", "ml")) {
            unit = MeasurementUnit.MILLILITER;
        } else if (containsAny(unitText, "litre", "liter") || unitText.equals("l")) {
            unit = MeasurementUnit.LITER;
        } else if (containsAny(unitText, "gram") || unitText.equals("g")) {
            unit = MeasurementUnit.GRAM;
        } else if (containsAny(unitText, "cup")) {
            unit = MeasurementUnit.MILLILITER;
            amount = amount.multiply(CUP_MILLILITERS);
        } else if (containsAny(unitText, "ounce", "oz")) {
            unit = MeasurementUnit.GRAM;
            amount = amount.multiply(OUNCE_GRAMS);
        } else if (containsAny(unitText, "pound", "lb")) {
            unit = MeasurementUnit.GRAM;
            amount = amount.multiply(POUND_GRAMS);
        }

        amount = amount.max(new BigDecimal("0.01")).setScale(2, RoundingMode.HALF_UP);
        return new ParsedMeasure(amount, unit);
    }

    private boolean containsAny(String text, String... tokens) {
        for (String token : tokens) {
            if (text.contains(token)) {
                return true;
            }
        }
        return false;
    }
}
