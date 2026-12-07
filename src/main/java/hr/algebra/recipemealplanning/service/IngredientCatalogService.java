package hr.algebra.recipemealplanning.service;

import hr.algebra.recipemealplanning.domain.entity.TheoreticalIngredient;
import hr.algebra.recipemealplanning.domain.model.NutritionalInformation;
import hr.algebra.recipemealplanning.repository.TheoreticalIngredientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@Transactional
@RequiredArgsConstructor
public class IngredientCatalogService {

    private final TheoreticalIngredientRepository ingredientRepository;

    @PreAuthorize("hasRole('ADMIN')")
    public boolean toggleActive(Long ingredientId) {
        TheoreticalIngredient ingredient = ingredientRepository.findById(ingredientId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown ingredient: " + ingredientId));
        if (ingredient.isActive()) {
            ingredient.deactivate();
        } else {
            ingredient.activate();
        }
        return ingredient.isActive();
    }

    @PreAuthorize("hasAnyRole('PLANNER','ADMIN')")
    public TheoreticalIngredient quickCreate(String name) {
        String cleanName = name == null ? "" : name.strip().replaceAll("\\s+", " ");
        if (cleanName.length() < 2 || cleanName.length() > 150) {
            throw new IllegalArgumentException("Ingredient name must be between 2 and 150 characters.");
        }
        return ingredientRepository.findByCanonicalName(cleanName)
                .map(existing -> {
                    existing.activate();
                    return existing;
                })
                .orElseGet(() -> ingredientRepository.save(new TheoreticalIngredient(
                        cleanName,
                        "Custom",
                        new BigDecimal("1.00"),
                        new NutritionalInformation(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO))));
    }
}
