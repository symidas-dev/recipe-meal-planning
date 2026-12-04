package hr.algebra.recipemealplanning.domain.model;

import java.util.Objects;

/**
 * Where a recipe came from. Web-registered recipes have no provenance.
 */
public record RecipeProvenance(String source, String externalId, String imageUrl) {

    public RecipeProvenance {
        source = Objects.requireNonNull(source, "source must not be null").trim();
        externalId = Objects.requireNonNull(externalId, "externalId must not be null").trim();
        if (source.isEmpty() || externalId.isEmpty()) {
            throw new IllegalArgumentException("source and externalId must not be blank");
        }
        imageUrl = imageUrl == null || imageUrl.isBlank() ? null : imageUrl.trim();
        if (imageUrl != null && imageUrl.length() > 500) {
            throw new IllegalArgumentException("imageUrl must not exceed 500 characters");
        }
    }
}
