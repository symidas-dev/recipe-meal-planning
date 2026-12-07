-- V6__seed_catalog_recipes.sql: Seed dump of the 40 catalog recipes and their ingredients

-- 1. Catalog Theoretical Ingredients (id > 14)
INSERT INTO theoretical_ingredients (id, canonical_name, taxonomy_tag, standard_density, nominal_calories_per_100g, nominal_protein_per_100g, nominal_carbs_per_100g, nominal_fat_per_100g, is_active, version) VALUES
(15, 'Chicken breasts', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(16, 'Oil', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(17, 'Hotsauce', 'Imported', 1.00, 116.40, 1.40, 10.70, 7.10, TRUE, 0),
(18, 'Lemon juice', 'Imported', 1.00, 24.00, 0.00, 6.10, 0.00, TRUE, 0),
(19, 'Buns', 'Imported', 1.00, 277.78, 9.26, 53.70, 2.78, TRUE, 0),
(20, 'Cheese', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(21, 'Cabbage', 'Imported', 1.00, 24.00, 1.80, 2.60, 0.50, TRUE, 0),
(22, 'Mayonnaise', 'Imported', 1.00, 615.00, 0.90, 1.10, 67.00, TRUE, 0),
(23, 'Sour cream', 'Imported', 1.00, 166.67, 3.33, 6.67, 15.00, TRUE, 0),
(24, 'Lettuce', 'Imported', 1.00, 17.60, 1.18, 3.53, 0.00, TRUE, 0),
(25, 'Red pepper', 'Imported', 1.00, 233.33, 1.67, 6.67, 23.33, TRUE, 0),
(26, 'Chicken thighs', 'Imported', 1.00, 210.00, 26.00, 0.00, 11.00, TRUE, 0),
(27, 'Challots', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(28, 'Ginger', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(29, 'Garlic clove', 'Imported', 1.00, 277.67, 29.76, 69.42, 0.00, TRUE, 0),
(30, 'Cayenne pepper', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(31, 'Turmeric', 'Imported', 1.00, 250.00, 50.00, 50.00, 0.00, TRUE, 0),
(32, 'Cumin', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(33, 'Coriander', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(34, 'Fennel', 'Imported', 1.00, 17.00, 0.90, 1.80, 0.20, TRUE, 0),
(35, 'Tamarind paste', 'Imported', 1.00, 214.00, 2.90, 45.00, 2.00, TRUE, 0),
(36, 'Coconut milk', 'Imported', 1.00, 93.00, 0.30, 1.80, 9.30, TRUE, 0),
(37, 'Sugar', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(38, 'Water', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(39, 'Chicken legs', 'Imported', 1.00, 189.00, 18.00, 0.00, 13.00, TRUE, 0),
(40, 'Carrots', 'Imported', 1.00, 41.15, 1.18, 9.41, 0.00, TRUE, 0),
(41, 'Leek', 'Imported', 1.00, 27.00, 1.60, 2.80, 0.50, TRUE, 0),
(42, 'Celery', 'Imported', 1.00, 13.20, 0.00, 3.31, 0.00, TRUE, 0),
(43, 'Potatoes', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(44, 'Rosemary', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(45, 'Cream', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(46, 'Bay leaf', 'Imported', 1.00, 300.00, 0.00, 80.00, 0.00, TRUE, 0),
(47, 'Unsalted butter', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(48, 'Egg yolks', 'Imported', 1.00, 300.00, 0.00, 73.33, 0.00, TRUE, 0),
(49, 'Pepper', 'Imported', 1.00, 167.00, 0.00, 36.67, 3.33, TRUE, 0),
(50, 'Salt', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(51, 'Olive oil', 'Imported', 1.00, 800.00, 0.00, 0.00, 93.33, TRUE, 0),
(52, 'Onion', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(53, 'Ginger garlic paste', 'Imported', 1.00, 116.67, 6.67, 16.67, 3.33, TRUE, 0),
(54, 'Tomato', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(55, 'Curry powder', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(56, 'Garam masala', 'Imported', 1.00, 850.00, 20.00, 20.00, 8.00, TRUE, 0),
(57, 'Ground turmeric', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(58, 'Ground cumin', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(59, 'Red potatoes', 'Imported', 1.00, 74.30, 2.03, 17.60, 0.00, TRUE, 0),
(60, 'Cilantro', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(61, 'Chicken', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(62, 'Onions', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(63, 'Lime', 'Imported', 1.00, 11.50, 0.70, 0.80, 0.50, TRUE, 0),
(64, 'Thyme', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(65, 'Allspice', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(66, 'Soy sauce', 'Imported', 1.00, 100.00, 6.67, 13.33, 0.00, TRUE, 0),
(67, 'Cornstarch', 'Imported', 1.00, 400.00, 0.00, 90.00, 0.00, TRUE, 0),
(68, 'Vegetable oil', 'Imported', 1.00, 857.00, 0.00, 0.00, 100.00, TRUE, 0),
(69, 'Pickle juice', 'Imported', 1.00, 17.00, 0.00, 3.33, 0.00, TRUE, 0),
(70, 'Egg', 'Imported', 1.00, 23.00, 2.23, 2.97, 0.50, TRUE, 0),
(71, 'Milk', 'Imported', 1.00, 580.00, 5.10, 53.70, 39.30, TRUE, 0),
(72, 'Flour', 'Imported', 1.00, 333.33, 10.00, 73.33, 0.00, TRUE, 0),
(73, 'Icing sugar', 'Imported', 1.00, 400.00, 0.00, 100.00, 0.00, TRUE, 0),
(74, 'Paprika', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(75, 'Black pepper', 'Imported', 1.00, 359.93, 11.96, 65.49, 5.57, TRUE, 0),
(76, 'Garlic powder', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(77, 'Celery salt', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(78, 'Sesame seed burger buns', 'Imported', 1.00, 206.00, 13.00, 27.00, 3.80, TRUE, 0),
(79, 'Chorizo', 'Imported', 1.00, 465.00, 22.50, 1.60, 40.30, TRUE, 0),
(80, 'Tomato puree', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(81, 'White wine', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(82, 'Chicken stock', 'Imported', 1.00, 8.00, 1.67, 0.42, 0.00, TRUE, 0),
(83, 'Rice', 'Imported', 1.00, 360.00, 6.67, 80.00, 0.00, TRUE, 0),
(84, 'Parsley', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(85, 'Butter', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(86, 'Mushrooms', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(87, 'Plain flour', 'Imported', 1.00, 381.00, 9.10, 80.90, 1.40, TRUE, 0),
(88, 'Chicken stock cube', 'Imported', 1.00, 248.00, 0.00, 0.00, 19.20, TRUE, 0),
(89, 'Nutmeg', 'Imported', 1.00, 525.00, 5.00, 50.00, 30.00, TRUE, 0),
(90, 'Mustard powder', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(91, 'Sweetcorn', 'Imported', 1.00, 76.00, 2.80, 11.80, 1.40, TRUE, 0),
(92, 'Squash', 'Imported', 1.00, 18.10, 0.35, 3.80, 0.17, TRUE, 0),
(93, 'Broccoli', 'Imported', 1.00, 34.00, 2.70, 5.41, 0.34, TRUE, 0),
(94, 'Red pepper flakes', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(95, 'Heavy cream', 'Imported', 1.00, 333.33, 0.00, 0.00, 33.33, TRUE, 0),
(96, 'Parmesan cheese', 'Imported', 1.00, 393.00, 32.10, 0.00, 25.00, TRUE, 0),
(97, 'Bowtie pasta', 'Imported', 1.00, 357.14, 10.71, 71.43, 1.79, TRUE, 0),
(98, 'Shortening', 'Imported', 1.00, 900.00, 0.00, 0.00, 100.00, TRUE, 0),
(99, 'Jerk', 'Imported', 1.00, 352.00, 2.80, 78.70, 2.70, TRUE, 0),
(100, 'Scotch bonnet', 'Imported', 1.00, 30.00, 1.80, 4.20, 0.50, TRUE, 0),
(101, 'Red onions', 'Imported', 1.00, 71.43, 0.00, 14.29, 0.00, TRUE, 0),
(102, 'Sun-dried tomatoes', 'Imported', 1.00, 500.00, 7.14, 21.43, 42.86, TRUE, 0),
(103, 'Bay leaves', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(104, 'Dry white wine', 'Imported', 1.00, 67.00, 0.00, 0.00, 0.00, TRUE, 0),
(105, 'Lemons', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(106, 'Black olives', 'Imported', 1.00, 142.00, 0.50, 0.00, 15.00, TRUE, 0),
(107, 'Ginger cordial', 'Imported', 1.00, 18.00, 0.00, 4.50, 0.00, TRUE, 0),
(108, 'Spring onions', 'Imported', 1.00, 28.00, 2.00, 3.00, 0.50, TRUE, 0),
(109, 'Harissa spice', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(110, 'Dried apricots', 'Imported', 1.00, 300.00, 7.50, 75.00, 0.00, TRUE, 0),
(111, 'Chickpeas', 'Imported', 1.00, 380.00, 20.00, 66.00, 4.00, TRUE, 0),
(112, 'Couscous', 'Imported', 1.00, 349.00, 12.00, 69.00, 1.80, TRUE, 0),
(113, 'Enchilada sauce', 'Imported', 1.00, 42.00, 0.00, 6.67, 2.50, TRUE, 0),
(114, 'Shredded monterey jack cheese', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(115, 'Corn tortillas', 'Imported', 1.00, 303.00, 8.50, 55.00, 5.00, TRUE, 0),
(116, 'Macaroni', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(117, 'Fajita seasoning', 'Imported', 1.00, 286.00, 0.00, 57.14, 0.00, TRUE, 0),
(118, 'Cheddar cheese', 'Imported', 1.00, 392.86, 21.43, 7.14, 32.14, TRUE, 0),
(119, 'Canola oil', 'Imported', 1.00, 857.00, 0.00, 0.00, 100.00, TRUE, 0),
(120, 'Ground ginger', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(121, 'Peas', 'Imported', 1.00, 82.40, 4.71, 14.10, 0.00, TRUE, 0),
(122, 'Jasmine rice', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(123, 'Scallions', 'Imported', 1.00, 40.00, 0.00, 8.00, 0.00, TRUE, 0),
(124, 'Chinese five spice powder', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(125, 'Sesame seed oil', 'Imported', 1.00, 866.67, 0.00, 0.00, 93.33, TRUE, 0),
(126, 'Double cream', 'Imported', 1.00, 301.00, 0.50, 10.00, 29.00, TRUE, 0),
(127, 'Ham', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(128, 'Sea salt', 'Imported', 1.00, 643.00, 21.40, 17.90, 57.10, TRUE, 0),
(129, 'Free-range egg, beaten', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(130, 'Cold water', 'Imported', 1.00, 7.00, 0.00, 1.00, 1.00, TRUE, 0),
(131, 'Tomatoes', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(132, 'Ginger paste', 'Imported', 1.00, 166.67, 0.00, 66.67, 0.00, TRUE, 0),
(133, 'Cumin seeds', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(134, 'Coriander seeds', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(135, 'Turmeric powder', 'Imported', 1.00, 240.00, 0.00, 60.00, 0.00, TRUE, 0),
(136, 'Chilli powder', 'Imported', 1.00, 12.14, 0.49, 2.43, 0.24, TRUE, 0),
(137, 'Green chilli', 'Imported', 1.00, 226.00, 3.23, 54.80, 0.00, TRUE, 0),
(138, 'Yogurt', 'Imported', 1.00, 100.00, 3.00, 12.00, 3.00, TRUE, 0),
(139, 'Fenugreek', 'Imported', 1.00, 300.00, 20.00, 60.00, 5.00, TRUE, 0),
(140, 'Orange juice', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(141, 'Brown sugar', 'Imported', 1.00, 375.00, 0.00, 100.00, 0.00, TRUE, 0),
(142, 'Sake', 'Imported', 1.00, 134.00, 0.00, 4.92, 0.00, TRUE, 0),
(143, 'Granulated sugar', 'Imported', 1.00, 375.00, 0.00, 100.00, 0.00, TRUE, 0),
(144, 'Potato starch', 'Imported', 1.00, 333.00, 0.00, 83.30, 0.00, TRUE, 0),
(145, 'Lemon', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(146, 'Chicken liver', 'Imported', 1.00, 107.00, 17.00, 0.00, 4.46, TRUE, 0),
(147, 'Bacon', 'Imported', 1.00, 265.20, 30.90, 0.50, 15.40, TRUE, 0),
(148, 'Ground mustard', 'Imported', 1.00, 100.00, 0.00, 0.00, 0.00, TRUE, 0),
(149, 'Sherry', 'Imported', 1.00, 140.00, 0.00, 0.00, 0.00, TRUE, 0),
(150, 'Chicken wings', 'Imported', 1.00, 187.00, 17.30, 0.90, 12.70, TRUE, 0),
(151, 'Cardamom', 'Imported', 1.00, 70.00, 0.00, 72.00, 0.00, TRUE, 0),
(152, 'Cloves', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(153, 'Cinnamon', 'Imported', 1.00, 440.00, 0.00, 80.00, 0.00, TRUE, 0),
(154, 'Passata', 'Imported', 1.00, 132.00, 1.30, 4.60, 0.50, TRUE, 0),
(155, 'Shallots', 'Imported', 1.00, 67.00, 0.00, 13.33, 0.00, TRUE, 0),
(156, 'Tinned tomatos', 'Imported', 1.00, 11.25, 1.10, 3.75, 0.05, TRUE, 0),
(157, 'Gruyere cheese', 'Imported', 1.00, 393.00, 28.57, 0.00, 32.14, TRUE, 0),
(158, 'Quinoa', 'Imported', 1.00, 333.33, 13.33, 66.67, 5.56, TRUE, 0),
(159, 'Red chilli', 'Imported', 1.00, 20.00, 0.80, 2.89, 0.71, TRUE, 0),
(160, 'Feta', 'Imported', 1.00, 275.00, 16.00, 1.00, 23.00, TRUE, 0),
(161, 'Mint', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(162, 'Creme fraiche', 'Imported', 1.00, 244.00, 3.00, 4.00, 24.00, TRUE, 0),
(163, 'Dijon mustard', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(164, 'Apple cider vinegar', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(165, 'Ground coriander', 'Imported', 1.00, 100.00, 0.00, 0.00, 100.00, TRUE, 0),
(166, 'Ground cardomom', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(167, 'Smoked paprika', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(168, 'Greek yogurt', 'Imported', 1.00, 86.04, 8.60, 3.90, 4.00, TRUE, 0),
(169, 'Honey', 'Imported', 1.00, 320.00, 0.00, 80.00, 0.00, TRUE, 0),
(170, 'Saffron', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(171, 'Dry sherry', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(172, 'Raisins', 'Imported', 1.00, 305.00, 1.50, 70.00, 0.50, TRUE, 0),
(173, 'Pine nuts', 'Imported', 1.00, 667.00, 13.30, 13.30, 70.00, TRUE, 0),
(174, 'Orange', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(175, 'Rice vinegar', 'Imported', 1.00, 25.00, 0.00, 6.00, 0.00, TRUE, 0),
(176, 'All purpose flour', 'Imported', 1.00, 366.67, 10.00, 76.67, 0.00, TRUE, 0),
(177, 'Sesame seed', 'Imported', 1.00, 616.00, 18.20, 0.90, 58.00, TRUE, 0),
(178, 'Brandy', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(179, 'Red wine', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(180, 'Chestnut mushroom', 'Imported', 1.00, 8.00, 1.00, 0.50, 0.50, TRUE, 0),
(181, 'Mustard', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(182, 'Vinaigrette dressing', 'Imported', 1.00, 300.00, 0.00, 10.00, 30.00, TRUE, 0),
(183, 'Refried beans', 'Imported', 1.00, 84.30, 4.14, 13.60, 1.48, TRUE, 0),
(184, 'Hard taco shells', 'Imported', 1.00, 469.23, 7.69, 65.38, 19.23, TRUE, 0),
(185, 'Shredded mexican cheese', 'Imported', 1.00, 392.86, 21.43, 3.57, 28.57, TRUE, 0),
(186, 'Grape tomatoes', 'Imported', 1.00, 100.00, 1.00, 0.00, 0.00, TRUE, 0),
(187, 'Jalapeno', 'Imported', 1.00, 314.00, 7.30, 26.70, 19.40, TRUE, 0),
(188, 'Avocado', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(189, 'Green salsa', 'Imported', 1.00, 28.00, 0.00, 5.56, 0.00, TRUE, 0),
(190, 'Yellow pepper', 'Imported', 1.00, 28.00, 1.00, 6.00, 0.00, TRUE, 0),
(191, 'Sweet smoked paprika', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(192, 'Green olives', 'Imported', 1.00, 166.67, 0.00, 60.00, 13.33, TRUE, 0),
(193, 'Butter beans', 'Imported', 1.00, 100.00, 6.00, 19.00, 0.00, TRUE, 0),
(194, 'Cassava', 'Imported', 1.00, 175.00, 2.91, 40.80, 0.00, TRUE, 0),
(195, 'Beef stock', 'Imported', 1.00, 3.47, 0.52, 0.35, 0.00, TRUE, 0),
(196, 'Mozzarella', 'Imported', 1.00, 164.00, 20.00, 0.80, 9.00, TRUE, 0),
(197, 'Starch', 'Imported', 1.00, 350.00, 0.00, 90.00, 0.00, TRUE, 0),
(198, 'Baking powder', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(199, 'Onion salt', 'Imported', 1.00, 81.00, 2.40, 15.30, 0.50, TRUE, 0),
(200, 'Duck sauce', 'Imported', 1.00, 189.00, 0.00, 51.35, 0.00, TRUE, 0),
(201, 'Gochujang', 'Imported', 1.00, 199.00, 6.20, 42.10, 1.40, TRUE, 0),
(202, 'Balsamic vinegar', 'Imported', 1.00, 300.00, 0.00, 73.33, 0.00, TRUE, 0),
(203, 'All-purpose seasoning', 'Imported', 1.00, 0.00, 0.00, 0.00, 0.00, TRUE, 0),
(204, 'Green pepper', 'Imported', 1.00, 18.00, 1.77, 3.54, 0.00, TRUE, 0),
(205, 'Russet potato', 'Imported', 1.00, 74.30, 2.03, 17.60, 0.00, TRUE, 0);
SELECT setval('theoretical_ingredients_id_seq', (SELECT MAX(id) FROM theoretical_ingredients));

-- 2. Catalog Recipes (40 recipes)
INSERT INTO recipes (id, title, instructions, reference_servings, prep_time_minutes, cook_time_minutes, nominal_calories, nominal_protein, nominal_carbs, nominal_fat, is_archived, image_url, version) VALUES
(7, '15-minute chicken & halloumi burgers', 'STEP 1

Put the chicken breasts between two pieces of baking parchment and use a rolling pin to gently bash them until they are approximately 1cm thick. Cut each chicken breast into two even pieces.

STEP 2

If you''re using a frying pan, heat two frying pans over medium-high heat, with one of them containing oil. Fry the chicken in the oiled pan for 3-4 mins on each side until they are cooked through. Season the chicken, reduce the heat, drizzle in the chilli sauce and half of the lemon juice, and cook for an additional 1-2 mins until the sauce is reduced. Remove the chicken from the heat.

STEP 3

If you''re using an air-fryer, preheat it to 180C for 4 mins. Add the chicken to the air-fryer and cook for 12 mins. Drizzle over the chilli sauce and half the lemon juice and cook for an additional 1-2 mins until the chicken is cooked through and the sauce is reduced. Remove the chicken and keep it warm.
STEP 4

While the chicken is cooking, toast the buns in the dry frying pan for 30 seconds. Transfer them to a plate. If you''re using an air fryer, put the buns in the air fryer for 1-2 mins until they are warm. Increase the air fryer temperature to 200C. Add the halloumi to the air fryer basket and cook for 10 mins, turning halfway through, until it''s golden. Toss the cabbage with the mayo and the remaining lemon juice.

STEP 5

Spoon the hummus (or dip of your choice) into the toasted buns, then top with the rocket, chilli chicken, halloumi, and peppers. Drizzle with a little more chilli sauce, spoon over the cabbage, season with black pepper, and top with the bun lids. Serve with any extra cabbage on the side or a green salad.', 4, 0, 0, 365.45, 3.38, 12.13, 33.89, FALSE, 'https://www.themealdb.com/images/media/meals/vdwloy1713225718.jpg', 0),
(8, 'Ayam Percik', 'In a blender, add the ingredients for the spice paste and blend until smooth.
Over medium heat, pour the spice paste in a skillet or pan and fry for 10 minutes until fragrant. Add water or oil 1 tablespoon at a time if the paste becomes too dry. Don''t burn the paste. Lower the fire slightly if needed.
Add the cloves, cardamom, tamarind pulp, coconut milk, water, sugar and salt. Turn the heat up and bring the mixture to boil. Turn the heat to medium low and simmer for 10 minutes. Stir occasionally. It will reduce slightly. This is the marinade/sauce, so taste and adjust seasoning if necessary. Don''t worry if it''s slightly bitter. It will go away when roasting.
When the marinade/sauce has cooled, pour everything over the chicken and marinate overnight to two days.
Preheat the oven to 425 F.
Remove the chicken from the marinade. Spoon the marinade onto a greased (or aluminum lined) baking sheet. Lay the chicken on top of the sauce (make sure the chicken covers the sauce and the sauce isn''t exposed or it''ll burn) and spread the remaining marinade on the chicken. Roast for 35-45 minutes or until internal temp of the thickest part of chicken is at least 175 F.
Let chicken rest for 5 minutes. Brush the chicken with some of the oil. Serve chicken with the sauce over steamed rice (or coconut rice).', 4, 0, 0, 169.65, 19.23, 32.72, 1.35, FALSE, 'https://www.themealdb.com/images/media/meals/020z181619788503.jpg', 0),
(9, 'Belgian Waterzooi Chicken', 'Put the chicken, water and one garlic clove in a large saucepan. Place it over medium-high heat until boiling. Then turn the heat low, cover the pan and simmer the chicken for 10 minutes. Remove the chicken leg and breast. Keep the fresh chicken stock for later.

Let the chicken cool. Then dice the chicken breast up. Pick the meat off the leg. Discard any bones and skin. Slice the leek, celery and carrot finely (julienne). Add the butter, rosemary and bay leaves to a large pan and place it over medium heat until melted.

Then add the sliced vegetables. Season with pepper and salt.

Stir and cook the vegetables for 3 minutes. Then add the shredded and diced chicken.

Cover the pan and cook the chicken and vegetables for 5 minutes. Then add the cream and ½ cup (120 ml) of the fresh chicken stock.
Look at this delicious waterzooi recipe! Do try out my chunky chicken stew with fresh leeks, celery, carrots and lots of cream... This is Belgian comfort food!

Cover the pan and cook the stew for 20 minutes until the potatoes are tender. Add the egg yolk and 2 tablespoons of the warm cream from the pan to a cup. Whisk and add it back to the pan to thicken the sauce.

Stir all the ingredients and then turn the heat very low. Check the seasoning and add extra pepper or salt to taste. Remove the rosemary and bay leaves. Divide the stew over deep plates and drizzle with the remaining cream sauce. Serve hot.', 4, 0, 0, 18.27, 0.66, 3.54, 0.22, FALSE, 'https://www.themealdb.com/images/media/meals/nmxec11782498644.jpg', 0),
(10, 'Bengali Chicken Curry with Potatoes', 'Heat the olive oil in a large skillet over medium-high heat. Cook and stir the onions in the hot oil until translucent, about 5 minutes. Add the ginger-garlic paste and continue cooking another 5 minutes. Reduce heat to medium; stir the tomatoes into the mixture and cook until the tomatoes are pulpy, 5 to 10 minutes. Season with the cayenne pepper, curry powder, garam masala, turmeric, and cumin; cook and stir another 5 minutes.

Add the chicken and potatoes to the mixture in the skillet; simmer, stirring occasionally, until the potatoes are tender and the chicken is no longer pink in the center, about 20 minutes. Sprinkle the cilantro over the mixture and continue simmering another 10 minutes. Serve hot.', 4, 0, 0, 308.09, 3.28, 3.85, 29.04, FALSE, 'https://www.themealdb.com/images/media/meals/9ya6o71780262651.jpg', 0),
(11, 'Brown Stew Chicken', 'Squeeze lime over chicken and rub well. Drain off excess lime juice.
Combine tomato, scallion, onion, garlic, pepper, thyme, pimento and soy sauce in a large bowl with the chicken pieces. Cover and marinate at least one hour.
Heat oil in a dutch pot or large saucepan. Shake off the seasonings as you remove each piece of chicken from the marinade. Reserve the marinade for sauce.
Lightly brown the chicken a few pieces at a time in very hot oil. Place browned chicken pieces on a plate to rest while you brown the remaining pieces.
Drain off excess oil and return the chicken to the pan. Pour the marinade over the chicken and add the carrots. Stir and cook over medium heat for 10 minutes.
Mix flour and coconut milk and add to stew, stirring constantly. Turn heat down to minimum and cook another 20 minutes or until tender.', 4, 0, 0, 647.02, 4.06, 23.08, 59.25, FALSE, 'https://www.themealdb.com/images/media/meals/sypxpx1515365095.jpg', 0),
(12, 'Chick-Fil-A Sandwich', 'Wrap the chicken loosely between plastic wrap and pound gently with the flat side of a meat tenderizer until about 1/2 inch thick all around.
Cut into two pieces, as even as possible.
Marinate in the pickle juice for 30 minutes to one hour (add a teaspoon of Tabasco sauce now for a spicy sandwich).
Beat the egg with the milk in a bowl.
Combine the flour, sugar, and spices in another bowl.
Dip the chicken pieces each into the egg on both sides, then coat in flour on both sides.
Heat the oil in a skillet (1/2 inch deep) to about 345-350.
Fry each cutlet for 2 minutes on each side, or until golden and cooked through.
Blot on paper and serve on toasted buns with pickle slices.', 4, 0, 0, 2708.62, 15.46, 136.60, 244.22, FALSE, 'https://www.themealdb.com/images/media/meals/sbx7n71587673021.jpg', 0),
(13, 'Chicken & chorizo rice pot', 'step 1
Heat the oil in a large flameproof casserole dish and brown the chicken pieces on all sides – you may have to do this in batches. Remove from the dish and put to one side.

step 2
Lower the heat, add the onion and pepper, and gently cook for 10 mins until softened. Add the garlic and chorizo, and cook for a further 2 mins until the chorizo has released some of its oils into the dish. Stir in the tomato purée and cook for 1 min more.

step 3
Return the chicken pieces to the dish along with the thyme, white wine and stock. Bring the liquid to a boil, cover the dish with a tight-fitting lid and lower the heat. Cook for 30 mins.

step 4
Tip in the rice and stir everything together. Cover, set over a low heat and cook for a further 15 mins, or until the rice is cooked and has absorbed most of the cooking liquid. Remove from the heat and leave the dish to sit for 10 mins to absorb any remaining liquid. Season to taste and scatter with parsley to serve.', 4, 0, 0, 2557.05, 90.88, 328.02, 90.93, FALSE, 'https://www.themealdb.com/images/media/meals/fk80jp1763280767.jpg', 0),
(14, 'Chicken & mushroom Hotpot', 'Heat oven to 200C/180C fan/gas 6. Put the butter in a medium-size saucepan and place over a medium heat. Add the onion and leave to cook for 5 mins, stirring occasionally. Add the mushrooms to the saucepan with the onions.

Once the onion and mushrooms are almost cooked, stir in the flour – this will make a thick paste called a roux. If you are using a stock cube, crumble the cube into the roux now and stir well. Put the roux over a low heat and stir continuously for 2 mins – this will cook the flour and stop the sauce from having a floury taste.

Take the roux off the heat. Slowly add the fresh stock, if using, or pour in 500ml water if you’ve used a stock cube, stirring all the time. Once all the liquid has been added, season with pepper, a pinch of nutmeg and mustard powder. Put the saucepan back onto a medium heat and slowly bring it to the boil, stirring all the time. Once the sauce has thickened, place on a very low heat. Add the cooked chicken and vegetables to the sauce and stir well. Grease a medium-size ovenproof pie dish with a little butter and pour in the chicken and mushroom filling.

Carefully lay the potatoes on top of the hot-pot filling, overlapping them slightly, almost like a pie top.

Brush the potatoes with a little melted butter and cook in the oven for about 35 mins. The hot-pot is ready once the potatoes are cooked and golden brown.', 4, 0, 0, 161.65, 3.75, 33.10, 1.08, FALSE, 'https://www.themealdb.com/images/media/meals/uuuspp1511297945.jpg', 0),
(15, 'Chicken Alfredo Primavera', 'Heat 1 tablespoon of butter and 2 tablespoons of olive oil in a large skillet over medium-high heat. Season both sides of each chicken breast with seasoned salt and a pinch of pepper. Add the chicken to the skillet and cook for 5-7 minutes on each side, or until cooked through.  While the chicken is cooking, bring a large pot of water to a boil. Season the boiling water with a few generous pinches of kosher salt. Add the pasta and give it a stir. Cook, stirring occasionally, until al dente, about 12 minutes. Reserve 1/2 cup of  pasta water before draining the pasta.  Remove the chicken from the pan and transfer it to a cutting board; allow it to rest. Turn the heat down to medium and dd the remaining 1 tablespoon of butter and olive oil to the same pan you used to cook the chicken. Add the veggies (minus the garlic) and red pepper flakes to the pan and stir to coat with the oil and butter (refrain from seasoning with salt until the veggies are finished browning). Cook, stirring often, until the veggies are tender, about 5 minutes. Add the garlic and a generous pinch of salt and pepper to the pan and cook for 1 minute.  Deglaze the pan with the white wine. Continue to cook until the wine has reduced by half, about 3 minutes. Stir in the milk, heavy cream, and reserved pasta water. Bring the mixture to a gentle boil and allow to simmer and reduce for 2-3 minutes. Turn off the heat and add the Parmesan cheese and cooked pasta. Season with salt and pepper to taste. Garnish with Parmesan cheese and chopped parsley, if desired.', 4, 0, 0, 3998.59, 130.78, 389.36, 195.27, FALSE, 'https://www.themealdb.com/images/media/meals/syqypv1486981727.jpg', 0),
(16, 'Chicken and Potato Roti', 'Add a pint of chicken stock to the simmer and put three tablespoons of sugar into a large saucepan on high; cook until the sugar caramelizes, then add the cubed chicken breasts and stir until the chicken browns.
Add chopped onions, garlic, parsley, thyme, jerk seasoning, salt, and the whole scotch bonnet pepper – do not cut up the pepper! Reduce the heat to low and let this simmer for 25 minutes.
In a large mixing bowl, sift the flour, and add a pinch of salt to taste.
Now add the first tablespoon of shortening, and with your fingers, rub the flour into the shortening until it forms a breadcrumb-like consistency.
Then add the second tablespoon of shortening and rub against the flour until it looks like breadcrumbs.
Now add the third tablespoon of shortening and repeat the process.
You should by now have used all the flour. Your bowl should be all breadcrumb-like; if you still have fresh flour, use another tablespoon of shortening until your fresh flour is all used up.
Add a small amount of water and mix with a butter knife; keep adding small amounts until your mixture forms a soft dough.
Now dust your surface with flour and roll out your pastry; you want to roll wafer-thin rounds – this mixture should make at least 12 roti skins.
Cover with a tea towel while returning to the pot.
Now peel the potatoes and cube them into small bite-size pieces.
After 25 minutes of simmering, add 1/2 pint of water and the potatoes to the pool.
Now cover and cook for 30 minutes on low heat.
Turn a flat baking tray upside down, lightly cover with foil, and place on the stovetop on high; cook each roti skin for 1 minute on each side until brown but not crisp.
Now pile up your cooked roti skins, remove the pot after 30 minutes, and remove the whole scotch bonnet.
Take the entire pot to the table with a pile of plates; each person assumes the roti skin, lays it flat on the scale, spoons some filling into the middle of the roti skin, and folds around the filling eats enjoy.', 4, 0, 0, 1940.23, 47.65, 335.42, 45.34, FALSE, 'https://www.themealdb.com/images/media/meals/mp9z0i1782238092.jpg', 0),
(17, 'Chicken Basquaise', 'Preheat the oven to 180°C/Gas mark 4. Have the chicken joints ready to cook. Heat the butter and 3 tbsp olive oil in a flameproof casserole or large frying pan. Brown the chicken pieces in batches on both sides, seasoning them with salt and pepper as you go. Don''t crowd the pan - fry the chicken in small batches, removing the pieces to kitchen paper as they are done.

Add a little more olive oil to the casserole and fry the onions over a medium heat for 10 minutes, stirring frequently, until softened but not browned. Add the rest of the oil, then the peppers and cook for another 5 minutes.

Add the chorizo, sun-dried tomatoes and garlic and cook for 2-3 minutes. Add the rice, stirring to ensure it is well coated in the oil. Stir in the tomato paste, paprika, bay leaves and chopped thyme. Pour in the stock and wine. When the liquid starts to bubble, turn the heat down to a gentle simmer. Press the rice down into the liquid if it isn''t already submerged and place the chicken on top. Add the lemon wedges and olives around the chicken.

Cover and cook in the oven for 50 minutes. The rice should be cooked but still have some bite, and the chicken should have juices that run clear when pierced in the thickest part with a knife. If not, cook for another 5 minutes and check again.', 4, 0, 0, 2097.14, 57.90, 248.11, 79.88, FALSE, 'https://www.themealdb.com/images/media/meals/wruvqv1511880994.jpg', 0),
(18, 'Chicken Congee', 'STEP 1 - MARINATING THE CHICKEN
In a bowl, add chicken, salt, white pepper, ginger juice and then mix it together well.
Set the chicken aside.
STEP 2 - RINSE THE WHITE RICE
Rinse the rice in a metal bowl or pot a couple times and then drain the water.
STEP 2 - BOILING THE WHITE RICE
Next add 8 cups of water and then set the stove on high heat until it is boiling. Once rice porridge starts to boil, set the stove on low heat and then stir it once every 8-10 minutes for around 20-25 minutes.
After 25 minutes, this is optional but you can add a little bit more water to make rice porridge to make it less thick or to your preference.
Next add the marinated chicken to the rice porridge and leave the stove on low heat for another 10 minutes.
After an additional 10 minutes add the green onions, sliced ginger, 1 pinch of salt, 1 pinch of white pepper and stir for 10 seconds.
Serve the rice porridge in a bowl
Optional: add Coriander on top of the rice porridge.', 4, 0, 0, 432.65, 8.19, 95.69, 0.11, FALSE, 'https://www.themealdb.com/images/media/meals/1529446352.jpg', 0),
(19, 'Chicken Couscous', 'Heat the olive oil in a large frying pan and cook the onion for 1-2 mins just until softened. Add the chicken and fry for 7-10 mins until cooked through and the onions have turned golden. Grate over the ginger, stir through the harissa to coat everything and cook for 1 min more.

Tip in the apricots, chickpeas and couscous, then pour over the stock and stir once. Cover with a lid or tightly cover the pan with foil and leave for about 5 mins until the couscous has soaked up all the stock and is soft. Fluff up the couscous with a fork and scatter over the coriander to serve. Serve with extra harissa, if you like.', 4, 0, 0, 2030.00, 134.09, 291.54, 33.60, FALSE, 'https://www.themealdb.com/images/media/meals/qxytrx1511304021.jpg', 0),
(20, 'Chicken Enchilada Casserole', 'Cut each chicken breast in about 3 pieces, so that it cooks faster and put it in a small pot. Pour Enchilada sauce over it and cook covered on low to medium heat until chicken is cooked through, about 20 minutes. No water is needed, the chicken will cook in the Enchilada sauce. Make sure you stir occasionally so that it doesn''t stick to the bottom.
Remove chicken from the pot and shred with two forks.
Preheat oven to 375 F degrees.
Start layering the casserole. Start with about ¼ cup of the leftover Enchilada sauce over the bottom of a baking dish. I used a longer baking dish, so that I can put 2 corn tortillas across. Place 2 tortillas on the bottom, top with ⅓ of the chicken and ⅓ of the remaining sauce. Sprinkle with ⅓ of the cheese and repeat starting with 2 more tortillas, then chicken, sauce, cheese. Repeat with last layer with the remaining ingredients, tortillas, chicken, sauce and cheese.
Bake for 20 to 30 minutes uncovered, until bubbly and cheese has melted and started to brown on top.
Serve warm.', 4, 0, 0, 184.88, 0.51, 29.77, 10.22, FALSE, 'https://www.themealdb.com/images/media/meals/qtuwxu1468233098.jpg', 0),
(21, 'Chicken Fajita Mac and Cheese', 'Fry your onion, peppers and garlic in olive oil until nicely translucent. Make a well in your veg and add your chicken. Add your seasoning and salt. Allow to colour slightly.
Add your cream, stock and macaroni.
Cook on low for 20 minutes. Add your cheeses, stir to combine.
Top with roasted peppers and parsley.', 4, 0, 0, 1617.11, 59.69, 20.24, 144.06, FALSE, 'https://www.themealdb.com/images/media/meals/qrqywr1503066605.jpg', 0),
(22, 'Chicken Fried Rice', 'Fried rice is best made with leftover rice that''s at least a day old. Otherwise it becomes gummy in the skillet.
If you don’t have any leftover rice from the night before, cook a batch of rice and spread it on a large baking sheet or several large plates. Let the rice dry out for about 1 to 2 hours before using it for fried rice.

Rice sticks to the pan very easily, so make sure to use a wok or pan that doesn’t have a sticky surface. I usually cook stir-fries in my seasoned carbon steel wok, but cast iron or nonstick pans work well, too. You might need to add a little more oil if things aren’t releasing easily.

Prepare the chicken:
Chop the chicken into small 1/4-inch to 1/2-inch cubes. Sprinkle 1/2 teaspoon of salt over the chicken and mix to combine. Set the chicken aside for about 10 minutes (I usually use this time to chop all the vegetables).

Scramble the egg:
Heat a wok or large sauté pan over medium-high heat. Swirl in a tablespoon of oil and add the whisked eggs. Use a spatula to quickly scramble the eggs, breaking the curds into smaller pieces as they come together. Transfer the eggs to a plate.

Cook the chicken:
Add another tablespoon of oil in the wok or pan. Add the chicken and cook for 4 to 5 minutes, stirring occasionally. Turn off the heat and transfer the cooked chicken to a plate.

Using your spatula, scrape off any chicken bits that are still stuck to the wok so they don''t burn during the next step. You can also use paper towels to wipe down your wok or pan.

Cook the vegetables:
Swirl 1 tablespoon of oil into the wok over medium-high heat. Add the diced onions and cook them for 1 minute, until they start to soften. Mix in the minced garlic and ginger and cook until fragrant, about 30 seconds. Add the diced carrots and cook for 2 minutes, stirring frequently. Add 1/2 teaspoon salt and the peas, and stir to incorporate.

Cook the rice:
Add the rice to the wok or pan on top of the vegetables and stir to combine. Using the back of your spatula, smash any large chunks of rice to break them apart. Add the white and green parts of the sliced scallions (save the dark green parts) and five-spice powder. Stir to incorporate. If the rice starts to stick to the pan, stir in a little more oil.

Drizzle the soy sauce and sesame oil over the rice and stir to incorporate. Stir in the cooked chicken, scrambled eggs, and the dark parts of the scallions. Stir briefly to bring it together, and cook for another 1 to 2 minutes.

Serve:
Taste, and add more soy sauce if necessary. Serve immediately.', 4, 0, 0, 1553.87, 128.07, 28.24, 99.59, FALSE, 'https://www.themealdb.com/images/media/meals/wuyd2h1765655837.jpg', 0),
(23, 'Chicken Ham and Leek Pie', 'Heat the chicken stock in a lidded saucepan. Add the chicken breast and bring to a low simmer. Cover with a lid and cook for 10 minutes. Remove the chicken breasts from the water with tongs and place on a plate. Pour the cooking liquor into a large jug.
Melt 25g/1oz of the butter in a large heavy-based saucepan over a low heat. Stir in the leeks and fry gently for two minutes, stirring occasionally until just softened. Add the garlic and cook for a further minute. Add the remaining butter and stir in the flour as soon as the butter has melted. Cook for 30 seconds, stirring constantly.
Slowly pour the milk into the pan, just a little at a time, stirring well between each adding. Gradually add 250ml/10fl oz of the reserved stock and the wine, if using, stirring until the sauce is smooth and thickened slightly. Bring to a gentle simmer and cook for 3 minutes.
Season the mixture, to taste, with salt and freshly ground black pepper. Remove from the heat and stir in the cream. Pour into a large bowl and cover the surface of the sauce with cling ilm to prevent a skin forming. Set aside to cool.
Preheat the oven to 200C/400F/Gas 6. Put a baking tray in the oven to heat.
For the pastry, put the flour and butter in a food processor and blend on the pulse setting until the mixture resembles fine breadcrumbs. With the motor running, add the beaten egg and water and blend until the mixture forms a ball. Portion off 250g/10oz of pastry for the lid.
Roll the remaining pastry out on a lightly floured surface, turning the pastry frequently until around 5mm/¼in thick and 4cm/1½in larger than the pie dish. Lift the pastry over the rolling pin and place it gently into the pie dish. Press the pastry firmly up the sides, making sure there are no air bubbles. Leave the excess pastry overhanging the sides.
Cut the chicken breasts into 3cm/1¼in pieces. Stir the chicken, ham and leeks into the cooled sauce. Pour the chicken filling into the pie dish. Brush the rim of the dish with beaten egg. Roll out the reserved pastry for the lid.
Cover the pie with the pastry lid and press the edges together firmly to seal. Trim any excess pastry.
Make a small hole in the centre of the pie with the tip of a knife. Glaze the top of the pie with beaten egg. Bake on the preheated tray in the centre of the oven for 35-40 minutes or until the pie is golden-brown all over and the filling is piping hot.', 4, 0, 0, 3188.14, 56.17, 449.17, 128.44, FALSE, 'https://www.themealdb.com/images/media/meals/xrrtss1511555269.jpg', 0),
(24, 'Chicken Handi', 'Take a large pot or wok, big enough to cook all the chicken, and heat the oil in it. Once the oil is hot, add sliced onion and fry them until deep golden brown. Then take them out on a plate and set aside.
To the same pot, add the chopped garlic and sauté for a minute. Then add the chopped tomatoes and cook until tomatoes turn soft. This would take about 5 minutes.
Then return the fried onion to the pot and stir. Add ginger paste and sauté well.
Now add the cumin seeds, half of the coriander seeds and chopped green chillies. Give them a quick stir.
Next goes in the spices – turmeric powder and red chilli powder. Sauté the spices well for couple of minutes.
Add the chicken pieces to the wok, season it with salt to taste and cook the chicken covered on medium-low heat until the chicken is almost cooked through. This would take about 15 minutes. Slowly sautéing the chicken will enhance the flavor, so do not expedite this step by putting it on high heat.
When the oil separates from the spices, add the beaten yogurt keeping the heat on lowest so that the yogurt doesn’t split. Sprinkle the remaining coriander seeds and add half of the dried fenugreek leaves. Mix well.
Finally add the cream and give a final mix to combine everything well.
Sprinkle the remaining kasuri methi and garam masala and serve the chicken handi hot with naan or rotis. Enjoy!', 4, 0, 0, 885.06, 11.69, 55.26, 67.45, FALSE, 'https://www.themealdb.com/images/media/meals/wyxwsp1486979827.jpg', 0),
(25, 'Chicken in Orange Sauce Recipe (Pollo a la Naranja)', 'Place the olive oil and butter in a large sauce pan over medium heat. Add the chopped onions, red bell pepper and garlic. Cook for about 3 minutes, stirring often until the vegetables are soft.
Add the chicken legs and season with salt and pepper. Cook for about 1 minute on each side.

Add the chicken broth, orange juice and cook for about 2 minutes scraping the bottom of the pan with a wooden spoon. Add the brown sugar and cover the pot. Reduce the heat to medium and cook for about 45 minutes or until chicken is cooked.
Spoon the sauce over the chicken and serve over white rice. Garnish with fresh cilantro.', 4, 0, 0, 451.04, 5.18, 48.69, 28.91, FALSE, 'https://www.themealdb.com/images/media/meals/uuns781783804024.jpg', 0),
(26, 'Chicken Karaage', 'Add the ginger, garlic, soy sauce, sake and sugar to a bowl and whisk to combine. Add the chicken, then stir to coat evenly. Cover and refrigerate for at least 1 hour.

Add 1 inch of vegetable oil to a heavy bottomed pot and heat until the oil reaches 360 degrees F. Line a wire rack with 2 sheets of paper towels and get your tongs out. Put the potato starch in a bowl

Add a handful of chicken to the potato starch and toss to coat each piece evenly.

Fry the karaage in batches until the exterior is a medium brown and the chicken is cooked through. Transfer the fried chicken to the paper towel lined rack. If you want the karaage to stay crispy longer, you can fry the chicken a second time, until it''s a darker color after it''s cooled off once. Serve with lemon wedges.', 4, 0, 0, 1027.52, 2.06, 80.76, 78.87, FALSE, 'https://www.themealdb.com/images/media/meals/tyywsw1505930373.jpg', 0),
(27, 'Chicken Liver Pate Recipe', 'Clean livers of sinews and gall.
Put into a fireproof casserole with all other ingredients roughly chopped.
Season and cover with milk.
Put the lid on the casserole and cook in a slow oven (300ºF) for 2 hours.
Liquidize in a blender.
Adjust seasoning.
Add sherry or brandy.
Put in a dish and cover with melted butte', 4, 0, 0, 1126.77, 147.30, 2.37, 55.59, FALSE, 'https://www.themealdb.com/images/media/meals/hob03q1780264260.jpg', 0),
(28, 'Chicken Lollipop', 'Wash chicken with lemon
Drain and season chicken
Using shears, cut through the meat at the tip of the drumettes
Add all seasoning ingredients to the drumettes
Pour oil into a deep fryer, or saucepan to the level of about 5 inches so that the chicken will be submerged
Fry until medium brown, add your favorite sauce (I used honey garlic barbecue sauce) to place in the oven
Or fry until golden brown if you''re not putting it in the oven
Using a silicon brush add sauce to chicken and place in the oven', 4, 0, 0, 2012.77, 159.69, 76.95, 116.13, FALSE, 'https://www.themealdb.com/images/media/meals/nz0lg71784671684.jpg', 0),
(29, 'Chicken Mandi', '1. Clean and cut the chicken; marinate briefly with salt, turmeric and a little oil.
2. Rinse and soak basmati rice 20–30 minutes.
3. In a large pot, heat ghee/oil. Fry chopped onion until golden. Add minced garlic and green chillies and fry 1–2 min.
4. Add whole spices (cardamom, cloves, cinnamon, bay leaves) and ground spices (coriander, cumin). Stir until fragrant.
5. Add chicken pieces, brown lightly and add enough water/chicken stock to cover. Simmer until chicken is nearly cooked.
6. Remove chicken; measure remaining liquid and add soaked rice. Bring to a boil, then reduce heat, cover and cook rice until almost done.
7. Return the chicken to the rice pot on top, cover tightly and steam on low for 10–15 min so flavors meld.
8. (Optional) For authentic smoky aroma: heat a small charcoal until red hot, place it on a small foil cup in the centre of the pot, add a tsp of butter/oil on the coal then cover immediately to trap smoke for 5–10 minutes. Remove coal.
9. Garnish with fried onions, chopped coriander and serve with chutney or raita.', 4, 0, 0, 1545.11, 28.88, 344.01, 3.81, FALSE, 'https://www.themealdb.com/images/media/meals/er4d081765186828.jpg', 0),
(30, 'Chicken Marengo', 'Heat the oil in a large flameproof casserole dish and stir-fry the mushrooms until they start to soften. Add the chicken legs and cook briefly on each side to colour them a little.
Pour in the passata, crumble in the stock cube and stir in the olives. Season with black pepper – you shouldn’t need salt. Cover and simmer for 40 mins until the chicken is tender. Sprinkle with parsley and serve with pasta and a salad, or mash and green veg, if you like.', 4, 0, 0, 932.04, 7.72, 23.00, 32.21, FALSE, 'https://www.themealdb.com/images/media/meals/qpxvuq1511798906.jpg', 0),
(31, 'Chicken Parmentier', '1. Boil the peeled potatoes in a large pot of water over high heat for 15-20 minutes, until a knife slides through with no resistance.
2. Drain the potatoes, then push them through a potato ricer or mash thoroughly. Stir in the butter, double cream and egg yolks until smooth. Season to taste and set aside.
3. Melt the 30 g butter in a large pan over medium heat. Gently fry the shallots, carrots and celery for 8-10 minutes until soft, then stir in the garlic clove for 1 minute.
4. Pour the white wine into the pan and cook over medium heat for 1 minute, scraping up any browned bits from the base.
5. Stir in the tomato puree, tinned tomatoes and chicken stock. Simmer over medium-low heat for 10-15 minutes, until the sauce has thickened.
6. Add the cooked shredded chicken, black olives and parsley to the pan. Season to taste and heat through for 2 minutes.
7. Preheat the oven to 180C/160C Fan/Gas 4. Spoon the filling into a 20x30cm ovenproof dish and spread the mashed potato evenly over the top.
8. Grate the Gruyere cheese over the potato and bake for 30-35 minutes, until piping hot and the potato topping is golden-brown.', 4, 25, 70, 322.23, 24.99, 20.41, 20.12, FALSE, 'https://www.themealdb.com/images/media/meals/uwvxpv1511557015.jpg', 1),
(32, 'Chicken Quinoa Greek Salad', 'Cook the quinoa following the pack instructions, then rinse in cold water and drain thoroughly.

Meanwhile, mix the butter, chilli and garlic into a paste. Toss the chicken fillets in 2 tsp of the olive oil with some seasoning. Lay in a hot griddle pan and cook for 3-4 mins each side or until cooked through. Transfer to a plate, dot with the spicy butter and set aside to melt.

Next, tip the tomatoes, olives, onion, feta and mint into a bowl. Toss in the cooked quinoa. Stir through the remaining olive oil, lemon juice and zest, and season well. Serve with the chicken fillets on top, drizzled with any buttery chicken juices.', 4, 0, 0, 1928.81, 170.07, 151.51, 78.08, FALSE, 'https://www.themealdb.com/images/media/meals/k29viq1585565980.jpg', 0),
(33, 'Chicken Salad With Mushrooms and Bacon', 'Place chicken breast in a saucepan and cover with water. Bring to a boil, add 1 tsp salt and simmer for approximately 15 minutes. Allow chicken to cool and then shred meat with two forks.
Finely chop shallot/red onion.
Stir mayonnaise, crème fraîche, Dijon mustard and apple cider vinegar to combine. Season with salt, pepper and extra Dijon mustard to taste. Combine with onion and chicken.
Fry bacon until crisp and transfer to plate lined with paper towels.
Rinse mushrooms, slice and fry in the same pan as bacon until golden (approximately 5 minutes). Season with a bit of salt and pepper.
Arrange your chicken salad in a serving dish, topped with crisp bacon, mushrooms and chopped parsley. Serve on a slice of light or dark bread.', 4, 0, 0, 1185.69, 126.11, 3.90, 70.78, FALSE, 'https://www.themealdb.com/images/media/meals/t5rgav1784659936.jpg', 0),
(34, 'Chicken Shawarma with homemade garlic herb yoghurt sauce', '1
Start by cutting your chicken up into reasonably small slices. Grab your ziplock bag and dump the freshly sliced chicken inside.
2
Add garlic, coriander, cumin, cardomom, cayenne pepper, paprika, salt, pepper, lemon juice and olive oil to the bag. Close the bag and mix thoroughly. Place in fridge for 10-12 hours (shorter is fine but longer is better).
3
Once ready to cook, heat your fry pan to medium-high and add a tiny bit of olive oil. Fry one side of all of your flatbreads until slightly toasty. Remove from pan, add enough oil to coat the fry pan. Put crumble fries into air fryer on 180 for 15 minutes shaking occasionally.
4
The pan should be pretty hot by now, add the chicken in 2 batches (unless you have a big fry pan) to avoid overcrowding. The chicken should get a nice sear and darker colour which is perfect. Cook for a further 5-8 minutes or until cooked through. Repeat with next chicken batch.
5
While chicken is cooking, place your Greek yoghurt into a bowl. Combine garlic, finely chopped mint and parsley, squeeze or so of lemon and cumin. Combine and add salt to taste. In a small bowl, combine 1tsp garlic powder, paprika, cumin, onion powder, oregano, dried parsley, cayenne pepper (optional) mix and leave aside for fries.
6
Season fries immediately once cooked and add salt to taste. Once the chicken is complete, serve immediately by laying out your flatbread, spreading the sauce evenly over the bread, add lettuce, onion, tomato, fries, chicken, feta and more sauce on top. Serve immediately.', 4, 0, 0, 2219.75, 330.54, 10.40, 88.48, FALSE, 'https://www.themealdb.com/images/media/meals/hcg6l91763596970.jpg', 0),
(35, 'Chicken wings with cumin, lemon & garlic', 'step 1
Using a pair of sharp kitchen scissors, cut each wing at the knuckle into two pieces. Mix the garlic, lemon zest and juice, cumin and oil with plenty of seasoning, then tip into a dish with the chicken wings and toss to coat. Cover and put in the fridge to marinate for at least 1 hr, or overnight if you have time.

step 2
Heat oven to 200C/180C fan/gas 6, or heat an outdoor barbecue. Bake the chicken wings on an oven tray for 45-50 mins until crisp, or barbecue for 20 mins, drizzling over the honey for the final 10 mins of each method. Serve on a platter with plenty of paper napkins. Fill small bowls with olives, pistachios or almonds, dates and pickled chillies and flatbreads to serve alongside, along with the dishes below.', 4, 0, 0, 313.42, 2.21, 12.77, 29.53, FALSE, 'https://www.themealdb.com/images/media/meals/4hzyvq1763792564.jpg', 0),
(36, 'Chicken with saffron, raisins & pine nuts', 'step 1
Heat a large frying pan on a high heat and season the chicken. Add the olive oil to the pan, then the chicken. Brown for about 5 mins on each side, remove onto a plate, then set aside.

step 2
Lower the heat to medium. In the remaining fat, fry the onions for 3 mins, then add the garlic and saffron. Cook for 3-4 mins more. Add the sherry, then simmer for 3-5 mins until syrupy.

step 3
Put the chicken leg pieces back into the pan, tip in the stock, thyme and raisins, cover, then gently cook on a low heat for 20 mins. Add the breast meat and any juices left on the plate. Simmer for 10 mins more until cooked through and the sauce in the pan has reduced.

step 4
While the chicken is cooking, heat oven to 200C/180C fan/gas 6. Scatter the pine nuts over a baking sheet, then roast for 10 mins until golden and toasted. Once the chicken has cooked through, season to taste, scatter with pine nuts and parsley, then serve with rice.', 4, 0, 0, 389.07, 8.27, 40.82, 23.14, FALSE, 'https://www.themealdb.com/images/media/meals/4mhr3u1763481087.jpg', 0),
(37, 'Chinese Orange Chicken', 'Make the orange sauce:
Whisk together sauce ingredients in a medium bowl. Set aside.


Prep the chicken:
Cut chicken into about 1-inch cubes. Whisk eggs with salt and black pepper in a bowl and add chicken. Stir together.

In a separate bowl, whisk together flour and cornstarch. Remove chicken from eggs with a slotted spoon or tongs, letting excess egg drain off, then transfer to cornstarch mixture and coat well.


Fry the chicken:
Add oil to a large 10- to 12-inch skillet. Heat over medium-high heat until it reaches 350°F. If you don’t have a thermometer, you can also test the temperature by sprinkling in some flour. If the oil is hot enough, it should fizzle immediately.

Once oil is hot, fry the chicken in two batches. The oil might not completely cover the chicken—that’s okay. Cook for 3 to 4 minutes. Flip the chicken pieces and cook until the chicken is cooked through, about 3 to 4 more minutes. Total cook time is about 6 to 8 minutes.

Remove fried chicken cubes and transfer to a plate lined with paper towels, so the chicken can drain. Repeat until all the chicken is cooked.


Simmer the chicken in the sauce:
Once chicken is done, pour out hot oil and wipe pan clean. Add a fresh tablespoon of oil along with chopped garlic and shallot. Cook for a minute and then add the sauce. Simmer the sauce until it starts to thicken.

Once the sauce is lightly bubbling, add fried chicken and toss together to coat. The sauce should continue to thicken and stick to the chicken. Let simmer for a minute or two more. Serve orange chicken over cooked white rice, garnished with sesame seeds and fresh scallions.

Did you love this recipe? Let us know with a rating and review!


LEFTOVERS! The orange chicken keeps well in the fridge for 5 days. Reheat in a skillet with a splash of water over low heat. Freeze the orange chicken for up to 3 months, but be sure to thaw it before reheating so the chicken doesn’t clump together.', 4, 0, 0, 6614.76, 185.35, 225.84, 559.35, FALSE, 'https://www.themealdb.com/images/media/meals/s73ytv1765567838.jpg', 0),
(38, 'Coq au vin', 'Heat 1 tbsp of the oil in a large, heavy-based saucepan or flameproof dish. Tip in the bacon and fry until crisp. Remove and drain on kitchen paper. Add the shallots to the pan and fry, stirring or shaking the pan often, for 5-8 mins until well browned all over. Remove and set aside with the bacon.
Pat the chicken pieces dry with kitchen paper. Pour the remaining oil into the pan, then fry half the chicken pieces, turning regularly, for 5-8 mins until well browned. Remove, then repeat with the remaining chicken. Remove and set aside.
Scatter in the garlic and fry briefly, then, with the heat medium-high, pour in the brandy or Cognac, stirring the bottom of the pan to deglaze. The alcohol should sizzle and start to evaporate so there is not much left.
Return the chicken legs and thighs to the pan along with any juices, then pour in a little of the wine, stirring the bottom of the pan again. Stir in the rest of the wine, the stock and tomato purée, drop in the bouquet garni, season with pepper and a pinch of salt, then return the bacon and shallots to the pan. Cover, lower the heat to a gentle simmer, add the chicken breasts and cook for 50 mins-1hr.
Just before ready to serve, heat the oil for the mushrooms in a large non-stick frying pan. Add the mushrooms and fry over a high heat for a few mins until golden. Remove and keep warm.
Lift the chicken, shallots and bacon from the pan and transfer to a warmed serving dish. Remove the bouquet garni. To make the thickener, mix the flour, olive oil and butter in a small bowl using the back of a teaspoon. Bring the wine mixture to a gentle boil, then gradually drop in small pieces of the thickener, whisking each piece in using a wire whisk. Simmer for 1-2 mins. Scatter the mushrooms over the chicken, then pour over the wine sauce. Garnish with chopped parsley.', 4, 0, 0, 358.95, 10.26, 28.76, 23.85, FALSE, 'https://www.themealdb.com/images/media/meals/qstyvs1505931190.jpg', 0),
(39, 'Creamy Mustard Chicken', 'Pat the chicken dry and season the pieces with salt, pepper and paprika.
Heat a saucepan over medium high heat and add the oil. Let the oil heat for a few seconds. Add the chicken and cook to sear all the sides turning the pieces a couple of times until they are golden browned about 10 minutes.
Transfer the browned chicken to a plate and set a side. Add the onions and garlic to the skillet and cook for about 2 minutes or until soft. Add the chicken broth, mustard, honey and cream. Season with salt and black pepper.

Stir well and return the chicken pieces to the pan. Cover the pan and cook over medium low for about 45 minutes or until the chicken is cooked. The final temperature for chicken legs should be 170˚F.
Serve warm over white rice and garnish with chopped parsley.', 4, 0, 0, 1392.07, 10.13, 18.25, 136.20, FALSE, 'https://www.themealdb.com/images/media/meals/4htbtm1783803558.jpg', 0),
(40, 'Crock Pot Chicken Baked Tacos', 'Put the uncooked chicken breasts in the crock pot. Pour the full bottle of salad dressing over the chicken. Sprinkle the rest of the ingredients over the top and mix them in a bit with a spoon.
Cover your crock pot with the lid and cook on high for 4 hours.
Remove all the chicken breasts from the crock pot and let cool.
Shred the chicken breasts and move to a glass bowl.
Pour most of the liquid over the shredded chicken.
FOR THE TACOS:
Make the guacamole sauce by mixing the avocado and green salsa together. Pour the guacamole mixture through a strainer until smooth and transfer to a squeeze bottle. Cut the tip off the lid of the squeeze bottle to make the opening more wide if needed.
Make the sour cream sauce by mixing the sour cream and milk together until you get a more liquid sour cream sauce. Transfer to a squeeze bottle.
In a 9x 13 glass baking dish, fill all 12+ tacos with a layer of refried beans, cooked chicken and shredded cheese.
Bake at 450 for 10-15 minutes just until the cheese is melted and bubbling.
Out of the oven top all the tacos with the sliced grape tomaotes, jalapeno and cilantro.
Finish with a drizzle of guacamole and sour cream.
Enjoy!', 4, 0, 0, 2101.07, 105.03, 39.64, 150.68, FALSE, 'https://www.themealdb.com/images/media/meals/ypxvwv1505333929.jpg', 0),
(41, 'Easy Spanish chicken', 'step 1
Heat the oven to 200C/180C fan/gas 6. Heat the olive oil in a large ovenproof frying pan over a medium heat and fry the onion, chorizo and peppers along with a pinch of salt and pepper for 15 mins until the veg has softened and the chorizo has released its oils. Add the paprika and garlic, and cook for another few minutes until fragrant.

step 2
Tip in the chopped tomatoes, olives and butter beans, stir to combine and season. Nestle in the chicken thighs and season well. Transfer to the oven and bake for 40 mins until the chicken skin is crisp and the meat cooked through and tender. Scatter with the parsley and serve.

Watch after ad (0.04):
3 Budget Egg Ideas', 4, 0, 0, 1661.86, 64.52, 184.85, 109.38, FALSE, 'https://www.themealdb.com/images/media/meals/kzxflc1763194887.jpg', 0),
(42, 'Extra crispy chicken wings', 'Wash chicken and pat dry
Place in a large bowl
Season with garlic, salt, pepper and turmeric (you can expand your seasoning options if you''d like.
Marinate for at least an hour
Pour some tapioca flour on a plate
Coat the wings with the cassava flour and place them on a rack or plater to set. Leave them for at least 30minutes to an hour.
Heat the oil in the saucepan until it’s hot.
Place wings in pan on medium heat, until light brown.
Drain on a paper towel, and let the wings rest for at least 10 minutes, then return the wings to the hot pan on high heat and fry until golden brown.
Enjoy!', 4, 0, 0, 2383.98, 171.56, 165.28, 116.05, FALSE, 'https://www.themealdb.com/images/media/meals/feh9k21784665694.jpg', 0),
(43, 'French Onion Chicken with Roasted Carrots & Mashed Potatoes', '1

Preheat oven to 425 degrees. Wash and dry all produce. Trim, peel, and cut carrots on a diagonal into ¼-inch-thick pieces. Dice potatoes into ½-inch pieces. Halve, peel, and thinly slice onion.

2

Toss carrots on a baking sheet with a drizzle of oil, salt, and pepper. Roast until browned and tender, 15-20 minutes.

3

Meanwhile, place potatoes in a medium pot with enough salted water to cover by 2 inches. Bring to a boil and cook until tender, 12-15 minutes. Drain and return potatoes to pot; cover to keep warm.

4

While potatoes cook, heat a drizzle of oil in a large pan over medium-high heat. Add onion and cook, stirring occasionally, until lightly browned and softened, 8-10 minutes. Sprinkle with 1 tsp sugar (2 tsp for 4 servings). Stir in stock concentrate and 2 TBSP water (¼ cup for 4); season with salt and pepper. Cook until jammy, 2-3 minutes more. Turn off heat; transfer to a small bowl. Wash out pan.

5

Pat chicken dry with paper towels; season all over with salt and pepper. Heat a drizzle of oil in pan used for onion over medium-high heat. Add chicken and cook until browned and cooked through, 5-6 minutes per side. In the last 1-2 minutes of cooking, top with caramelized onion and cheese. Cover pan until cheese melts. (If your pan doesn’t have a lid, cover with a baking sheet!)

6

Heat pot with drained potatoes over low heat; mash with sour cream, 2 TBSP butter (4 TBSP for 4 servings), salt, pepper, and a splash of water (or milk, for extra richness) until smooth. Divide chicken, roasted carrots, and mashed potatoes between plates.', 4, 0, 0, 782.28, 76.00, 37.22, 37.47, FALSE, 'https://www.themealdb.com/images/media/meals/b5ft861583188991.jpg', 0),
(44, 'General Tsos Chicken', 'DIRECTIONS:
STEP 1 - SAUCE
In a bowl, add 2 Cups of water, 2 Tablespoon soy sauce, 2 Tablespoon white vinegar, sherry cooking wine, 1/4 Teaspoon white pepper, minced ginger, minced garlic, hot pepper, ketchup, hoisin sauce, and sugar.
Mix together well and set aside.
STEP 2 - MARINATING THE CHICKEN
In a bowl, add the chicken, 1 pinch of salt, 1 pinch of white pepper, 2 egg whites, and 3 Tablespoon of corn starch
STEP 3 - DEEP FRY THE CHICKEN
Deep fry the chicken at 350 degrees for 3-4 minutes or until it is golden brown and loosen up the chicken so that they don''t stick together.
Set the chicken aside.
STEP 4 - STIR FRY
Add the sauce to the wok and then the broccoli and wait until it is boiling.
To thicken the sauce, whisk together 2 Tablespoon of cornstarch and 4 Tablespoon of water in a bowl and slowly add to your stir-fry until it''s the right thickness.
Next add in the chicken and stir-fry for a minute and serve on a plate', 4, 0, 0, 1433.77, 22.25, 263.28, 30.68, FALSE, 'https://www.themealdb.com/images/media/meals/1529444113.jpg', 0),
(45, 'Honey Balsamic Chicken with Crispy Broccoli & Potatoes', '2 Servings

1. Preheat oven to 425 degrees. Wash and dry all produce. Cut potatoes into 1/2-inch-thick wedges. Toss on one side of a baking sheet with a drizzle of oil, salt, and pepper. (For 4 servings, spread potatoes out across entire sheet.) Roast on top rack for 5 minutes (we''ll add the broccoli then). 

2. Meanwhile, cut broccoli florets into bite-size pieces, if necessary. Peel and finely chop garlic. In a small microwave-safe bowl, combine 1 TBSP olive oil (2 TBSP for 4 servings) and half the garlic. Microwave until garlic sizzles, 30 seconds. 

3. Once potatoes have roasted 5 minutes, remove sheet from oven and add broccoli to empty side; carefully toss with garlic oil, salt, and pepper. (For 4 servings, add broccoli to a second sheet.) Continue roasting until potatoes and broccoli are browned and crispy, 15-20 minutes more. 

4. While veggies roast, pat chicken dry with paper towels; season all over with salt and pepper. Heat a drizzle of oil in a large pan over medium-high heat. Add chicken and cook until browned and cooked through, 5-6 minutes per side. (If chicken browns too quickly, reduce heat to medium.) Turn off heat; set chicken aside to rest. Wash out pan. 

5. Heat pan used for chicken over medium-high heat. Add a drizzle of oil and remaining garlic; cook until fragrant, 30 seconds. Stir in vinegar, honey, stock concentrate, and 1/4 cup water (1/3 cup for 4 servings). Simmer until thick and glossy, 2-3 minutes. Remove from heat and stir in 1 TBSP butter (2 TBSP for 4). Season with salt and pepper. 

6. Return chicken to pan and turn to coat in glaze. Divide chicken, broccoli, and potatoes between plates. Spoon any remaining glaze over chicken and serve.', 4, 0, 0, 261.45, 0.80, 2.24, 29.08, FALSE, 'https://www.themealdb.com/images/media/meals/kvbotn1581012881.jpg', 0),
(46, 'Jamaican Curry Chicken Recipe', 'Equipment

Dutch Oven

Instructions
 
Add chicken thighs, all-purpose seasoning, 1 tablespoon of curry powder, onion, green onions, green pepper, garlic cloves, scotch bonnet pepper (if using), and thyme to a large bowl and combine, making sure all chicken pieces are covered with the seasoning. Cover and refrigerate for at least 1 hour or up to overnight.
One the chicken is done marinating, remove onions, peppers, and garlic cloves from chicken and set aside.
Heat olive oil in a large heavy bottom pot over medium heat. Add remaining curry powder and stir, cooking for about 20-30 seconds. Add onions, green pepper, garlic cloves, thyme, and scotch bonnet pepper (if using) to pot and stir until onions have softened, about 3-5 minutes. If your onions and peppers are looking dry, add about 1 tablespoon of water.
Add chicken and ¼ cup of water to the pot. Cover and reduce heat to medium low. Cook, stirring occasionally, for 30-35 minutes.
When there is about 15 minutes remaining, stir in potato and continue to cook covered.
Once chicken is cooked and potatoes are softened, remove from heat. Salt and pepper to taste.', 4, 0, 0, 2274.68, 236.24, 2.02, 141.87, FALSE, 'https://www.themealdb.com/images/media/meals/o5fuq51764789643.jpg', 0);
SELECT setval('recipes_id_seq', (SELECT MAX(id) FROM recipes));

-- 3. Catalog Recipe Ingredient Lines
INSERT INTO recipe_ingredients (id, recipe_id, theoretical_ingredient_id, sub_recipe_id, display_amount, display_unit, canonical_grams) VALUES
(24, 7, 15, NULL, 2.00, 'UNIT', 2.00),
(25, 7, 16, NULL, 1.00, 'TABLESPOON', 15.00),
(26, 7, 17, NULL, 4.00, 'TABLESPOON', 60.00),
(27, 7, 18, NULL, 0.50, 'UNIT', 0.50),
(28, 7, 19, NULL, 2.00, 'UNIT', 2.00),
(29, 7, 20, NULL, 250.00, 'GRAM', 250.00),
(30, 7, 21, NULL, 0.25, 'UNIT', 0.25),
(31, 7, 22, NULL, 2.00, 'TABLESPOON', 30.00),
(32, 7, 23, NULL, 4.00, 'TABLESPOON', 60.00),
(33, 7, 24, NULL, 4.00, 'UNIT', 4.00),
(34, 7, 25, NULL, 2.00, 'UNIT', 2.00),
(35, 8, 26, NULL, 6.00, 'UNIT', 6.00),
(36, 8, 27, NULL, 16.00, 'UNIT', 16.00),
(37, 8, 28, NULL, 1.50, 'UNIT', 1.50),
(38, 8, 29, NULL, 6.00, 'UNIT', 6.00),
(39, 8, 30, NULL, 8.00, 'UNIT', 8.00),
(40, 8, 31, NULL, 2.00, 'TABLESPOON', 30.00),
(41, 8, 32, NULL, 1.50, 'UNIT', 1.50),
(42, 8, 33, NULL, 1.50, 'UNIT', 1.50),
(43, 8, 34, NULL, 1.50, 'UNIT', 1.50),
(44, 8, 35, NULL, 2.00, 'TABLESPOON', 30.00),
(45, 8, 36, NULL, 1.00, 'UNIT', 1.00),
(46, 8, 37, NULL, 1.00, 'TEASPOON', 5.00),
(47, 8, 38, NULL, 236.59, 'MILLILITER', 236.59),
(48, 9, 39, NULL, 1.00, 'UNIT', 1.00),
(49, 9, 5, NULL, 1.00, 'UNIT', 1.00),
(50, 9, 38, NULL, 709.77, 'MILLILITER', 709.77),
(51, 9, 40, NULL, 1.00, 'UNIT', 1.00),
(52, 9, 41, NULL, 2.00, 'UNIT', 2.00),
(53, 9, 42, NULL, 1.00, 'UNIT', 1.00),
(54, 9, 43, NULL, 100.00, 'GRAM', 100.00),
(55, 9, 10, NULL, 2.00, 'UNIT', 2.00),
(56, 9, 44, NULL, 1.00, 'UNIT', 1.00),
(57, 9, 45, NULL, 354.89, 'MILLILITER', 354.89),
(58, 9, 46, NULL, 2.00, 'UNIT', 2.00),
(59, 9, 47, NULL, 1.00, 'TABLESPOON', 15.00),
(60, 9, 48, NULL, 1.00, 'UNIT', 1.00),
(61, 9, 49, NULL, 1.00, 'UNIT', 1.00),
(62, 9, 50, NULL, 1.00, 'UNIT', 1.00),
(63, 10, 51, NULL, 2.00, 'TABLESPOON', 30.00),
(64, 10, 52, NULL, 2.00, 'UNIT', 2.00),
(65, 10, 53, NULL, 1.00, 'TABLESPOON', 15.00),
(66, 10, 54, NULL, 2.00, 'UNIT', 2.00),
(67, 10, 30, NULL, 1.00, 'TEASPOON', 5.00),
(68, 10, 55, NULL, 1.00, 'TEASPOON', 5.00),
(69, 10, 56, NULL, 1.00, 'TEASPOON', 5.00),
(70, 10, 57, NULL, 1.00, 'TEASPOON', 5.00),
(71, 10, 58, NULL, 1.00, 'TEASPOON', 5.00),
(72, 10, 5, NULL, 4.00, 'UNIT', 4.00),
(73, 10, 59, NULL, 2.00, 'UNIT', 2.00),
(74, 10, 60, NULL, 118.30, 'MILLILITER', 118.30),
(75, 11, 61, NULL, 1.00, 'UNIT', 1.00),
(76, 11, 54, NULL, 1.00, 'UNIT', 1.00),
(77, 11, 62, NULL, 2.00, 'UNIT', 2.00),
(78, 11, 29, NULL, 2.00, 'UNIT', 2.00),
(79, 11, 25, NULL, 1.00, 'UNIT', 1.00),
(80, 11, 40, NULL, 1.00, 'UNIT', 1.00),
(81, 11, 63, NULL, 1.00, 'UNIT', 1.00),
(82, 11, 64, NULL, 2.00, 'TEASPOON', 10.00),
(83, 11, 65, NULL, 1.00, 'TEASPOON', 5.00),
(84, 11, 66, NULL, 2.00, 'TABLESPOON', 30.00),
(85, 11, 67, NULL, 2.00, 'TEASPOON', 10.00),
(86, 11, 36, NULL, 473.18, 'MILLILITER', 473.18),
(87, 11, 68, NULL, 1.00, 'TABLESPOON', 15.00),
(88, 12, 5, NULL, 1.00, 'UNIT', 1.00),
(89, 12, 69, NULL, 59.15, 'MILLILITER', 59.15),
(90, 12, 70, NULL, 1.00, 'UNIT', 1.00),
(91, 12, 71, NULL, 59.15, 'MILLILITER', 59.15),
(92, 12, 72, NULL, 118.30, 'MILLILITER', 118.30),
(93, 12, 73, NULL, 1.00, 'TABLESPOON', 15.00),
(94, 12, 74, NULL, 0.50, 'TEASPOON', 2.50),
(95, 12, 50, NULL, 0.50, 'TEASPOON', 2.50),
(96, 12, 75, NULL, 0.25, 'TEASPOON', 1.25),
(97, 12, 76, NULL, 0.25, 'TEASPOON', 1.25),
(98, 12, 77, NULL, 0.25, 'TEASPOON', 1.25),
(99, 12, 30, NULL, 0.50, 'TEASPOON', 2.50),
(100, 12, 51, NULL, 236.59, 'MILLILITER', 236.59),
(101, 12, 78, NULL, 1.00, 'UNIT', 1.00),
(102, 13, 16, NULL, 1.00, 'UNIT', 1.00),
(103, 13, 61, NULL, 1.00, 'UNIT', 1.00),
(104, 13, 52, NULL, 1.00, 'UNIT', 1.00),
(105, 13, 25, NULL, 1.00, 'UNIT', 1.00),
(106, 13, 10, NULL, 3.00, 'UNIT', 3.00),
(107, 13, 79, NULL, 225.00, 'GRAM', 225.00),
(108, 13, 80, NULL, 1.00, 'UNIT', 1.00),
(109, 13, 64, NULL, 1.00, 'TABLESPOON', 15.00),
(110, 13, 81, NULL, 150.00, 'MILLILITER', 150.00),
(111, 13, 82, NULL, 800.00, 'MILLILITER', 800.00),
(112, 13, 83, NULL, 400.00, 'GRAM', 400.00),
(113, 13, 84, NULL, 2.00, 'TABLESPOON', 30.00),
(114, 14, 85, NULL, 50.00, 'GRAM', 50.00),
(115, 14, 52, NULL, 1.00, 'UNIT', 1.00),
(116, 14, 86, NULL, 100.00, 'GRAM', 100.00),
(117, 14, 87, NULL, 40.00, 'GRAM', 40.00),
(118, 14, 88, NULL, 1.00, 'UNIT', 1.00),
(119, 14, 89, NULL, 1.00, 'UNIT', 1.00),
(120, 14, 90, NULL, 1.00, 'UNIT', 1.00),
(121, 14, 61, NULL, 250.00, 'GRAM', 250.00),
(122, 14, 91, NULL, 2.00, 'UNIT', 2.00),
(123, 14, 43, NULL, 2.00, 'UNIT', 2.00),
(124, 14, 85, NULL, 1.00, 'UNIT', 1.00),
(125, 15, 85, NULL, 2.00, 'TABLESPOON', 30.00),
(126, 15, 51, NULL, 3.00, 'TABLESPOON', 45.00),
(127, 15, 61, NULL, 5.00, 'UNIT', 5.00),
(128, 15, 50, NULL, 1.00, 'TEASPOON', 5.00),
(129, 15, 92, NULL, 1.00, 'UNIT', 1.00),
(130, 15, 93, NULL, 1.00, 'UNIT', 1.00),
(131, 15, 86, NULL, 226.80, 'GRAM', 226.80),
(132, 15, 49, NULL, 1.00, 'UNIT', 1.00),
(133, 15, 52, NULL, 1.00, 'UNIT', 1.00),
(134, 15, 10, NULL, 3.00, 'UNIT', 3.00),
(135, 15, 94, NULL, 0.50, 'TEASPOON', 2.50),
(136, 15, 81, NULL, 118.30, 'MILLILITER', 118.30),
(137, 15, 71, NULL, 118.30, 'MILLILITER', 118.30),
(138, 15, 95, NULL, 118.30, 'MILLILITER', 118.30),
(139, 15, 96, NULL, 236.59, 'MILLILITER', 236.59),
(140, 15, 97, NULL, 453.60, 'GRAM', 453.60),
(141, 15, 50, NULL, 1.00, 'UNIT', 1.00),
(142, 15, 49, NULL, 1.00, 'UNIT', 1.00),
(143, 15, 84, NULL, 1.00, 'UNIT', 1.00),
(144, 16, 72, NULL, 453.59, 'GRAM', 453.59),
(145, 16, 98, NULL, 3.00, 'TABLESPOON', 45.00),
(146, 16, 50, NULL, 1.00, 'UNIT', 1.00),
(147, 16, 38, NULL, 1.00, 'UNIT', 1.00),
(148, 16, 5, NULL, 6.00, 'UNIT', 6.00),
(149, 16, 84, NULL, 1.00, 'UNIT', 1.00),
(150, 16, 64, NULL, 1.00, 'UNIT', 1.00),
(151, 16, 99, NULL, 1.00, 'UNIT', 1.00),
(152, 16, 50, NULL, 1.00, 'UNIT', 1.00),
(153, 16, 37, NULL, 1.00, 'UNIT', 1.00),
(154, 16, 75, NULL, 1.00, 'UNIT', 1.00),
(155, 16, 52, NULL, 2.00, 'UNIT', 2.00),
(156, 16, 10, NULL, 4.00, 'UNIT', 4.00),
(157, 16, 100, NULL, 1.00, 'UNIT', 1.00),
(158, 16, 43, NULL, 226.80, 'GRAM', 226.80),
(159, 17, 61, NULL, 1.50, 'KILOGRAM', 1500.00),
(160, 17, 85, NULL, 25.00, 'GRAM', 25.00),
(161, 17, 51, NULL, 6.00, 'UNIT', 6.00),
(162, 17, 101, NULL, 2.00, 'UNIT', 2.00),
(163, 17, 25, NULL, 3.00, 'UNIT', 3.00),
(164, 17, 79, NULL, 130.00, 'GRAM', 130.00),
(165, 17, 102, NULL, 8.00, 'UNIT', 8.00),
(166, 17, 10, NULL, 6.00, 'UNIT', 6.00),
(167, 17, 6, NULL, 300.00, 'GRAM', 300.00),
(168, 17, 80, NULL, 1.00, 'UNIT', 1.00),
(169, 17, 74, NULL, 0.50, 'TEASPOON', 2.50),
(170, 17, 103, NULL, 4.00, 'UNIT', 4.00),
(171, 17, 64, NULL, 1.00, 'UNIT', 1.00),
(172, 17, 82, NULL, 350.00, 'MILLILITER', 350.00),
(173, 17, 104, NULL, 180.00, 'GRAM', 180.00),
(174, 17, 105, NULL, 2.00, 'UNIT', 2.00),
(175, 17, 106, NULL, 100.00, 'GRAM', 100.00),
(176, 17, 50, NULL, 1.00, 'UNIT', 1.00),
(177, 17, 49, NULL, 1.00, 'UNIT', 1.00),
(178, 18, 61, NULL, 226.80, 'GRAM', 226.80),
(179, 18, 50, NULL, 1.00, 'UNIT', 1.00),
(180, 18, 49, NULL, 1.00, 'UNIT', 1.00),
(181, 18, 107, NULL, 1.00, 'TEASPOON', 5.00),
(182, 18, 28, NULL, 1.00, 'TEASPOON', 5.00),
(183, 18, 108, NULL, 1.00, 'TABLESPOON', 15.00),
(184, 18, 83, NULL, 118.30, 'MILLILITER', 118.30),
(185, 18, 38, NULL, 1892.72, 'MILLILITER', 1892.72),
(186, 18, 33, NULL, 56.70, 'GRAM', 56.70),
(187, 19, 51, NULL, 1.00, 'TABLESPOON', 15.00),
(188, 19, 52, NULL, 1.00, 'UNIT', 1.00),
(189, 19, 5, NULL, 200.00, 'GRAM', 200.00),
(190, 19, 28, NULL, 1.00, 'UNIT', 1.00),
(191, 19, 109, NULL, 2.00, 'UNIT', 2.00),
(192, 19, 110, NULL, 10.00, 'UNIT', 10.00),
(193, 19, 111, NULL, 220.00, 'GRAM', 220.00),
(194, 19, 112, NULL, 200.00, 'GRAM', 200.00),
(195, 19, 82, NULL, 200.00, 'MILLILITER', 200.00),
(196, 19, 33, NULL, 1.00, 'UNIT', 1.00),
(197, 20, 113, NULL, 396.90, 'GRAM', 396.90),
(198, 20, 114, NULL, 709.77, 'MILLILITER', 709.77),
(199, 20, 115, NULL, 6.00, 'UNIT', 6.00),
(200, 20, 15, NULL, 2.00, 'UNIT', 2.00),
(201, 21, 116, NULL, 500.00, 'GRAM', 500.00),
(202, 21, 82, NULL, 473.18, 'MILLILITER', 473.18),
(203, 21, 95, NULL, 118.30, 'MILLILITER', 118.30),
(204, 21, 117, NULL, 1.00, 'UNIT', 1.00),
(205, 21, 50, NULL, 1.00, 'TEASPOON', 5.00),
(206, 21, 5, NULL, 3.00, 'UNIT', 3.00),
(207, 21, 51, NULL, 2.00, 'TABLESPOON', 30.00),
(208, 21, 52, NULL, 1.00, 'UNIT', 1.00),
(209, 21, 25, NULL, 2.00, 'UNIT', 2.00),
(210, 21, 10, NULL, 2.00, 'UNIT', 2.00),
(211, 21, 118, NULL, 236.59, 'MILLILITER', 236.59),
(212, 21, 84, NULL, 1.00, 'UNIT', 1.00),
(213, 22, 26, NULL, 453.59, 'GRAM', 453.59),
(214, 22, 50, NULL, 1.00, 'TEASPOON', 5.00),
(215, 22, 119, NULL, 3.00, 'TABLESPOON', 45.00),
(216, 22, 70, NULL, 3.00, 'UNIT', 3.00),
(217, 22, 52, NULL, 157.73, 'MILLILITER', 157.73),
(218, 22, 10, NULL, 2.00, 'UNIT', 2.00),
(219, 22, 120, NULL, 2.00, 'TEASPOON', 10.00),
(220, 22, 40, NULL, 1.00, 'UNIT', 1.00),
(221, 22, 121, NULL, 157.73, 'MILLILITER', 157.73),
(222, 22, 122, NULL, 946.36, 'MILLILITER', 946.36),
(223, 22, 123, NULL, 2.00, 'UNIT', 2.00),
(224, 22, 124, NULL, 0.50, 'TEASPOON', 2.50),
(225, 22, 66, NULL, 2.50, 'TABLESPOON', 37.50),
(226, 22, 125, NULL, 1.00, 'TEASPOON', 5.00),
(227, 23, 82, NULL, 450.00, 'MILLILITER', 450.00),
(228, 23, 5, NULL, 3.00, 'UNIT', 3.00),
(229, 23, 85, NULL, 75.00, 'GRAM', 75.00),
(230, 23, 41, NULL, 2.00, 'UNIT', 2.00),
(231, 23, 10, NULL, 2.00, 'UNIT', 2.00),
(232, 23, 87, NULL, 50.00, 'GRAM', 50.00),
(233, 23, 71, NULL, 200.00, 'MILLILITER', 200.00),
(234, 23, 81, NULL, 3.00, 'TABLESPOON', 45.00),
(235, 23, 126, NULL, 150.00, 'MILLILITER', 150.00),
(236, 23, 127, NULL, 150.00, 'GRAM', 150.00),
(237, 23, 128, NULL, 1.00, 'UNIT', 1.00),
(238, 23, 49, NULL, 1.00, 'UNIT', 1.00),
(239, 23, 87, NULL, 350.00, 'GRAM', 350.00),
(240, 23, 85, NULL, 200.00, 'GRAM', 200.00),
(241, 23, 129, NULL, 1.00, 'UNIT', 1.00),
(242, 23, 130, NULL, 1.00, 'UNIT', 1.00),
(243, 23, 129, NULL, 1.00, 'UNIT', 1.00),
(244, 24, 61, NULL, 1.20, 'KILOGRAM', 1200.00),
(245, 24, 52, NULL, 5.00, 'UNIT', 5.00),
(246, 24, 131, NULL, 2.00, 'UNIT', 2.00),
(247, 24, 10, NULL, 8.00, 'UNIT', 8.00),
(248, 24, 132, NULL, 1.00, 'TABLESPOON', 15.00),
(249, 24, 68, NULL, 59.15, 'MILLILITER', 59.15),
(250, 24, 133, NULL, 2.00, 'TEASPOON', 10.00),
(251, 24, 134, NULL, 3.00, 'TEASPOON', 15.00),
(252, 24, 135, NULL, 1.00, 'TEASPOON', 5.00),
(253, 24, 136, NULL, 1.00, 'TEASPOON', 5.00),
(254, 24, 137, NULL, 2.00, 'UNIT', 2.00),
(255, 24, 138, NULL, 236.59, 'MILLILITER', 236.59),
(256, 24, 45, NULL, 177.44, 'MILLILITER', 177.44),
(257, 24, 139, NULL, 3.00, 'TEASPOON', 15.00),
(258, 24, 56, NULL, 1.00, 'TEASPOON', 5.00),
(259, 24, 50, NULL, 1.00, 'UNIT', 1.00),
(260, 25, 39, NULL, 4.00, 'UNIT', 4.00),
(261, 25, 51, NULL, 2.00, 'TABLESPOON', 30.00),
(262, 25, 85, NULL, 2.00, 'TABLESPOON', 30.00),
(263, 25, 52, NULL, 118.30, 'MILLILITER', 118.30),
(264, 25, 25, NULL, 1.00, 'UNIT', 1.00),
(265, 25, 10, NULL, 3.00, 'UNIT', 3.00),
(266, 25, 50, NULL, 1.00, 'TEASPOON', 5.00),
(267, 25, 75, NULL, 0.50, 'TEASPOON', 2.50),
(268, 25, 82, NULL, 236.59, 'MILLILITER', 236.59),
(269, 25, 140, NULL, 118.30, 'MILLILITER', 118.30),
(270, 25, 141, NULL, 3.00, 'TABLESPOON', 45.00),
(271, 25, 60, NULL, 59.15, 'MILLILITER', 59.15),
(272, 26, 61, NULL, 450.00, 'GRAM', 450.00),
(273, 26, 28, NULL, 1.00, 'TABLESPOON', 15.00),
(274, 26, 10, NULL, 1.00, 'UNIT', 1.00),
(275, 26, 66, NULL, 2.00, 'TABLESPOON', 30.00),
(276, 26, 142, NULL, 1.00, 'TABLESPOON', 15.00),
(277, 26, 143, NULL, 2.00, 'TEASPOON', 10.00),
(278, 26, 144, NULL, 78.86, 'MILLILITER', 78.86),
(279, 26, 68, NULL, 78.86, 'MILLILITER', 78.86),
(280, 26, 145, NULL, 78.86, 'MILLILITER', 78.86),
(281, 27, 146, NULL, 453.59, 'GRAM', 453.59),
(282, 27, 147, NULL, 226.80, 'GRAM', 226.80),
(283, 27, 10, NULL, 1.00, 'UNIT', 1.00),
(284, 27, 52, NULL, 1.00, 'UNIT', 1.00),
(285, 27, 148, NULL, 2.00, 'TEASPOON', 10.00),
(286, 27, 50, NULL, 1.00, 'UNIT', 1.00),
(287, 27, 49, NULL, 1.00, 'UNIT', 1.00),
(288, 27, 71, NULL, 1.00, 'UNIT', 1.00),
(289, 27, 149, NULL, 1.00, 'TABLESPOON', 15.00),
(290, 28, 150, NULL, 907.18, 'GRAM', 907.18),
(291, 28, 75, NULL, 1.00, 'TABLESPOON', 15.00),
(292, 28, 74, NULL, 1.00, 'TABLESPOON', 15.00),
(293, 28, 10, NULL, 1.00, 'TABLESPOON', 15.00),
(294, 28, 50, NULL, 1.00, 'TABLESPOON', 15.00),
(295, 28, 67, NULL, 4.00, 'TABLESPOON', 60.00),
(296, 29, 61, NULL, 1.00, 'UNIT', 1.00),
(297, 29, 6, NULL, 473.18, 'MILLILITER', 402.20),
(298, 29, 38, NULL, 946.36, 'MILLILITER', 946.36),
(299, 29, 52, NULL, 1.00, 'UNIT', 1.00),
(300, 29, 10, NULL, 4.00, 'UNIT', 4.00),
(301, 29, 137, NULL, 2.00, 'UNIT', 2.00),
(302, 29, 50, NULL, 1.50, 'TEASPOON', 7.50),
(303, 29, 16, NULL, 3.00, 'TABLESPOON', 45.00),
(304, 29, 135, NULL, 1.00, 'TABLESPOON', 15.00),
(305, 29, 33, NULL, 1.00, 'TEASPOON', 5.00),
(306, 29, 151, NULL, 0.50, 'TABLESPOON', 7.50),
(307, 29, 152, NULL, 0.25, 'TEASPOON', 1.25),
(308, 29, 153, NULL, 0.50, 'TEASPOON', 2.50),
(309, 29, 49, NULL, 1.00, 'TEASPOON', 5.00),
(310, 29, 46, NULL, 2.00, 'UNIT', 2.00),
(311, 30, 51, NULL, 1.00, 'TABLESPOON', 15.00),
(312, 30, 86, NULL, 300.00, 'GRAM', 300.00),
(313, 30, 39, NULL, 4.00, 'UNIT', 4.00),
(314, 30, 154, NULL, 500.00, 'GRAM', 500.00),
(315, 30, 88, NULL, 1.00, 'UNIT', 1.00),
(316, 30, 106, NULL, 100.00, 'GRAM', 100.00),
(317, 30, 84, NULL, 1.00, 'UNIT', 1.00),
(335, 32, 158, NULL, 225.00, 'GRAM', 225.00),
(336, 32, 85, NULL, 25.00, 'GRAM', 25.00),
(337, 32, 159, NULL, 1.00, 'UNIT', 1.00),
(338, 32, 10, NULL, 1.00, 'UNIT', 1.00),
(339, 32, 5, NULL, 400.00, 'GRAM', 400.00),
(340, 32, 51, NULL, 2.00, 'TABLESPOON', 30.00),
(341, 32, 106, NULL, 1.00, 'UNIT', 1.00),
(342, 32, 101, NULL, 1.00, 'UNIT', 1.00),
(343, 32, 160, NULL, 100.00, 'GRAM', 100.00),
(344, 32, 161, NULL, 1.00, 'UNIT', 1.00),
(345, 32, 145, NULL, 1.00, 'UNIT', 1.00),
(346, 33, 5, NULL, 300.00, 'GRAM', 300.00),
(347, 33, 155, NULL, 1.00, 'UNIT', 1.00),
(348, 33, 22, NULL, 3.00, 'TABLESPOON', 45.00),
(349, 33, 162, NULL, 4.00, 'TABLESPOON', 60.00),
(350, 33, 163, NULL, 3.00, 'TEASPOON', 15.00),
(351, 33, 164, NULL, 1.00, 'TABLESPOON', 15.00),
(352, 33, 147, NULL, 100.00, 'GRAM', 100.00),
(353, 33, 86, NULL, 250.00, 'GRAM', 250.00),
(354, 33, 84, NULL, 1.00, 'UNIT', 1.00),
(355, 33, 50, NULL, 1.00, 'UNIT', 1.00),
(356, 33, 49, NULL, 1.00, 'UNIT', 1.00),
(357, 34, 5, NULL, 1.00, 'KILOGRAM', 1000.00),
(358, 34, 10, NULL, 2.00, 'UNIT', 2.00),
(359, 34, 165, NULL, 1.00, 'UNIT', 1.00),
(360, 34, 58, NULL, 1.00, 'UNIT', 1.00),
(361, 34, 166, NULL, 1.00, 'UNIT', 1.00),
(362, 34, 30, NULL, 1.00, 'TEASPOON', 5.00),
(363, 34, 167, NULL, 2.00, 'TEASPOON', 10.00),
(364, 34, 50, NULL, 2.00, 'TEASPOON', 10.00),
(365, 34, 18, NULL, 2.00, 'UNIT', 2.00),
(366, 34, 51, NULL, 3.00, 'TABLESPOON', 45.00),
(367, 34, 168, NULL, 236.59, 'MILLILITER', 236.59),
(368, 34, 10, NULL, 1.00, 'UNIT', 1.00),
(369, 34, 32, NULL, 1.00, 'TEASPOON', 5.00),
(370, 34, 18, NULL, 1.00, 'UNIT', 1.00),
(371, 35, 150, NULL, 12.00, 'UNIT', 12.00),
(372, 35, 10, NULL, 2.00, 'UNIT', 2.00),
(373, 35, 145, NULL, 1.00, 'UNIT', 1.00),
(374, 35, 133, NULL, 1.00, 'TEASPOON', 5.00),
(375, 35, 51, NULL, 2.00, 'TABLESPOON', 30.00),
(376, 35, 169, NULL, 1.00, 'TABLESPOON', 15.00),
(377, 36, 61, NULL, 1.25, 'KILOGRAM', 1250.00),
(378, 36, 51, NULL, 2.00, 'UNIT', 2.00),
(379, 36, 10, NULL, 3.00, 'UNIT', 3.00),
(380, 36, 170, NULL, 1.00, 'UNIT', 1.00),
(381, 36, 171, NULL, 125.00, 'MILLILITER', 125.00),
(382, 36, 82, NULL, 200.00, 'MILLILITER', 200.00),
(383, 36, 64, NULL, 1.00, 'TABLESPOON', 15.00),
(384, 36, 172, NULL, 50.00, 'GRAM', 50.00),
(385, 36, 173, NULL, 2.00, 'TABLESPOON', 30.00),
(386, 36, 84, NULL, 1.00, 'UNIT', 1.00),
(387, 37, 174, NULL, 1.00, 'UNIT', 1.00),
(388, 37, 140, NULL, 59.15, 'MILLILITER', 59.15),
(389, 37, 66, NULL, 59.15, 'MILLILITER', 59.15),
(390, 37, 38, NULL, 59.15, 'MILLILITER', 59.15),
(391, 37, 175, NULL, 78.86, 'MILLILITER', 78.86),
(392, 37, 67, NULL, 1.00, 'TABLESPOON', 15.00),
(393, 37, 125, NULL, 1.00, 'TABLESPOON', 15.00),
(394, 37, 37, NULL, 118.30, 'MILLILITER', 118.30),
(395, 37, 26, NULL, 650.00, 'GRAM', 650.00),
(396, 37, 70, NULL, 2.00, 'UNIT', 2.00),
(397, 37, 50, NULL, 1.00, 'TEASPOON', 5.00),
(398, 37, 75, NULL, 0.25, 'TEASPOON', 1.25),
(399, 37, 67, NULL, 118.30, 'MILLILITER', 118.30),
(400, 37, 176, NULL, 118.30, 'MILLILITER', 118.30),
(401, 37, 68, NULL, 473.18, 'MILLILITER', 473.18),
(402, 37, 10, NULL, 2.00, 'UNIT', 2.00),
(403, 37, 155, NULL, 1.00, 'UNIT', 1.00),
(404, 37, 123, NULL, 1.00, 'UNIT', 1.00),
(405, 37, 177, NULL, 1.00, 'UNIT', 1.00),
(406, 37, 83, NULL, 1.00, 'UNIT', 1.00),
(407, 38, 51, NULL, 1.50, 'TABLESPOON', 22.50),
(408, 38, 147, NULL, 3.00, 'UNIT', 3.00),
(409, 38, 155, NULL, 12.00, 'UNIT', 12.00),
(410, 38, 39, NULL, 2.00, 'UNIT', 2.00),
(411, 38, 26, NULL, 4.00, 'UNIT', 4.00),
(412, 38, 15, NULL, 2.00, 'UNIT', 2.00),
(413, 38, 10, NULL, 3.00, 'UNIT', 3.00),
(414, 38, 178, NULL, 3.00, 'TABLESPOON', 45.00),
(415, 38, 179, NULL, 600.00, 'MILLILITER', 600.00),
(416, 38, 82, NULL, 150.00, 'MILLILITER', 150.00),
(417, 38, 80, NULL, 2.00, 'TEASPOON', 10.00),
(418, 38, 64, NULL, 3.00, 'UNIT', 3.00),
(419, 38, 44, NULL, 2.00, 'UNIT', 2.00),
(420, 38, 103, NULL, 2.00, 'UNIT', 2.00),
(421, 38, 84, NULL, 1.00, 'UNIT', 1.00),
(422, 38, 180, NULL, 250.00, 'GRAM', 250.00),
(423, 38, 87, NULL, 2.00, 'TABLESPOON', 30.00),
(424, 38, 85, NULL, 1.00, 'TEASPOON', 5.00),
(425, 39, 39, NULL, 8.00, 'UNIT', 8.00),
(426, 39, 74, NULL, 1.00, 'TEASPOON', 5.00),
(427, 39, 50, NULL, 1.00, 'TEASPOON', 5.00),
(428, 39, 75, NULL, 1.00, 'TEASPOON', 5.00),
(429, 39, 51, NULL, 4.00, 'TABLESPOON', 60.00),
(430, 39, 10, NULL, 3.00, 'UNIT', 3.00),
(431, 39, 52, NULL, 118.30, 'MILLILITER', 118.30),
(432, 39, 82, NULL, 473.18, 'MILLILITER', 473.18),
(433, 39, 181, NULL, 2.00, 'TABLESPOON', 30.00),
(434, 39, 95, NULL, 236.59, 'MILLILITER', 236.59),
(435, 39, 169, NULL, 1.00, 'TABLESPOON', 15.00),
(436, 39, 84, NULL, 1.00, 'UNIT', 1.00),
(437, 40, 15, NULL, 4.00, 'UNIT', 4.00),
(438, 40, 182, NULL, 1.00, 'UNIT', 1.00),
(439, 40, 32, NULL, 1.50, 'TABLESPOON', 22.50),
(440, 40, 167, NULL, 1.00, 'TABLESPOON', 15.00),
(441, 40, 10, NULL, 1.00, 'TEASPOON', 5.00),
(442, 40, 183, NULL, 1.00, 'UNIT', 1.00),
(443, 40, 184, NULL, 12.00, 'UNIT', 12.00),
(444, 40, 185, NULL, 473.18, 'MILLILITER', 473.18),
(445, 40, 186, NULL, 1.00, 'UNIT', 1.00),
(446, 40, 187, NULL, 1.00, 'UNIT', 1.00),
(447, 40, 188, NULL, 1.00, 'UNIT', 1.00),
(448, 40, 189, NULL, 2.00, 'TABLESPOON', 30.00),
(449, 40, 23, NULL, 3.00, 'TABLESPOON', 45.00),
(450, 40, 71, NULL, 1.00, 'TABLESPOON', 15.00),
(451, 41, 1, NULL, 2.00, 'TABLESPOON', 27.60),
(452, 41, 52, NULL, 1.00, 'UNIT', 1.00),
(453, 41, 79, NULL, 150.00, 'GRAM', 150.00),
(454, 41, 25, NULL, 1.00, 'UNIT', 1.00),
(455, 41, 190, NULL, 1.00, 'UNIT', 1.00),
(456, 41, 191, NULL, 1.00, 'TEASPOON', 5.00),
(457, 41, 10, NULL, 4.00, 'UNIT', 4.00),
(458, 41, 156, NULL, 400.00, 'GRAM', 400.00),
(459, 41, 192, NULL, 150.00, 'GRAM', 150.00),
(460, 41, 193, NULL, 400.00, 'GRAM', 400.00),
(461, 41, 26, NULL, 8.00, 'UNIT', 8.00),
(462, 41, 84, NULL, 1.00, 'UNIT', 1.00),
(463, 42, 150, NULL, 907.18, 'GRAM', 907.18),
(464, 42, 50, NULL, 1.00, 'UNIT', 1.00),
(465, 42, 75, NULL, 1.00, 'TABLESPOON', 15.00),
(466, 42, 76, NULL, 1.00, 'TABLESPOON', 15.00),
(467, 42, 31, NULL, 1.00, 'TEASPOON', 5.00),
(468, 42, 16, NULL, 1.00, 'UNIT', 1.00),
(469, 42, 194, NULL, 354.89, 'MILLILITER', 354.89),
(470, 43, 15, NULL, 2.00, 'UNIT', 2.00),
(471, 43, 40, NULL, 340.20, 'GRAM', 340.20),
(472, 43, 43, NULL, 5.00, 'UNIT', 5.00),
(473, 43, 52, NULL, 1.00, 'UNIT', 1.00),
(474, 43, 195, NULL, 1.00, 'UNIT', 1.00),
(475, 43, 196, NULL, 354.89, 'MILLILITER', 354.89),
(476, 43, 23, NULL, 2.00, 'TABLESPOON', 30.00),
(477, 43, 85, NULL, 1.00, 'UNIT', 1.00),
(478, 43, 37, NULL, 1.00, 'UNIT', 1.00),
(479, 43, 68, NULL, 1.00, 'UNIT', 1.00),
(480, 43, 50, NULL, 1.00, 'UNIT', 1.00),
(481, 43, 49, NULL, 1.00, 'UNIT', 1.00),
(482, 44, 5, NULL, 1.50, 'UNIT', 1.50),
(483, 44, 87, NULL, 177.44, 'MILLILITER', 177.44),
(484, 44, 70, NULL, 1.00, 'UNIT', 1.00),
(485, 44, 197, NULL, 2.00, 'TABLESPOON', 30.00),
(486, 44, 198, NULL, 1.00, 'TABLESPOON', 15.00),
(487, 44, 50, NULL, 1.00, 'TEASPOON', 5.00),
(488, 44, 199, NULL, 0.50, 'TEASPOON', 2.50),
(489, 44, 76, NULL, 0.25, 'TEASPOON', 1.25),
(490, 44, 38, NULL, 177.44, 'MILLILITER', 177.44),
(491, 44, 82, NULL, 118.30, 'MILLILITER', 118.30),
(492, 44, 200, NULL, 59.15, 'MILLILITER', 59.15),
(493, 44, 66, NULL, 3.00, 'TABLESPOON', 45.00),
(494, 44, 169, NULL, 2.00, 'TABLESPOON', 30.00),
(495, 44, 175, NULL, 1.00, 'TABLESPOON', 15.00),
(496, 44, 125, NULL, 2.00, 'TABLESPOON', 30.00),
(497, 44, 201, NULL, 0.50, 'TABLESPOON', 7.50),
(498, 44, 197, NULL, 2.00, 'TABLESPOON', 30.00),
(499, 44, 10, NULL, 1.00, 'UNIT', 1.00),
(500, 44, 108, NULL, 2.00, 'UNIT', 2.00),
(501, 44, 28, NULL, 1.00, 'TEASPOON', 5.00),
(502, 45, 43, NULL, 5.00, 'UNIT', 5.00),
(503, 45, 93, NULL, 1.00, 'UNIT', 1.00),
(504, 45, 10, NULL, 2.00, 'UNIT', 2.00),
(505, 45, 5, NULL, 2.00, 'UNIT', 2.00),
(506, 45, 202, NULL, 1.00, 'UNIT', 1.00),
(507, 45, 169, NULL, 1.00, 'UNIT', 1.00),
(508, 45, 82, NULL, 1.00, 'UNIT', 1.00),
(509, 45, 85, NULL, 1.00, 'TABLESPOON', 15.00),
(510, 45, 68, NULL, 1.00, 'TABLESPOON', 15.00),
(511, 45, 51, NULL, 1.00, 'TABLESPOON', 15.00),
(512, 46, 26, NULL, 907.18, 'GRAM', 907.18),
(513, 46, 55, NULL, 2.50, 'TABLESPOON', 37.50),
(514, 46, 203, NULL, 1.00, 'TEASPOON', 5.00),
(515, 46, 52, NULL, 1.00, 'UNIT', 1.00),
(516, 46, 108, NULL, 3.00, 'UNIT', 3.00),
(517, 46, 204, NULL, 0.50, 'UNIT', 0.50),
(518, 46, 10, NULL, 4.00, 'UNIT', 4.00),
(519, 46, 100, NULL, 1.00, 'UNIT', 1.00),
(520, 46, 64, NULL, 3.00, 'UNIT', 3.00),
(521, 46, 51, NULL, 3.00, 'TABLESPOON', 45.00),
(522, 46, 38, NULL, 59.15, 'MILLILITER', 59.15),
(523, 46, 205, NULL, 1.00, 'UNIT', 1.00),
(524, 46, 50, NULL, 1.00, 'UNIT', 1.00),
(525, 46, 49, NULL, 1.00, 'UNIT', 1.00),
(526, 31, 43, NULL, 1.50, 'KILOGRAM', 1500.00),
(527, 31, 85, NULL, 30.00, 'GRAM', 30.00),
(528, 31, 126, NULL, 5.00, 'UNIT', 5.00),
(529, 31, 48, NULL, 2.00, 'UNIT', 2.00),
(530, 31, 85, NULL, 30.00, 'GRAM', 30.00),
(531, 31, 155, NULL, 7.00, 'UNIT', 7.00),
(532, 31, 40, NULL, 3.00, 'UNIT', 3.00),
(533, 31, 42, NULL, 2.00, 'UNIT', 2.00),
(534, 31, 29, NULL, 1.00, 'UNIT', 1.00),
(535, 31, 81, NULL, 4.00, 'TABLESPOON', 60.00),
(536, 31, 80, NULL, 1.00, 'UNIT', 1.00),
(537, 31, 156, NULL, 400.00, 'GRAM', 400.00),
(538, 31, 82, NULL, 350.00, 'MILLILITER', 350.00),
(539, 31, 61, NULL, 600.00, 'GRAM', 600.00),
(540, 31, 106, NULL, 16.00, 'UNIT', 16.00),
(541, 31, 84, NULL, 2.00, 'TABLESPOON', 30.00),
(542, 31, 157, NULL, 50.00, 'GRAM', 50.00);
SELECT setval('recipe_ingredients_id_seq', (SELECT MAX(id) FROM recipe_ingredients));
