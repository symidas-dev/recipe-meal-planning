package hr.algebra.recipemealplanning.ai;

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
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Outbound adapter for the LiteLLM pool bridge on Tower. Only this class knows the wire format. */
@Component
public class LiteLlmMethodSuggestionAdapter implements RecipeMethodPort {

    private static final JsonMapper JSON = JsonMapper.builder().build();

    private static final String SYSTEM_PROMPT = """
            You are a professional chef writing a cooking-mode step list for a recipe app. Output ONLY valid JSON, no code fences, matching: {"prepMinutes": <int>, "cookMinutes": <int>, "steps": ["<step>", ...]}. Rules: 5 to 10 steps. Each step is one imperative action, at most 180 characters, understandable on its own (name the ingredient or pan), includes heat level, duration and a doneness cue where relevant. Use the same language as the recipe title. Do not invent ingredients missing from the list. Do not include numbering or markdown inside strings. Estimate prepMinutes and cookMinutes from the method. If a draft description is provided, rewrite its actions into the ordered steps without dropping distinct actions and without adding new ingredients.
            """;

    private static final String UNUSABLE = "AI bridge returned an unusable draft";
    private static final int MINUTES_CEILING = 600;
    private static final Pattern MINUTES_DIGITS = Pattern.compile("-?\\d+");

    private final HttpClient httpClient;
    private final String completionsUrl;
    private final String model;
    private final String apiKey;
    private final int maxTokens;

    public LiteLlmMethodSuggestionAdapter(
            @Value("${app.ai.base-url:http://tower:4043/v1}") String baseUrl,
            @Value("${app.ai.model:pool/auto}") String model,
            @Value("${app.ai.api-key:pool}") String apiKey,
            @Value("${app.ai.max-tokens:4000}") int maxTokens) {
        String trimmedBase = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        this.completionsUrl = trimmedBase + "/chat/completions";
        this.model = model;
        this.apiKey = apiKey;
        this.maxTokens = maxTokens;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
    }

    @Override
    public MethodSuggestion suggest(String title, int servings, List<String> ingredientLines, String draftInstructions) {
        HttpRequest request = HttpRequest.newBuilder(URI.create(completionsUrl))
                .timeout(Duration.ofSeconds(60))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(requestBody(model, maxTokens, title, servings, ingredientLines, draftInstructions)))
                .build();
        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() > 299) {
                throw new IllegalStateException("HTTP " + response.statusCode() + " from AI bridge");
            }
            return parseContent(contentOf(response.body()));
        } catch (IOException exception) {
            throw new IllegalStateException("AI bridge request failed", exception);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("AI bridge request interrupted", exception);
        }
    }

    /** Package-private for the wire-format test: model, budget and shape are this class's contract. */
    static String requestBody(String model, int maxTokens, String title, int servings,
                             List<String> ingredientLines, String draftInstructions) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", model);
        body.put("temperature", 0.2);
        // reasoning tokens count against this budget: too small and the draft comes back truncated
        body.put("max_tokens", maxTokens);
        body.put("response_format", Map.of("type", "json_object"));
        body.put("messages", List.of(
                Map.of("role", "system", "content", SYSTEM_PROMPT),
                Map.of("role", "user", "content", userPrompt(title, servings, ingredientLines, draftInstructions))));
        return JSON.writeValueAsString(body);
    }

    private static String userPrompt(String title, int servings, List<String> ingredientLines, String draftInstructions) {
        StringBuilder prompt = new StringBuilder()
                .append("Title: ").append(title).append('\n')
                .append("Servings: ").append(servings).append('\n')
                .append("Ingredients:\n");
        for (String line : ingredientLines) {
            prompt.append("- ").append(line).append('\n');
        }
        if (draftInstructions != null && !draftInstructions.isBlank()) {
            prompt.append("Draft description:\n").append(draftInstructions.strip());
        }
        return prompt.toString();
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

    /** Pure: no network, no Spring. Extracts the ordered steps and the estimated times from the model answer. */
    static MethodSuggestion parseContent(String raw) {
        JsonNode root = readTreeOrFail(stripFences(raw));

        JsonNode stepsNode = root.path("steps");
        if (!stepsNode.isArray()) {
            throw new IllegalStateException(UNUSABLE);
        }
        List<String> steps = new ArrayList<>();
        for (JsonNode node : stepsNode) {
            if (!node.isString()) {
                continue;
            }
            String step = normalizeStep(node.asString());
            if (!step.isEmpty()) {
                steps.add(step);
            }
        }
        if (steps.isEmpty()) {
            throw new IllegalStateException(UNUSABLE);
        }

        return new MethodSuggestion(
                steps,
                minutes(root.path("prepMinutes")),
                minutes(root.path("cookMinutes")));
    }

    private static JsonNode readTreeOrFail(String content) {
        JsonNode root;
        try {
            root = JSON.readTree(content);
        } catch (RuntimeException exception) {
            // models sometimes wrap the object in prose: retry on the outermost braces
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

    private static String normalizeStep(String step) {
        String clean = step.strip()
                .replaceFirst("^\\d+[.)]\\s*", "")
                .replaceFirst("^[-*•]\\s*", "")
                .replace("**", "")
                .replace("*", "")
                .replace("`", "");
        return clean.replaceAll("\\s+", " ").strip();
    }

    private static int minutes(JsonNode node) {
        double raw;
        if (node.isNumber()) {
            raw = node.doubleValue();
        } else if (node.isString()) {
            Matcher digits = MINUTES_DIGITS.matcher(node.asString());
            if (!digits.find()) {
                throw new IllegalStateException(UNUSABLE);
            }
            raw = Integer.parseInt(digits.group());
        } else {
            throw new IllegalStateException(UNUSABLE);
        }
        if (!Double.isFinite(raw)) {
            throw new IllegalStateException(UNUSABLE);
        }
        return Math.max(0, Math.min(MINUTES_CEILING, (int) Math.round(raw)));
    }
}
