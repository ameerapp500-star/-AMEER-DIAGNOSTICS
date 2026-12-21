# Knowledge resolver behavior

Reports and diagnostic detail screens should call `DiagnosticKnowledgeResolver.resolve(code, languageTag, knowledgeStore, make, model, year, engineCode)`.

Resolution order:
1. Vehicle-matched manufacturer/service-bulletin records from installed packs.
2. Generic records from installed packs.
3. The built-in multilingual generic starter catalog.
4. Existing Arabic generic DTC catalog when Arabic is selected.
5. Explicit code-only result when no explanation is available.

OEM records are only eligible when make matches and any model/year/engine constraints declared by the record also match. A generic SAE entry is never relabeled as OEM. The report builder accepts an optional `DiagnosticKnowledgeStore` and uses the scanned vehicle identity for matching.

Translation quality is exposed as REVIEWED, DRAFT, ENGLISH_FALLBACK or MISSING. Generated starter translations and legacy Arabic descriptions remain DRAFT until a qualified reviewer approves them. Missing translations are not fabricated. Source names are preserved for display; UI should show source and evidence level alongside any OEM explanation.
