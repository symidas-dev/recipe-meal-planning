package hr.algebra.recipemealplanning.importer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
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

    private final HttpClient httpClient;
    private final JsonMapper jsonMapper = JsonMapper.builder().build();
    private final String baseUrl;

    public TheMealDbCatalogAdapter(
            @Value("${app.import.api-base:https://www.themealdb.com/api/json/v1/1}") String baseUrl) {
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl : baseUrl + "/";
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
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
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + path))
                .timeout(Duration.ofSeconds(15))
                .GET()
                .build();
        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new IllegalStateException("HTTP " + response.statusCode() + " for " + request.uri());
            }
            return jsonMapper.readTree(response.body());
        } catch (IOException exception) {
            throw new IllegalStateException("Catalog request failed: " + request.uri(), exception);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Catalog request interrupted: " + request.uri(), exception);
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
