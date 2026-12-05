package hr.algebra.recipemealplanning.importer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Outbound adapter for TheMealDB. Only this class knows the wire format. */
@Component
public class TheMealDbCatalogAdapter implements RecipeCatalogPort {

    private static final Logger log = LoggerFactory.getLogger(TheMealDbCatalogAdapter.class);
    private static final List<String> CATEGORIES = List.of(
            "Chicken", "Beef", "Pasta", "Seafood", "Vegetarian", "Breakfast", "Dessert", "Side");
    private static final int SERVINGS_ASSUMED_BY_CATALOG = 4;

    private final RestClient restClient;
    private final JsonMapper jsonMapper = JsonMapper.builder().build();

    public TheMealDbCatalogAdapter(@Qualifier("importRestClient") RestClient restClient, ImportProperties properties) {
        String base = properties.apiBase();
        this.restClient = restClient.mutate().baseUrl(base.endsWith("/") ? base : base + "/").build();
    }

    @Override
    public String source() {
        return "themealdb";
    }

    @Override
    public List<CatalogRecipe> fetch(int limit) {
        Map<String, String> mealIds = new LinkedHashMap<>();
        for (String category : CATEGORIES) {
            if (mealIds.size() >= limit) {
                break;
            }
            try {
                for (JsonNode summary : array(getJson("filter.php?c=" + category), "meals")) {
                    mealIds.putIfAbsent(text(summary, "idMeal"), text(summary, "strMeal"));
                    if (mealIds.size() >= limit) {
                        break;
                    }
                }
            } catch (RuntimeException exception) {
                log.warn("Skipping category {}: {}", category, exception.toString());
            }
        }

        List<CatalogRecipe> recipes = new ArrayList<>();
        for (String mealId : mealIds.keySet()) {
            try {
                CatalogRecipe recipe = lookup(mealId);
                if (recipe != null) {
                    recipes.add(recipe);
                }
            } catch (RuntimeException exception) {
                log.warn("Skipping meal {}: {}", mealId, exception.toString());
            }
        }
        return recipes;
    }

    private CatalogRecipe lookup(String mealId) {
        List<JsonNode> meals = array(getJson("lookup.php?i=" + mealId), "meals");
        if (meals.isEmpty()) {
            return null;
        }
        JsonNode meal = meals.get(0);

        List<CatalogIngredient> ingredients = new ArrayList<>();
        for (int index = 1; index <= 20; index++) {
            String name = text(meal, "strIngredient" + index);
            if (!name.isBlank()) {
                ingredients.add(new CatalogIngredient(name, text(meal, "strMeasure" + index)));
            }
        }

        String instructions = text(meal, "strInstructions")
                .replace("\r\n", "\n")
                .replace("\r", "\n")
                .strip();

        return new CatalogRecipe(
                mealId,
                text(meal, "strMeal"),
                instructions,
                SERVINGS_ASSUMED_BY_CATALOG,
                0,
                0,
                nullIfBlank(text(meal, "strMealThumb")),
                ingredients
        );
    }

    private JsonNode getJson(String path) {
        try {
            return jsonMapper.readTree(restClient.get().uri(path).retrieve().body(String.class));
        } catch (RestClientResponseException ex) {
            throw new IllegalStateException("HTTP " + ex.getStatusCode().value() + " for " + path, ex);
        } catch (RestClientException ex) {
            throw new IllegalStateException("Network failure for " + path, ex);
        }
    }

    private List<JsonNode> array(JsonNode root, String field) {
        JsonNode node = root.path(field);
        if (node.isArray()) {
            List<JsonNode> values = new ArrayList<>();
            node.forEach(values::add);
            return values;
        }
        return List.of();
    }

    private String text(JsonNode node, String field) {
        JsonNode value = node.path(field);
        return value.isNull() ? "" : value.asString("").strip();
    }

    private String nullIfBlank(String value) {
        return value.isBlank() ? null : value;
    }
}
