# Issue #9: [Feature] Supermarket Receipt OCR Scanner for Bulk Grocery Ingestion

- **Status:** Backlog / Secondary Feature (AI Vision / OCR Ingestion)
- **Labels:** `enhancement`, `ai-vision`, `ocr`, `receipt-scanner`, `pantry`, `future-scope`
- **Milestone:** Post-V1.0 Roadmap

---

## 1. Problem Description
Scanning individual barcode packages (EAN-13) one by one after a massive weekly supermarket shopping trip is time-consuming and introduces friction. Users typically bring home a printed paper receipt containing 20–40 line items with truncated commercial descriptions (e.g., `"TOMATE FRITO TRAD 3X390G"`, `"PECH POLLO FILET 500G"`).

## 2. Proposed Solution
Implement a batch receipt scanner using AI Vision / Multimodal OCR:
1. The user snaps a picture of the paper receipt (or uploads a PDF e-receipt).
2. The vision parser extracts:
   - Supermarket chain name and store location (e.g., Mercadona, Carrefour, Lupa).
   - Purchase timestamp (used as `purchaseDate` for the FIFO queue).
   - List of line items with quantity, unit price, and total price.
3. A fuzzy-matching / semantic similarity service maps receipt abbreviations to existing `RawIngredient` items in the system catalog.
4. Unmatched items are presented in a quick-review interface allowing the user to either associate them with a generic catalog item or query Open Food Facts.
5. Persists the recognized items in bulk into the user's `PantryItem` FIFO inventory (as defined in [[4.7 Lista Dinamica de Requisitos Semanales y Cola FIFO de Lotes]]).

## 3. Interaction with Domain
- Feeds directly into the FIFO queue modeled in [[4.7 Lista Dinamica de Requisitos Semanales y Cola FIFO de Lotes]].
- Complements unit barcode scanning [[4.6 Resolucion Ambiguedad de Ingredientes y Escaneo EAN]] and label OCR [[Issue 06 - AI Vision Nutritional Label Scanner]].
