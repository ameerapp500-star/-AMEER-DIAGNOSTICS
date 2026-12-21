package com.ameer.diagnostics.i18n

data class AppLanguage(val tag: String, val nativeName: String, val isRtl: Boolean = false)

data class AppStrings(
    val appSubtitle: String,
    val connectionTitle: String,
    val disconnected: String,
    val connectionHelp: String,
    val toolsTitle: String,
    val fullScan: String,
    val fullScanDescription: String,
    val engineFaults: String,
    val engineFaultsDescription: String,
    val liveData: String,
    val liveDataDescription: String,
    val vehicleInfo: String,
    val vehicleInfoDescription: String,
    val scanHistory: String,
    val scanHistoryDescription: String,
    val reports: String,
    val reportsDescription: String,
    val absSrs: String,
    val absSrsDescription: String,
    val serviceFunctions: String,
    val serviceFunctionsDescription: String,
    val safetyNotice: String,
    val language: String,
    val languageHelp: String
)

object LanguageCatalog {
    val languages = listOf(
        AppLanguage("ar", "العربية", true),
        AppLanguage("en", "English"),
        AppLanguage("ku", "کوردی", true),
        AppLanguage("tr", "Türkçe"),
        AppLanguage("fa", "فارسی", true),
        AppLanguage("fr", "Français"),
        AppLanguage("de", "Deutsch"),
        AppLanguage("es", "Español"),
        AppLanguage("ru", "Русский"),
        AppLanguage("zh", "中文"),
        AppLanguage("hi", "हिन्दी")
    )

    fun normalize(tag: String?): String {
        val candidate = tag?.substringBefore('-')?.lowercase().orEmpty()
        return languages.firstOrNull { it.tag == candidate }?.tag ?: "en"
    }

    fun language(tag: String?): AppLanguage =
        languages.first { it.tag == normalize(tag) }

    fun strings(tag: String?): AppStrings = when (normalize(tag)) {
        "ar" -> AppStrings(
            "منصة تشخيص أعطال السيارات", "حالة جهاز الفحص", "غير متصل",
            "اربط واجهة VCI مدعومة بعد إضافة تعريفها. الاتصال الحقيقي غير مفعّل حالياً.",
            "أدوات التشخيص", "الفحص الشامل", "فحص الأنظمة المدعومة",
            "أعطال المحرك", "قراءة رموز OBD-II", "البيانات المباشرة", "RPM والحرارة والحساسات",
            "معلومات السيارة", "VIN والبروتوكول", "سجل الفحوصات", "حفظ نتائج الفحص",
            "التقارير", "ملخص فني قابل للمشاركة", "ABS و SRS", "تظهر عند توفر دعم موثوق",
            "وظائف الصيانة", "تخضع للتحقق والترخيص",
            "وضع آمن: هذه النسخة لا تمسح الأعطال ولا تنفذ اختبارات تشغيل أو برمجة لوحدات السيارة.",
            "لغة التطبيق", "اختر لغة واجهة التطبيق"
        )
        "ku" -> AppStrings(
            "پلاتفۆرمی پشکنینی ئۆتۆمبێل", "دۆخی ئامێری پشکنین", "پەیوەست نییە",
            "دوای زیادکردنی درایڤەری گونجاو، VCI پەیوەست بکە. پەیوەندی ڕاستەوخۆ هێشتا چالاک نییە.",
            "ئامرازەکانی پشکنین", "پشکنینی گشتی", "پشکنینی سیستەمە پشتگیریکراوەکان",
            "هەڵەکانی مۆتۆر", "خوێندنەوەی کۆدەکانی OBD-II", "داتای ڕاستەوخۆ", "RPM و پلەی گەرمی و هەستەوەرەکان",
            "زانیاری ئۆتۆمبێل", "VIN و پرۆتۆکۆڵ", "مێژووی پشکنین", "پاشەکەوتکردنی ئەنجامەکان",
            "ڕاپۆرتەکان", "پوختەی تەکنیکی بۆ هاوبەشکردن", "ABS و SRS", "کاتێک پشتگیریی باوەڕپێکراو هەبێت",
            "فەرمانەکانی چاککردنەوە", "پێویستیان بە پشتڕاستکردنەوە و مۆڵەت هەیە",
            "دۆخی پارێزراو: ئەم وەشانە هەڵەکان ناسڕێتەوە و تاقیکردنەوە یان بەرنامەسازی بۆ ECU ناکات.",
            "زمانی ئەپ", "زمانی ڕووکار هەڵبژێرە"
        )
        "tr" -> AppStrings(
            "Araç arıza teşhis platformu", "Teşhis cihazı durumu", "Bağlı değil",
            "Sürücüsü eklendikten sonra desteklenen VCI'yi bağlayın. Gerçek bağlantı henüz etkin değil.",
            "Teşhis araçları", "Tam tarama", "Desteklenen sistemleri tara",
            "Motor arızaları", "OBD-II kodlarını oku", "Canlı veriler", "RPM, sıcaklık ve sensörler",
            "Araç bilgileri", "VIN ve protokol", "Tarama geçmişi", "Tarama sonuçlarını kaydet",
            "Raporlar", "Paylaşılabilir teknik özet", "ABS ve SRS", "Güvenilir destek olduğunda kullanılabilir",
            "Servis işlevleri", "Doğrulama ve lisans gerektirir",
            "Güvenli mod: Bu sürüm arıza kodlarını silmez, aktüatör testi veya ECU programlama yapmaz.",
            "Uygulama dili", "Arayüz dilini seçin"
        )
        "fa" -> AppStrings(
            "سامانه عیب‌یابی خودرو", "وضعیت دستگاه عیب‌یاب", "متصل نیست",
            "پس از افزودن درایور سازگار، VCI پشتیبانی‌شده را متصل کنید. اتصال واقعی هنوز فعال نیست.",
            "ابزارهای عیب‌یابی", "اسکن کامل", "بررسی سامانه‌های پشتیبانی‌شده",
            "خطاهای موتور", "خواندن کدهای OBD-II", "داده‌های زنده", "دور موتور، دما و حسگرها",
            "اطلاعات خودرو", "VIN و پروتکل", "تاریخچه اسکن", "ذخیره نتایج اسکن",
            "گزارش‌ها", "خلاصه فنی قابل اشتراک", "ABS و SRS", "در صورت وجود پشتیبانی معتبر",
            "عملکردهای سرویس", "نیازمند اعتبارسنجی و مجوز",
            "حالت ایمن: این نسخه کدها را پاک نمی‌کند و آزمون عملگر یا برنامه‌ریزی ECU انجام نمی‌دهد.",
            "زبان برنامه", "زبان رابط را انتخاب کنید"
        )
        "fr" -> AppStrings(
            "Plateforme de diagnostic automobile", "État de l’interface", "Non connecté",
            "Connectez un VCI compatible après l’ajout de son pilote. La connexion réelle n’est pas encore activée.",
            "Outils de diagnostic", "Analyse complète", "Analyser les systèmes pris en charge",
            "Défauts moteur", "Lire les codes OBD-II", "Données en direct", "Régime, température et capteurs",
            "Informations véhicule", "VIN et protocole", "Historique", "Enregistrer les résultats",
            "Rapports", "Résumé technique partageable", "ABS et SRS", "Disponible avec une prise en charge vérifiée",
            "Fonctions de service", "Validation et licence requises",
            "Mode sécurisé : cette version n’efface pas les défauts et ne programme pas les calculateurs.",
            "Langue de l’application", "Choisissez la langue de l’interface"
        )
        "de" -> AppStrings(
            "Fahrzeugdiagnoseplattform", "Status des Diagnosegeräts", "Nicht verbunden",
            "Verbinden Sie einen unterstützten VCI-Adapter, sobald dessen Treiber verfügbar ist. Die Verbindung ist noch nicht aktiv.",
            "Diagnosewerkzeuge", "Vollständiger Scan", "Unterstützte Systeme prüfen",
            "Motorfehler", "OBD-II-Fehlercodes lesen", "Live-Daten", "Drehzahl, Temperatur und Sensoren",
            "Fahrzeuginformationen", "FIN und Protokoll", "Scan-Verlauf", "Scan-Ergebnisse speichern",
            "Berichte", "Teilbare technische Zusammenfassung", "ABS und SRS", "Bei verifizierter Unterstützung verfügbar",
            "Servicefunktionen", "Validierung und Lizenz erforderlich",
            "Sicherer Modus: Diese Version löscht keine Fehler und programmiert keine Steuergeräte.",
            "App-Sprache", "Sprache der Benutzeroberfläche auswählen"
        )
        "es" -> AppStrings(
            "Plataforma de diagnóstico de vehículos", "Estado del dispositivo", "No conectado",
            "Conecte un VCI compatible cuando se añada su controlador. La conexión real aún no está activa.",
            "Herramientas de diagnóstico", "Escaneo completo", "Analizar sistemas compatibles",
            "Fallos del motor", "Leer códigos OBD-II", "Datos en vivo", "RPM, temperatura y sensores",
            "Información del vehículo", "VIN y protocolo", "Historial", "Guardar resultados del escaneo",
            "Informes", "Resumen técnico para compartir", "ABS y SRS", "Disponible con soporte verificado",
            "Funciones de servicio", "Requiere validación y licencia",
            "Modo seguro: esta versión no borra códigos ni programa unidades de control.",
            "Idioma de la aplicación", "Seleccione el idioma de la interfaz"
        )
        "ru" -> AppStrings(
            "Платформа диагностики автомобилей", "Состояние адаптера", "Не подключено",
            "Подключите совместимый VCI после добавления драйвера. Реальное соединение пока не включено.",
            "Инструменты диагностики", "Полное сканирование", "Проверка поддерживаемых систем",
            "Ошибки двигателя", "Чтение кодов OBD-II", "Текущие данные", "Обороты, температура и датчики",
            "Данные автомобиля", "VIN и протокол", "История сканирования", "Сохранение результатов",
            "Отчёты", "Техническая сводка для отправки", "ABS и SRS", "При наличии проверенной поддержки",
            "Сервисные функции", "Требуются проверка и лицензия",
            "Безопасный режим: версия не удаляет ошибки и не программирует блоки управления.",
            "Язык приложения", "Выберите язык интерфейса"
        )
        "hi" -> AppStrings(
            "वाहन निदान प्लेटफ़ॉर्म", "डायग्नोस्टिक डिवाइस की स्थिति", "कनेक्ट नहीं है",
            "ड्राइवर जोड़ने के बाद समर्थित VCI कनेक्ट करें। वास्तविक वाहन कनेक्शन अभी सक्रिय नहीं है।",
            "डायग्नोस्टिक उपकरण", "पूर्ण स्कैन", "समर्थित सिस्टम स्कैन करें",
            "इंजन की खराबियाँ", "OBD-II कोड पढ़ें", "लाइव डेटा", "RPM, तापमान और सेंसर",
            "वाहन की जानकारी", "VIN और प्रोटोकॉल", "स्कैन इतिहास", "स्कैन परिणाम सहेजें",
            "रिपोर्ट", "साझा करने योग्य तकनीकी सारांश", "ABS और SRS", "सत्यापित समर्थन उपलब्ध होने पर",
            "सर्विस फ़ंक्शन", "सत्यापन और लाइसेंस आवश्यक",
            "सुरक्षित मोड: यह संस्करण कोड साफ़ नहीं करता, एक्ट्यूएटर परीक्षण या ECU प्रोग्रामिंग नहीं करता।",
            "ऐप की भाषा", "इंटरफ़ेस की भाषा चुनें"
        )
        "zh" -> AppStrings(
            "汽车故障诊断平台", "诊断设备状态", "未连接",
            "添加兼容驱动后连接受支持的 VCI。目前尚未启用真实车辆连接。",
            "诊断工具", "全面扫描", "扫描支持的系统",
            "发动机故障", "读取 OBD-II 故障码", "实时数据", "转速、温度和传感器",
            "车辆信息", "VIN 和协议", "扫描历史", "保存扫描结果",
            "报告", "可分享的技术摘要", "ABS 和 SRS", "验证支持后提供",
            "维修功能", "需要验证和许可",
            "安全模式：此版本不会清除故障码，也不会执行执行器测试或 ECU 编程。",
            "应用语言", "选择界面语言"
        )
        else -> AppStrings(
            "Vehicle diagnostics platform", "Adapter status", "Not connected",
            "Connect a supported VCI after its driver is added. Live vehicle connection is not enabled yet.",
            "Diagnostic tools", "Full scan", "Scan supported systems",
            "Engine faults", "Read OBD-II trouble codes", "Live data", "RPM, temperature and sensors",
            "Vehicle information", "VIN and protocol", "Scan history", "Save scan results",
            "Reports", "Shareable technical summary", "ABS and SRS", "Available when verified support exists",
            "Service functions", "Requires validation and licensing",
            "Safe mode: this version does not clear codes, run actuator tests or program vehicle ECUs.",
            "App language", "Choose the interface language"
        )
    }
}
