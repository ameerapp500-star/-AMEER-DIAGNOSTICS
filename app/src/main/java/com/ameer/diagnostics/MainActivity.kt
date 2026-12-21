package com.ameer.diagnostics

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.ameer.diagnostics.i18n.LanguageCatalog
import com.ameer.diagnostics.obd.*
import com.ameer.diagnostics.report.ScanReportBuilder
import com.ameer.diagnostics.report.ScanReportStore
import com.ameer.diagnostics.vehicle.IranianVehicleCatalog
import com.ameer.diagnostics.vehicle.IranianVehicleModel
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val lang = getSharedPreferences("ameer_settings", Context.MODE_PRIVATE).getString("language", "ar") ?: "ar"
        setContent { DiagnosticsApp(lang) }
    }
}

@SuppressLint("MissingPermission")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DiagnosticsApp(initialLanguage: String) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val adapter = remember { (context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager)?.adapter }
    val store = remember { ScanReportStore(File(context.filesDir, "scan-reports")) }
    var lang by remember { mutableStateOf(LanguageCatalog.normalize(initialLanguage)) }
    var langMenu by remember { mutableStateOf(false) }
    var hasPermission by remember { mutableStateOf(Build.VERSION.SDK_INT < 31 || context.checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) == android.content.pm.PackageManager.PERMISSION_GRANTED) }
    var devices by remember { mutableStateOf<List<BluetoothDevice>>(emptyList()) }
    var selectedAddress by remember { mutableStateOf<String?>(null) }
    var transport by remember { mutableStateOf<BluetoothElm327Transport?>(null) }
    var adapterName by remember { mutableStateOf<String?>(null) }
    var connection by remember { mutableStateOf(label(lang, "disconnected")) }
    var busy by remember { mutableStateOf(false) }
    var scanStatus by remember { mutableStateOf("") }
    var session by remember { mutableStateOf<ScanSession?>(null) }
    var reports by remember { mutableStateOf(store.list()) }
    var reportPreview by remember { mutableStateOf<String?>(null) }
    var make by remember { mutableStateOf("") }
    var model by remember { mutableStateOf("") }
    var modelSearch by remember { mutableStateOf("") }
    var year by remember { mutableStateOf("") }
    var engine by remember { mutableStateOf("") }
    var vin by remember { mutableStateOf("") }
    var catalogChoice by remember { mutableStateOf<IranianVehicleModel?>(null) }

    fun refreshDevices() {
        if (!hasPermission) return
        devices = runCatching { adapter?.bondedDevices?.toList()?.sortedBy { it.name ?: it.address } ?: emptyList() }
            .getOrElse { connection = it.message ?: "Bluetooth unavailable"; emptyList() }
        if (devices.none { it.address == selectedAddress }) selectedAddress = devices.firstOrNull()?.address
    }
    val permissionRequest = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasPermission = granted
        if (granted) refreshDevices() else connection = label(lang, "permissionDenied")
    }
    LaunchedEffect(Unit) { if (hasPermission) refreshDevices(); reports = store.list() }

    fun connect(device: BluetoothDevice) {
        scope.launch {
            busy = true
            connection = label(lang, "connecting")
            runCatching {
                transport?.disconnect()
                val next = BluetoothElm327Transport(adapter ?: error("Bluetooth unavailable"), device.address)
                try {
                    next.connect()
                    val client = Elm327Client(next)
                    val handshake = client.initialize()
                    if (handshake.any { it.contains("?", true) || it.contains("ERROR", true) }) {
                        error("The paired device did not accept ELM327 initialization commands")
                    }
                    val protocol = client.detectProtocol()?.displayName
                    transport = next
                    adapterName = device.name ?: device.address
                    connection = label(lang, "connected") + ": " + (device.name ?: device.address) +
                        (protocol?.let { " · " + it } ?: "")
                } catch (error: Exception) {
                    runCatching { next.disconnect() }
                    throw error
                }
            }.onFailure {
                transport = null
                adapterName = null
                connection = it.message ?: it.javaClass.simpleName
            }
            busy = false
        }
    }
    fun disconnect() {
        scope.launch { runCatching { transport?.disconnect() }; transport = null; adapterName = null; connection = label(lang, "disconnected") }
    }
    fun scan() {
        val active = transport
        if (active == null || !active.isConnected) { scanStatus = label(lang, "connectFirst"); return }
        scope.launch {
            busy = true
            scanStatus = label(lang, "scanning")
            runCatching {
                val identity = VehicleIdentity(
                    vin = vin.trim().takeIf { it.isNotEmpty() },
                    make = make.trim().takeIf { it.isNotEmpty() },
                    model = model.trim().takeIf { it.isNotEmpty() },
                    modelYear = year.toIntOrNull(),
                    engine = engine.trim().takeIf { it.isNotEmpty() }
                )
                val result = GenericObdScanCoordinator(Elm327Client(active)).scan(identity, adapterName)
                session = result.session
                store.save(result.session, lang)
                reports = store.list()
                scanStatus = label(lang, "complete") + ": " + result.session.dtcs.size + " DTC / " + result.session.liveValues.size + " PID"
            }.onFailure { scanStatus = label(lang, "failed") + ": " + (it.message ?: it.javaClass.simpleName) }
            busy = false
        }
    }

    MaterialTheme {
        CompositionLocalProvider(LocalLayoutDirection provides if (LanguageCatalog.language(lang).isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr) {
            Scaffold(topBar = {
                TopAppBar(title = { Column { Text("AMEER DIAGNOSTICS", fontWeight = FontWeight.Bold); Text(LanguageCatalog.strings(lang).appSubtitle, style = MaterialTheme.typography.labelMedium) } },
                    actions = {
                        TextButton(onClick = { langMenu = true }) { Text(LanguageCatalog.language(lang).nativeName) }
                        DropdownMenu(expanded = langMenu, onDismissRequest = { langMenu = false }) {
                            LanguageCatalog.languages.forEach { l ->
                                DropdownMenuItem(text = { Text(l.nativeName) }, onClick = {
                                    lang = l.tag; langMenu = false
                                    context.getSharedPreferences("ameer_settings", Context.MODE_PRIVATE).edit().putString("language", l.tag).apply()
                                })
                            }
                        }
                    })
            }) { padding ->
                Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(label(lang, "adapter"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(connection)
                            Text(label(lang, "pairedHelp"), style = MaterialTheme.typography.bodySmall)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(enabled = !busy, onClick = {
                                    if (Build.VERSION.SDK_INT >= 31 && !hasPermission) permissionRequest.launch(Manifest.permission.BLUETOOTH_CONNECT)
                                    else refreshDevices()
                                }) { Text(label(lang, "refresh")) }
                                OutlinedButton(onClick = {
                                    runCatching { context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS)) }
                                }) { Text(label(lang, "bluetoothSettings")) }
                                if (transport?.isConnected == true) OutlinedButton(enabled = !busy, onClick = { disconnect() }) { Text(label(lang, "disconnect")) }
                            }
                            if (devices.isEmpty()) Text(label(lang, "noDevices"), style = MaterialTheme.typography.bodySmall)
                            devices.forEach { device ->
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Column(Modifier.weight(1f)) {
                                        Text(device.name ?: label(lang, "unnamed"), fontWeight = FontWeight.Medium)
                                        Text(device.address, style = MaterialTheme.typography.labelSmall)
                                    }
                                    if (device.address == selectedAddress && transport?.isConnected == true) Text(label(lang, "active"))
                                    else TextButton(enabled = !busy, onClick = { selectedAddress = device.address; connect(device) }) { Text(label(lang, "connect")) }
                                }
                                Divider()
                            }
                        }
                    }

                    Text(label(lang, "vehicle"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    OutlinedTextField(make, { make = it }, Modifier.fillMaxWidth(), label = { Text(label(lang, "make")) }, singleLine = true)
                    OutlinedTextField(modelSearch, { modelSearch = it; model = it; catalogChoice = null }, Modifier.fillMaxWidth(), label = { Text(label(lang, "model")) }, singleLine = true)
                    if (modelSearch.length >= 2) IranianVehicleCatalog.search(modelSearch).take(7).forEach { candidate ->
                        TextButton(onClick = {
                            catalogChoice = candidate; make = candidate.makeName; model = candidate.modelName; modelSearch = candidate.modelName
                        }) { Text(candidate.makeName + " · " + candidate.modelName) }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(year, { year = it.filter(Char::isDigit).take(4) }, Modifier.weight(1f), label = { Text(label(lang, "year")) }, singleLine = true)
                        OutlinedTextField(engine, { engine = it }, Modifier.weight(1f), label = { Text(label(lang, "engine")) }, singleLine = true)
                    }
                    OutlinedTextField(vin, { vin = it.uppercase(Locale.ROOT).filter(Char::isLetterOrDigit).take(17) }, Modifier.fillMaxWidth(), label = { Text("VIN") }, singleLine = true)
                    catalogChoice?.let {
                        Text(label(lang, "catalogNote") + ": " + it.platformNotes, style = MaterialTheme.typography.bodySmall)
                        Text(label(lang, "ecu") + ": " + it.knownEcuFamilies.ifEmpty { setOf(label(lang, "unknown")) }.joinToString(), style = MaterialTheme.typography.bodySmall)
                    }

                    Card {
                        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(label(lang, "obdScan"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(label(lang, "scope"), style = MaterialTheme.typography.bodySmall)
                            Button(onClick = { scan() }, enabled = !busy && transport?.isConnected == true, modifier = Modifier.fillMaxWidth()) {
                                Text(if (busy) label(lang, "working") else label(lang, "start"))
                            }
                            if (scanStatus.isNotBlank()) Text(scanStatus)
                        }
                    }

                    session?.let { s ->
                        Text(label(lang, "results"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Card {
                            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                Text(label(lang, "dtcs") + " (" + s.dtcs.size + ")", fontWeight = FontWeight.Bold)
                                if (s.dtcs.isEmpty()) Text(label(lang, "noCodes"))
                                s.dtcs.forEach { dtc ->
                                    val k = com.ameer.diagnostics.catalog.DiagnosticKnowledgeResolver.resolve(dtc.code, lang, null, s.vehicle.make, s.vehicle.model, s.vehicle.modelYear, s.vehicle.engine)
                                    Text(dtc.code + " · " + dtc.status, fontWeight = FontWeight.SemiBold)
                                    Text(k.title)
                                    Text(k.explanation, style = MaterialTheme.typography.bodySmall)
                                }
                                Divider()
                                Text(label(lang, "live") + " (" + s.liveValues.size + ")", fontWeight = FontWeight.Bold)
                                s.liveValues.forEach { Text(it.labelAr + ": " + String.format(Locale.US, "%.2f", it.value) + " " + it.unit) }
                                if (s.warnings.isNotEmpty()) {
                                    Divider(); Text(label(lang, "warnings"), fontWeight = FontWeight.Bold)
                                    s.warnings.forEach { Text("• " + it, style = MaterialTheme.typography.bodySmall) }
                                }
                                Button(onClick = {
                                    val send = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"; putExtra(Intent.EXTRA_SUBJECT, "AMEER DIAGNOSTICS")
                                        putExtra(Intent.EXTRA_TEXT, ScanReportBuilder.toText(s, lang))
                                    }
                                    context.startActivity(Intent.createChooser(send, label(lang, "shareReport")))
                                }) { Text(label(lang, "shareReport")) }
                            }
                        }
                    }

                    Text(label(lang, "reports"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    if (reports.isEmpty()) Text(label(lang, "noReports"))
                    reports.forEach { report ->
                        Card {
                            Column(Modifier.fillMaxWidth().padding(12.dp)) {
                                Text(report.id, fontWeight = FontWeight.Bold)
                                Text(report.sizeBytes.toString() + " bytes", style = MaterialTheme.typography.labelSmall)
                                Row {
                                    TextButton(onClick = { reportPreview = store.read(report.id) }) { Text(label(lang, "open")) }
                                    TextButton(onClick = {
                                        val send = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, store.read(report.id).orEmpty()) }
                                        context.startActivity(Intent.createChooser(send, label(lang, "shareReport")))
                                    }) { Text(label(lang, "share")) }
                                    TextButton(onClick = { store.delete(report.id); reports = store.list(); reportPreview = null }) { Text(label(lang, "delete")) }
                                }
                            }
                        }
                    }
                    reportPreview?.let { Card { Column(Modifier.padding(12.dp)) { Text(it); TextButton(onClick = { reportPreview = null }) { Text(label(lang, "close")) } } } }
                    Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = MaterialTheme.shapes.medium) {
                        Text(LanguageCatalog.strings(lang).safetyNotice, Modifier.padding(12.dp), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

private fun label(lang: String, key: String): String {
    val ar = mapOf(
        "disconnected" to "غير متصل", "permissionDenied" to "لم يتم منح إذن البلوتوث", "connecting" to "جارٍ الاتصال...", "connected" to "متصل",
        "adapter" to "حالة جهاز الفحص", "pairedHelp" to "يعرض الأجهزة المقترنة مسبقاً من إعدادات الهاتف. لا يبحث عن أجهزة قريبة.",
        "refresh" to "تحديث الأجهزة", "bluetoothSettings" to "إعدادات البلوتوث", "disconnect" to "قطع الاتصال", "noDevices" to "لا توجد أجهزة مقترنة. اقترن بقطعة ELM327 من إعدادات الهاتف أولاً.",
        "unnamed" to "جهاز Bluetooth", "active" to "متصل", "connect" to "اتصال", "vehicle" to "معلومات السيارة", "make" to "الشركة المصنعة",
        "model" to "ابحث عن الموديل أو اكتبه", "year" to "سنة الصنع", "engine" to "المحرك", "catalogNote" to "ملاحظة الكتالوج وليست إثبات توافق",
        "ecu" to "عائلات ECU المرجعية", "unknown" to "غير متحقق", "obdScan" to "فحص OBD-II للمحرك",
        "scope" to "قراءة بيانات المحرك القياسية والأكواد المسجلة والمعلقة والدائمة والبيانات الحية المدعومة فقط. لا يشمل الوحدات غير المتحققة.",
        "start" to "ابدأ الفحص", "working" to "جارٍ العمل...", "connectFirst" to "اتصل بقطعة فحص ELM327 أولاً.",
        "scanning" to "الفحص جارٍ. أبقِ السيارة متوقفة وبوضع آمن.", "complete" to "اكتمل الفحص", "failed" to "تعذر إكمال الفحص",
        "results" to "نتائج الفحص", "dtcs" to "رموز الأعطال", "noCodes" to "لم تُستلم رموز أعطال من السيارة.", "live" to "البيانات الحية",
        "warnings" to "ملاحظات الفحص", "reports" to "التقارير المحفوظة", "noReports" to "لا توجد تقارير محفوظة بعد.",
        "open" to "فتح", "share" to "مشاركة", "delete" to "حذف", "shareReport" to "مشاركة تقرير الفحص", "close" to "إغلاق"
    )
    val en = mapOf(
        "disconnected" to "Not connected", "permissionDenied" to "Bluetooth permission denied", "connecting" to "Connecting...", "connected" to "Connected",
        "adapter" to "Adapter status", "pairedHelp" to "Shows devices already paired in Android settings. Nearby discovery is not used.",
        "refresh" to "Refresh devices", "bluetoothSettings" to "Bluetooth settings", "disconnect" to "Disconnect", "noDevices" to "No paired devices. Pair your ELM327 in Android settings first.",
        "unnamed" to "Bluetooth device", "active" to "Connected", "connect" to "Connect", "vehicle" to "Vehicle details", "make" to "Manufacturer",
        "model" to "Search or enter model", "year" to "Model year", "engine" to "Engine", "catalogNote" to "Catalogue note, not proof of compatibility",
        "ecu" to "Referenced ECU families", "unknown" to "Not verified", "obdScan" to "Generic OBD-II powertrain scan",
        "scope" to "Reads standardized engine data, stored/pending/permanent codes and supported live PIDs only. Unverified modules are not scanned.",
        "start" to "Start scan", "working" to "Working...", "connectFirst" to "Connect an ELM327 adapter first.",
        "scanning" to "Scan running. Keep the vehicle safely stationary.", "complete" to "Scan complete", "failed" to "Scan failed",
        "results" to "Scan results", "dtcs" to "Trouble codes", "noCodes" to "No trouble codes received from the vehicle.", "live" to "Live data",
        "warnings" to "Scan notes", "reports" to "Saved reports", "noReports" to "No saved reports yet.",
        "open" to "Open", "share" to "Share", "delete" to "Delete", "shareReport" to "Share scan report", "close" to "Close"
    )
    val translations = when (lang) {
        "ar" -> ar
        "ku" -> mapOf("disconnected" to "پەیوەست نییە", "connecting" to "پەیوەندی دەکرێت...", "connected" to "پەیوەست بوو", "adapter" to "دۆخی ئامێری پشکنین", "refresh" to "نوێکردنەوە", "disconnect" to "بڕینی پەیوەندی", "noDevices" to "هیچ ئامێرێکی هاوتاکراو نییە؛ لە ڕێکخستنەکانی مۆبایل هاوتای بکە.", "connect" to "پەیوەندی", "vehicle" to "زانیاری ئۆتۆمبێل", "make" to "کۆمپانیا", "model" to "مۆدێل", "year" to "ساڵ", "engine" to "مۆتۆر", "start" to "دەستپێکردنی پشکنین", "complete" to "پشکنین تەواو بوو", "failed" to "پشکنین سەرکەوتوو نەبوو", "results" to "ئەنجامەکان", "dtcs" to "کۆدەکانی هەڵە", "noCodes" to "هیچ کۆدێک وەرنەگیرا.", "live" to "داتای ڕاستەوخۆ", "reports" to "ڕاپۆرتەکان", "noReports" to "هێشتا ڕاپۆرت نییە.", "open" to "کردنەوە", "share" to "هاوبەشکردن", "delete" to "سڕینەوە", "close" to "داخستن")
        "tr" -> mapOf("disconnected" to "Bağlı değil", "connecting" to "Bağlanıyor...", "connected" to "Bağlandı", "adapter" to "Adaptör durumu", "refresh" to "Cihazları yenile", "disconnect" to "Bağlantıyı kes", "noDevices" to "Eşleştirilmiş cihaz yok. Önce Android ayarlarından ELM327'yi eşleştirin.", "connect" to "Bağlan", "vehicle" to "Araç bilgileri", "make" to "Marka", "model" to "Model ara veya yaz", "year" to "Yıl", "engine" to "Motor", "start" to "Taramayı başlat", "complete" to "Tarama tamamlandı", "failed" to "Tarama başarısız", "results" to "Sonuçlar", "dtcs" to "Arıza kodları", "noCodes" to "Kod alınmadı.", "live" to "Canlı veriler", "reports" to "Kayıtlı raporlar", "noReports" to "Henüz rapor yok.", "open" to "Aç", "share" to "Paylaş", "delete" to "Sil", "close" to "Kapat")
        "fa" -> mapOf("disconnected" to "متصل نیست", "connecting" to "در حال اتصال...", "connected" to "متصل شد", "adapter" to "وضعیت دستگاه", "refresh" to "تازه‌سازی", "disconnect" to "قطع اتصال", "noDevices" to "دستگاه جفت‌شده‌ای نیست؛ ابتدا ELM327 را در تنظیمات گوشی جفت کنید.", "connect" to "اتصال", "vehicle" to "اطلاعات خودرو", "make" to "سازنده", "model" to "مدل", "year" to "سال", "engine" to "موتور", "start" to "شروع اسکن", "complete" to "اسکن کامل شد", "failed" to "اسکن ناموفق بود", "results" to "نتایج", "dtcs" to "کدهای خطا", "noCodes" to "کدی دریافت نشد.", "live" to "داده زنده", "reports" to "گزارش‌ها", "noReports" to "گزارشی ذخیره نشده.", "open" to "بازکردن", "share" to "اشتراک", "delete" to "حذف", "close" to "بستن")
        else -> en
    }
    return translations[key] ?: en[key] ?: ar[key] ?: key
}
