package com.ameer.diagnostics.catalog

import java.util.Locale

enum class KnowledgeKind { GENERIC_SAE, MANUFACTURER, SERVICE_BULLETIN }
enum class EvidenceLevel { VERIFIED, PUBLISHED_REFERENCE, COMMUNITY, UNKNOWN }

enum class TranslationQuality { REVIEWED, DRAFT, ENGLISH_FALLBACK, MISSING }

data class LocalizedText(
    val values: Map<String, String>,
    val englishFallback: String,
    val reviewedLanguages: Set<String> = emptySet()
) {
    private fun matchingKey(languageTag: String): String? {
        val locale = Locale.forLanguageTag(languageTag)
        return listOf(locale.toLanguageTag(), locale.language).distinct().firstNotNullOfOrNull { key ->
            values[key]?.takeIf(String::isNotBlank)?.let { key }
                ?: values[key.substringBefore('-')]?.takeIf(String::isNotBlank)?.let { key.substringBefore('-') }
        }
    }

    fun resolve(languageTag: String): String =
        matchingKey(languageTag)?.let { values[it] } ?: values["en"]?.takeIf(String::isNotBlank) ?: englishFallback

    fun quality(languageTag: String): TranslationQuality {
        val key = matchingKey(languageTag)
        if (key != null) return if (key in reviewedLanguages) TranslationQuality.REVIEWED else TranslationQuality.DRAFT
        return if (values["en"].orEmpty().isNotBlank() || englishFallback.isNotBlank())
            TranslationQuality.ENGLISH_FALLBACK else TranslationQuality.MISSING
    }
}

data class DiagnosticCodeEntry(
    val code: String, val system: String, val title: LocalizedText,
    val explanation: LocalizedText, val causes: List<LocalizedText>,
    val safetyNote: LocalizedText, val kind: KnowledgeKind = KnowledgeKind.GENERIC_SAE,
    val evidence: EvidenceLevel = EvidenceLevel.PUBLISHED_REFERENCE,
    val sourceName: String, val sourceUrl: String? = null,
    val manufacturer: String? = null, val models: Set<String> = emptySet(),
    val modelYears: IntRange? = null, val engineCodes: Set<String> = emptySet()
)

data class ManufacturerReference(
    val id: String, val name: LocalizedText, val sourceName: String,
    val sourceUrl: String?, val evidence: EvidenceLevel,
    val region: String? = null, val models: Set<String> = emptySet()
)

class LocalizedDiagnosticCatalog(
    entries: Collection<DiagnosticCodeEntry>,
    manufacturers: Collection<ManufacturerReference> = emptyList()
) {
    private val codes = entries.associateBy { it.code.uppercase(Locale.ROOT) }
    private val brands = manufacturers.associateBy { it.id.lowercase(Locale.ROOT) }

    fun findCode(code: String) = codes[code.trim().uppercase(Locale.ROOT)]
    fun allCodes() = codes.values.sortedBy { it.code }
    fun manufacturer(id: String) = brands[id.trim().lowercase(Locale.ROOT)]

    fun search(query: String, languageTag: String): List<DiagnosticCodeEntry> {
        val q = query.trim()
        if (q.isEmpty()) return emptyList()
        return codes.values.filter {
            it.code.contains(q, true) || it.title.resolve(languageTag).contains(q, true) ||
                it.explanation.resolve(languageTag).contains(q, true) ||
                it.title.englishFallback.contains(q, true) ||
                it.explanation.englishFallback.contains(q, true)
        }.sortedBy { it.code }
    }

    fun manufacturerCodes(id: String, model: String? = null, year: Int? = null,
                          engineCode: String? = null): List<DiagnosticCodeEntry> =
        codes.values.filter { e ->
            e.kind != KnowledgeKind.GENERIC_SAE && e.manufacturer.equals(id.trim(), true) &&
                (model == null || e.models.isEmpty() || e.models.any { it.equals(model, true) }) &&
                (year == null || e.modelYears == null || year in e.modelYears) &&
                (engineCode == null || e.engineCodes.isEmpty() || e.engineCodes.any { it.equals(engineCode, true) })
        }.sortedBy { it.code }
}

/** Small multilingual SAE seed. OEM coverage must be added from licensed/official sources. */
object StarterDiagnosticCatalog {
    private fun t(en: String, ar: String, ku: String, tr: String, fa: String,
                  fr: String, de: String, es: String, ru: String, zh: String, hi: String) =
        LocalizedText(mapOf("en" to en, "ar" to ar, "ku" to ku, "tr" to tr, "fa" to fa,
            "fr" to fr, "de" to de, "es" to es, "ru" to ru, "zh" to zh, "hi" to hi), en)

    private val entries = listOf(
        DiagnosticCodeEntry("P0101", "POWERTRAIN",
            t("Mass or Volume Air Flow Circuit Range/Performance","نطاق/أداء دائرة قياس تدفق الهواء","مەودا و کارایی بازنەی ڕەوتی هەوا","Hava Akışı Devresi Aralık/Performans","محدوده و عملکرد مدار جریان هوا","Plage/performance du circuit de débit d’air","Bereich/Leistung des Luftstromkreises","Rango/rendimiento del circuito de flujo de aire","Диапазон/характеристика цепи расхода воздуха","空气流量电路范围/性能","वायु प्रवाह सर्किट रेंज/प्रदर्शन"),
            t("Measured airflow is outside the expected range.","تدفق الهواء المقاس خارج النطاق المتوقع.","ڕەوتی هەوای پێوراو لە مەودای چاوەڕوانکراو دەرەوەیە.","Ölçülen hava akışı beklenen aralığın dışında.","جریان هوای اندازه‌گیری‌شده خارج از محدوده است.","Le débit d’air mesuré est hors plage.","Der gemessene Luftstrom liegt außerhalb des Bereichs.","El flujo de aire medido está fuera del rango.","Измеренный расход воздуха вне диапазона.","测得空气流量超出范围。","मापा गया वायु प्रवाह सीमा से बाहर है।"),
            listOf(t("Intake leak or restriction","تسرّب أو انسداد في مجرى السحب","لیک یان بەربەستی هەڵمژین","Emiş kaçağı veya tıkanıklık","نشتی یا گرفتگی ورودی هوا","Fuite ou obstruction d’admission","Undichtigkeit oder Verengung im Ansaugtrakt","Fuga u obstrucción de admisión","Утечка или засор впуска","进气泄漏或堵塞","इनटेक रिसाव या रुकावट")),
            t("Check intake and wiring before replacing parts.","افحص السحب والأسلاك قبل استبدال القطع.","پێش گۆڕینی پارچەکان هەڵمژین و وایەر بپشکنە.","Parça değiştirmeden önce emişi ve kabloları kontrol edin.","پیش از تعویض قطعه، ورودی و سیم‌کشی را بررسی کنید.","Contrôlez admission et câblage avant remplacement.","Ansaugung und Verkabelung vor Austausch prüfen.","Revise admisión y cableado antes de sustituir piezas.","Перед заменой проверьте впуск и проводку.","更换部件前检查进气和线路。","पुर्ज़े बदलने से पहले इनटेक और वायरिंग जाँचें。"),
            sourceName = "SAE J2012 generic definition"),
        DiagnosticCodeEntry("P0102", "POWERTRAIN",
            t("Mass or Volume Air Flow Circuit Low Input","إشارة منخفضة في دائرة تدفق الهواء","نیشانەی نزم لە بازنەی ڕەوتی هەوا","Hava Akışı Devresi Düşük Giriş","ورودی پایین مدار جریان هوا","Entrée basse du circuit de débit d’air","Niedriger Eingang im Luftstromkreis","Entrada baja del circuito de flujo de aire","Низкий сигнал цепи расхода воздуха","空气流量电路输入过低","वायु प्रवाह सर्किट इनपुट कम"),
            t("The airflow signal is below its calibrated threshold.","إشارة تدفق الهواء أقل من الحد المعاير.","نیشانەی ڕەوتی هەوا لە سنووری دیاریکراو کەمترە.","Hava akışı sinyali kalibre edilmiş eşiğin altında.","سیگنال جریان هوا پایین‌تر از آستانه تنظیم‌شده است.","Le signal est sous le seuil calibré.","Das Signal liegt unter dem kalibrierten Grenzwert.","La señal está por debajo del umbral calibrado.","Сигнал ниже калиброванного порога.","空气流量信号低于标定阈值。","वायु प्रवाह संकेत निर्धारित सीमा से कम है।"),
            listOf(t("Connector, wiring, sensor supply or sensor fault","موصل أو أسلاك أو تغذية الحساس أو عطل الحساس","پەیوەندی، وایەر یان خراپی هەستەوەر","Konnektör, kablo veya sensör arızası","سوکت، سیم‌کشی یا خرابی حسگر","Connecteur, câblage ou capteur défectueux","Stecker, Leitung oder Sensorfehler","Conector, cableado o sensor defectuoso","Разъём, проводка или датчик","连接器、线路或传感器故障","कनेक्टर, वायरिंग या सेंसर खराबी")),
            t("Verify the circuit with vehicle-specific service data.","تحقق من الدائرة ببيانات صيانة السيارة المحددة.","بازنەکە بە داتای تایبەتی ئۆتۆمبێل بپشکنە.","Devreyi araca özgü servis verileriyle doğrulayın.","مدار را با داده تعمیراتی مخصوص خودرو بررسی کنید.","Vérifiez avec les données propres au véhicule.","Mit fahrzeugspezifischen Servicedaten prüfen.","Verifique con datos específicos del vehículo.","Проверьте по данным для конкретного автомобиля.","使用车辆专用维修数据检查电路。","वाहन-विशिष्ट सर्विस डेटा से जाँचें।"),
            sourceName = "SAE J2012 generic definition"),
        DiagnosticCodeEntry("P0113", "POWERTRAIN",
            t("Intake Air Temperature Sensor Circuit High Input","إشارة مرتفعة في دائرة حساس حرارة هواء السحب","نیشانەی بەرز لە بازنەی پلەی گەرمی هەوای هەڵمژراو","Emme Hava Sıcaklık Sensörü Devresi Yüksek Giriş","ورودی بالای مدار حسگر دمای هوای ورودی","Entrée haute du capteur de température d’admission","Hoher Eingang des Ansauglufttemperatursensors","Entrada alta del sensor de temperatura de admisión","Высокий сигнал датчика температуры впуска","进气温度传感器电路输入过高","इनटेक तापमान सेंसर सर्किट इनपुट अधिक"),
            t("The intake temperature circuit reports voltage above its expected range.","دائرة حرارة هواء السحب تسجل جهداً أعلى من النطاق المتوقع.","بازنەی پلەی گەرمی هەوای هەڵمژراو ڤۆڵتاژی بەرز دەردەخات.","Emme havası devresi beklenenden yüksek voltaj bildiriyor.","مدار دمای ورودی ولتاژ بالاتر از محدوده گزارش می‌کند.","Le circuit indique une tension trop élevée.","Der Stromkreis meldet eine zu hohe Spannung.","El circuito indica voltaje demasiado alto.","Цепь показывает повышенное напряжение.","温度电路报告电压过高。","तापमान सर्किट अधिक वोल्टेज दिखाता है।"),
            listOf(t("Open circuit or disconnected sensor","دائرة مفتوحة أو حساس مفصول","بازنەی کراوە یان هەستەوەری جیاکراوە","Açık devre veya bağlantısı kesik sensör","مدار باز یا حسگر جداشده","Circuit ouvert ou capteur débranché","Unterbrechung oder abgezogener Sensor","Circuito abierto o sensor desconectado","Обрыв или отключённый датчик","断路或传感器断开","ओपन सर्किट या डिस्कनेक्ट सेंसर")),
            t("Compare live data with ambient temperature when cold.","قارن البيانات الحية بحرارة الجو والمحرك بارد.","کاتێک بزوێنەر ساردە داتای زیندوو بە پلەی ژینگە بەراورد بکە.","Motor soğukken canlı veriyi ortam sıcaklığıyla karşılaştırın.","در حالت سرد بودن موتور داده زنده را با دمای محیط مقایسه کنید.","À froid, comparez à la température ambiante.","Bei kaltem Motor mit Umgebungstemperatur vergleichen.","En frío, compare con la temperatura ambiente.","На холодном двигателе сравните с температурой среды.","冷车时与环境温度比较。","ठंडे इंजन पर परिवेश तापमान से तुलना करें।"),
            sourceName = "SAE J2012 generic definition"),
        DiagnosticCodeEntry("P0128", "POWERTRAIN",
            t("Coolant Temperature Below Thermostat Regulating Temperature","حرارة سائل التبريد أقل من درجة تنظيم الثرموستات","پلەی گەرمی ساردکەرەوە لە پلەی ترمۆستات کەمترە","Soğutma Sıvısı Sıcaklığı Termostat Eşiğinin Altında","دمای مایع خنک‌کننده کمتر از دمای تنظیم ترموستات","Température du liquide sous le seuil du thermostat","Kühlmitteltemperatur unter Thermostat-Sollwert","Temperatura del refrigerante inferior al umbral del termostato","Температура охлаждающей жидкости ниже порога термостата","冷却液温度低于节温器调节阈值","कूलेंट तापमान थर्मोस्टैट सीमा से कम"),
            t("The engine takes too long to reach regulated temperature.","المحرك يستغرق وقتاً أطول من المتوقع للوصول لحرارته المنظمة.","بزوێنەر کاتی زۆر دەخایەنێت بۆ گەیشتن بە پلەی ڕێکخراو.","Motorun çalışma sıcaklığına ulaşması uzun sürüyor.","موتور برای رسیدن به دمای کاری بیش از حد زمان می‌برد.","Le moteur met trop longtemps à atteindre sa température.","Der Motor erreicht die Betriebstemperatur zu langsam.","El motor tarda demasiado en alcanzar su temperatura.","Двигатель слишком долго прогревается.","发动机达到工作温度时间过长。","इंजन को कार्य तापमान तक पहुँचने में अधिक समय लगता है।"),
            listOf(t("Thermostat stuck open or coolant sensor issue","ثرموستات عالق مفتوحاً أو مشكلة بحساس حرارة التبريد","ترمۆستات گیرساوە یان کێشەی هەستەوەری ساردکەرەوە","Açık kalan termostat veya sıcaklık sensörü sorunu","ترموستات گیرکرده در حالت باز یا ایراد حسگر","Thermostat bloqué ouvert ou sonde défectueuse","Thermostat hängt offen oder Sensorfehler","Termostato abierto o sensor defectuoso","Термостат открыт или неисправен датчик","节温器卡开或传感器故障","थर्मोस्टैट खुला अटका या सेंसर खराब")),
            t("Confirm actual temperature and follow vehicle service data.","حرارة السائل الفعلية واتبع بيانات صيانة السيارة.","پلەی ڕاستەقینە بپشکنە و داتای خزمەتگوزاری جێبەجێ بکە.","Gerçek sıcaklığı doğrulayın ve servis verilerini izleyin.","دمای واقعی را بررسی و دستورالعمل خودرو را دنبال کنید.","Confirmez la température et suivez les données constructeur.","Temperatur prüfen und Herstellervorgaben beachten.","Confirme la temperatura y siga los datos del fabricante.","Проверьте температуру и следуйте документации.","确认实际温度并遵循维修资料。","वास्तविक तापमान जाँचें और निर्माता निर्देश अपनाएँ।"),
            sourceName = "SAE J2012 generic definition"),
        DiagnosticCodeEntry("P0300", "POWERTRAIN",
            t("Random/Multiple Cylinder Misfire Detected","تم اكتشاف اختلال احتراق عشوائي أو متعدد الأسطوانات","ناڕێکی سووتان لە چەند ئەستوانە دۆزرایەوە","Rastgele/Çoklu Silindir Teklemesi Algılandı","بدسوزی تصادفی یا چندسیلندری تشخیص داده شد","Ratés aléatoires ou multiples détectés","Zufällige/mehrfache Zündaussetzer erkannt","Fallos aleatorios o múltiples detectados","Обнаружены случайные/множественные пропуски","检测到随机/多缸失火","रैंडम/कई सिलेंडर मिसफायर मिला"),
            t("Engine control detected crankshaft variations consistent with misfire.","نظام المحرك رصد تغيرات تتوافق مع اختلال الاحتراق.","سیستەمی بزوێنەر گۆڕانکاری گونجاو بە نەسووتان دۆزییەوە.","Motor kontrolü teklemeyle uyumlu krank değişimleri algıladı.","کنترل موتور تغییرات سازگار با بدسوزی را تشخیص داد.","Le calculateur détecte des variations compatibles avec des ratés.","Das Steuergerät erkennt drehzahlbedingte Fehlzündungen.","La unidad detecta variaciones compatibles con fallos.","Блок выявил колебания, характерные для пропусков.","控制系统检测到与失火相符的转速变化。","कंट्रोल सिस्टम ने मिसफायर से जुड़े बदलाव पाए।"),
            listOf(t("Ignition, fuel, air leak or mechanical condition","الإشعال أو الوقود أو تسرب الهواء أو الحالة الميكانيكية","سووتاندن، سووتەمەنی، لیکی هەوا یان کێشەی میکانیکی","Ateşleme, yakıt, hava kaçağı veya mekanik sorun","جرقه، سوخت، نشتی هوا یا ایراد مکانیکی","Allumage, carburant, fuite d’air ou mécanique","Zündung, Kraftstoff, Falschluft oder Mechanik","Encendido, combustible, fuga de aire o mecánica","Зажигание, топливо, подсос воздуха или механика","点火、燃油、进气泄漏或机械问题","इग्निशन, ईंधन, एयर लीक या यांत्रिक समस्या")),
            t("If the warning lamp flashes or engine shakes severely, stop safely; catalyst damage may occur.","إذا يومض ضوء الأعطال أو يهتز المحرك بشدة، توقف بأمان لتجنب تلف المحول الحفاز.","ئەگەر چرای ئاگادارکردنەوە بدرەوشێتەوە یان بزوێنەر بتوندی بلەرزێت، بە سەلامەتی بوەستە.","Uyarı lambası yanıp sönüyor veya motor şiddetle sarsılıyorsa güvenle durun.","اگر چراغ هشدار چشمک می‌زند یا موتور شدید می‌لرزد، در محل امن توقف کنید.","Si le voyant clignote, arrêtez-vous en sécurité.","Bei blinkender Warnleuchte sicher anhalten.","Si parpadea la luz, deténgase con seguridad.","При мигающей лампе безопасно остановитесь.","警告灯闪烁时请安全停车。","लाइट चमके तो सुरक्षित रुकें।"),
            sourceName = "SAE J2012 generic definition"),
        DiagnosticCodeEntry("P0420", "POWERTRAIN",
            t("Catalyst System Efficiency Below Threshold Bank 1","كفاءة المحول الحفاز أقل من الحد في المصرف 1","کارایی کاتالیزەر لە بانکی ١ لە سنوور کەمترە","Katalizör Verimliliği Eşik Altında Bank 1","بازده کاتالیزور بانک ۱ کمتر از آستانه","Efficacité catalytique sous le seuil, banc 1","Katalysatorwirkungsgrad unter Grenzwert, Bank 1","Eficiencia del catalizador bajo el umbral, banco 1","Эффективность катализатора ниже порога, банк 1","气缸列1催化器效率低于阈值","बैंक 1 उत्प्रेरक दक्षता सीमा से कम"),
            t("Downstream oxygen sensor behavior indicates catalyst efficiency below threshold.","قراءات حساس الأوكسجين بعد المحول تشير إلى كفاءة أقل من الحد.","نیشانەی هەستەوەری ئۆکسجین دوای کاتالیزەر ئاماژە بە کارایی کەم دەکات.","Katalizör sonrası oksijen sensörü verimi düşük gösteriyor.","رفتار حسگر اکسیژن پایین‌دست بازده کم کاتالیزور را نشان می‌دهد.","La sonde aval indique une efficacité faible.","Die Nachkat-Sonde weist auf geringe Effizienz hin.","El sensor posterior indica baja eficiencia.","Задний датчик указывает на низкую эффективность.","后氧传感器显示催化效率偏低。","डाउनस्ट्रीम सेंसर कम दक्षता दिखाता है।"),
            listOf(t("Exhaust leak, oxygen sensor or degraded catalyst","تسرب عادم أو حساس أوكسجين أو تدهور المحول","لیکچوونی دەرچوون، هەستەوەری ئۆکسجین یان کاتالیزەری خراپ","Egzoz kaçağı, oksijen sensörü veya katalizör aşınması","نشتی اگزوز، حسگر اکسیژن یا فرسودگی کاتالیزور","Fuite, sonde lambda ou catalyseur dégradé","Abgasleck, Lambdasonde oder Katalysatorverschleiß","Fuga, sensor de oxígeno o catalizador degradado","Утечка, датчик кислорода или износ катализатора","排气泄漏、氧传感器或催化器老化","एग्जॉस्ट लीक, ऑक्सीजन सेंसर या उत्प्रेरक घिसाव")),
            t("Check leaks, misfires and sensor operation before replacing the catalyst.","افحص تسرب العادم واختلال الاحتراق والحساسات قبل استبدال المحول.","پێش گۆڕینی کاتالیزەر لیک و نەسووتان و هەستەوەرەکان بپشکنە.","Katalizörü değiştirmeden önce kaçakları, teklemeyi ve sensörleri kontrol edin.","پیش از تعویض کاتالیزور نشتی، بدسوزی و حسگرها را بررسی کنید.","Contrôlez fuites, ratés et sondes avant remplacement.","Vor Austausch Lecks, Fehlzündungen und Sensoren prüfen.","Revise fugas, fallos y sensores antes de cambiarlo.","Перед заменой проверьте утечки, пропуски и датчики.","更换前检查泄漏、失火和传感器。","बदलने से पहले लीक, मिसफायर और सेंसर जाँचें।"),
            sourceName = "SAE J2012 generic definition")
    )
    val catalog = LocalizedDiagnosticCatalog(entries)
}
