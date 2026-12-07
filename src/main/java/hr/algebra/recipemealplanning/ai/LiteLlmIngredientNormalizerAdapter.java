package hr.algebra.recipemealplanning.ai;

import hr.algebra.recipemealplanning.domain.enums.MeasurementUnit;
import hr.algebra.recipemealplanning.dto.NormalizedIngredient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Outbound adapter for ingredient-line normalization via the LiteLLM pool bridge.
 */
@Component
@ConditionalOnProperty(name = "app.ai.stub", havingValue = "false", matchIfMissing = true)
public class LiteLlmIngredientNormalizerAdapter implements IngredientNormalizerPort {

    private static final JsonMapper JSON = JsonMapper.builder().build();
    private static final String UNUSABLE = "AI bridge returned an unusable ingredient normalization payload";

    private static final String SYSTEM_PROMPT_TEMPLATE = """
            You are a culinary ingredient normalizer for a meal-planning database.
            Active ingredient catalog (JSON):
            %s

            Allowed unit enum values: GRAM, KILOGRAM, MILLILITER, LITER, TEASPOON, TABLESPOON, UNIT.

            Worked example:
            Input line: "2 vel. žlice maslinovog ulja"
            Output: {"ingredients":[{"rawText":"2 vel. žlice maslinovog ulja","quantity":2,"unit":"TABLESPOON","ingredientId":12,"ingredientName":"olive oil","matched":true}]}

            Rules:
            - Output ONLY valid JSON (no prose, no markdown code fences) matching {"ingredients":[...]}.
            - Extract ONLY actual culinary ingredient lines from the text. Ignore navigation links, URLs, headings, cooking instructions, tips, comments, and footers.
            - Deduplicate: return each ingredient at most once (do not repeat ingredients mentioned again in the cooking steps).
            - For each extracted ingredient, include {"rawText": "<ingredient text>", "quantity": <number|null>, "unit": "<ENUM|null>", "ingredientId": <id|null>, "ingredientName": "<name|null>", "matched": <true|false>}.
            - ingredientId MUST be an integer ID from the active ingredient catalog above, or null if no catalog entry matches.
            - Imprecise or missing quantities ("al gusto", "to taste", "a pinch", "un puñado", "un poco", "un chorrito"): if the ingredient IS in the active catalog, still set matched=true and assign a sensible small culinary default (1 TEASPOON for salt/pepper/spices "al gusto" or "a pinch", 30 GRAM for "un puñado" or "un poco" of herbs/vegetables/grains, 1 TABLESPOON for "un chorrito" of oil/liquid).
            - NEVER invent ingredients or IDs. If missing from the catalog, set matched=false, ingredientId=null, ingredientName=null, quantity=null, unit=null.
            - quantity must be a positive number when matched=true, and unit must be one of the allowed enum values.
            """;

    private final RestClient restClient;
    private final String completionsUrl;
    private final String model;
    private final String apiKey;
    private final int maxTokens;

    public LiteLlmIngredientNormalizerAdapter(@Qualifier("aiRestClient") RestClient restClient, AiProperties properties) {
        String base = properties.baseUrl();
        this.completionsUrl = (base.endsWith("/") ? base.substring(0, base.length() - 1) : base) + "/chat/completions";
        this.model = properties.model();
        this.apiKey = properties.apiKey();
        this.maxTokens = properties.maxTokens();
        this.restClient = restClient;
    }

    @Override
    public List<NormalizedIngredient> normalize(List<String> rawLines, List<CatalogItem> catalog) {
        if (rawLines == null || rawLines.isEmpty()) {
            return List.of();
        }
        try {
            String body = restClient.post()
                    .uri(completionsUrl)
                    .header("Authorization", "Bearer " + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(requestBody(model, maxTokens, rawLines, catalog))
                    .retrieve()
                    .body(String.class);
            return parseAndValidate(contentOf(body), rawLines, catalog);
        } catch (RestClientResponseException ex) {
            throw new IllegalStateException("HTTP " + ex.getStatusCode().value() + " from AI bridge", ex);
        } catch (RestClientException ex) {
            throw new IllegalStateException("AI bridge request failed", ex);
        }
    }

    static String requestBody(String model, int maxTokens, List<String> rawLines, List<CatalogItem> catalog) {
        String catalogJson = JSON.writeValueAsString(catalog == null ? List.of() : catalog);
        String systemPrompt = SYSTEM_PROMPT_TEMPLATE.formatted(catalogJson);

        StringBuilder userPrompt = new StringBuilder("Normalize these ingredient lines:\n");
        for (int i = 0; i < rawLines.size(); i++) {
            userPrompt.append(i + 1).append(". ").append(rawLines.get(i)).append('\n');
        }

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", model);
        body.put("temperature", 0.1);
        body.put("max_tokens", maxTokens);
        body.put("response_format", Map.of("type", "json_object"));
        body.put("messages", List.of(
                Map.of("role", "system", "content", systemPrompt),
                Map.of("role", "user", "content", userPrompt.toString())));
        return JSON.writeValueAsString(body);
    }

    static String contentOf(String responseBody) {
        JsonNode root = readTreeOrFail(responseBody);
        JsonNode choice = root.path("choices").path(0);
        JsonNode content = choice.path("message").path("content");
        if (!content.isString() || content.asString().isBlank()) {
            if ("length".equals(choice.path("finish_reason").asString(""))) {
                throw new IllegalStateException("AI bridge ran out of tokens (finish_reason=length)");
            }
            throw new IllegalStateException(UNUSABLE);
        }
        return content.asString();
    }

    static List<NormalizedIngredient> parseAndValidate(String rawContent, List<String> rawLines, List<CatalogItem> catalog) {
        JsonNode root = readTreeOrFail(stripFences(rawContent));
        JsonNode array = root.path("ingredients");
        if (!array.isArray()) {
            throw new IllegalStateException(UNUSABLE);
        }

        Map<Long, String> catalogById = new LinkedHashMap<>();
        if (catalog != null) {
            for (CatalogItem item : catalog) {
                if (item != null && item.id() != null) {
                    catalogById.put(item.id(), item.name());
                }
            }
        }

        List<NormalizedIngredient> results = new ArrayList<>(array.size());
        for (int i = 0; i < array.size(); i++) {
            JsonNode node = array.get(i);
            if (node == null || !node.isObject()) {
                continue;
            }
            String fallback = i < rawLines.size() ? rawLines.get(i) : "";
            String rawText = node.path("rawText").asString("").strip();
            if (rawText.isEmpty()) {
                rawText = fallback == null ? "" : fallback.strip();
            }
            if (rawText.isEmpty()) {
                continue;
            }
            results.add(toValidatedItem(rawText, node, catalogById));
        }
        return results;
    }

    private static NormalizedIngredient toValidatedItem(String rawLine, JsonNode node, Map<Long, String> catalogById) {
        if (node == null || !node.isObject()) {
            return unmatched(rawLine);
        }
        boolean matched = node.path("matched").asBoolean(false);
        if (!matched) {
            return unmatched(rawLine);
        }

        Long ingredientId = parseId(node.path("ingredientId"));
        if (ingredientId == null || !catalogById.containsKey(ingredientId)) {
            return unmatched(rawLine);
        }

        BigDecimal quantity = parseQuantity(node.path("quantity"));
        if (quantity == null || quantity.compareTo(BigDecimal.ZERO) <= 0) {
            return unmatched(rawLine);
        }

        MeasurementUnit unit = parseUnit(node.path("unit"));
        if (unit == null) {
            return unmatched(rawLine);
        }

        return new NormalizedIngredient(
                rawLine,
                quantity,
                unit,
                ingredientId,
                catalogById.get(ingredientId),
                true);
    }

    private static NormalizedIngredient unmatched(String rawLine) {
        return new NormalizedIngredient(rawLine, null, null, null, null, false);
    }

    private static Long parseId(JsonNode node) {
        if (node.isIntegralNumber()) {
            return node.longValue();
        }
        if (node.isString()) {
            try {
                return Long.parseLong(node.asString().strip());
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        return null;
    }

    private static BigDecimal parseQuantity(JsonNode node) {
        if (node.isNumber()) {
            return node.decimalValue();
        }
        if (node.isString()) {
            try {
                return new BigDecimal(node.asString().strip().replace(',', '.'));
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        return null;
    }

    private static MeasurementUnit parseUnit(JsonNode node) {
        if (!node.isString()) {
            return null;
        }
        try {
            return MeasurementUnit.valueOf(node.asString().strip().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    private static JsonNode readTreeOrFail(String content) {
        JsonNode root;
        try {
            root = JSON.readTree(content);
        } catch (RuntimeException exception) {
            int open = content.indexOf('{');
            int close = content.lastIndexOf('}');
            if (open < 0 || close <= open) {
                throw new IllegalStateException(UNUSABLE, exception);
            }
            try {
                root = JSON.readTree(content.substring(open, close + 1));
            } catch (RuntimeException second) {
                throw new IllegalStateException(UNUSABLE, second);
            }
        }
        if (root == null || !root.isObject()) {
            throw new IllegalStateException(UNUSABLE);
        }
        return root;
    }

    private static String stripFences(String raw) {
        if (raw == null) {
            throw new IllegalStateException(UNUSABLE);
        }
        String content = raw.strip();
        if (!content.startsWith("```")) {
            return content;
        }
        int firstBreak = content.indexOf('\n');
        if (firstBreak < 0) {
            return "";
        }
        content = content.substring(firstBreak + 1);
        int lastFence = content.lastIndexOf("```");
        if (lastFence >= 0) {
            content = content.substring(0, lastFence);
        }
        return content.strip();
    }
}
