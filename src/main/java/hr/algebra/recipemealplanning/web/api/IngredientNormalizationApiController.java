package hr.algebra.recipemealplanning.web.api;

import hr.algebra.recipemealplanning.ai.AiProperties;
import hr.algebra.recipemealplanning.dto.IngredientNormalizeRequest;
import hr.algebra.recipemealplanning.dto.IngredientNormalizeResponse;
import hr.algebra.recipemealplanning.dto.NormalizedIngredient;
import hr.algebra.recipemealplanning.service.IngredientNormalizationService;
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
 * Exposes the P20 AI ingredient-line normalizer endpoint.
 */
@RestController
@RequestMapping("/api/v1/ingredients")
@Tag(name = "AI Ingredient Normalizer")
@RequiredArgsConstructor
public class IngredientNormalizationApiController {

    private static final Logger log = LoggerFactory.getLogger(IngredientNormalizationApiController.class);

    private final AiProperties aiProperties;
    private final IngredientNormalizationService ingredientNormalizationService;
    private final MessageSource messageSource;

    @PostMapping("/normalize")
    @PreAuthorize("hasAnyRole('PLANNER','ADMIN')")
    public ResponseEntity<Object> normalize(
            @RequestBody(required = false) IngredientNormalizeRequest request,
            Locale locale) {
        if (!aiProperties.enabled()) {
            return problem(HttpStatus.SERVICE_UNAVAILABLE, "api.error.unavailable", locale);
        }
        if (request == null || request.lines() == null || request.lines().isEmpty()) {
            return problem(HttpStatus.BAD_REQUEST, "api.error.missingRawIngredients", locale);
        }
        boolean allBlank = request.lines().stream().allMatch(line -> line == null || line.isBlank());
        if (allBlank) {
            return problem(HttpStatus.UNPROCESSABLE_ENTITY, "api.error.unprocessableIngredients", locale);
        }

        try {
            List<NormalizedIngredient> normalized = ingredientNormalizationService.normalizeLines(request.lines());
            return ResponseEntity.ok(new IngredientNormalizeResponse(normalized));
        } catch (IllegalArgumentException ex) {
            return problemWithDetail(HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage());
        } catch (RuntimeException ex) {
            log.warn("AI ingredient normalization failed over the API: {}", ex.toString());
            return problem(HttpStatus.BAD_GATEWAY, "api.error.normalizeBridge", locale);
        }
    }

    private ResponseEntity<Object> problem(HttpStatus status, String messageKey, Locale locale) {
        return problemWithDetail(status, messageSource.getMessage(messageKey, null, locale));
    }

    private static ResponseEntity<Object> problemWithDetail(HttpStatus status, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        return ResponseEntity.status(status)
                .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .body(problem);
    }
}
