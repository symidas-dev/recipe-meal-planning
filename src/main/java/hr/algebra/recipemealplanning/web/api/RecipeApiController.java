package hr.algebra.recipemealplanning.web.api;

import hr.algebra.recipemealplanning.dto.PageResponse;
import hr.algebra.recipemealplanning.dto.RecipeCreateCommand;
import hr.algebra.recipemealplanning.dto.RecipeResponseDTO;
import hr.algebra.recipemealplanning.service.RecipeService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

import static org.springframework.http.HttpStatus.NO_CONTENT;

/**
 * REST surface of the recipe aggregate. Roles are enforced on the write verbs before the body is read, so a
 * viewer gets 403 without paying for deserialization.
 */
@RestController
@RequestMapping("/api/v1/recipes")
@Tag(name = "Recipes")
@RequiredArgsConstructor
public class RecipeApiController {

    private final RecipeService recipeService;

    @GetMapping
    public PageResponse<RecipeResponseDTO> list(
            @PageableDefault(size = 12, sort = "title") Pageable pageable) {
        return PageResponse.of(recipeService.listActiveCookbook(pageable));
    }

    @GetMapping("/{id}")
    public RecipeResponseDTO get(@PathVariable("id") Long id) {
        return recipeService.getRecipeTechnicalSheet(id);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('PLANNER','ADMIN')")
    public ResponseEntity<RecipeResponseDTO> create(@Valid @RequestBody RecipeCreateCommand command) {
        RecipeResponseDTO created = recipeService.registerNewRecipe(command);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('PLANNER','ADMIN')")
    public RecipeResponseDTO update(
            @PathVariable("id") Long id,
            @Valid @RequestBody RecipeCreateCommand command) {
        return recipeService.updateRecipe(id, command);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('PLANNER','ADMIN')")
    @ResponseStatus(NO_CONTENT)
    public void archive(@PathVariable("id") Long id) {
        recipeService.archiveRecipeFromCookbook(id);
    }
}
