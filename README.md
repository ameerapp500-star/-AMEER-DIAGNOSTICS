# AMEER DIAGNOSTICS

منصة أندرويد لتشخيص أعطال السيارات، تبدأ بـ OBD-II وتُبنى بمعمارية قابلة للتوسع إلى UDS وتشخيص وحدات ECU حسب دعم السيارة وواجهة VCI والتراخيص المتاحة.

## Project status
This repository is being initialized. The first milestone is a safe, read-only Android diagnostic foundation.

## Architecture
- Android app: Kotlin + Jetpack Compose.
- Diagnostic domain: vehicle, ECU, DTC, PID, scan session and report models.
- Protocol layer: OBD-II services and response decoding.
- Transport layer: vendor-independent VCI interface (Bluetooth/USB/Wi-Fi implementations are adapter-specific).
- Future extensions: ISO-TP, UDS, manufacturer-specific diagnostics and licensed service functions.

## Safety boundary
The initial release is read-only. It must not clear DTCs, run actuator tests, perform security access, code/adapt modules, or flash ECUs. Such functions require separate safety review, verified vehicle-specific procedures, supported hardware and appropriate authorization.

## Development
Open the project in a current Android Studio release and sync Gradle. The app is a development foundation, not a validated workshop diagnostic instrument. Real vehicle support must be confirmed with a documented VCI and controlled tests.

## First validation vehicle
Kia Optima 2019 (test target only; exact trim, engine and market configuration must be identified before claiming coverage).
