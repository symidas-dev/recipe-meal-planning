# ADR 006: AI Ingredient-Line Normalizer (LO5)

- **Status:** Accepted
- **Date:** 2026-12-07
- **Author:** Javier Liaño Rioz
- **Project Context:** P20 - Recipe and Meal Planning (Algebra Bernays University)

---

## 1. Context and Problem Statement

Topic P20 requires normalizing messy, pasted natural-language ingredient lines (for example, `"2 vel. žlice maslinovog ulja"`) into structured quantity, `MeasurementUnit`, and canonical `TheoreticalIngredient` references without inventing new catalog rows.

Key architectural requirements:
1. **Strict catalog integrity:** Only active IDs from `theoretical_ingredients` may be returned as matches; unknown items must come back as `matched=false`.
2. **Human review before persistence:** AI output must populate editable rows in the recipe form rather than writing directly into the domain/database.
3. **Dual exposure & offline testability:** Reachable from both the recipe form UI (`POST /recipes/ai/ingredients`) and the REST API (`POST /api/v1/ingredients/normalize`), while running deterministically without external network calls via `app.ai.stub=true` or mocked tests.

---

## 2. Decision

We adopt a hexagonal port/adapter boundary in `hr.algebra.recipemealplanning.ai`:

- **Port:** `IngredientNormalizerPort.normalize(List<String> rawLines, List<CatalogItem> catalog)` returning `List<NormalizedIngredient>`.
- **Live Adapter:** `LiteLlmIngredientNormalizerAdapter` (`@ConditionalOnProperty(name = "app.ai.stub", havingValue = "false", matchIfMissing = true)`), reusing `aiRestClient` and `AiProperties`. It embeds the active catalog JSON, allowed `MeasurementUnit` enum values, and a worked example in the system prompt, then parses and re-validates every returned ID, quantity, and unit against the catalog.
- **Stub Adapter:** `StubIngredientNormalizer` (`@ConditionalOnProperty(name = "app.ai.stub", havingValue = "true")`), providing deterministic multilingual parsing (Croatian, English, Spanish) and zero-network execution for offline demos and verification.
- **Application Service:** `IngredientNormalizationService` loads the active catalog from `TheoreticalIngredientRepository`, enforces non-blank input lines, delegates to `IngredientNormalizerPort`, and performs defense-in-depth validation against active catalog IDs.
- **Delivery:**
  - `RecipeWebController` (`POST /recipes/ai/ingredients`) serves the recipe form's "Paste ingredient lines" / "Extract ingredients" workflow; matched rows fill the existing dynamic ingredient rows while keeping the trailing blank row, and unmatched lines display in a warning list.
  - `IngredientNormalizationApiController` (`POST /api/v1/ingredients/normalize`) returns `200 OK` with `IngredientNormalizeResponse` or RFC 9457 `ProblemDetail` (`400`, `422`, `502`, `503`).

---

## 3. Consequences

- **Positive:** Zero hallucinated ingredients can reach the domain or database; nutrition aggregation, recipe scaling, and shopping-list consolidation continue to work unchanged once the user reviews and saves the recipe.
- **Positive:** Switching between live LiteLLM inference and deterministic offline stubbing requires only `--app.ai.stub=true` with no code changes.
- **Trade-off:** The active catalog is serialized into the prompt on each normalization call, which assumes a curated household/canonical catalog size (bounded by `TheoreticalIngredient` active rows).
