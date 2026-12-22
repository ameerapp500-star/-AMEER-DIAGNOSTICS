# Multilingual diagnostic knowledge and OEM data strategy

## Separation and provenance
The catalog separates generic SAE DTC definitions, manufacturer-specific definitions, and service bulletins. Every record carries its source, evidence level, and optional applicability (make, model, year, engine). A generic code definition must never be presented as an OEM-confirmed diagnosis.

## Languages
The catalog layer supports the app's 11 locales: Arabic, English, Kurdish, Turkish, Persian, French, German, Spanish, Russian, Chinese and Hindi. Resolution tries exact BCP-47 locale, base language, English, then the authored fallback. Search covers both translated and English descriptions. The current in-app SAE seed is intentionally small and is not a complete DTC database.

## OEM ingestion contract
Each imported OEM data pack must preserve publisher, document title, revision, publication date, source URL or licensed package identifier, usage rights, market, model, year, trim, engine, ECU/module applicability, original-language text, translations, DTC/subcode/failure-type definitions, service procedure references, safety warnings, evidence level and review status.

Do not scrape, redistribute or embed proprietary workshop manuals, paid databases, dealer software data or copyrighted translations without permission. Prefer official public technical documents, licensed data feeds and manufacturer-published service bulletins. Where redistribution is not allowed, store source metadata and a link only.

## Required application behavior
1. Load generic and OEM packs independently; merge only by exact code and vehicle applicability.
2. Display source, revision, applicability and evidence beside every explanation.
3. Show an explicit not-verified-for-this-vehicle state when vehicle/ECU matching is incomplete.
4. Keep original source text available beside the selected translation.
5. Version local packs with checksum and update timestamp; support incremental updates.
6. Search code, translated/original description, manufacturer, model and ECU.
7. A DTC description is not proof that the VCI can access that ECU.
8. Preserve read-only operation; knowledge data must never trigger clearing, actuation, coding, security access or flashing.

## Coverage limits
The starter data is a small generic SAE sample. It does not contain all SAE codes, manufacturer-enhanced DTCs, proprietary subcodes, wiring diagrams, OEM diagnostic trees or complete workshop information. Complete coverage requires authoritative datasets, redistribution rights, vehicle applicability metadata and expert review. No OEM-complete coverage is claimed.
