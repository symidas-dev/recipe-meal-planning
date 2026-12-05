---
name: Atelier Culinaire
description: Recipe-book weekly meal planner in stone and sage
colors:
  canvas: "#EEF1E9"
  surface: "#FFFFFF"
  ink: "#151A14"
  muted: "#697262"
  line: "#D7DCCF"
  line-soft: "#EDF0EA"
  brand: "#1E4D3A"
  brand-hover: "#163A2B"
  saffron: "#C67C05"
  danger: "#B42318"
  danger-soft: "#FEF3F2"
  danger-line: "#FECDCA"
rounded:
  sm: 6px
  md: 8px
components:
  button-primary:
    backgroundColor: "{colors.brand}"
    textColor: "{colors.surface}"
    rounded: "{rounded.sm}"
    size: 12px
  button-secondary:
    backgroundColor: "{colors.surface}"
    textColor: "#3A4336"
    rounded: "{rounded.sm}"
    size: 12px
  button-accent:
    backgroundColor: "{colors.saffron}"
    textColor: "{colors.ink}"
    rounded: "{rounded.sm}"
    size: 12px
  card:
    backgroundColor: "{colors.surface}"
    rounded: "{rounded.md}"
---

# Design System: Atelier Culinaire

## Overview

A paper ledger for a kitchen. Everything is a white sheet on a canvas of `#EEF1E9`, separated by 1px hairlines and a single hard shadow line — no blur, no ambient glow. Density is high in the board (a 7×5 grid must stay readable at 390 px) and low everywhere else, where one column of prose governs the page.

The whole interface is set in one family, Archivo. Hierarchy comes from weight, size steps and italic serif-flavoured labels rather than a second typeface; numbers are tabular and monospaced-looking so columns of calories line up.

**Key Characteristics:**
- One typeface, carried by weight and tabular numerals.
- One border + one hard shadow line as the entire depth system.
- Sage `#1E4D3A` for action, saffron `#C67C05` for calorie data, sky for protein, emerald for carbs.
- Editorial labels: small italic captions naming exactly what a figure measures.

## Colors

Stone neutrals with a single sage accent; saffron reserved for kcal.

### Primary
- **Culinary Sage** (`#1E4D3A`, hover `#163A2B`): `.btn-primary`, links on hover, "Active Plan", main actions.

### Neutral
- **Parchment Canvas** (`#EEF1E9`): page background; also `stone-50`.
- **Sheet White** (`#FFFFFF`): every card and panel surface.
- **Ink** (`#151A14`): body text; `stone-900`.
- **Muted Slate-Olive** (`#697262`): secondary text, captions; `stone-500`.
- **Hairline** (`#D7DCCF`): borders between regions; `stone-200`.
- **Soft Hairline** (`#EDF0EA`): dividers inside cards.

### Tertiary
- **Saffron Measure** (`#C67C05`): calorie figures (`text-amber-800` region), `.btn-accent`.
- **Signal Red** (`#B42318` on `#FEF3F2`): destructive actions and over-target states.

**The Two-Voice Rule.** Sage means "act", saffron means "kcal". Neither appears as decoration.

## Typography

**Display Font:** Archivo (`400..800`, width axis `75..125`) with `system-ui` fallback
**Body Font:** Archivo
**Label/Mono Font:** Archivo — `font-serif`, `font-display` and `font-mono` all alias Archivo in the Tailwind theme; italic and `tabular-nums` carry the distinction

**Character:** One grotesque doing every job. Editorial feel comes from italic captions and tight tracking, never from a serif.

### Hierarchy
- **Display** (700–800, `text-4xl`–`text-5xl`, `tracking-tight`): page titles and the dominant calorie callout.
- **Headline** (500–600, `text-xl`–`text-2xl`): card headings (`.page-title`, `h3` in panels).
- **Title** (500–600, `text-sm`–`text-base`): recipe names on cards, meal-slot labels.
- **Body** (400, `text-xs`–`text-sm`): descriptions and captions; prose blocks stay under ~75ch.
- **Label** (600, `text-[11px]`–`text-xs`, uppercase for column heads): `.field-label`, table headers, badges.

### Named Rules
**The Tabular Rule.** Any number that can change (kcal, grams, percentages, servings) is set with `tabular-nums` so columns do not jitter.

## Layout

Container-less pages: `layout.html` supplies the masthead and a max-width content column; the board breaks into full-width panels. The weekly grid is `min-w-[960px]` inside an `overflow-x-auto` panel — the grid scrolls, the document never does. Page rhythm is `space-y-10` between sections, `space-y-6` inside a panel, `pb-5 border-b` under a panel header.

Breakpoints follow Tailwind defaults; the mobile layout collapses headers to a single column (`flex-col lg:flex-row`) and stacks action buttons with `flex-wrap`.

## Elevation & Depth

Flat by doctrine. One shadow token: `shadow-paper` = `0 1px 0 rgba(21,26,20,.05–.08)`, always paired with a 1px border. No blurred shadows, no colored halos, no glass. Depth is expressed by hairline separation and paper tint (`bg-stone-50/60`), not by distance from the page.

## Shapes

Radii: `6px` for controls (`.btn`, inputs), `8px` for panels and cards (`--radius`), `rounded-l-xl` on the first column of a table to seat it in the panel. Pills (`rounded-full`) are reserved for the 2px progress bar and the 2×2 status dots. No clipped corners, no asymmetric containers.

## Components

- **`.btn`** — 12px/600, 6px radius, `0.5rem 0.875rem` padding, 14px icon. Variants `btn-primary`, `btn-secondary`, `btn-danger`, `btn-accent`, `btn-ghost` in `app.css`; button markup is fragmentised in `src/main/resources/templates/components/ui.html`.
- **`.surface` / `.panel`** — white sheet with 1px `--line` border, 8px radius, 1.5rem padding (2rem ≥640px).
- **`.input` / `.select` / `.textarea`** — 1px `--line`, 6px radius, focus `ring-2 ring-stone-400` plus the global `outline` from `app.css`.
- **Recipe card** — `src/main/resources/templates/components/recipe-card.html`; nutrition strip `macro-grid` lives in `src/main/resources/templates/components/macro-pills.html`.
- **Nutrition ledger** — `macro-dashboard(nutrition, caption, badge)` in `src/main/resources/templates/components/macro-pills.html`; the badge names the period (`Week totals`) and is omitted when the caption already does.
- **Meal slot** — `[#EEF1E9]` card with servings stepper, recipe link, kcal + protein footer; empty state is a dashed `+ Add Meal` button opening the picker modal.
- **Day total row** — `<tfoot>` of the weekly grid: kcal (saffron), `P · C · F`, and the percentage of the client-side daily goal.

## Do's and Don'ts

- **Do** name the period and unit of every figure ("Day total", "Week totals", `kcal/day`).
- **Do** keep secondary text at `stone-600` or darker on white; `stone-400` is for icons only.
- **Do** put `focus:ring-2 focus:ring-stone-400` (and the global outline) on every input.
- **Do** keep Alpine state in `fridgeBoardController()` in `src/main/resources/templates/menu/board.html` and render numbers through one helper per threshold.
- **Don't** add a second typeface, a blurred shadow, a gradient, or a new accent hue.
- **Don't** label a weekly or per-batch figure as a daily value.
- **Don't** put transitions on data rows; motion stays on controls, ≤300 ms, and respects `prefers-reduced-motion` (already global in `app.css`).
