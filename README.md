# AMEER DIAGNOSTICS

منصة أندرويد متعددة اللغات لتشخيص أعطال السيارات، بواجهة قابلة للتبديل بين 11 لغة مع دعم اتجاه RTL/LTR. يبدأ المشروع بنواة OBD-II عامة قابلة للتوسع، مع فصل واضح بين منطق البروتوكول وواجهة الاتصال VCI.

## Current development status

- تطبيق Android أولي باستخدام Kotlin وJetpack Compose.
- واجهة متعددة اللغات: العربية والإنجليزية والكردية والتركية والفارسية والفرنسية والألمانية والإسبانية والروسية والصينية والهندية.
- اختيار اللغة محفوظ محلياً، مع ضبط اتجاه الواجهة تلقائياً للغات RTL.
- إنشاء تقارير تشخيصية مترجمة حسب لغة التطبيق للغات المدعومة.
- طبقة توافق VCI قائمة على تعريفات قابلة للإضافة، مع سجل مزودات واكتشاف البروتوكول المعلن من الجهاز.
- جسر موحد يربط تعريفات الشركات بعميل OBD الحالي، مع قائمة سماح تمنع أوامر المسح والبرمجة.
- مصفوفة استهداف لأجهزة ELM327 Bluetooth/USB/BLE/Wi-Fi وSTN وJ2534 وCAN FD وDoIP وواجهات OEM؛ هذه عائلات مستهدفة وليست أجهزة تم التحقق منها بعد.
- لا يوجد حتى الآن تعريف Bluetooth/USB/BLE/Wi-Fi فعلي مدمج، ولا اختبار على سيارة حقيقية.
- أوامر OBD-II المسموح بها في النواة الحالية للقراءة فقط.
- منسق فحص OBD-II للقراءة فقط: تفاوض البروتوكول، اجتياز كتل PIDs المعلنة، قراءة القراءات المعروفة، حالة الجاهزية، وأكواد الأعطال المخزنة/المعلقة/الدائمة.
- طلبات Freeze Frame القياسية Mode 02 للقراءة فقط، مع تصحيح تحليل ترتيب الاستجابة القياسي.
- دعم إعادة تجميع ISO-TP من إطارات CAN المسجلة/المقدمة للنواة، وليس من ناقل CAN حي.
- اختبارات وحدات لمنطق التحليل؛ يجب انتظار نجاح GitHub Actions قبل اعتبار البناء والاختبارات متحققين.

## Architecture

- Android app: Kotlin + Jetpack Compose.
- Diagnostic domain: vehicle identity, DTC, PID, scan session and report models.
- Protocol layer: OBD-II request boundary, generic read-only scan coordinator, supported-PID traversal, readiness/DTC/freeze-frame parsers and ISO-TP offline reassembly.
- Transport layer: vendor-independent VCI interface, capability handshake, driver-provider registry and a provider-to-OBD bridge with a strict read-only allowlist.
- Compatibility strategy: separate transport support (Bluetooth/BLE/USB/Wi-Fi/vendor SDK) from vehicle protocol support (ISO 9141, KWP, CAN, CAN FD, DoIP, J1939) and ECU/module coverage.
- See `docs/VCI_COMPATIBILITY_MATRIX.md` for targeted adapter families and validation gates.
- Future extensions: UDS, manufacturer-specific ECU diagnostics and licensed service coverage.

## Safety boundary

The current protocol scope is read-only. It does not clear DTCs, run actuator tests, perform security access, code/adapt modules, or flash ECUs. Such capabilities remain excluded until independently reviewed and supported by verified vehicle-specific procedures, compatible hardware and authorization.

## Development and validation

Open the project in a current Android Studio release and sync Gradle. GitHub Actions is configured to run unit tests and assemble a debug APK. A successful workflow run and uploaded artifact are required before claiming build success.

The app is a development foundation, not yet a validated workshop diagnostic instrument. Real vehicle support must be confirmed with a documented VCI and controlled tests.

## First validation vehicle

Kia Optima 2019 is the first intended test target only. Exact trim, engine, market configuration and ECU topology must be identified before claiming coverage.
