# Issue #6: [Feature] AI Vision OCR Scanner for Nutritional Label Ingestion

- **Status:** Backlog / Secondary Feature (AI Vision Enhancement)
- **Labels:** `enhancement`, `ai-vision`, `ocr`, `raw-ingredient`, `future-scope`
- **Milestone:** Post-V1.0 Roadmap

---

## 1. Problem Description
Manually typing all nutritional values from supermarket food labels into `RawIngredient` (calories, protein, carbohydrates, fat per 100g, piece weight, and density) is tedious, prone to human transcription errors, and creates friction when expanding the grocery catalog.

## 2. Proposed Solution
Implement a multi-modal AI Vision assistant:
1. The user/admin snaps or uploads a photo of the physical supermarket product packaging or nutritional facts table.
2. An AI Vision module (Spring AI / multimodal model with OCR capability) analyzes the image.
3. Automatically extracts and structures the relevant fields:
   - `name`: Product commercial title.
   - `caloriesPer100g`: Energy value (kcal).
   - `proteinPer100g`: Protein (g).
   - `carbsPer100g`: Carbohydrates (g).
   - `fatPer100g`: Fat (g).
   - `density`: If volume-based and explicit on the bottle.
4. Pre-fills the admin form for one-click review and persistence into the PostgreSQL database.

### Relationship with EAN Barcode Ingestion:
- If an EAN-13 barcode is visible, the primary resolution channel is the **Open Food Facts API** (`world.openfoodfacts.org`), which returns verified nutritional tables in milliseconds without LLM inference costs.
- The AI Vision OCR model acts as the specialized fallback for items without readable barcodes (e.g., custom deli cuts, local bakery packaging, or torn labels). See details in the `archive/pantry` branch (4.6 Resolucion Ambiguedad de Ingredientes y Escaneo EAN).
