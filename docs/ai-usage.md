# AI Usage and Academic Integrity Disclosure

- **Student:** Javier Liaño Rioz
- **Institution:** Algebra Bernays University — Academic Year 2026/27
- **Course:** Rapid Development of Java Applications Using Programming Frameworks
- **Project Topic:** `P20` — Recipe and Meal Planning

---

## 1. Declarative Statement of AI Assistance: "Controlled Vibecoding" Methodology

In compliance with Algebra Bernays University's academic integrity regulations and software engineering best practices, this document formalizes the deliberate, transparent, and structured utilization of Artificial Intelligence coding assistants during the architecture, modeling, testing, and implementation phases of Project P20.

The development paradigm strictly rejects autonomous, unconstrained code generation ("blind vibecoding" / "AI slop"). Instead, the engineering workflow adopts a rigorous **Controlled Vibecoding** methodology grounded in the software design principles taught by **Luis Fernández Muñoz (EscuelaIT)**:

1. **Pre-Implementation Architectural Analysis & ADR Governance**: Every technical challenge or data modeling dilemma was debated and documented in conceptual Markdown analysis notes prior to touching production code. Crucial architectural trade-offs are codified as formal **Architecture Decision Records (ADRs)** with pure PlantUML diagrams.
2. **Strict Bottom-Up Construction**: Implementation proceeded methodically from foundational mathematical primitives toward higher levels of abstraction:
   - **Level 1 (Foundations):** Immutable Domain Primitives, Value Objects (`records`), physical units, and constructors enforcing business invariants.
   - **Level 2 (Persistence & Schema):** Explicit DDL migrations via Flyway (`V1`, `V2`) and JPA aggregate root entities adhering to the *Tell, Don't Ask* principle.
   - **Level 3 (Persistence Interfaces):** Domain-driven repository interfaces with zero static code smell warnings.
   - **Level 4 (Domain Engines):** Pure calculation algorithms (`RecipeScalingEngine`, `NominalNutritionCalculator`, `GroceryListConsolidator`).
   - **Level 5 (Application Services):** Transactional orchestrators and bounded DTO records.
   - **Level 6 (Presentation & Interfaces):** Server-driven UI controllers, REST endpoints, and Thymeleaf templates.
3. **Stacked Atomic Commits & Visual Inspection in Ephemeral Branches (`review/*`)**: AI was never permitted to perform bulk commits directly to `main`. Work was isolated in ephemeral feature branches (`review/<feature>`) decomposed into cohesive, atomic commits with multiline contextual rationales (what, why, invariants, side effects), visually audited commit-by-commit in VSCodium (Git Graph) before fast-forward merges.
4. **Test-Driven Development (TDD) with Real PostgreSQL**: Strict Red-Green-Refactor cycles using **Testcontainers** against real PostgreSQL engines, ensuring zero false positives and zero mock leaks on database boundaries.
---

## 2. Tools and Models Utilized

| AI Assistant / Model | Primary Usage Scope | Human Verification Mechanism |
| :--- | :--- | :--- |
| **Anthropic Claude 3.7 Sonnet / Thinking** | Tactical DDD domain modeling, PlantUML diagram generation, architecture reviews against SOLID principles, Test-Driven Development (TDD) cycle orchestration. | Continuous compilation checks, domain invariant assertions, and strict regression test runs with JUnit 5/6 and AssertJ. |
| **Google Gemini 2.5 Flash / Pro** | Architectural Decision Records (ADRs) drafting, Tailwind CSS utility layout refinement, documentation synchronization in Obsidian. | Static analysis checks, visual audit in Google Chrome headless, and manual code review. |

---

## 3. Targeted Areas of Assistance

### 3.1. Architectural & Domain Design
- **Assistance provided:** Brainstorming and drafting trade-offs between a direct `@ManyToMany` relationship vs. an explicit association entity `RecipeIngredient` with physical measurement attributes.
- **Human decision:** Adoption of **ADR 001** (explicit `RecipeIngredient` association entity, write-time precomputation) and **ADR 003** (`NutritionalInformation` embedded value objects); composite sub-recipes were later archived to `archive/subrecipes`.

### 3.2. Test-Driven Development (TDD)
- **Assistance provided:** Scaffolding parameterized test cases for culinary metrology conversions (aqueous density $\rho = 1.00\text{ g/ml}$, lipid density $\rho = 0.92\text{ g/ml}$, continuous vs. discrete ceiling scaling).
- **Human decision:** All tests execute against real PostgreSQL database containers via **Testcontainers**, guaranteeing zero mock artifacts in integration boundaries.

### 3.3. Metrology & Regular Expressions
- **Assistance provided:** Drafting regular expressions and parsing logic for the GS1 EAN-13 barcode Modulo 10 check digit verification algorithm.
- **Human decision:** Encapsulated in the immutable Domain Primitive `Barcode.java` with explicit `IllegalArgumentException` bounds.

### 3.4. P20 Ingredient-Line Normalizer (Issue #1)
- **Assistance provided:** Designing the hexagonal `IngredientNormalizerPort`, `LiteLlmIngredientNormalizerAdapter` system prompt (injecting active catalog JSON, `MeasurementUnit` enum, and Croatian worked example `"2 vel. žlice maslinovog ulja"`), deterministic `StubIngredientNormalizer` (`app.ai.stub=true`), `IngredientNormalizationService`, REST/web endpoints, and form auto-fill JS.
- **Human decision:** Enforced strict non-hallucination validation in both adapter and service layers (demoting unknown catalog IDs to `matched=false`), kept AI output strictly inside the editable recipe form rows prior to user submission, and ensured zero live LLM calls during `./mvnw clean test`.

---

## 5. Verification and Anti-Hallucination Policy

1. **Compilation Guarantee:** No AI-assisted code is merged without passing a clean Maven build (`./mvnw clean test-compile`) on Java 25 LTS.
2. **Deterministic Database Verification:** Every database schema modification is managed exclusively through deterministic Flyway migrations (`V1__init_schema.sql`, `V2__seed_data.sql`) and verified against PostgreSQL 18 in Testcontainers.
3. **Zero Blind Trust & Human Accountability:** AI models served exclusively as high-speed implementation copilots for human-designed architectural plans. All domain modeling, class hierarchies, and algorithmic bounds were directed, verified, and audited by the student.
