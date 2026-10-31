# AI Usage and Academic Integrity Disclosure

- **Student:** Javier Liaño Rioz
- **Institution:** Algebra Bernays University — Academic Year 2026/27
- **Course:** Rapid Development of Java Applications Using Programming Frameworks
- **Project Topic:** `P20` — Recipe and Meal Planning

---

## 1. Declarative Statement of AI Assistance

In compliance with Algebra Bernays University's academic integrity regulations and software engineering best practices, this document formalizes the deliberate, transparent, and structured utilization of Artificial Intelligence coding assistants during the architecture, modeling, testing, and implementation phases of Project P20.

All conceptual decisions, domain boundaries, database constraints, business invariants, and final implementations were directed, verified, and audited by the student.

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
- **Human decision:** Adoption of **ADR 001** (composite sub-recipes, acyclic DFS validation, write-time precomputation) and **ADR 003** (`NutritionalComponent` LSP polymorphism).

### 3.2. Test-Driven Development (TDD)
- **Assistance provided:** Scaffolding parameterized test cases for culinary metrology conversions (aqueous density $\rho = 1.00\text{ g/ml}$, lipid density $\rho = 0.92\text{ g/ml}$, continuous vs. discrete ceiling scaling).
- **Human decision:** All tests execute against real PostgreSQL database containers via **Testcontainers**, guaranteeing zero mock artifacts in integration boundaries.

### 3.3. Metrology & Regular Expressions
- **Assistance provided:** Drafting regular expressions and parsing logic for the GS1 EAN-13 barcode Modulo 10 check digit verification algorithm.
- **Human decision:** Encapsulated in the immutable Domain Primitive `Barcode.java` with explicit `IllegalArgumentException` bounds.

---

## 4. Verification and Anti-Hallucination Policy

1. **Compilation Guarantee:** No AI-generated code is merged without passing a clean Maven build (`./mvnw clean test-compile`) on Java 21 LTS.
2. **Deterministic Database Verification:** Every database schema modification is managed exclusively through deterministic Flyway migrations (`V1__init_schema.sql`, `V2__seed_data.sql`) and verified against PostgreSQL 18 in Testcontainers.
3. **Zero Blind Trust:** AI outputs were treated as tentative drafts; all code was subject to strict adherence to the project's ubiquitous domain language.
