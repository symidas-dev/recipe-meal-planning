-- Drop unused external provenance index and columns originally added in V3__recipe_provenance.sql
DROP INDEX IF EXISTS uq_recipes_external_reference;

ALTER TABLE recipes
    DROP COLUMN IF EXISTS external_source,
    DROP COLUMN IF EXISTS external_id;
