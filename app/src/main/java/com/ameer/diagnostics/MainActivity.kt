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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import com.ameer.diagnostics.i18n.LanguageCatalog
import com.ameer.diagnostics.catalog.DiagnosticKnowledgeStore
import com.ameer.diagnostics.catalog.DiagnosticPackArchive
import com.ameer.diagnostics.obd.*
import com.ameer.diagnostics.report.ScanReportBuilder
import com.ameer.diagnostics.report.ScanReportStore
import com.ameer.diagnostics.vehicle.IranianVehicleCatalog
import com.ameer.diagnostics.vehicle.IranianVehicleModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.ByteArrayOutputStream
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
    val knowledgeStore = remember { DiagnosticKnowledgeStore() }
    val packArchive = remember { DiagnosticPackArchive(File(context.filesDir, "diagnostic-packs"), knowledgeStore) }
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
    var readiness by remember { mutableStateOf<ReadinessStatus?>(null) }
    var supportedPidCount by remember { mutableStateOf(0) }
    var reports by remember { mutableStateOf(store.list()) }
    var reportPreview by remember { mutableStateOf<String?>(null) }
    var installedPacks by remember { mutableStateOf(packArchive.installed()) }
    var packStatus by remember { mutableStateOf("") }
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
    val packPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            val imported = runCatching {
                val json = withContext(Dispatchers.IO) {
                    val input = context.contentResolver.openInputStream(uri)
                        ?: error("Could not read selected diagnostic pack")
                    input.use { stream ->
                        val output = ByteArrayOutputStream()
                        val buffer = ByteArray(8192)
                        while (true) {
                            val count = stream.read(buffer)
                            if (count < 0) break
                            require(output.size() + count <= 5_500_000) { "Diagnostic pack exceeds 5.5 MB" }
                            output.write(buffer, 0, count)
                        }
                        String(output.toByteArray(), Charsets.UTF_8)
                    }
                }
                withContext(Dispatchers.IO) { packArchive.importEnvelope(json) }
            }.getOrElse { com.ameer.diagnostics.catalog.PackArchiveImportResult(false, errors = listOf(it.message ?: "import_failed")) }
            installedPacks = packArchive.installed()
            packStatus = if (imported.accepted) {
                "Installed " + imported.metadata?.displayName + " v" + imported.metadata?.version
            } else {
                "Pack rejected: " + imported.errors.joinToString()
            }
        }
    }
    DisposableEffect(transport) {
        val activeTransport = transport
        onDispose {
            if (activeTransport != null) scope.launch { runCatching { activeTransport.disconnect() } }
        }
    }
    LaunchedEffect(Unit) {
        if (hasPermission) refreshDevices()
        reports = withContext(Dispatchers.IO) { store.list() }
        withContext(Dispatchers.IO) { packArchive.restore() }
        installedPacks = packArchive.installed()
    }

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
                    if (handshake.any { it.isBlank() || it.contains("?", true) || it.contains("ERROR", true) }) {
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
                readiness = result.readiness
                supportedPidCount = result.supportedPids.size
                val updatedReports = withContext(Dispatchers.IO) {
                    store.save(result.session, lang)
                    store.list()
                }
                reports = updatedReports
                scanStatus = label(lang, "complete") + ": " + result.session.dtcs.size + " DTC / " + result.session.liveValues.size + " PID"
            }.onFailure { scanStatus = label(lang, "failed") + ": " + (it.message ?: it.javaClass.simpleName) }
            busy = false
        }
    }

    val ink = Color(0xFF172B35)
    val muted = Color(0xFF667982)
    val teal = Color(0xFF176B63)
    val canvas = Color(0xFFF3F6F5)
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = teal, onPrimary = Color.White,
            primaryContainer = Color(0xFFDCEFEA), onPrimaryContainer = Color(0xFF123E39),
            secondary = Color(0xFFB77936), onSecondary = Color.White,
            secondaryContainer = Color(0xFFFFEBD5), onSecondaryContainer = Color(0xFF4D2C0C),
            background = canvas, onBackground = ink,
            surface = Color.White, onSurface = ink,
            surfaceVariant = Color(0xFFE8EFED), onSurfaceVariant = muted,
            outline = Color(0xFFD5E0DD)
        ),
        shapes = Shapes(
            extraSmall = RoundedCornerShape(8.dp),
            small = RoundedCornerShape(12.dp),
            medium = RoundedCornerShape(18.dp),
            large = RoundedCornerShape(24.dp),
            extraLarge = RoundedCornerShape(30.dp)
        )
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides if (LanguageCatalog.language(lang).isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr) {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White, titleContentColor = ink),
                    title = { Column(verticalArrangement = Arrangement.spacedBy(2.dp)) { Text("AMEER DIAGNOSTICS", fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleMedium, letterSpacing = 1.sp); Text(LanguageCatalog.strings(lang).appSubtitle, style = MaterialTheme.typography.labelSmall, color = muted) } },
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
                Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF173D3B)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("AMEER", color = Color(0xFFB8D9CE), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                            Text(label(lang, "obdScan"), color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                            Text(label(lang, "scope"), color = Color(0xFFD8E8E3), style = MaterialTheme.typography.bodySmall)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                Surface(color = if (transport?.isConnected == true) Color(0xFFBCE8D3) else Color(0xFFFFE1C2), shape = RoundedCornerShape(50)) {
                                    Text(if (transport?.isConnected == true) label(lang, "connected") else label(lang, "disconnected"),
                                        Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        color = if (transport?.isConnected == true) Color(0xFF14543C) else Color(0xFF74431B),
                                        style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                }
                                Text(label(lang, "adapter"), color = Color(0xFFB8D0CA), style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                    Card(elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(label(lang, "adapter"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(connection, color = if (transport?.isConnected == true) teal else muted, fontWeight = FontWeight.SemiBold)
                            Text(label(lang, "pairedHelp"), style = MaterialTheme.typography.bodySmall)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(enabled = !busy, shape = RoundedCornerShape(12.dp), onClick = {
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

                    Card(elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(label(lang, "vehicle"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text(label(lang, "catalogNote"), style = MaterialTheme.typography.bodySmall, color = muted)
                            OutlinedTextField(make, { make = it }, Modifier.fillMaxWidth(), label = { Text(label(lang, "make")) }, singleLine = true, shape = RoundedCornerShape(14.dp))
                            OutlinedTextField(modelSearch, { modelSearch = it; model = it; catalogChoice = null }, Modifier.fillMaxWidth(), label = { Text(label(lang, "model")) }, singleLine = true, shape = RoundedCornerShape(14.dp))
                            if (modelSearch.length >= 2) IranianVehicleCatalog.search(modelSearch).take(7).forEach { candidate ->
                                Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                                    TextButton(onClick = {
                                        catalogChoice = candidate; make = candidate.makeName; model = candidate.modelName; modelSearch = candidate.modelName
                                    }) { Text(candidate.makeName + " · " + candidate.modelName, color = teal) }
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(year, { year = it.filter(Char::isDigit).take(4) }, Modifier.weight(1f), label = { Text(label(lang, "year")) }, singleLine = true, shape = RoundedCornerShape(14.dp))
                                OutlinedTextField(engine, { engine = it }, Modifier.weight(1f), label = { Text(label(lang, "engine")) }, singleLine = true, shape = RoundedCornerShape(14.dp))
                            }
                            OutlinedTextField(vin, { vin = it.uppercase(Locale.ROOT).filter(Char::isLetterOrDigit).take(17) }, Modifier.fillMaxWidth(), label = { Text("VIN") }, singleLine = true, shape = RoundedCornerShape(14.dp))
                            catalogChoice?.let {
                                Text(label(lang, "ecu") + ": " + it.knownEcuFamilies.ifEmpty { setOf(label(lang, "unknown")) }.joinToString(), style = MaterialTheme.typography.bodySmall, color = muted)
                            }
                        }
                    }

                    Card(elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(label(lang, "obdScan"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(label(lang, "scope"), style = MaterialTheme.typography.bodySmall)
                            Button(
                                onClick = { scan() },
                                enabled = !busy && transport?.isConnected == true,
                                modifier = Modifier.fillMaxWidth().height(54.dp),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Text(if (busy) label(lang, "working") else label(lang, "start"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            }
                            if (scanStatus.isNotBlank()) Text(scanStatus)
                        }
                    }

                    session?.let { s ->
                        Text(label(lang, "results"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Card(elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
                            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                                Text("VIN: " + (s.vehicle.vin ?: label(lang, "unknown")), style = MaterialTheme.typography.bodySmall)
                                Text(label(lang, "adapter") + ": " + (s.adapterName ?: label(lang, "unknown")) +
                                    " · " + (s.protocolName ?: label(lang, "unknown")), style = MaterialTheme.typography.bodySmall)
                                Text(label(lang, "supportedPids") + ": " + supportedPidCount, style = MaterialTheme.typography.bodySmall)
                                readiness?.let { status ->
                                    Text(label(lang, "readiness") + ": " + (if (status.malfunctionIndicatorOn) label(lang, "milOn") else label(lang, "milOff")) +
                                        " · " + label(lang, "storedCount") + ": " + status.storedDtcCount, style = MaterialTheme.typography.bodySmall)
                                }
                                Text(label(lang, "dtcs") + " (" + s.dtcs.size + ")", fontWeight = FontWeight.Bold)
                                if (s.dtcs.isEmpty()) Text(label(lang, "noCodes"))
                                s.dtcs.forEach { dtc ->
                                    val k = com.ameer.diagnostics.catalog.DiagnosticKnowledgeResolver.resolve(dtc.code, lang, knowledgeStore, s.vehicle.make, s.vehicle.model, s.vehicle.modelYear, s.vehicle.engine)
                                    Text(dtc.code + " · " + dtc.status, fontWeight = FontWeight.SemiBold)
                                    Text(k.title)
                                    Text(k.explanation, style = MaterialTheme.typography.bodySmall)
                                    Text(k.safetyNote, style = MaterialTheme.typography.bodySmall)
                                    Text(k.source + " · " + k.translationQuality.name, style = MaterialTheme.typography.labelSmall)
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

                    Text(label(lang, "knowledgePacks"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Card(elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)) {
                        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(label(lang, "packIntegrity"), style = MaterialTheme.typography.bodySmall)
                            Button(onClick = { packPicker.launch(arrayOf("application/json", "text/plain")) }) {
                                Text(label(lang, "importPack"))
                            }
                            if (packStatus.isNotBlank()) Text(packStatus, style = MaterialTheme.typography.bodySmall)
                            if (installedPacks.isEmpty()) Text(label(lang, "noPacks"))
                            installedPacks.forEach { pack ->
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Column(Modifier.weight(1f)) {
                                        Text(pack.displayName, fontWeight = FontWeight.SemiBold)
                                        Text(pack.publisher + " · v" + pack.version, style = MaterialTheme.typography.labelSmall)
                                        Text(pack.sourceLicense, style = MaterialTheme.typography.labelSmall)
                                    }
                                    TextButton(onClick = {
                                        packArchive.remove(pack.packId)
                                        installedPacks = packArchive.installed()
                                    }) { Text(label(lang, "delete")) }
                                }
                            }
                        }
                    }

                    Text(label(lang, "reports"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    if (reports.isEmpty()) Text(label(lang, "noReports"), color = muted)
                    reports.forEach { report ->
                        Card(elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)) {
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
        "ecu" to "عائلات ECU المرجعية", "supportedPids" to "PIDs المدعومة", "readiness" to "جاهزية الانبعاثات", "milOn" to "لمبة المحرك مضاءة", "milOff" to "لمبة المحرك مطفأة", "storedCount" to "عدد الأعطال المسجلة", "unknown" to "غير متحقق", "obdScan" to "فحص OBD-II للمحرك",
        "scope" to "قراءة بيانات المحرك القياسية والأكواد المسجلة والمعلقة والدائمة والبيانات الحية المدعومة فقط. لا يشمل الوحدات غير المتحققة.",
        "start" to "ابدأ الفحص", "working" to "جارٍ العمل...", "connectFirst" to "اتصل بقطعة فحص ELM327 أولاً.",
        "scanning" to "الفحص جارٍ. أبقِ السيارة متوقفة وبوضع آمن.", "complete" to "اكتمل الفحص", "failed" to "تعذر إكمال الفحص",
        "results" to "نتائج الفحص", "dtcs" to "رموز الأعطال", "noCodes" to "لم تُستلم رموز أعطال من السيارة.", "live" to "البيانات الحية",
        "warnings" to "ملاحظات الفحص", "knowledgePacks" to "حزم قاعدة الأعطال", "packIntegrity" to "التحقق من SHA-256 يفحص سلامة الملف فقط ولا يثبت هوية الناشر.", "importPack" to "استيراد حزمة تشخيص JSON", "noPacks" to "لا توجد حزم إضافية مثبتة.", "reports" to "التقارير المحفوظة", "noReports" to "لا توجد تقارير محفوظة بعد.",
        "open" to "فتح", "share" to "مشاركة", "delete" to "حذف", "shareReport" to "مشاركة تقرير الفحص", "close" to "إغلاق"
    )
    val en = mapOf(
        "disconnected" to "Not connected", "permissionDenied" to "Bluetooth permission denied", "connecting" to "Connecting...", "connected" to "Connected",
        "adapter" to "Adapter status", "pairedHelp" to "Shows devices already paired in Android settings. Nearby discovery is not used.",
        "refresh" to "Refresh devices", "bluetoothSettings" to "Bluetooth settings", "disconnect" to "Disconnect", "noDevices" to "No paired devices. Pair your ELM327 in Android settings first.",
        "unnamed" to "Bluetooth device", "active" to "Connected", "connect" to "Connect", "vehicle" to "Vehicle details", "make" to "Manufacturer",
        "model" to "Search or enter model", "year" to "Model year", "engine" to "Engine", "catalogNote" to "Catalogue note, not proof of compatibility",
        "ecu" to "Referenced ECU families", "supportedPids" to "Supported PIDs", "readiness" to "Emissions readiness", "milOn" to "MIL on", "milOff" to "MIL off", "storedCount" to "Stored DTC count", "unknown" to "Not verified", "obdScan" to "Generic OBD-II powertrain scan",
        "scope" to "Reads standardized engine data, stored/pending/permanent codes and supported live PIDs only. Unverified modules are not scanned.",
        "start" to "Start scan", "working" to "Working...", "connectFirst" to "Connect an ELM327 adapter first.",
        "scanning" to "Scan running. Keep the vehicle safely stationary.", "complete" to "Scan complete", "failed" to "Scan failed",
        "results" to "Scan results", "dtcs" to "Trouble codes", "noCodes" to "No trouble codes received from the vehicle.", "live" to "Live data",
        "warnings" to "Scan notes", "knowledgePacks" to "Diagnostic knowledge packs", "packIntegrity" to "SHA-256 checks file integrity only; publisher identity is not authenticated.", "importPack" to "Import diagnostic JSON pack", "noPacks" to "No additional packs installed.", "reports" to "Saved reports", "noReports" to "No saved reports yet.",
        "open" to "Open", "share" to "Share", "delete" to "Delete", "shareReport" to "Share scan report", "close" to "Close"
    )
    val translations = when (lang) {
        "ar" -> ar
        "ku" -> mapOf("disconnected" to "پەیوەست نییە", "connecting" to "پەیوەندی دەکرێت...", "connected" to "پەیوەست بوو", "adapter" to "دۆخی ئامێری پشکنین", "refresh" to "نوێکردنەوە", "disconnect" to "بڕینی پەیوەندی", "noDevices" to "هیچ ئامێرێکی هاوتاکراو نییە؛ لە ڕێکخستنەکانی مۆبایل هاوتای بکە.", "connect" to "پەیوەندی", "vehicle" to "زانیاری ئۆتۆمبێل", "make" to "کۆمپانیا", "model" to "مۆدێل", "year" to "ساڵ", "engine" to "مۆتۆر", "start" to "دەستپێکردنی پشکنین", "complete" to "پشکنین تەواو بوو", "failed" to "پشکنین سەرکەوتوو نەبوو", "results" to "ئەنجامەکان", "dtcs" to "کۆدەکانی هەڵە", "noCodes" to "هیچ کۆدێک وەرنەگیرا.", "live" to "داتای ڕاستەوخۆ", "reports" to "ڕاپۆرتەکان", "noReports" to "هێشتا ڕاپۆرت نییە.", "open" to "کردنەوە", "share" to "هاوبەشکردن", "delete" to "سڕینەوە", "close" to "داخستن")
        "tr" -> mapOf("disconnected" to "Bağlı değil", "connecting" to "Bağlanıyor...", "connected" to "Bağlandı", "adapter" to "Adaptör durumu", "refresh" to "Cihazları yenile", "disconnect" to "Bağlantıyı kes", "noDevices" to "Eşleştirilmiş cihaz yok. Önce Android ayarlarından ELM327'yi eşleştirin.", "connect" to "Bağlan", "vehicle" to "Araç bilgileri", "make" to "Marka", "model" to "Model ara veya yaz", "year" to "Yıl", "engine" to "Motor", "start" to "Taramayı başlat", "complete" to "Tarama tamamlandı", "failed" to "Tarama başarısız", "results" to "Sonuçlar", "dtcs" to "Arıza kodları", "noCodes" to "Kod alınmadı.", "live" to "Canlı veriler", "reports" to "Kayıtlı raporlar", "noReports" to "Henüz rapor yok.", "open" to "Aç", "share" to "Paylaş", "delete" to "Sil", "close" to "Kapat")
        "fa" -> mapOf("disconnected" to "متصل نیست", "connecting" to "در حال اتصال...", "connected" to "متصل شد", "adapter" to "وضعیت دستگاه", "refresh" to "تازه‌سازی", "disconnect" to "قطع اتصال", "noDevices" to "دستگاه جفت‌شده‌ای نیست؛ ابتدا ELM327 را در تنظیمات گوشی جفت کنید.", "connect" to "اتصال", "vehicle" to "اطلاعات خودرو", "make" to "سازنده", "model" to "مدل", "year" to "سال", "engine" to "موتور", "start" to "شروع اسکن", "complete" to "اسکن کامل شد", "failed" to "اسکن ناموفق بود", "results" to "نتایج", "dtcs" to "کدهای خطا", "noCodes" to "کدی دریافت نشد.", "live" to "داده زنده", "reports" to "گزارش‌ها", "noReports" to "گزارشی ذخیره نشده.", "open" to "بازکردن", "share" to "اشتراک", "delete" to "حذف", "close" to "بستن")
        "fr" -> mapOf("disconnected" to "Non connecté", "permissionDenied" to "Autorisation Bluetooth refusée", "connecting" to "Connexion...", "connected" to "Connecté", "adapter" to "État de l’adaptateur", "pairedHelp" to "Affiche les appareils déjà associés dans Android. Aucune recherche à proximité.", "refresh" to "Actualiser", "bluetoothSettings" to "Paramètres Bluetooth", "disconnect" to "Déconnecter", "noDevices" to "Aucun appareil associé. Associez d’abord l’ELM327 dans Android.", "unnamed" to "Appareil Bluetooth", "active" to "Connecté", "connect" to "Connecter", "vehicle" to "Véhicule", "make" to "Marque", "model" to "Rechercher ou saisir le modèle", "year" to "Année", "engine" to "Moteur", "catalogNote" to "Entrée du catalogue, pas une preuve de compatibilité", "ecu" to "Familles ECU référencées", "unknown" to "Non vérifié", "obdScan" to "Analyse OBD-II du groupe motopropulseur", "scope" to "Lit uniquement les données moteur OBD-II standard, les codes stockés/en attente/permanents et les PID pris en charge.", "start" to "Démarrer l’analyse", "working" to "En cours...", "connectFirst" to "Connectez d’abord un adaptateur ELM327.", "scanning" to "Analyse en cours. Immobilisez le véhicule.", "complete" to "Analyse terminée", "failed" to "Échec de l’analyse", "results" to "Résultats", "dtcs" to "Codes défaut", "noCodes" to "Aucun code reçu du véhicule.", "live" to "Données en direct", "warnings" to "Remarques", "reports" to "Rapports enregistrés", "noReports" to "Aucun rapport enregistré.", "open" to "Ouvrir", "share" to "Partager", "delete" to "Supprimer", "shareReport" to "Partager le rapport", "close" to "Fermer")
        "de" -> mapOf("disconnected" to "Nicht verbunden", "permissionDenied" to "Bluetooth-Berechtigung verweigert", "connecting" to "Verbindung wird hergestellt...", "connected" to "Verbunden", "adapter" to "Adapterstatus", "pairedHelp" to "Zeigt bereits in Android gekoppelte Geräte. Keine Gerätesuche.", "refresh" to "Aktualisieren", "bluetoothSettings" to "Bluetooth-Einstellungen", "disconnect" to "Trennen", "noDevices" to "Keine gekoppelten Geräte. Koppeln Sie ELM327 zuerst in Android.", "unnamed" to "Bluetooth-Gerät", "active" to "Verbunden", "connect" to "Verbinden", "vehicle" to "Fahrzeugdaten", "make" to "Hersteller", "model" to "Modell suchen oder eingeben", "year" to "Baujahr", "engine" to "Motor", "catalogNote" to "Katalogeintrag, kein Kompatibilitätsnachweis", "ecu" to "Referenzierte ECU-Familien", "unknown" to "Nicht verifiziert", "obdScan" to "Generischer OBD-II-Antriebsstrangscan", "scope" to "Liest nur standardisierte Motordaten, gespeicherte/ausstehende/permanente Codes und unterstützte PIDs.", "start" to "Scan starten", "working" to "Wird ausgeführt...", "connectFirst" to "Verbinden Sie zuerst einen ELM327-Adapter.", "scanning" to "Scan läuft. Fahrzeug sicher anhalten.", "complete" to "Scan abgeschlossen", "failed" to "Scan fehlgeschlagen", "results" to "Ergebnisse", "dtcs" to "Fehlercodes", "noCodes" to "Keine Fehlercodes empfangen.", "live" to "Live-Daten", "warnings" to "Hinweise", "reports" to "Gespeicherte Berichte", "noReports" to "Noch keine Berichte.", "open" to "Öffnen", "share" to "Teilen", "delete" to "Löschen", "shareReport" to "Bericht teilen", "close" to "Schließen")
        "es" -> mapOf("disconnected" to "No conectado", "permissionDenied" to "Permiso Bluetooth denegado", "connecting" to "Conectando...", "connected" to "Conectado", "adapter" to "Estado del adaptador", "pairedHelp" to "Muestra dispositivos ya vinculados en Android. No busca dispositivos cercanos.", "refresh" to "Actualizar", "bluetoothSettings" to "Ajustes de Bluetooth", "disconnect" to "Desconectar", "noDevices" to "No hay dispositivos vinculados. Vincule ELM327 en Android primero.", "unnamed" to "Dispositivo Bluetooth", "active" to "Conectado", "connect" to "Conectar", "vehicle" to "Datos del vehículo", "make" to "Fabricante", "model" to "Buscar o escribir modelo", "year" to "Año", "engine" to "Motor", "catalogNote" to "Entrada de catálogo, no prueba de compatibilidad", "ecu" to "Familias ECU de referencia", "unknown" to "No verificado", "obdScan" to "Escaneo OBD-II genérico del motor", "scope" to "Lee solo datos estándar del motor, códigos almacenados/pendientes/permanentes y PID compatibles.", "start" to "Iniciar escaneo", "working" to "Procesando...", "connectFirst" to "Conecte primero un adaptador ELM327.", "scanning" to "Escaneo en curso. Mantenga el vehículo detenido.", "complete" to "Escaneo completo", "failed" to "Error de escaneo", "results" to "Resultados", "dtcs" to "Códigos de avería", "noCodes" to "No se recibieron códigos.", "live" to "Datos en vivo", "warnings" to "Notas", "reports" to "Informes guardados", "noReports" to "Aún no hay informes.", "open" to "Abrir", "share" to "Compartir", "delete" to "Eliminar", "shareReport" to "Compartir informe", "close" to "Cerrar")
        "ru" -> mapOf("disconnected" to "Не подключено", "permissionDenied" to "Нет разрешения Bluetooth", "connecting" to "Подключение...", "connected" to "Подключено", "adapter" to "Состояние адаптера", "pairedHelp" to "Показывает устройства, сопряжённые в Android. Поиск поблизости не выполняется.", "refresh" to "Обновить", "bluetoothSettings" to "Настройки Bluetooth", "disconnect" to "Отключить", "noDevices" to "Нет сопряжённых устройств. Сначала выполните сопряжение ELM327 в Android.", "unnamed" to "Bluetooth-устройство", "active" to "Подключено", "connect" to "Подключить", "vehicle" to "Данные автомобиля", "make" to "Производитель", "model" to "Найти или ввести модель", "year" to "Год выпуска", "engine" to "Двигатель", "catalogNote" to "Запись каталога, не подтверждение совместимости", "ecu" to "Справочные семейства ЭБУ", "unknown" to "Не проверено", "obdScan" to "Стандартная диагностика OBD-II", "scope" to "Читает только стандартные данные двигателя, сохранённые/ожидающие/постоянные коды и поддерживаемые PID.", "start" to "Начать сканирование", "working" to "Выполняется...", "connectFirst" to "Сначала подключите адаптер ELM327.", "scanning" to "Идёт сканирование. Остановите автомобиль безопасно.", "complete" to "Сканирование завершено", "failed" to "Ошибка сканирования", "results" to "Результаты", "dtcs" to "Коды неисправностей", "noCodes" to "Коды не получены.", "live" to "Текущие данные", "warnings" to "Примечания", "reports" to "Сохранённые отчёты", "noReports" to "Отчётов пока нет.", "open" to "Открыть", "share" to "Поделиться", "delete" to "Удалить", "shareReport" to "Поделиться отчётом", "close" to "Закрыть")
        "zh" -> mapOf("disconnected" to "未连接", "permissionDenied" to "蓝牙权限被拒绝", "connecting" to "正在连接...", "connected" to "已连接", "adapter" to "适配器状态", "pairedHelp" to "显示已在 Android 中配对的设备，不搜索附近设备。", "refresh" to "刷新设备", "bluetoothSettings" to "蓝牙设置", "disconnect" to "断开连接", "noDevices" to "没有已配对设备。请先在 Android 设置中配对 ELM327。", "unnamed" to "蓝牙设备", "active" to "已连接", "connect" to "连接", "vehicle" to "车辆信息", "make" to "制造商", "model" to "搜索或输入车型", "year" to "年份", "engine" to "发动机", "catalogNote" to "目录记录，不代表兼容性已验证", "ecu" to "参考 ECU 系列", "unknown" to "未验证", "obdScan" to "通用 OBD-II 动力系统扫描", "scope" to "仅读取标准发动机数据、已存储/待定/永久故障码和支持的 PID。", "start" to "开始扫描", "working" to "正在处理...", "connectFirst" to "请先连接 ELM327 适配器。", "scanning" to "正在扫描，请安全停车。", "complete" to "扫描完成", "failed" to "扫描失败", "results" to "扫描结果", "dtcs" to "故障码", "noCodes" to "未收到故障码。", "live" to "实时数据", "warnings" to "扫描备注", "reports" to "已保存报告", "noReports" to "暂无报告。", "open" to "打开", "share" to "分享", "delete" to "删除", "shareReport" to "分享报告", "close" to "关闭")
        "hi" -> mapOf("disconnected" to "कनेक्ट नहीं है", "permissionDenied" to "ब्लूटूथ अनुमति अस्वीकृत", "connecting" to "कनेक्ट हो रहा है...", "connected" to "कनेक्ट हो गया", "adapter" to "एडाप्टर स्थिति", "pairedHelp" to "Android में पहले से पेयर किए गए डिवाइस दिखाता है। आसपास खोज नहीं करता।", "refresh" to "डिवाइस रीफ़्रेश करें", "bluetoothSettings" to "ब्लूटूथ सेटिंग", "disconnect" to "डिस्कनेक्ट", "noDevices" to "कोई पेयर डिवाइस नहीं। पहले Android सेटिंग में ELM327 पेयर करें।", "unnamed" to "ब्लूटूथ डिवाइस", "active" to "कनेक्टेड", "connect" to "कनेक्ट", "vehicle" to "वाहन विवरण", "make" to "निर्माता", "model" to "मॉडल खोजें या लिखें", "year" to "वर्ष", "engine" to "इंजन", "catalogNote" to "कैटलॉग प्रविष्टि, संगतता का प्रमाण नहीं", "ecu" to "संदर्भ ECU परिवार", "unknown" to "सत्यापित नहीं", "obdScan" to "सामान्य OBD-II इंजन स्कैन", "scope" to "केवल मानक इंजन डेटा, संग्रहीत/लंबित/स्थायी कोड और समर्थित PID पढ़ता है।", "start" to "स्कैन शुरू करें", "working" to "कार्य जारी...", "connectFirst" to "पहले ELM327 एडाप्टर कनेक्ट करें।", "scanning" to "स्कैन चल रहा है। वाहन सुरक्षित रूप से रोकें।", "complete" to "स्कैन पूरा", "failed" to "स्कैन विफल", "results" to "परिणाम", "dtcs" to "त्रुटि कोड", "noCodes" to "कोई कोड प्राप्त नहीं हुआ।", "live" to "लाइव डेटा", "warnings" to "स्कैन नोट्स", "reports" to "सहेजी गई रिपोर्ट", "noReports" to "अभी कोई रिपोर्ट नहीं।", "open" to "खोलें", "share" to "साझा करें", "delete" to "हटाएँ", "shareReport" to "रिपोर्ट साझा करें", "close" to "बंद करें")
        else -> en
    }
    return translations[key] ?: en[key] ?: ar[key] ?: key
}
