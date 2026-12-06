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

    @NotNull(message = "{validation.pantry.ingredient.required}")
    private Long theoreticalIngredientId;

    @NotBlank(message = "{validation.pantry.brand.required}")
    @Size(max = 120, message = "{validation.pantry.brand.size}")
    private String brandName;

    @Pattern(regexp = "^$|^\\d{13}$", message = "{validation.pantry.barcode.pattern}")
    private String barcodeEan13;

    @NotNull(message = "{validation.pantry.purchaseDate.required}")
    @PastOrPresent(message = "{validation.pantry.purchaseDate.pastOrPresent}")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate purchaseDate;

    @NotNull(message = "{validation.pantry.initialGrams.required}")
    @DecimalMin(value = "1.00", message = "{validation.pantry.initialGrams.min}")
    @Digits(integer = 6, fraction = 2, message = "{validation.pantry.initialGrams.digits}")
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
