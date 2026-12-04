-- Provenance for recipes pulled from a public catalog
ALTER TABLE recipes ADD COLUMN external_source VARCHAR(40);
ALTER TABLE recipes ADD COLUMN external_id VARCHAR(40);
ALTER TABLE recipes ADD COLUMN image_url VARCHAR(500);

CREATE UNIQUE INDEX uq_recipes_external_reference
    ON recipes (external_source, external_id)
    WHERE external_source IS NOT NULL;
