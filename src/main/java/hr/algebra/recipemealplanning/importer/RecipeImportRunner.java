package hr.algebra.recipemealplanning.importer;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/** Startup trigger. Off in tests via app.import.enabled=false; a network failure never blocks boot. */
@Component
public class RecipeImportRunner implements ApplicationRunner {

    private final RecipeImportService recipeImportService;
    private final boolean enabled;
    private final int limit;

    public RecipeImportRunner(RecipeImportService recipeImportService,
                              @Value("${app.import.enabled:false}") boolean enabled,
                              @Value("${app.import.limit:40}") int limit) {
        this.recipeImportService = recipeImportService;
        this.enabled = enabled;
        this.limit = limit;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!enabled) {
            return;
        }
        try {
            recipeImportService.importFromCatalog(limit);
        } catch (RuntimeException exception) {
            org.slf4j.LoggerFactory.getLogger(getClass())
                    .warn("Recipe import skipped: {}", exception.toString());
        }
    }
}
