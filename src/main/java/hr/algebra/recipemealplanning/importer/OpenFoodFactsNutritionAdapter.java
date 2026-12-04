package hr.algebra.recipemealplanning.importer;

import hr.algebra.recipemealplanning.domain.model.NutritionalInformation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

/**
 * Keyless nutrition lookup against Open Food Facts (search-a-licious).
 * Results are branded products, so a product is accepted only when its name is a plausible
 * match for the ingredient; otherwise the ingredient stays "pending" instead of taking bad data.
 */
@Component
public class OpenFoodFactsNutritionAdapter implements IngredientNutritionPort {

    private static final Logger log = LoggerFactory.getLogger(OpenFoodFactsNutritionAdapter.class);
    private static final Set<String> STOP_WORDS = Set.of("with", "and", "the", "of", "in", "a", "an", "raw", "fresh");

    private final HttpClient httpClient;
    private final JsonMapper jsonMapper = JsonMapper.builder().build();
    private final String searchUrl;

    public OpenFoodFactsNutritionAdapter(
            @Value("${app.import.nutrition-api:https://search.openfoodfacts.org/search}") String searchUrl) {
        this.searchUrl = searchUrl;
        this.httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();
    }

    @Override
    public Optional<NutritionalInformation> lookupPer100g(String ingredientName) {
        String query = ingredientName == null ? "" : ingredientName.strip();
        if (query.isEmpty()) {
            return Optional.empty();
        }
        String url = searchUrl
                + (searchUrl.contains("?") ? "&" : "?")
                + "q=" + URLEncoder.encode(query, StandardCharsets.UTF_8)
                + "&page_size=5&fields=product_name,nutriments";
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(6))
                .GET()
                .build();
        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                return Optional.empty();
            }
            JsonNode hits = jsonMapper.readTree(response.body()).path("hits");
            for (JsonNode hit : hits) {
                String productName = hit.path("product_name").asString("");
                if (!isPlausibleIngredient(query, productName)) {
                    continue;
                }
                JsonNode nutrients = hit.path("nutriments");
                BigDecimal calories = decimal(nutrients, "energy-kcal_100g");
                BigDecimal protein = decimal(nutrients, "proteins_100g");
                BigDecimal carbohydrates = decimal(nutrients, "carbohydrates_100g");
                BigDecimal fat = decimal(nutrients, "fat_100g");
                // Reject products whose macros cannot describe 100 g of food, then keep values inside column limits.
                if (calories.signum() <= 0 || protein.add(carbohydrates).add(fat).compareTo(new BigDecimal("105")) > 0) {
                    continue;
                }
                return Optional.of(new NutritionalInformation(
                        clamp(calories, new BigDecimal("900")),
                        clamp(protein, new BigDecimal("100")),
                        clamp(carbohydrates, new BigDecimal("100")),
                        clamp(fat, new BigDecimal("100"))
                ));
            }
            return Optional.empty();
        } catch (IOException exception) {
            log.debug("Nutrition lookup failed for '{}': {}", query, exception.toString());
            return Optional.empty();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            return Optional.empty();
        }
    }

    private static BigDecimal clamp(BigDecimal value, BigDecimal maximum) {
        return value.min(maximum).max(BigDecimal.ZERO);
    }

    private BigDecimal decimal(JsonNode node, String field) {
        JsonNode value = node.path(field);
        return value.isNumber() ? value.decimalValue() : BigDecimal.ZERO;
    }

    /** Package-visible so the acceptance rule is testable without the network. */
    static boolean isPlausibleIngredient(String query, String productName) {
        Set<String> queryTokens = tokens(query);
        Set<String> productTokens = tokens(productName);
        if (queryTokens.isEmpty() || productTokens.isEmpty() || productName.contains(",")) {
            return false;
        }
        // A product may qualify the ingredient by one word ("free range eggs"), not by a whole label.
        if (productTokens.size() - queryTokens.size() > 1) {
            return false;
        }
        return productTokens.containsAll(queryTokens);
    }

    private static Set<String> tokens(String text) {
        Set<String> tokens = new LinkedHashSet<>();
        for (String raw : text.toLowerCase(Locale.ROOT).split("[^a-z0-9]+")) {
            String token = raw.strip();
            if (token.length() < 2 || STOP_WORDS.contains(token)) {
                continue;
            }
            token = token.endsWith("s") && token.length() > 3 ? token.substring(0, token.length() - 1) : token;
            tokens.add(token);
        }
        return tokens;
    }
}
