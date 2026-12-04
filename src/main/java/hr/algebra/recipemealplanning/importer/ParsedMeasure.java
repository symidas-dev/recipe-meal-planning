package hr.algebra.recipemealplanning.importer;

import hr.algebra.recipemealplanning.domain.enums.MeasurementUnit;

import java.math.BigDecimal;

public record ParsedMeasure(BigDecimal amount, MeasurementUnit unit) {
}
