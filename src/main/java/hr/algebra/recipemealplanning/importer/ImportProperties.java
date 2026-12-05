package hr.algebra.recipemealplanning.importer;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("app.import")
public record ImportProperties(boolean enabled, int limit, String nutritionApi, String apiBase) {
    public ImportProperties {
        limit = limit <= 0 ? 40 : limit;
        nutritionApi = nutritionApi == null || nutritionApi.isBlank()
                ? "https://search.openfoodfacts.org/search" : nutritionApi.strip();
        apiBase = apiBase == null || apiBase.isBlank()
                ? "https://www.themealdb.com/api/json/v1/1" : apiBase.strip();
    }
}
