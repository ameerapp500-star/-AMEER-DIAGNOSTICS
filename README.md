# AMEER DIAGNOSTICS

منصة أندرويد متعددة اللغات لتشخيص أعطال السيارات، بواجهة قابلة للتبديل بين 11 لغة مع دعم اتجاه RTL/LTR. يبدأ المشروع بنواة OBD-II عامة قابلة للتوسع، مع فصل واضح بين منطق البروتوكول وواجهة الاتصال VCI.

## Current development status

- تطبيق Android باستخدام Kotlin وJetpack Compose يتضمن لوحة تشغيل فعلية لاختيار المركبة، وإدارة الاتصال، وبدء الفحص، وعرض النتائج والتقارير.
- واجهة متعددة اللغات: العربية والإنجليزية والكردية والتركية والفارسية والفرنسية والألمانية والإسبانية والروسية والصينية والهندية.
- اختيار اللغة محفوظ محلياً، مع ضبط اتجاه الواجهة تلقائياً للغات RTL.
- إنشاء تقارير تشخيصية مترجمة حسب لغة التطبيق للغات المدعومة.
- طبقة توافق VCI قائمة على تعريفات قابلة للإضافة، مع سجل مزودات واكتشاف البروتوكول المعلن من الجهاز.
- جسر موحد يربط تعريفات الشركات بعميل OBD الحالي، مع قائمة سماح تمنع أوامر المسح والبرمجة.
- مصفوفة استهداف لأجهزة ELM327 Bluetooth/USB/BLE/Wi-Fi وSTN وJ2534 وCAN FD وDoIP وواجهات OEM؛ هذه عائلات مستهدفة وليست أجهزة تم التحقق منها بعد.
- أضيف تعريف اتصال Bluetooth Classic SPP فعلي لأجهزة ELM327 المتوافقة، مع تهيئة ELM والتحقق من استجابة الجهاز وتحديد البروتوكول. BLE/USB/Wi-Fi وبقية الواجهات غير مدمجة بعد، ولم يتم التحقق على سيارة حقيقية.
- أوامر OBD-II المسموح بها في النواة الحالية للقراءة فقط.
- منسق فحص OBD-II للقراءة فقط: تفاوض البروتوكول، اجتياز كتل PIDs المعلنة، قراءة القراءات المعروفة، حالة الجاهزية، وأكواد الأعطال المخزنة/المعلقة/الدائمة.
- طلبات Freeze Frame القياسية Mode 02 للقراءة فقط، مع تصحيح تحليل ترتيب الاستجابة القياسي.
- دعم إعادة تجميع ISO-TP من إطارات CAN المسجلة/المقدمة للنواة، وليس من ناقل CAN حي.
- محمّل حزم تشخيص JSON بإصدارات وفحص SHA-256، والتحقق من المصدر والترخيص وانطباق الشركة والطراز والسنة والمحرك، مع تخزين محلي خاص واستعادة وإدارة الحزم من داخل التطبيق. الهاش يكشف تلف النقل فقط ولا يثبت هوية الناشر؛ توقيع الناشر والتحديث الشبكي ما زالت مطلوبة.
- ربط تفسير أكواد DTC بالتقارير: يستخدم الترجمات المعتمدة المتوفرة، ثم كتالوج العربية الحالي عند اختيار العربية، وإلا يوضح صراحة عدم توفر ترجمة مراجعة بدلاً من اختراع ترجمة.
- طبقة كتالوج تشخيص متعدد اللغات مع بحث بالنص المترجم أو الإنجليزي، واسترجاع اللغة حسب locale مع fallback.
- فصل صريح بين تعريفات SAE العامة وبيانات OEM ونشرات الخدمة، مع مصدر ومستوى دليل وقيود انطباق حسب الطراز والسنة والمحرك.
- بيانات SAE الأولية الحالية محدودة للتجربة وليست قاعدة شاملة؛ بيانات OEM تحتاج مصادر رسمية أو تراخيص صالحة ومراجعة مختصين.
- اختبارات وحدات لمنطق التحليل والكتالوج؛ يجب انتظار نجاح GitHub Actions قبل اعتبار البناء والاختبارات متحققين.

## Architecture

- Android app: Kotlin + Jetpack Compose.
- Diagnostic domain: vehicle identity, DTC, PID, scan session and report models.
- Knowledge layer: locale-aware DTC catalog, manufacturer references, provenance/evidence metadata and vehicle applicability filtering.
- Protocol layer: OBD-II request boundary, generic read-only scan coordinator, supported-PID traversal, readiness/DTC/freeze-frame parsers and ISO-TP offline reassembly.
- Transport layer: vendor-independent VCI interface, capability handshake, driver-provider registry and a provider-to-OBD bridge with a strict read-only allowlist.
- Compatibility strategy: separate transport support (Bluetooth/BLE/USB/Wi-Fi/vendor SDK) from vehicle protocol support (ISO 9141, KWP, CAN, CAN FD, DoIP, J1939) and ECU/module coverage.
- See docs/VCI_COMPATIBILITY_MATRIX.md and docs/DIAGNOSTIC_KNOWLEDGE_LOCALIZATION.md.

## Safety boundary

The current protocol scope is read-only. It does not clear DTCs, run actuator tests, perform security access, code/adapt modules, or flash ECUs. Catalog content is explanatory only and cannot trigger vehicle operations.

## Development and validation

Open the project in a current Android Studio release and sync Gradle. GitHub Actions is configured to run unit tests and assemble a debug APK. A successful workflow run and uploaded artifact are required before claiming build success.

The app now has a concrete Bluetooth Classic ELM327 transport and a usable generic OBD-II workflow, but it is not yet a validated workshop diagnostic instrument. No physical VCI or vehicle test has been performed; all live support must be confirmed with real hardware and controlled tests.

## First validation vehicle

Kia Optima 2019 is the first intended test target only. Exact trim, engine, market configuration and ECU topology must be identified before claiming coverage.

- تتبع حالة مراجعة الترجمة لكل لغة: REVIEWED أو DRAFT أو ENGLISH_FALLBACK أو MISSING. الترجمات الأولية الحالية غير مراجعة بشرياً، لذلك لا تعرض على أنها ترجمة معتمدة.

- ربط محرك التقارير بقاعدة الحزم الاختيارية: يعطي الأولوية لبيانات OEM المطابقة للشركة والطراز والسنة والمحرك، ثم يرجع إلى البيانات العامة؛ لا يعرض سجل شركة أخرى عند عدم تطابق المركبة.
- حماية تحميل الحزم بحد أقصى لحجم الملف وعدد السجلات، ورفض الروابط غير الآمنة أو سجلات SAE العامة المنسوبة خطأً إلى شركة.

## Iranian vehicle directory

- Offline searchable catalogue for Iran Khodro (IKCO), SAIPA and Pars Khodro, with Persian/Arabic and Latin aliases. Initial models include Samand, Soren, Dena, Peugeot Pars/405/206/207i, Runna, Arisun, ROA, Pride, Tiba, Saina, Quick, Shahin, Atlas, SAIPA 151, Tondar 90, Sandero and Pars Khodro H-series.
- Market-year OBD-II expectations are explicitly separate from verified vehicle/adapter support. The published international compliance table lists Iran from model year 2012; this is not proof for every trim or ECU.
- Known engine/ECU families are source-linked hints only. No blanket ABS/SRS/transmission/body-module support is claimed. See [Iranian vehicle coverage](docs/IRANIAN_VEHICLE_COVERAGE.md).

## Android application workflow

The Android app now includes a working Compose dashboard, vehicle identity entry/search (including Iranian-market models), paired Bluetooth Classic device selection, ELM327 SPP connection/initialization and protocol identification, generic read-only OBD-II scanning, DTC/live-data results, and a private report archive with preview/share/delete actions.

The first concrete transport is **Bluetooth Classic SPP for ELM327-compatible adapters**. Pair the adapter in Android settings before connecting in the app. BLE-only, Wi-Fi, USB, J2534 and proprietary adapters are not implemented by this transport. See [Android test guide](docs/ANDROID_TEST_GUIDE.md).

The app does not fabricate scan results. Without a connected adapter it cannot communicate with the vehicle. No physical adapter or vehicle has validated this transport yet; treat it as an implementation awaiting hardware verification. Generic OBD-II scans cover standardized powertrain/emissions data only, not enhanced ABS/SRS/transmission/body modules.

- Diagnostic knowledge packs can now be imported from a user-selected JSON file, validated with the existing schema/checksum rules, stored in app-private storage, restored on launch, listed and removed from the app. The app warns that SHA-256 is integrity checking only; publisher signatures are not yet implemented.

- The Android interface now uses a modern Material 3 visual system with a refined teal/ivory palette, rounded cards, clearer hierarchy, improved vehicle-entry grouping and a prominent scan action. Arabic RTL and language selection remain supported.


## Advanced diagnostic scope

See [Advanced diagnostics scope](docs/ADVANCED_DIAGNOSTICS_SCOPE.md) for the new read-only UDS/ISO-TP protocol primitives, VCI target inventory, module coverage matrix and OEM data provenance model. These additions do not claim live ABS/SRS/TCM or non-ELM adapter support until concrete drivers and vehicle validation exist.
