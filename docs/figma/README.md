# Figma Export Guide & Code-to-Canvas Workflow

This directory contains standalone HTML renders and high-resolution viewport screenshots for the **P20 Culinary Precision Engine** interface.

## 1. Design System & Principles Applied
- **Design Skill**: `frontend-design` & `modern-web-design-system`.
- **Aesthetic**: *Culinary Precision Engine* (Linear / Stripe / Supabase inspired).
- **Zero AI-Slop**: No generic cyan/purple gradients, no glassmorphism blur, no floating clone cards.
- **Color System**:
  - Base: `slate-50` background with `border-slate-200/90` and `bg-white` cards.
  - Accent: `emerald-600` (primary CTA and botanical freshness).
  - Semantic Macro Colorway:
    - **Calories**: Amber (`#f59e0b` / `bg-amber-50 text-amber-900`)
    - **Protein**: Sky Blue (`#0284c7` / `bg-sky-50 text-sky-900`)
    - **Carbohydrates**: Emerald Green (`#10b981` / `bg-emerald-50 text-emerald-900`)
    - **Lipids / Fats**: Rose (`#e11d48` / `bg-rose-50 text-rose-900`)
- **Typography**: `Inter` (UI & headings), `JetBrains Mono` with `tabular-nums` (measurements, barcodes, nutrition metrics).

---

## 2. 1-Click Import into Figma

### Method A: HTML-to-Design Figma Plugin (Direct URL or Local File)
1. In Figma, open the plugin **html.to.design** or **Code to Canvas**.
2. **If application is running locally** (`./mvnw spring-boot:run` or active background server on port `8080`):
   - `http://localhost:8080/recipes`
   - `http://localhost:8080/recipes/1`
   - `http://localhost:8080/recipes/new`
   - `http://localhost:8080/menu`
   - `http://localhost:8080/pantry`
3. **If importing offline**:
   - Drag & drop the pre-rendered HTML files located in this directory:
     - `recipes-list.html`
     - `recipe-detail.html`
     - `recipe-form.html`
     - `weekly-board.html`
     - `pantry-inventory.html`
4. Set Viewport targets:
   - **Desktop**: `1440px` width
   - **Mobile**: `390px` width (iPhone 14/15)

---

## 3. Pre-Rendered Assets & Prototype Document
- `docs/prototype.pdf`: 10-page consolidated design presentation (5 Desktop views + 5 Mobile views).
- `desktop/`: 1440px lossless PNG screenshots.
- `mobile/`: 390px lossless PNG screenshots.
