package hr.algebra.recipemealplanning.web;

import hr.algebra.recipemealplanning.dto.PantryBatchCommand;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
public class PantryBatchForm {

    @NotNull(message = "Choose a canonical ingredient.")
    private Long theoreticalIngredientId;

    @NotBlank(message = "Brand name is required.")
    @Size(max = 120, message = "Brand name must be at most 120 characters.")
    private String brandName;

    @Pattern(regexp = "^$|^\\d{13}$", message = "EAN-13 must be exactly 13 digits.")
    private String barcodeEan13;

    @NotNull(message = "Purchase date is required.")
    @PastOrPresent(message = "Purchase date cannot be in the future.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate purchaseDate;

    @NotNull(message = "Initial mass is required.")
    @DecimalMin(value = "1.00", message = "Initial mass must be at least 1 g.")
    @Digits(integer = 6, fraction = 2, message = "Initial mass allows at most 2 decimals.")
    private BigDecimal initialGrams;

    public PantryBatchCommand toCommand() {
        return new PantryBatchCommand(
                theoreticalIngredientId,
                brandName,
                barcodeEan13,
                purchaseDate,
                initialGrams
        );
    }
}
