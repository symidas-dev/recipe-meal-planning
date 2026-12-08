package hr.algebra.recipemealplanning.web.api;

import hr.algebra.recipemealplanning.domain.entity.TheoreticalIngredient;
import hr.algebra.recipemealplanning.dto.IngredientCreateRequest;
import hr.algebra.recipemealplanning.dto.IngredientSummaryDTO;
import hr.algebra.recipemealplanning.service.IngredientCatalogService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST endpoint for quick-adding canonical ingredients to the catalog from the recipe form or API clients.
 */
@RestController
@RequestMapping("/api/v1/ingredients")
@Tag(name = "Ingredients")
@RequiredArgsConstructor
public class IngredientApiController {

    private final IngredientCatalogService ingredientCatalogService;

    @PostMapping
    @PreAuthorize("hasAnyRole('PLANNER','ADMIN')")
    public IngredientSummaryDTO quickCreate(@RequestBody(required = false) IngredientCreateRequest request) {
        String name = request == null ? null : request.name();
        TheoreticalIngredient saved = ingredientCatalogService.quickCreate(name);
        return new IngredientSummaryDTO(saved.getId(), saved.getDisplayName());
    }
}
