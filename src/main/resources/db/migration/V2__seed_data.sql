-- V2__seed_data.sql: Baseline Canonical Ingredient Catalog, Pantry Batches, Recipes and Weekly Menu
-- 1. Canonical Theoretical Ingredients (14 baseline pantry foods)
INSERT INTO theoretical_ingredients (
    id, canonical_name, taxonomy_tag, standard_density,
    nominal_calories_per_100g, nominal_protein_per_100g, nominal_carbs_per_100g, nominal_fat_per_100g,
    is_active, version
) VALUES
(1, 'Extra Virgin Olive Oil', 'Oils & Fats', 0.92, 884.00, 0.00, 0.00, 100.00, TRUE, 0),
(2, 'Whole Egg', 'Eggs & Poultry', 1.00, 143.00, 12.60, 0.80, 9.50, TRUE, 0),
(3, 'Potato', 'Tubers & Roots', 1.00, 77.00, 2.00, 17.00, 0.10, TRUE, 0),
(4, 'Yellow Onion', 'Vegetables', 1.00, 40.00, 1.10, 9.30, 0.10, TRUE, 0),
(5, 'Chicken Breast', 'Meat & Poultry', 1.00, 165.00, 31.00, 0.00, 3.60, TRUE, 0),
(6, 'Basmati Rice', 'Grains & Cereals', 0.85, 365.00, 7.10, 80.00, 0.90, TRUE, 0),
(7, 'Carrot', 'Vegetables', 1.00, 41.00, 0.90, 9.60, 0.20, TRUE, 0),
(8, 'Whole Milk', 'Dairy & Milk', 1.03, 62.00, 3.20, 4.80, 3.30, TRUE, 0),
(9, 'Bread Flour', 'Flours & Grains', 0.55, 364.00, 10.30, 76.00, 1.00, TRUE, 0),
(10, 'Garlic', 'Vegetables', 1.00, 149.00, 6.40, 33.10, 0.50, TRUE, 0),
(11, 'Plum Tomato', 'Vegetables', 1.00, 18.00, 0.90, 3.90, 0.20, TRUE, 0),
(12, 'Brown Pardina Lentils', 'Legumes & Pulses', 0.85, 353.00, 24.60, 63.40, 1.10, TRUE, 0),
(13, 'Fine Sea Salt', 'Seasonings & Spices', 1.20, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(14, 'Rolled Whole Oats', 'Grains & Cereals', 0.40, 389.00, 16.90, 66.30, 6.90, TRUE, 0);

SELECT setval('theoretical_ingredients_id_seq', (SELECT MAX(id) FROM theoretical_ingredients));

-- 2. Physical Pantry Batches (Raw Ingredients for FIFO rotation & barcode scanning)
INSERT INTO raw_ingredients (
    id, theoretical_ingredient_id, brand_name, barcode_ean13, purchase_date,
    initial_grams, remaining_grams, calories_per_100g, protein_per_100g, carbs_per_100g, fat_per_100g,
    density, average_unit_weight_grams, status, version
) VALUES
(1, 1, 'Hacendado Gran Seleccion', '8480000123459', '2026-10-01', 920.00, 750.00, 884.00, 0.00, 0.00, 100.00, 0.92, NULL, 'ACTIVE', 0),
(2, 2, 'Matines Free Range Eggs', '8412345678905', '2026-10-25', 600.00, 600.00, 143.00, 12.60, 0.80, 9.50, 1.00, 60.00, 'ACTIVE', 0),
(3, 3, 'Monalisa Select Potatoes', '8423456789015', '2026-10-20', 3000.00, 2400.00, 77.00, 2.00, 17.00, 0.10, 1.00, NULL, 'ACTIVE', 0),
(4, 5, 'Coren Clean Chicken Breast', '8434567890125', '2026-10-28', 1000.00, 1000.00, 165.00, 31.00, 0.00, 3.60, 1.00, NULL, 'ACTIVE', 0),
(5, 6, 'Sundari Basmati Rice', '8445678901235', '2026-09-15', 1000.00, 850.00, 365.00, 7.10, 80.00, 0.90, 0.85, NULL, 'ACTIVE', 0),
(6, 6, 'SOS Basmati Rice', '8456789012345', '2026-10-20', 1000.00, 1000.00, 365.00, 7.10, 80.00, 0.90, 0.85, NULL, 'QUEUED', 0),
(7, 8, 'Asturiana Whole Milk', '8410200123454', '2026-10-26', 1000.00, 1000.00, 62.00, 3.20, 4.80, 3.30, 1.03, NULL, 'ACTIVE', 0),
(8, 12, 'Luengo Pardina Lentils', '8410100123455', '2026-09-10', 1000.00, 1000.00, 353.00, 24.60, 63.40, 1.10, 0.85, NULL, 'ACTIVE', 0),
(9, 14, 'Kolln Whole Grain Rolled Oats', '8410300123453', '2026-10-12', 500.00, 500.00, 389.00, 16.90, 66.30, 6.90, 0.40, NULL, 'ACTIVE', 0);

SELECT setval('raw_ingredients_id_seq', (SELECT MAX(id) FROM raw_ingredients));

-- 3. Master Recipes (Breakfast, morning snack, lunch, afternoon snack, dinner)
INSERT INTO recipes (
    id, title, instructions, reference_servings, prep_time_minutes, cook_time_minutes,
    nominal_calories, nominal_protein, nominal_carbs, nominal_fat, is_archived, version
) VALUES
(1, 'Classic Spanish Potato Omelette', '1. **Peel and slice the potatoes** and yellow onion into thin, uniform rounds.
2. **Gently poach over medium heat** in extra virgin olive oil until tender and melting without over-browning.
3. **Beat the eggs** in a large bowl with fine sea salt and fold in drained potatoes; rest for `5 min` to equalize temperature.
4. **Set in a hot non-stick skillet** over medium-high heat for `2 min` per side, keeping the center golden and juicy.', 4, 20, 25, 1216.20, 51.45, 118.35, 59.25, FALSE, 0),
(2, 'Sautéed Chicken Breast with Basmati Rice & Vegetables', '1. **Rinse the basmati rice** under cold water to remove surface starch and boil in salted water for `12 min`.
2. **Dice the chicken breast** into uniform 2 cm cubes and sear over high heat with one tablespoon of olive oil until golden.
3. **Add sliced carrots** during the final `3 min` of sautéing to preserve their crisp texture.
4. **Plate hot chicken and vegetables** over the freshly drained warm basmati rice.', 2, 15, 20, 1216.10, 104.55, 129.60, 27.35, FALSE, 0),
(3, 'Warm Rolled Oat Porridge with Whole Milk', '1. **Gently warm the milk** in a small saucepan over low heat without letting it boil.
2. **Stir in rolled whole oats** and a pinch of fine sea salt.
3. **Simmer over low heat** for `6 min`, stirring continuously with a wooden spatula until rich and creamy.
4. **Serve warm** in individual breakfast bowls.', 2, 5, 6, 575.00, 26.50, 80.70, 16.80, FALSE, 0),
(4, 'Braised Brown Pardina Lentils with Garden Vegetables', '1. **Rinse brown lentils** in cold water and drain.
2. **Finely dice the onion**, garlic cloves, carrots, and plum tomatoes into brunoise.
3. **Sauté the aromatics** with extra virgin olive oil in a deep pot for `8 min`.
4. **Add lentils**, cover with cold water, and simmer covered for `35 min` until tender and the broth is rich.', 4, 15, 35, 1011.00, 54.64, 166.26, 18.10, FALSE, 0),
(5, 'Rustic Garlic & Tomato Toast with Olive Oil', '1. **Toast hearty country bread slices** until golden and crunchy.
2. **Grate ripe plum tomatoes** and season with a pinch of sea salt.
3. **Spoon the grated tomato** generously over warm toasted bread.
4. **Drizzle with cold-pressed extra virgin olive oil** right before serving.', 2, 5, 4, 587.40, 13.26, 95.10, 16.40, FALSE, 0),
(6, 'Creamy Soft Scrambled Eggs with Tomato & Onion', '1. **Finely mince the onion** and peeled plum tomato.
2. **Soften aromatics** in olive oil over gentle heat for `5 min`.
3. **Lightly whisk the eggs** with a pinch of salt and pour over the softened aromatics over very low heat.
4. **Gently fold with a spatula** for `3 min`, removing from heat while still soft and creamy.', 2, 5, 8, 383.80, 24.13, 9.99, 27.35, FALSE, 0);

SELECT setval('recipes_id_seq', (SELECT MAX(id) FROM recipes));

-- 4. Inserción de Líneas de Ingredientes de Receta (Recipe Ingredients)
INSERT INTO recipe_ingredients (
    id, recipe_id, theoretical_ingredient_id, sub_recipe_id,
    display_amount, display_unit, canonical_grams
) VALUES
-- Líneas para Tortilla de patatas tradicional (Receta 1)
(1, 1, 3, NULL, 600.00, 'GRAM', 600.00),         -- Patata (600g)
(2, 1, 2, NULL, 5.00, 'UNIT', 300.00),           -- 5 Huevos (~300g)
(3, 1, 4, NULL, 1.00, 'UNIT', 150.00),           -- 1 Cebolla (~150g)
(4, 1, 1, NULL, 2.00, 'TABLESPOON', 30.00),      -- 2 Cucharadas AOVE (~30g)

-- Líneas para Pechuga de pollo con arroz basmati y verduras (Receta 2)
(5, 2, 5, NULL, 300.00, 'GRAM', 300.00),         -- Pechuga de pollo (300g)
(6, 2, 6, NULL, 150.00, 'GRAM', 150.00),         -- Arroz basmati (150g)
(7, 2, 7, NULL, 1.00, 'UNIT', 100.00),           -- 1 Zanahoria (~100g)
(8, 2, 1, NULL, 1.00, 'TABLESPOON', 15.00),      -- 1 Cucharada AOVE (~15g)

-- Líneas para Porridge de avena templada (Receta 3)
(9, 3, 14, NULL, 100.00, 'GRAM', 100.00),        -- Avena (100g)
(10, 3, 8, NULL, 300.00, 'MILLILITER', 309.00),  -- Leche entera (300ml -> ~309g con densidad 1.03)

-- Líneas para Lentejas pardinas estofadas (Receta 4)
(11, 4, 12, NULL, 200.00, 'GRAM', 200.00),       -- Lenteja pardina (200g)
(12, 4, 4, NULL, 1.00, 'UNIT', 150.00),          -- Cebolla (150g)
(13, 4, 7, NULL, 1.50, 'UNIT', 150.00),          -- Zanahoria (150g)
(14, 4, 11, NULL, 2.00, 'UNIT', 200.00),         -- Tomate (200g)
(15, 4, 10, NULL, 2.00, 'UNIT', 10.00),          -- Ajo (10g)
(16, 4, 1, NULL, 1.00, 'TABLESPOON', 15.00),     -- AOVE (15g)

-- Líneas para Tostada rústica de tomate (Receta 5)
(17, 5, 9, NULL, 120.00, 'GRAM', 120.00),        -- Harina de trigo / Pan rústico (120g)
(18, 5, 11, NULL, 1.00, 'UNIT', 100.00),         -- Tomate (100g)
(19, 5, 1, NULL, 1.00, 'TABLESPOON', 15.00),     -- AOVE (15g)

-- Líneas para Huevos revueltos cremosos (Receta 6)
(20, 6, 2, NULL, 3.00, 'UNIT', 180.00),          -- 3 Huevos (180g)
(21, 6, 11, NULL, 1.00, 'UNIT', 100.00),         -- Tomate (100g)
(22, 6, 4, NULL, 0.50, 'UNIT', 50.00),           -- Cebolla (50g)
(23, 6, 1, NULL, 0.70, 'TABLESPOON', 10.00);     -- AOVE (10g)

SELECT setval('recipe_ingredients_id_seq', (SELECT MAX(id) FROM recipe_ingredients));

-- 5. Inserción de Menú Semanal (Lunes a Domingo con almuerzos, cenas y meriendas seleccionadas)
INSERT INTO weekly_menus (
    id, week_start_date,
    total_week_calories_nominal, total_week_protein_nominal, total_week_carbs_nominal, total_week_fat_nominal,
    total_week_calories_actual, total_week_protein_actual, total_week_carbs_actual, total_week_fat_actual,
    is_closed, version
) VALUES (
    1, '2026-10-26',
    19466.20, 1086.05, 2340.26, 639.33,
    19466.20, 1086.05, 2340.26, 639.33,
    FALSE, 0
);

SELECT setval('weekly_menus_id_seq', (SELECT MAX(id) FROM weekly_menus));

-- 6. Inserción de Casillas del Calendario Semanal (Meal Slots)
-- Lunes
INSERT INTO meal_slots (weekly_menu_id, recipe_id, day_of_week, meal_time, servings, actual_calories, actual_protein, actual_carbs, actual_fat) VALUES
(1, 3, 'MONDAY', 'BREAKFAST', 2, 575.00, 26.50, 80.70, 16.80),
(1, 1, 'MONDAY', 'LUNCH', 4, 1216.20, 51.45, 118.35, 59.25),
(1, 2, 'MONDAY', 'DINNER', 2, 1216.10, 104.55, 129.60, 27.35),

-- Martes
(1, 5, 'TUESDAY', 'BREAKFAST', 2, 587.40, 13.26, 95.10, 16.40),
(1, 4, 'TUESDAY', 'LUNCH', 4, 1011.00, 54.64, 166.26, 18.10),
(1, 3, 'TUESDAY', 'AFTERNOON_SNACK', 1, 287.50, 13.25, 40.35, 8.40),
(1, 6, 'TUESDAY', 'DINNER', 2, 383.80, 24.13, 9.99, 27.35),

-- Miércoles
(1, 3, 'WEDNESDAY', 'BREAKFAST', 2, 575.00, 26.50, 80.70, 16.80),
(1, 5, 'WEDNESDAY', 'MID_MORNING_SNACK', 1, 293.70, 6.63, 47.55, 8.20),
(1, 2, 'WEDNESDAY', 'LUNCH', 2, 1216.10, 104.55, 129.60, 27.35),
(1, 4, 'WEDNESDAY', 'DINNER', 4, 1011.00, 54.64, 166.26, 18.10),

-- Jueves
(1, 6, 'THURSDAY', 'BREAKFAST', 2, 383.80, 24.13, 9.99, 27.35),
(1, 1, 'THURSDAY', 'LUNCH', 4, 1216.20, 51.45, 118.35, 59.25),
(1, 2, 'THURSDAY', 'DINNER', 2, 1216.10, 104.55, 129.60, 27.35),

-- Viernes
(1, 3, 'FRIDAY', 'BREAKFAST', 2, 575.00, 26.50, 80.70, 16.80),
(1, 4, 'FRIDAY', 'LUNCH', 4, 1011.00, 54.64, 166.26, 18.10),
(1, 5, 'FRIDAY', 'AFTERNOON_SNACK', 1, 293.70, 6.63, 47.55, 8.20),
(1, 6, 'FRIDAY', 'DINNER', 2, 383.80, 24.13, 9.99, 27.35),

-- Sábado
(1, 5, 'SATURDAY', 'BREAKFAST', 2, 587.40, 13.26, 95.10, 16.40),
(1, 1, 'SATURDAY', 'LUNCH', 4, 1216.20, 51.45, 118.35, 59.25),
(1, 2, 'SATURDAY', 'DINNER', 2, 1216.10, 104.55, 129.60, 27.35),

-- Domingo
(1, 3, 'SUNDAY', 'BREAKFAST', 2, 575.00, 26.50, 80.70, 16.80),
(1, 6, 'SUNDAY', 'MID_MORNING_SNACK', 1, 191.90, 12.07, 5.00, 13.68),
(1, 4, 'SUNDAY', 'LUNCH', 4, 1011.00, 54.64, 166.26, 18.10),
(1, 1, 'SUNDAY', 'DINNER', 4, 1216.20, 51.45, 118.35, 59.25);

SELECT setval('meal_slots_id_seq', (SELECT MAX(id) FROM meal_slots));
