package hr.algebra.recipemealplanning.service;

import hr.algebra.recipemealplanning.domain.entity.RawIngredient;
import hr.algebra.recipemealplanning.domain.entity.TheoreticalIngredient;
import hr.algebra.recipemealplanning.domain.enums.InventoryStatus;
import hr.algebra.recipemealplanning.domain.model.Barcode;
import hr.algebra.recipemealplanning.domain.service.PantryInventoryService;
import hr.algebra.recipemealplanning.dto.PantryBatchCommand;
import hr.algebra.recipemealplanning.repository.RawIngredientRepository;
import hr.algebra.recipemealplanning.repository.TheoreticalIngredientRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

@Service
@Transactional
public class PantryService {

    private final RawIngredientRepository rawIngredientRepository;
    private final TheoreticalIngredientRepository theoreticalIngredientRepository;
    private final PantryInventoryService pantryInventoryDomainService;

    public PantryService(
            RawIngredientRepository rawIngredientRepository,
            TheoreticalIngredientRepository theoreticalIngredientRepository,
            PantryInventoryService pantryInventoryDomainService) {
        this.rawIngredientRepository = Objects.requireNonNull(rawIngredientRepository, "rawIngredientRepository must not be null");
        this.theoreticalIngredientRepository = Objects.requireNonNull(theoreticalIngredientRepository, "theoreticalIngredientRepository must not be null");
        this.pantryInventoryDomainService = Objects.requireNonNull(pantryInventoryDomainService, "pantryInventoryDomainService must not be null");
    }

    public RawIngredient addBatch(PantryBatchCommand command) {
        Objects.requireNonNull(command, "command must not be null");

        TheoreticalIngredient ingredient = theoreticalIngredientRepository
                .findById(Objects.requireNonNull(command.theoreticalIngredientId(), "theoreticalIngredientId must not be null"))
                .orElseThrow(() -> new IllegalArgumentException("Unknown canonical ingredient: " + command.theoreticalIngredientId()));
        if (!ingredient.isActive()) {
            throw new IllegalArgumentException("Canonical ingredient is inactive: " + ingredient.getCanonicalName());
        }

        BigDecimal initialGrams = Objects.requireNonNull(command.initialGrams(), "initialGrams must not be null");
        if (initialGrams.signum() <= 0) {
            throw new IllegalArgumentException("Initial mass must be positive.");
        }

        LocalDate purchaseDate = Objects.requireNonNull(command.purchaseDate(), "purchaseDate must not be null");
        String barcode = command.barcodeEan13() == null || command.barcodeEan13().isBlank()
                ? null
                : Barcode.of(command.barcodeEan13()).value();

        InventoryStatus status = rawIngredientRepository.findActiveBatch(ingredient).isPresent()
                ? InventoryStatus.QUEUED
                : InventoryStatus.ACTIVE;

        RawIngredient batch = new RawIngredient(
                ingredient,
                command.brandName(),
                barcode,
                purchaseDate,
                initialGrams,
                ingredient.getNominalNutritionPer100g(),
                status
        );
        return rawIngredientRepository.save(batch);
    }

    public void switchActiveBatch(Long currentlyActiveBatchId, Long targetQueuedBatchId) {
        RawIngredient currentlyActiveBatch = rawIngredientRepository.findById(currentlyActiveBatchId)
                .orElseThrow(() -> new IllegalArgumentException("Active pantry batch not found: " + currentlyActiveBatchId));
        RawIngredient targetQueuedBatch = rawIngredientRepository.findById(targetQueuedBatchId)
                .orElseThrow(() -> new IllegalArgumentException("Target queued batch not found: " + targetQueuedBatchId));

        pantryInventoryDomainService.switchActiveBatch(currentlyActiveBatch, targetQueuedBatch);

        rawIngredientRepository.save(currentlyActiveBatch);
        rawIngredientRepository.save(targetQueuedBatch);
    }

    public List<RawIngredient> saveBatchesAtomically(List<RawIngredient> incomingPantryBatches) {
        Objects.requireNonNull(incomingPantryBatches, "incomingPantryBatches list must not be null");
        return rawIngredientRepository.saveAll(incomingPantryBatches);
    }
}
