package hr.algebra.recipemealplanning.web.api;

import hr.algebra.recipemealplanning.ai.AiProperties;
import hr.algebra.recipemealplanning.ai.MethodSuggestion;
import hr.algebra.recipemealplanning.ai.RecipeMethodPort;
import hr.algebra.recipemealplanning.dto.MethodSuggestionRequest;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Locale;

/**
 * Exposes the AI method assistant of the recipe form. Failure modes mirror the HTML endpoint: 503 when the
 * feature is switched off, 400 on unusable input, 502 when the bridge fails.
 */
@RestController
@RequestMapping("/api/v1/ai")
@Tag(name = "AI assistant")
@RequiredArgsConstructor
public class AiApiController {

    private static final Logger log = LoggerFactory.getLogger(AiApiController.class);

    private final AiProperties aiProperties;
    private final RecipeMethodPort recipeMethodPort;
    private final MessageSource messageSource;

    @PostMapping("/method-suggestions")
    @PreAuthorize("hasAnyRole('PLANNER','ADMIN')")
    public ResponseEntity<Object> suggest(@RequestBody MethodSuggestionRequest request, Locale locale) {
        if (!aiProperties.enabled()) {
            return problem(HttpStatus.SERVICE_UNAVAILABLE, "api.error.unavailable", locale);
        }

        String title = request.title() == null ? "" : request.title().strip();
        if (title.isEmpty()) {
            return problem(HttpStatus.BAD_REQUEST, "api.error.missingTitle", locale);
        }
        List<String> ingredientLines = request.ingredientLines().stream()
                .filter(line -> line != null && !line.isBlank())
                .toList();
        if (ingredientLines.isEmpty()) {
            return problem(HttpStatus.BAD_REQUEST, "api.error.missingIngredients", locale);
        }
        int servings = request.servings() != null && request.servings() >= 1 ? request.servings() : 4;

        try {
            MethodSuggestion suggestion = recipeMethodPort.suggest(
                    title, servings, ingredientLines, request.instructions());
            return ResponseEntity.ok(suggestion);
        } catch (RuntimeException ex) {
            log.warn("AI method draft failed over the API: {}", ex.toString());
            return problem(HttpStatus.BAD_GATEWAY, "api.error.bridge", locale);
        }
    }

    private ResponseEntity<Object> problem(HttpStatus status, String messageKey, Locale locale) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, messageSource.getMessage(messageKey, null, locale));
        return ResponseEntity.status(status)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(problem);
    }
}
