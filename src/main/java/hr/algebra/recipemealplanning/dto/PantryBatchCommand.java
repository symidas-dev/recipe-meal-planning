package hr.algebra.recipemealplanning.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PantryBatchCommand(
        Long theoreticalIngredientId,
        String brandName,
        String barcodeEan13,
        LocalDate purchaseDate,
        BigDecimal initialGrams
) {
}
