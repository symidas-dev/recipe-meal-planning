# Issue #10: [Feature] Internal Proprietary Food & Barcode Catalog with Community Crowdsourcing and Public B2B Open Data API

- **Status:** Backlog / Secondary Feature (Resilience & Open Data Architecture)
- **Labels:** `enhancement`, `catalog`, `resilience`, `crowdsourcing`, `open-data`, `future-scope`
- **Milestone:** Post-V1.0 Roadmap

---

## 1. Context & Problem Description
When a user scans a barcode (EAN-13) of a product that does not exist in public databases (Open Food Facts returns 404 or `status: 0`), or when the external network fails, the application must not block the user.
Instead, the system captures the missing item into an **internal proprietary database**.

However, two critical requirements arise:
1. **Provenance & Verification Traceability (Default vs. Verified Facts):**
   - If a user registers a missing product by selecting its canonical category (e.g., "Tomate frito") without manually adjusting the nutritional table, the system pre-fills it with **default / average values from the reference database (BEDCA/USDA)**.
   - The database must explicitly record which values are **official measured product facts** and which are **unmodified system defaults / statistical averages**, so the user interface can prominently display an advisory badge (e.g., `⚠️ Valores medios estimados`).
2. **Community Crowdsourcing & Monetizable / Open B2B Data Asset:**
   - Over time, our user base organically builds a rich, validated proprietary catalog of barcodes, local supermarket brands (Mercadona, Lupa, Dia, Carrefour), and verified nutritional tables.
   - This database becomes a standalone digital asset that can be published as an **Open Community Dataset** or exposed via a public/B2B REST API for third-party companies, food apps, or retail analytics.

---

## 2. Proposed Data Architecture

```plantuml
@startuml
skinparam monochrome true
skinparam packageStyle rectangle
skinparam shadowing false
skinparam defaultFontName "Helvetica", Arial, sans-serif
skinparam defaultFontSize 11

package "Proprietary Food Catalog" {
    class "ProprietaryProduct" {
        + barcodeEan13: String [PK]
        + brandName: String
        + productName: String
        + canonicalIngredientId: Long [FK]
        + isNutritionalDataDefault: boolean
        + verificationStatus: VerificationLevel
        + contributorUserId: Long
        + verifiedByCommunityCount: int
    }
    
    enum "VerificationLevel" {
        UNVERIFIED_DEFAULT_ESTIMATE
        USER_CONFIRMED_FROM_LABEL
        COMMUNITY_CROSS_CHECKED
        OFFICIAL_MANUFACTURER_VERIFIED
    }
    
    ProprietaryProduct --> VerificationLevel : tracking
}

package "External Ecosystem" {
    cloud "B2B / Open Data Public REST API" as b2b_api
    actor "Third-Party Companies / Developers" as devs
    
    ProprietaryProduct --> b2b_api : exporta
    b2b_api --> devs : GET /api/v1/public/products/{barcode}
}
@enduml
```

---

## 3. Operational Rules

1. **Explicit Data Origin Flags:**
   - Field `isNutritionalDataDefault = true` when values originate from standard BEDCA/USDA fallback averages.
   - Field `isNutritionalDataDefault = false` when the user has verified or typed the exact label numbers.
   - **UI Rule:** Any meal slot or pantry item relying on a product with `isNutritionalDataDefault = true` displays an advisory chip: `⚠️ Valores nutricionales medios estimados (no verificados en etiqueta)`.

2. **Community Upvoting & Crowdsourced Verification:**
   - When a second or third user scans the same barcode and confirms the label facts, the system increments `verifiedByCommunityCount` and transitions `verificationStatus` to `COMMUNITY_CROSS_CHECKED`.

3. **Public B2B REST API / Open Data Export:**
   - Provide an authenticated public developer endpoint (`GET /api/v1/public/products/{barcode}`) allowing external food apps, dietitians, and retail startups to consume our crowdsourced catalog with clear attribution and data licenses.
