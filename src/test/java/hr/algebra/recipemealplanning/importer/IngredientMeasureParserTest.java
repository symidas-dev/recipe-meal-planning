package hr.algebra.recipemealplanning.importer;

import hr.algebra.recipemealplanning.domain.enums.MeasurementUnit;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class IngredientMeasureParserTest {

    private final IngredientMeasureParser parser = new IngredientMeasureParser();

    @Test
    void parsesWholeAndDecimalMass() {
        assertThat(parser.parse("200g")).isEqualTo(new ParsedMeasure(new BigDecimal("200.00"), MeasurementUnit.GRAM));
        assertThat(parser.parse("1.5 kg")).isEqualTo(new ParsedMeasure(new BigDecimal("1.50"), MeasurementUnit.KILOGRAM));
    }

    @Test
    void parsesFractionsAndMixedNumbers() {
        assertThat(parser.parse("1/2 tsp")).isEqualTo(new ParsedMeasure(new BigDecimal("0.50"), MeasurementUnit.TEASPOON));
        assertThat(parser.parse("1 1/2 tbsp")).isEqualTo(new ParsedMeasure(new BigDecimal("1.50"), MeasurementUnit.TABLESPOON));
    }

    @Test
    void convertsImperialAndCupMeasures() {
        assertThat(parser.parse("2 oz")).isEqualTo(new ParsedMeasure(new BigDecimal("56.70"), MeasurementUnit.GRAM));
        assertThat(parser.parse("1 lb")).isEqualTo(new ParsedMeasure(new BigDecimal("453.59"), MeasurementUnit.GRAM));
        assertThat(parser.parse("1 cup")).isEqualTo(new ParsedMeasure(new BigDecimal("236.59"), MeasurementUnit.MILLILITER));
    }

    @Test
    void fallsBackToUnitCountWhenMeasureIsMissingOrUncountable() {
        assertThat(parser.parse("")).isEqualTo(new ParsedMeasure(new BigDecimal("1.00"), MeasurementUnit.UNIT));
        assertThat(parser.parse("3 cloves")).isEqualTo(new ParsedMeasure(new BigDecimal("3.00"), MeasurementUnit.UNIT));
        assertThat(parser.parse("to taste")).isEqualTo(new ParsedMeasure(new BigDecimal("1.00"), MeasurementUnit.UNIT));
    }
}
