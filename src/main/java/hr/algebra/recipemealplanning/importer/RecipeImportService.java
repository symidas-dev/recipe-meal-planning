package hr.algebra.recipemealplanning.importer;

import hr.algebra.recipemealplanning.domain.model.RecipeProvenance;
import hr.algebra.recipemealplanning.dto.RecipeCreateCommand;
import hr.algebra.recipemealplanning.dto.RecipeItemCommand;
import hr.algebra.recipemealplanning.repository.RecipeRepository;
import hr.algebra.recipemealplanning.service.RecipeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Use case: pull every configured public catalog into the cookbook once, idempotently.
 * New catalogs are added as adapters of {@link RecipeCatalogPort}; this service stays closed.
 */
@Service
public class RecipeImportService {

    public record ImportSummary(int fetched, int imported, int skipped, int failed) {
    }

    private static final Logger log = LoggerFactory.getLogger(RecipeImportService.class);

    private final List<RecipeCatalogPort> catalogPorts;
    private final IngredientCatalogResolver ingredientResolver;
    private final RecipeService recipeService;
    private final RecipeRepository recipeRepository;

    public RecipeImportService(List<RecipeCatalogPort> catalogPorts,
                               IngredientCatalogResolver ingredientResolver,
                               RecipeService recipeService,
                               RecipeRepository recipeRepository) {
        this.catalogPorts = List.copyOf(catalogPorts);
        this.ingredientResolver = ingredientResolver;
        this.recipeService = recipeService;
        this.recipeRepository = recipeRepository;
    }

    public ImportSummary importFromCatalog(int limit) {
        int fetched = 0;
        int imported = 0;
        int skipped = 0;
        int failed = 0;

        for (RecipeCatalogPort catalogPort : catalogPorts) {
            String source = catalogPort.source();
            long alreadyImported = recipeRepository.countByExternalSource(source);
            if (alreadyImported >= limit) {
                skipped += (int) alreadyImported;
                log.info("Catalog '{}' skipped, {} recipes already present", source, alreadyImported);
                continue;
            }

            for (CatalogRecipe catalogRecipe : catalogPort.fetch(limit)) {
                fetched++;
                if (recipeRepository.existsByExternalSourceAndExternalId(source, catalogRecipe.externalId())) {
                    skipped++;
                } else if (importSingle(source, catalogRecipe)) {
                    imported++;
                } else {
                    failed++;
                }
            }
        }

        ImportSummary summary = new ImportSummary(fetched, imported, skipped, failed);
        log.info("Catalog import finished: {}", summary);
        return summary;
    }

    private boolean importSingle(String source, CatalogRecipe catalogRecipe) {
        try {
            List<RecipeItemCommand> items = catalogRecipe.ingredients().stream()
                    .map(ingredientResolver::resolve)
                    .map(resolved -> RecipeItemCommand.ofCanonical(
                            resolved.ingredient().getId(), resolved.amount(), resolved.unit()))
                    .toList();
            if (items.isEmpty()) {
                return false;
            }

            recipeService.registerImportedRecipe(
                    new RecipeCreateCommand(
                            catalogRecipe.title(),
                            catalogRecipe.instructions(),
                            catalogRecipe.referenceServings(),
                            catalogRecipe.prepTimeMinutes(),
                            catalogRecipe.cookTimeMinutes(),
                            items
                    ),
                    new RecipeProvenance(source, catalogRecipe.externalId(), catalogRecipe.imageUrl())
            );
            return true;
        } catch (RuntimeException exception) {
            log.warn("Could not import '{}': {}", catalogRecipe.title(), exception.toString());
            return false;
        }
    }
}
