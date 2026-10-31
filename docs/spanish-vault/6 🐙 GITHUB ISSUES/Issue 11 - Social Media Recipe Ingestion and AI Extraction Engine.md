# Issue #11: [Feature] Social Media Recipe Ingestion and AI Extraction Engine (Instagram, TikTok, YouTube)

- **Status:** Backlog / Secondary Feature (AI Multimodal & Web Ingestion)
- **Labels:** `enhancement`, `ai-extraction`, `social-media`, `recipe-importer`, `web-scraping`, `future-scope`
- **Milestone:** Post-V1.0 Roadmap

---

## 1. Problem Description
A significant percentage of contemporary culinary inspiration comes from short-form and long-form video content on social networks (Instagram Reels, TikTok videos, YouTube Shorts, and full recipe videos). 

Currently, turning a video or social media post into a structured recipe in a meal planner requires tedious manual labor:
1. Pausing the video repeatedly to write down ingredients and measurements.
2. Manually converting informal/colloquial culinary units (*"un chorrito de aceite"*, *"dos puñados de espinacas"*, *"1 can of crushed tomatoes"*) into metric units.
3. Transcribing cooking instructions and estimating preparation times.
4. Manually linking ingredients to canonical foods (`TheoreticalIngredient`) for nutritional calculation.

This friction discourages users from cataloging recipes they discover daily on their feeds.

---

## 2. Proposed Architecture & Ingestion Pipeline

```plantuml
@startuml
skinparam monochrome true
skinparam packageStyle rectangle
skinparam shadowing false
skinparam defaultFontName "Helvetica", Arial, sans-serif
skinparam defaultFontSize 11

actor "Planner" as user
participant "Social Media Ingestion Service" as ingest_svc
participant "Video / Metadata Scraper\n(yt-dlp / Playwright / API)" as scraper
participant "Audio Transcriber\n(Whisper / STT)" as stt
participant "AI Recipe Normalizer\n(LLM / Spring AI)" as ai_llm
database "PostgreSQL\n(Canonical Catalog)" as db

user -> ingest_svc: Enviar enlace (URL TikTok / Reel / YouTube)
activate ingest_svc

ingest_svc -> scraper: Extraer metadata, descripción y pista de audio
activate scraper
scraper --> ingest_svc: Título, caption, autor y audio stream
deactivate scraper

alt Caption contiene la receta en texto
    ingest_svc -> ai_llm: Extraer ingredientes y pasos desde el caption
else Receta dictada en el audio del vídeo
    ingest_svc -> stt: Transcribir locución a texto estructurado
    activate stt
    stt --> ingest_svc: Transcripción textual del cocinero
    deactivate stt
    ingest_svc -> ai_llm: Extraer receta desde transcripción + caption
end

activate ai_llm
ai_llm -> ai_llm: 1. Parsear a JSON estricto (RecipeCreateCommand)\n2. Cuantificar unidades coloquiales a estándar (GRAM, ML)\n3. Sugerir mapping a TheoreticalIngredient
ai_llm --> ingest_svc: RecipeDraftDTO (con nivel de confianza)
deactivate ai_llm

ingest_svc --> user: Vista previa interactiva en 1-click (Human-in-the-Loop)
user -> ingest_svc: Confirmar / Ajustar cantidades
ingest_svc -> db: Guardar Recipe y RecipeIngredient (precomputando macros)
ingest_svc --> user: Receta incorporada al recetario
deactivate ingest_svc

@enduml
```

---

## 3. Detailed Processing Phases

### Phase A: URL Ingestion and Multi-Source Extraction
- **Input:** Single URL from supported platforms:
  * Instagram Reels (`instagram.com/reel/...`)
  * TikTok (`tiktok.com/@user/video/...`)
  * YouTube / YouTube Shorts (`youtube.com/watch?...`, `youtu.be/...`)
- **Metadata Harvesting:**
  * Title, author/creator attribution, thumbnail image URL, source video URL.
  * Primary recipe description / caption text (many food creators post full recipes in the description).
  * Video audio stream extraction for voiceover transcription when the caption is empty or promotional.

### Phase B: Speech-to-Text (STT) Fallback
- If the recipe ingredients and preparation steps are absent from the text description, the audio track is transcribed using an automatic speech recognition engine (e.g. OpenAI Whisper or local STT).
- Captures chef spoken tips and measurements (*"Añadimos medio kilo de carne picada y dejamos reducir diez minutos"*).

### Phase C: Structured Normalization with LLM (Spring AI)
The raw text (caption + transcript) is submitted to an extraction prompt with a strict JSON schema contract (`RecipeCreateCommand`):
1. **Title & Times:** Generates a concise title, estimated active prep time, and passive cook time.
2. **Serving Base:** Determines base servings ($P_{ref}$, default 2 or 4 if unspecified).
3. **Ingredient Disambiguation & Unit Normalization:**
   * Converts colloquial kitchen units (*"un vaso de leche"* $\rightarrow$ 250 ml, *"una pizca de sal"* $\rightarrow$ 1 g).
   * Identifies candidate canonical foods in the database (`TheoreticalIngredient`).
4. **Step-by-Step Instructions:** Synthesizes clear, imperative steps.

### Phase D: Human-in-the-Loop Approval Screen (Web / UI)
- The extracted recipe is presented in a **Pre-flight Review Screen** (Thymeleaf / REST):
  * Side-by-side view with creator attribution and original thumbnail.
  * Interactive table where the user can verify amounts and adjust detected ingredients before persistence.
  * Confidence badge: Highlights any unmapped or ambiguous ingredients for 1-click resolution.

---

## 4. Integration with Domain Model
- Stored directly into the canonical **`Recipe`** and **`RecipeIngredient`** entities.
- Attribution preservation: optional `sourceUrl` and `sourceAuthor` fields added to `Recipe` for creator credit.
- Computes nominal calories and macronutrients instantly via write-time precomputation ($O(1)$ read performance).
