package hr.algebra.recipemealplanning.service;

import hr.algebra.recipemealplanning.domain.entity.RawIngredient;
import hr.algebra.recipemealplanning.domain.entity.TheoreticalIngredient;
import hr.algebra.recipemealplanning.domain.enums.InventoryStatus;
import hr.algebra.recipemealplanning.domain.model.NutritionalInformation;
import hr.algebra.recipemealplanning.domain.service.PantryInventoryService;
import hr.algebra.recipemealplanning.dto.PantryBatchCommand;
import hr.algebra.recipemealplanning.repository.RawIngredientRepository;
import hr.algebra.recipemealplanning.repository.TheoreticalIngredientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PantryServiceTest {

    private static final LocalDate PURCHASE_DATE = LocalDate.of(2026, 11, 1);

    @Mock
    private RawIngredientRepository rawIngredientRepository;

    @Mock
    private TheoreticalIngredientRepository theoreticalIngredientRepository;

    private PantryService pantryService;
    private TheoreticalIngredient rice;

    @BeforeEach
    void setUp() {
        pantryService = new PantryService(
                rawIngredientRepository,
                theoreticalIngredientRepository,
                new PantryInventoryService());
        rice = new TheoreticalIngredient(
                "Basmati rice",
                "GRAIN",
                new BigDecimal("0.85"),
                new NutritionalInformation(
                        new BigDecimal("365.00"),
                        new BigDecimal("7.10"),
                        new BigDecimal("80.00"),
                        new BigDecimal("0.90"))
        );
    }

    private PantryBatchCommand command(String barcode, BigDecimal grams) {
        return new PantryBatchCommand(6L, "SOS Basmati", barcode, PURCHASE_DATE, grams);
    }

    private void stubIngredientLookup() {
        when(theoreticalIngredientRepository.findById(any())).thenReturn(Optional.of(rice));
    }

    @Test
    @DisplayName("A batch of an ingredient without stock becomes the ACTIVE batch")
    void shouldCreateActiveBatchWhenNoActiveExists() {
        stubIngredientLookup();
        when(rawIngredientRepository.findActiveBatch(rice)).thenReturn(Optional.empty());
        when(rawIngredientRepository.save(any(RawIngredient.class))).thenAnswer(invocation -> invocation.getArgument(0));

        RawIngredient saved = pantryService.addBatch(command("8456789012345", new BigDecimal("1000.00")));

        assertThat(saved.getStatus()).isEqualTo(InventoryStatus.ACTIVE);
        assertThat(saved.getRemainingGrams()).isEqualByComparingTo("1000.00");
        assertThat(saved.getInitialGrams()).isEqualByComparingTo("1000.00");
        assertThat(saved.getBarcodeEan13()).isEqualTo("8456789012345");
        assertThat(saved.getNutritionPer100g()).isEqualTo(rice.getNominalNutritionPer100g());
    }

    @Test
    @DisplayName("A second batch of an ingredient with an ACTIVE batch enters the FIFO queue")
    void shouldQueueBatchWhenActiveExists() {
        stubIngredientLookup();
        when(rawIngredientRepository.findActiveBatch(rice)).thenReturn(Optional.of(
                new RawIngredient(
                        rice,
                        "Sundari",
                        null,
                        PURCHASE_DATE.minusDays(10),
                        new BigDecimal("1000.00"),
                        rice.getNominalNutritionPer100g(),
                        InventoryStatus.ACTIVE)));
        when(rawIngredientRepository.save(any(RawIngredient.class))).thenAnswer(invocation -> invocation.getArgument(0));

        RawIngredient saved = pantryService.addBatch(command(null, new BigDecimal("500.00")));

        assertThat(saved.getStatus()).isEqualTo(InventoryStatus.QUEUED);
        assertThat(saved.getBarcodeEan13()).isNull();
    }

    @Test
    @DisplayName("An unknown canonical ingredient is rejected")
    void shouldRejectUnknownIngredient() {
        when(theoreticalIngredientRepository.findById(any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> pantryService.addBatch(command(null, BigDecimal.TEN)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Unknown canonical ingredient");
        verify(rawIngredientRepository, never()).save(any());
    }

    @Test
    @DisplayName("An inactive canonical ingredient is rejected")
    void shouldRejectInactiveIngredient() {
        rice.deactivate();
        stubIngredientLookup();

        assertThatThrownBy(() -> pantryService.addBatch(command(null, BigDecimal.TEN)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("inactive");
        verify(rawIngredientRepository, never()).save(any());
    }

    @Test
    @DisplayName("An invalid GS1 check digit is rejected before persisting")
    void shouldRejectInvalidBarcode() {
        stubIngredientLookup();

        assertThatThrownBy(() -> pantryService.addBatch(command("1234567890123", BigDecimal.TEN)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("check digit");
        verify(rawIngredientRepository, never()).save(any());
    }

    @Test
    @DisplayName("A non-positive initial mass is rejected")
    void shouldRejectNonPositiveMass() {
        stubIngredientLookup();

        assertThatThrownBy(() -> pantryService.addBatch(command(null, BigDecimal.ZERO)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("positive");
        verify(rawIngredientRepository, never()).save(any());
    }
}
