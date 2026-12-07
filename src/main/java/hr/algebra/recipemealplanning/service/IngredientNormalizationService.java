package hr.algebra.recipemealplanning.service;

import hr.algebra.recipemealplanning.ai.CatalogItem;
import hr.algebra.recipemealplanning.ai.IngredientNormalizerPort;
import hr.algebra.recipemealplanning.domain.entity.TheoreticalIngredient;
import hr.algebra.recipemealplanning.dto.NormalizedIngredient;
import hr.algebra.recipemealplanning.repository.TheoreticalIngredientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class IngredientNormalizationService {

    private final TheoreticalIngredientRepository theoreticalIngredientRepository;
    private final IngredientNormalizerPort ingredientNormalizerPort;

    public List<NormalizedIngredient> normalizeRawText(String rawText) {
        if (rawText == null || rawText.isBlank()) {
            throw new IllegalArgumentException("At least one ingredient line is required");
        }
        return normalizeLines(Arrays.asList(rawText.split("\\r?\\n")));
    }

    public List<NormalizedIngredient> normalizeLines(List<String> rawLines) {
        if (rawLines == null) {
            throw new IllegalArgumentException("At least one ingredient line is required");
        }
        List<String> cleanLines = rawLines.stream()
                .filter(line -> line != null && !line.isBlank())
                .map(String::strip)
                .toList();
        if (cleanLines.isEmpty()) {
            throw new IllegalArgumentException("At least one ingredient line is required");
        }

        List<TheoreticalIngredient> activeIngredients =
                theoreticalIngredientRepository.findByIsActiveTrueOrderByCanonicalNameAsc();
        List<CatalogItem> catalog = new ArrayList<>(activeIngredients.size());
        Map<Long, String> activeById = new LinkedHashMap<>();
        for (TheoreticalIngredient ingredient : activeIngredients) {
            catalog.add(new CatalogItem(ingredient.getId(), ingredient.getDisplayName()));
            activeById.put(ingredient.getId(), ingredient.getDisplayName());
        }

        List<NormalizedIngredient> rawResults = ingredientNormalizerPort.normalize(cleanLines, catalog);
        if (rawResults == null || rawResults.isEmpty()) {
            return List.of();
        }
        List<NormalizedIngredient> validated = new ArrayList<>(rawResults.size());
        Set<Long> seenIds = new HashSet<>();
        for (NormalizedIngredient candidate : rawResults) {
            if (candidate == null || candidate.rawText() == null || candidate.rawText().isBlank()) {
                continue;
            }
            NormalizedIngredient item = validateCandidate(candidate.rawText().strip(), candidate, activeById);
            if (item.matched() && !seenIds.add(item.ingredientId())) {
                continue;
            }
            validated.add(item);
        }
        return validated;
    }

    private static NormalizedIngredient validateCandidate(
            String rawLine,
            NormalizedIngredient candidate,
            Map<Long, String> activeById) {
        if (candidate == null || !candidate.matched() || candidate.ingredientId() == null) {
            return unmatched(rawLine);
        }
        String canonicalName = activeById.get(candidate.ingredientId());
        if (canonicalName == null
                || candidate.quantity() == null
                || candidate.quantity().compareTo(BigDecimal.ZERO) <= 0
                || candidate.unit() == null) {
            return unmatched(rawLine);
        }
        return new NormalizedIngredient(
                rawLine,
                candidate.quantity(),
                candidate.unit(),
                candidate.ingredientId(),
                canonicalName,
                true);
    }

    private static NormalizedIngredient unmatched(String rawLine) {
        return new NormalizedIngredient(rawLine, null, null, null, null, false);
    }
}
