# Iranian vehicle coverage

## Scope

The application now has an offline searchable model directory for Iranian-market vehicles. It includes Iran Khodro (IKCO), SAIPA and Pars Khodro, with Arabic/Persian and Latin aliases. The initial directory includes Samand, Soren, Dena, Peugeot Pars, 405, 206, 207i, Runna, Arisun, ROA, Pride, Tiba, Saina, Quick, Shahin, Atlas, SAIPA 151, Tondar 90, Sandero and Pars Khodro H-series models.

This is a **vehicle identity catalogue**, not a claim that all listed vehicles or ECUs can currently be scanned.

## Diagnostic confidence rules

- `MODEL_CATALOG_ONLY`: the make/model is searchable; no live protocol or ECU support is claimed.
- `GENERIC_OBD2_EXPECTED_BY_MARKET_YEAR`: market-level expectation only. OBDLink's published international compliance table lists Iran from model year 2012 for full OBD-II compliance. This does not prove a specific trim, engine, ECU or adapter works.
- `VEHICLE_AND_ADAPTER_VERIFIED`: reserved for a vehicle/engine/ECU plus exact VCI combination tested and recorded. No Iranian model is promoted to this level by this seed catalogue.

Older, imported, locally modified, dual-fuel/CNG, and market-specific variants must be checked individually. Do not infer EOBD/OBD-II support from the model name alone.

## ECU and engine identification

Known families are informational hints only. For example, published IKCO training references list SAGEM S2000, Siemens, SL96 and Bosch variants across different Peugeot/Samand/ROA applications; the same model name can therefore contain materially different control units. A SAIPA service bulletin identifies an EASYU strategy for selected Saina/Quick CVT variants. These references do not authorize enhanced scans on other trims.

The app must request/record model year, engine code, fuel type (petrol/CNG/dual-fuel), transmission and ECU identity before selecting enhanced definitions. If these are unknown, stay with verified generic read-only OBD services and display the uncertainty.

## Sources

- OBDLink international OBD-II market-year table: https://support.obdlink.com/support/solutions/articles/43000709048
- IKCO/Peugeot engine ECU training reference: https://cargeek.live/docs/EMS_Explained.pdf
- SAIPA Saina/Quick CVT diagnostic bulletin: https://cargeek.live/docs/Saina_Quick_OBD_Codes_Diagnosis.pdf
- IKCO Samand model/engine background: https://en.wikipedia.org/wiki/IKCO_Samand
- Peugeot Pars engine variants: https://en.wikipedia.org/wiki/Peugeot_Pars
- Pars Khodro model background: https://en.wikipedia.org/wiki/Pars_Khodro

Sources above support vehicle identity/selected ECU-family hints only; they do not constitute a complete OEM diagnostic database or permission to redistribute proprietary definitions.

## Still required

Exact vehicle/engine/ECU coverage tables, licensed OEM DTC definitions, UDS/KWP addressing, module topology, and physical validation with named VCI hardware. ABS, SRS, transmission, body, HVAC and other modules remain unverified unless a specific provider handshake and vehicle test establish otherwise.
