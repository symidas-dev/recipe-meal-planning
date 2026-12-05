package hr.algebra.recipemealplanning.importer;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/** Startup trigger. Off in tests via app.import.enabled=false; a network failure never blocks boot. */
@Component
public class RecipeImportRunner implements ApplicationRunner {

    private final RecipeImportService recipeImportService;
    private final ImportProperties properties;

    public RecipeImportRunner(RecipeImportService recipeImportService, ImportProperties properties) {
        this.recipeImportService = recipeImportService;
        this.properties = properties;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!properties.enabled()) {
            return;
        }
        try {
            recipeImportService.importFromCatalog(properties.limit());
        } catch (RuntimeException exception) {
            org.slf4j.LoggerFactory.getLogger(getClass())
                    .warn("Recipe import skipped: {}", exception.toString());
        }
    }
}
