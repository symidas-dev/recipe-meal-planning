package hr.algebra.recipemealplanning.service;

import hr.algebra.recipemealplanning.domain.entity.TheoreticalIngredient;
import hr.algebra.recipemealplanning.repository.TheoreticalIngredientRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Service
@Transactional
public class IngredientCatalogService {

    private final TheoreticalIngredientRepository ingredientRepository;

    public IngredientCatalogService(TheoreticalIngredientRepository ingredientRepository) {
        this.ingredientRepository = Objects.requireNonNull(ingredientRepository, "ingredientRepository must not be null");
    }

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
}
