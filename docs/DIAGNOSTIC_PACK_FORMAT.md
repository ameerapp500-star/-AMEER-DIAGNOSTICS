# Diagnostic knowledge packs

## Envelope
Each JSON envelope contains `content` (the exact UTF-8 JSON string) and `sha256` (SHA-256 of that exact string). A checksum detects corruption only; it is not a publisher signature or authenticity proof. Production downloads must additionally verify a detached Ed25519 signature against a trusted publisher key.

## Metadata and records
Metadata requires packId, positive version, displayName, publisher and sourceLicense. Optional sourceUrl must use HTTPS. Each record requires a valid DTC code, sourceName, English fallback title and explanation. Localized fields are keyed by BCP-47 language tags. An optional `_reviewed` array inside each localized text object lists language tags that have passed human automotive-language review; all other supplied translations are marked DRAFT and English fallback is explicitly marked ENGLISH_FALLBACK. OEM and service-bulletin records require manufacturer identity. Optional applicability includes models, modelYears and engineCodes.

Example record shape (placeholder only; not a real OEM code):
```json
{"code":"P1ABC","system":"POWERTRAIN","kind":"MANUFACTURER","manufacturer":"ExampleMake","models":["ExampleModel"],"modelYears":{"from":2020,"to":2023},"engineCodes":["ENG-1"],"evidence":"PUBLISHED_REFERENCE","sourceName":"Official public service bulletin title","sourceUrl":"https://manufacturer.example/reference","title":{"en":"Source title","ar":"عنوان تمت مراجعته"},"explanation":{"en":"Source-attributed explanation","ar":"شرح تمت مراجعته"},"causes":[{"en":"Cause stated by source","ar":"سبب موثق"}],"safetyNote":{"en":"Follow official procedure","ar":"اتبع الإجراء الرسمي"}}
```

## Current behavior
The pack reader validates checksum, metadata, code shape, duplicate identities, source attribution, evidence values, manufacturer identity and year ranges. The in-memory registry rejects same/older versions and filters OEM records by make/model/year/engine when the pack specifies those constraints. Generic SAE entries remain generic and are never relabeled as OEM.

## Remaining production requirements
Persist packs in app-private storage; verify checksums on reload; verify publisher signatures; support HTTPS conditional updates, rollback protection and publisher revocation; preserve source revision/market/license and original language; review translations and repair information with automotive specialists. Import only data with redistribution permission. Never scrape or redistribute proprietary dealer databases, paid workshop manuals or copyrighted translations without permission. No manufacturer-completeness claim is made.
