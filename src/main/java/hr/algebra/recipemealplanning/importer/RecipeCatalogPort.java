package hr.algebra.recipemealplanning.importer;

import java.util.List;

/**
 * Inbound port: a public recipe catalog. Adapters own transport, payload shape and their source id.
 * Adding a catalog means adding an adapter, not editing callers (OCP).
 */
public interface RecipeCatalogPort {

    /** Stable key stored on imported recipes (external_source). */
    String source();

    List<CatalogRecipe> fetch(int limit);
}
