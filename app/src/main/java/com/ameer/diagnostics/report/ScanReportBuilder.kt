package com.ameer.diagnostics.report

import com.ameer.diagnostics.catalog.DiagnosticKnowledgeResolver
import com.ameer.diagnostics.i18n.LanguageCatalog
import com.ameer.diagnostics.obd.ScanSession
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ScanReportBuilder {
    /** Backward-compatible Arabic report entry point. */
    fun toArabicText(session: ScanSession, knowledgeStore: com.ameer.diagnostics.catalog.DiagnosticKnowledgeStore? = null): String = toText(session, "ar", knowledgeStore)

    /** Creates a report in the selected app language; unknown tags safely fall back to English. */
    fun toText(session: ScanSession, languageTag: String, knowledgeStore: com.ameer.diagnostics.catalog.DiagnosticKnowledgeStore? = null): String {
        val tag = LanguageCatalog.normalize(languageTag)
        val date = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
            .format(Date(session.startedAtEpochMs))
        val t = reportWords(tag)
        val vehicle = listOfNotNull(
            session.vehicle.make,
            session.vehicle.model,
            session.vehicle.modelYear?.toString()
        ).joinToString(" ").ifBlank { t.unknown }
        return buildString {
            appendLine("AMEER DIAGNOSTICS")
            appendLine(t.title)
            appendLine("${t.scanId}: ${session.id}")
            appendLine("${t.date}: $date")
            appendLine("VIN: ${session.vehicle.vin ?: t.unavailable}")
            appendLine("${t.vehicle}: $vehicle")
            appendLine("${t.adapter}: ${session.adapterName ?: t.unknown}")
            appendLine("${t.protocol}: ${session.protocolName ?: t.unknown}")
            appendLine("Supported standard PIDs: ${session.supportedPids.size}")
            session.readiness?.let { readiness ->
                appendLine("MIL: ${if (readiness.malfunctionIndicatorOn) "ON" else "OFF"}")
                appendLine("Stored DTC count reported by monitor: ${readiness.storedDtcCount}")
            }
            appendLine()
            appendLine(t.faultCodes)
            if (session.dtcs.isEmpty()) appendLine(t.noFaults)
            session.dtcs.forEach { dtc ->
                val knowledge = DiagnosticKnowledgeResolver.resolve(dtc.code, tag, knowledgeStore, session.vehicle.make, session.vehicle.model, session.vehicle.modelYear, session.vehicle.engine)
                appendLine("${dtc.code} — ${translateStatus(dtc.status, tag)} — ${knowledge.title}")
                if (knowledge.translationQuality != com.ameer.diagnostics.catalog.TranslationQuality.REVIEWED) {
                    appendLine("  Translation quality: ${knowledge.translationQuality.name}")
                }
                if (knowledge.resolution != com.ameer.diagnostics.catalog.KnowledgeResolution.CODE_ONLY) {
                    appendLine("  ${knowledge.explanation}")
                } else {
                    appendLine("  ${t.notes}: ${knowledge.explanation}")
                }
            }
            appendLine()
            appendLine(t.liveData)
            session.liveValues.forEach {
                appendLine("${translatePid(it.pid, it.labelAr, tag)}: ${it.value} ${it.unit}")
            }
            if (session.warnings.isNotEmpty()) {
                appendLine()
                appendLine(t.notes)
                session.warnings.forEach { appendLine("- $it") }
            }
            appendLine()
            appendLine(t.disclaimer)
        }
    }

    private data class ReportWords(
        val title: String, val scanId: String, val date: String, val vehicle: String,
        val adapter: String, val protocol: String, val faultCodes: String,
        val noFaults: String, val liveData: String, val notes: String,
        val disclaimer: String, val unknown: String, val unavailable: String
    )

    private fun reportWords(tag: String) = when (tag) {
        "ar" -> ReportWords("تقرير تشخيص السيارة", "رقم الفحص", "التاريخ", "المركبة", "جهاز الاتصال", "البروتوكول",
            "أكواد الأعطال:", "لم تُسجل أكواد ضمن البيانات المستلمة.", "البيانات المباشرة:", "ملاحظات:",
            "تنبيه: التقرير مساعد فني، ولا يثبت وحده تلف أي قطعة. يجب التحقق من القياسات وإجراءات الشركة المصنعة.",
            "غير محدد", "غير متوفر")
        "ku" -> ReportWords("ڕاپۆرتی پشکنینی ئۆتۆمبێل", "ژمارەی پشکنین", "بەروار", "ئۆتۆمبێل", "ئامێری پەیوەندی", "پرۆتۆکۆڵ",
            "کۆدەکانی هەڵە:", "هیچ کۆدێک لە داتای وەرگیراودا تۆمار نەکراوە.", "داتای ڕاستەوخۆ:", "تێبینییەکان:",
            "ئاگاداری: ئەم ڕاپۆرتە یارمەتی تەکنیکییە؛ پێویستە پێوانەکان و ڕێنمایی بەرهەمهێنەر پشتڕاست بکرێنەوە.",
            "دیاری نەکراوە", "بەردەست نییە")
        "tr" -> ReportWords("Araç teşhis raporu", "Tarama kimliği", "Tarih", "Araç", "Adaptör", "Protokol",
            "Arıza kodları:", "Alınan verilerde arıza kodu bulunamadı.", "Canlı veriler:", "Notlar:",
            "Uyarı: Bu rapor teknik destek amaçlıdır; tek başına parça arızasını kanıtlamaz. Ölçümleri ve üretici prosedürlerini doğrulayın.",
            "Belirtilmedi", "Mevcut değil")
        "fa" -> ReportWords("گزارش عیب‌یابی خودرو", "شناسه اسکن", "تاریخ", "خودرو", "آداپتور", "پروتکل",
            "کدهای خطا:", "در داده‌های دریافت‌شده خطایی ثبت نشد.", "داده‌های زنده:", "یادداشت‌ها:",
            "هشدار: این گزارش صرفاً راهنمای فنی است و به‌تنهایی خرابی قطعه را ثابت نمی‌کند. اندازه‌گیری‌ها و دستورالعمل سازنده را بررسی کنید.",
            "نامشخص", "در دسترس نیست")
        "fr" -> ReportWords("Rapport de diagnostic du véhicule", "Identifiant du scan", "Date", "Véhicule", "Adaptateur", "Protocole",
            "Codes défaut:", "Aucun code défaut dans les données reçues.", "Données en direct:", "Remarques:",
            "Attention : ce rapport est une aide technique et ne prouve pas à lui seul une panne. Vérifiez les mesures et les procédures du constructeur.",
            "Inconnu", "Indisponible")
        "de" -> ReportWords("Fahrzeugdiagnosebericht", "Scan-ID", "Datum", "Fahrzeug", "Adapter", "Protokoll",
            "Fehlercodes:", "Keine Fehlercodes in den empfangenen Daten.", "Live-Daten:", "Hinweise:",
            "Hinweis: Dieser Bericht dient der technischen Unterstützung und beweist allein keinen Teiledefekt. Messwerte und Herstellervorgaben prüfen.",
            "Unbekannt", "Nicht verfügbar")
        "es" -> ReportWords("Informe de diagnóstico del vehículo", "ID de escaneo", "Fecha", "Vehículo", "Adaptador", "Protocolo",
            "Códigos de avería:", "No se encontraron códigos en los datos recibidos.", "Datos en vivo:", "Notas:",
            "Aviso: este informe es una ayuda técnica y no demuestra por sí solo una pieza defectuosa. Verifique las mediciones y los procedimientos del fabricante.",
            "Desconocido", "No disponible")
        "ru" -> ReportWords("Отчёт диагностики автомобиля", "ID сканирования", "Дата", "Автомобиль", "Адаптер", "Протокол",
            "Коды неисправностей:", "В полученных данных коды неисправностей не найдены.", "Текущие данные:", "Примечания:",
            "Внимание: отчёт является технической справкой и сам по себе не доказывает неисправность детали. Проверьте измерения и процедуры производителя.",
            "Не указано", "Недоступно")
        "hi" -> ReportWords("वाहन निदान रिपोर्ट", "स्कैन आईडी", "तारीख", "वाहन", "अडैप्टर", "प्रोटोकॉल",
            "फॉल्ट कोड:", "प्राप्त डेटा में कोई फॉल्ट कोड दर्ज नहीं हुआ।", "लाइव डेटा:", "टिप्पणियाँ:",
            "सूचना: यह रिपोर्ट तकनीकी सहायता के लिए है और अकेले किसी पुर्ज़े की खराबी सिद्ध नहीं करती। माप और निर्माता की प्रक्रियाओं की पुष्टि करें।",
            "अज्ञात", "उपलब्ध नहीं")
        "zh" -> ReportWords("车辆诊断报告", "扫描编号", "日期", "车辆", "适配器", "协议",
            "故障代码：", "接收的数据中未发现故障代码。", "实时数据：", "备注：",
            "提示：本报告仅供技术参考，不能单独证明部件损坏。请核实测量结果和制造商维修流程。",
            "未知", "不可用")
        else -> ReportWords("Vehicle Diagnostic Report", "Scan ID", "Date", "Vehicle", "Adapter", "Protocol",
            "Trouble codes:", "No trouble codes were recorded in the received data.", "Live data:", "Notes:",
            "Disclaimer: This report is a technical aid and does not by itself prove a component failure. Verify measurements and manufacturer procedures.",
            "Unknown", "Unavailable")
    }

    private fun translateStatus(status: String, tag: String): String {
        val key = status.lowercase(Locale.ROOT)
        return when (tag) {
            "ar" -> when (key) { "stored" -> "مسجل"; "pending" -> "معلق"; "permanent" -> "دائم"; else -> status }
            "tr" -> when (key) { "stored" -> "Kayıtlı"; "pending" -> "Beklemede"; "permanent" -> "Kalıcı"; else -> status }
            "fr" -> when (key) { "stored" -> "Mémorisé"; "pending" -> "En attente"; "permanent" -> "Permanent"; else -> status }
            "de" -> when (key) { "stored" -> "Gespeichert"; "pending" -> "Ausstehend"; "permanent" -> "Permanent"; else -> status }
            "es" -> when (key) { "stored" -> "Registrado"; "pending" -> "Pendiente"; "permanent" -> "Permanente"; else -> status }
            "ru" -> when (key) { "stored" -> "Сохранён"; "pending" -> "Ожидает"; "permanent" -> "Постоянный"; else -> status }
            "zh" -> when (key) { "stored" -> "已存储"; "pending" -> "待处理"; "permanent" -> "永久"; else -> status }
            "hi" -> when (key) { "stored" -> "सहेजा गया"; "pending" -> "लंबित"; "permanent" -> "स्थायी"; else -> status }
            "fa" -> when (key) { "stored" -> "ثبت‌شده"; "pending" -> "در انتظار"; "permanent" -> "دائمی"; else -> status }
            "ku" -> when (key) { "stored" -> "تۆمارکراو"; "pending" -> "چاوەڕوان"; "permanent" -> "هەمیشەیی"; else -> status }
            else -> when (key) { "stored" -> "Stored"; "pending" -> "Pending"; "permanent" -> "Permanent"; else -> status }
        }
    }

    private fun translatePid(pid: String, fallback: String, tag: String): String {
        val index = when (pid.uppercase(Locale.ROOT)) {
            "0105" -> 0
            "010B" -> 1
            "010C" -> 2
            "010D" -> 3
            "010E" -> 4
            "010F" -> 5
            "0110" -> 6
            "0111" -> 7
            "0142" -> 8
            else -> -1
        }
        if (index < 0) return fallback
        val labels = when (tag) {
            "ar" -> listOf("حرارة سائل التبريد", "ضغط مجمع السحب", "سرعة دوران المحرك", "سرعة المركبة", "تقديم توقيت الإشعال", "حرارة هواء السحب", "معدل تدفق الهواء", "موضع الخانق", "جهد وحدة التحكم")
            "tr" -> listOf("Soğutma sıvısı sıcaklığı", "Emme manifoldu basıncı", "Motor devri", "Araç hızı", "Ateşleme avansı", "Emme havası sıcaklığı", "Hava akış hızı", "Gaz kelebeği konumu", "Kontrol modülü voltajı")
            "fr" -> listOf("Température du liquide de refroidissement", "Pression du collecteur", "Régime moteur", "Vitesse du véhicule", "Avance à l’allumage", "Température d’admission", "Débit d’air", "Position du papillon", "Tension du calculateur")
            "de" -> listOf("Kühlmitteltemperatur", "Saugrohrdruck", "Motordrehzahl", "Fahrzeuggeschwindigkeit", "Zündvorverstellung", "Ansauglufttemperatur", "Luftmassenstrom", "Drosselklappenstellung", "Steuergerätespannung")
            "es" -> listOf("Temperatura del refrigerante", "Presión del colector", "Régimen del motor", "Velocidad del vehículo", "Avance de encendido", "Temperatura de admisión", "Caudal de aire", "Posición del acelerador", "Voltaje del módulo")
            "ru" -> listOf("Температура охлаждающей жидкости", "Давление во впускном коллекторе", "Обороты двигателя", "Скорость автомобиля", "Угол опережения зажигания", "Температура впускного воздуха", "Расход воздуха", "Положение дросселя", "Напряжение блока управления")
            "zh" -> listOf("冷却液温度", "进气歧管压力", "发动机转速", "车速", "点火提前角", "进气温度", "空气流量", "节气门位置", "控制模块电压")
            "hi" -> listOf("कूलेंट तापमान", "इनटेक मैनिफोल्ड दबाव", "इंजन RPM", "वाहन की गति", "इग्निशन टाइमिंग", "इनटेक हवा का तापमान", "वायु प्रवाह दर", "थ्रॉटल स्थिति", "कंट्रोल मॉड्यूल वोल्टेज")
            "fa" -> listOf("دمای مایع خنک‌کننده", "فشار منیفولد ورودی", "دور موتور", "سرعت خودرو", "آوانس جرقه", "دمای هوای ورودی", "دبی هوا", "موقعیت دریچه گاز", "ولتاژ واحد کنترل")
            "ku" -> listOf("پلەی گەرمیی ساردکەرەوە", "فشاری مانیفۆڵدی هەڵمژین", "خێرایی سووڕی مۆتۆر", "خێرایی ئۆتۆمبێل", "پێشخستنی ئاگر", "پلەی گەرمیی هەوای هەڵمژین", "ڕێژەی ڕەوتی هەوا", "شوێنی بۆتڵ", "ڤۆڵتاژی یەکەی کۆنترۆڵ")
            else -> listOf("Coolant temperature", "Intake manifold pressure", "Engine RPM", "Vehicle speed", "Ignition timing advance", "Intake air temperature", "Air flow rate", "Throttle position", "Control module voltage")
        }
        return labels[index]
    }
}
