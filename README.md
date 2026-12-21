# AMEER DIAGNOSTICS

منصة أندرويد متعددة اللغات لتشخيص أعطال السيارات، بواجهة قابلة للتبديل بين 11 لغة مع دعم اتجاه RTL/LTR. يبدأ المشروع بنواة OBD-II عامة قابلة للتوسع، مع فصل واضح بين منطق البروتوكول وواجهة الاتصال VCI.

## Current development status

- تطبيق Android أولي باستخدام Kotlin وJetpack Compose.
- واجهة متعددة اللغات: العربية والإنجليزية والكردية والتركية والفارسية والفرنسية والألمانية والإسبانية والروسية والصينية والهندية.
- اختيار اللغة محفوظ محلياً، مع ضبط اتجاه الواجهة تلقائياً للغات RTL.
- إنشاء تقارير تشخيصية مترجمة حسب لغة التطبيق للغات المدعومة.
- واجهة VCI مجردة؛ لا يوجد تعريف اتصال حقيقي مع قطعة فحص حتى الآن.
- أوامر OBD-II المسموح بها في النواة الحالية للقراءة فقط.
- تحليل بعض بيانات المحرك القياسية، رموز الأعطال، حالة الجاهزية وبيانات Freeze Frame.
- دعم إعادة تجميع ISO-TP من إطارات CAN المسجلة/المقدمة للنواة، وليس من ناقل CAN حي.
- اختبارات وحدات لمنطق التحليل؛ يجب انتظار نجاح GitHub Actions قبل اعتبار البناء والاختبارات متحققين.

## Architecture

- Android app: Kotlin + Jetpack Compose.
- Diagnostic domain: vehicle identity, DTC, PID, scan session and report models.
- Protocol layer: OBD-II request boundary, standardized response parsers and ISO-TP offline reassembly.
- Transport layer: vendor-independent VCI interface. Bluetooth/USB/Wi-Fi drivers require a selected adapter and documented SDK/API.
- Future extensions: UDS, manufacturer-specific ECU diagnostics and licensed service coverage.

## Safety boundary

The current protocol scope is read-only. It does not clear DTCs, run actuator tests, perform security access, code/adapt modules, or flash ECUs. Such capabilities remain excluded until independently reviewed and supported by verified vehicle-specific procedures, compatible hardware and authorization.

## Development and validation

Open the project in a current Android Studio release and sync Gradle. GitHub Actions is configured to run unit tests and assemble a debug APK. A successful workflow run and uploaded artifact are required before claiming build success.

The app is a development foundation, not yet a validated workshop diagnostic instrument. Real vehicle support must be confirmed with a documented VCI and controlled tests.

## First validation vehicle

Kia Optima 2019 is the first intended test target only. Exact trim, engine, market configuration and ECU topology must be identified before claiming coverage.
