# AI Feature Architecture and Evaluation Specification (LO5)

- **Student:** Javier Liaño Rioz
- **Institution:** Algebra Bernays University — Academic Year 2026/27
- **Course:** Rapid Development of Java Applications Using Programming Frameworks
- **Project Topic:** `P20` — Recipe and Meal Planning
- **Learning Outcome:** `LO5` — REST API and AI Integration

---

## 1. Feature Specification: Unstructured Recipe Ingredient Normalizer

### 1.1. Problem Statement & User Need
Home cooks and meal planners frequently copy and paste culinary ingredient lines directly from culinary blogs, books, or messaging applications in unformatted natural language (in Croatian, English, or Spanish):
- *"2 vel. žlice ekstra djevičanskog maslinovog ulja"*
- *"3 cucharadas soperas de aceite de oliva virgen extra"*
- *"500g de patatas agrias cortadas en dados"*
- *"2 large eggs"*

Directly inserting raw strings breaks relational nutrition aggregation, prevents serving scaling, and makes inventory deduction in the pantry impossible.

### 1.2. LLM Task & Strict Non-Hallucination Invariant
The AI feature is responsible for extracting:
1. `displayAmount` (`BigDecimal` numeric quantity).
2. `displayUnit` (`MeasurementUnit` enum: `GRAM`, `KILOGRAM`, `MILLILITER`, `LITER`, `TABLESPOON`, `TEASPOON`, `UNIT`).
3. `theoreticalIngredientId` (Matching existing database catalog ID).

```plantuml
@startuml
skinparam monochrome true
skinparam packageStyle rectangle
skinparam shadowing false
skinparam defaultFontName "Helvetica", Arial, sans-serif

actor User
participant "Web / REST Client" as Client
participant "IngredientNormalizationController" as Controller
participant "AiIngredientNormalizerService" as AiService
participant "TheoreticalIngredientRepository" as Repo
participant "LLM Client / Stub" as LLM

User -> Client : Paste raw text: "3 cucharadas de aceite de oliva"
Client -> Controller : POST /api/v1/ingredients/normalize
activate Controller

Controller -> Repo : findAllActive() -> Catalog Cache
activate Repo
Repo --> Controller : List<TheoreticalIngredient> (IDs + Canonical Names)
deactivate Repo

Controller -> AiService : normalizeLines(rawText, activeCatalog)
activate AiService

AiService -> LLM : Prompt (Instruction + Few-Shot Examples + Strict Catalog IDs)
activate LLM
LLM --> AiService : Structured JSON Payload: [{"amount": 3, "unit": "TABLESPOON", "matchedCatalogId": 1}]
deactivate LLM

AiService --> Controller : List<NormalizedIngredientDTO>
deactivate AiService

Controller --> Client : HTTP 200 OK (Structured Ingredient Lines for Form Auto-Fill)
deactivate Controller
@enduml
```

> **Strict Rubric Constraint (Non-Negotiable):**  
> The model MUST map the extracted entity to an existing canonical record in `theoretical_ingredients`. If no confident match exists, it must return a fallback warning with `matchedCatalogId: null` rather than hallucinating new database rows.

---

## 2. Evaluation Criteria and Metrics

| Metric | Target Threshold | Evaluation Methodology |
| :--- | :---: | :--- |
| **Catalog Mapping Accuracy** | $\ge 95\%$ | Precision of matched `theoreticalIngredientId` against 50 canonical culinary test benchmarks. |
| **Unit Extraction Precision** | $100\%$ | Extraction of standard physical units mapped cleanly to `MeasurementUnit` enum members. |
| **Numeric Quantity Parsing** | $\ge 98\%$ | Extraction of vulgar fractions (e.g., *"1/2 cup"* $\to 0.50$) and metric decimal numbers. |
| **Zero Database Hallucination** | $100\%$ | Strict validation rejecting any LLM response with an ID outside the active catalog. |

---

## 3. Testing and Verification Strategy (Rubric LO6 / LO5)

In accordance with course evaluation guidelines for **LO6**:
1. **Automated Testing Suite (No Live API Calls):**  
   The project test suite (`mvn test`) will NEVER perform real network calls to an external LLM provider.
2. **Deterministic Stubbing:**  
   The application integrates an `IngredientNormalizerPort` interface with two implementations:
   - `LiteLlmIngredientNormalizerAdapter` (active when `app.ai.stub=false`, default).
   - `StubIngredientNormalizer` (active when `app.ai.stub=true`): returns deterministic responses without network calls for offline demos and automated verification.

---

## 4. Empirical Evaluation Cases (10 Cases)

Evaluated against the seeded 14-item canonical catalog (`V2__seed_data.sql`) using `StubIngredientNormalizer` (`app.ai.stub=true`) and `LiteLlmIngredientNormalizerAdapter` strict JSON validation rules:

| # | Input Line | Expected Output | Actual Output (`app.ai.stub=true` / Validator) | Judgement |
| :---: | :--- | :--- | :--- | :---: |
| 1 | `"2 vel. žlice maslinovog ulja"` | `qty=2, unit=TABLESPOON, id=1 (Extra Virgin Olive Oil), matched=true` | `qty=2, unit=TABLESPOON, id=1 (Extra Virgin Olive Oil), matched=true` | PASS |
| 2 | `"500 g potato"` | `qty=500, unit=GRAM, id=3 (Potato), matched=true` | `qty=500, unit=GRAM, id=3 (Potato), matched=true` | PASS |
| 3 | `"500g potato"` | `qty=500, unit=GRAM, id=3 (Potato), matched=true` | `qty=500, unit=GRAM, id=3 (Potato), matched=true` | PASS |
| 4 | `"1/2 tsp fine sea salt"` | `qty=0.5, unit=TEASPOON, id=13 (Fine Sea Salt), matched=true` | `qty=0.5, unit=TEASPOON, id=13 (Fine Sea Salt), matched=true` | PASS |
| 5 | `"3 whole eggs"` | `qty=3, unit=UNIT, id=2 (Whole Egg), matched=true` | `qty=3, unit=UNIT, id=2 (Whole Egg), matched=true` | PASS |
| 6 | `"3 cucharadas de aceite de oliva"` | `qty=3, unit=TABLESPOON, id=1 (Extra Virgin Olive Oil), matched=true` | `qty=3, unit=TABLESPOON, id=1 (Extra Virgin Olive Oil), matched=true` | PASS |
| 7 | `"0.5 l whole milk"` | `qty=0.5, unit=LITER, id=8 (Whole Milk), matched=true` | `qty=0.5, unit=LITER, id=8 (Whole Milk), matched=true` | PASS |
| 8 | `"1.5 kg basmati rice"` | `qty=1.5, unit=KILOGRAM, id=6 (Basmati Rice), matched=true` | `qty=1.5, unit=KILOGRAM, id=6 (Basmati Rice), matched=true` | PASS |
| 9 | `"200 g dragonfruit"` (out of catalog) | `matched=false, ingredientId=null` (no invented row) | `matched=false, ingredientId=null` | PASS |
| 10 | `"a pinch of magic"` (no numeric quantity) | `matched=false, ingredientId=null` | `matched=false, ingredientId=null` | PASS |
