package com.ameer.diagnostics

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AmeerDiagnosticsApp() }
    }
}

private data class Feature(val title: String, val description: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AmeerDiagnosticsApp() {
    val features = listOf(
        Feature("الفحص الشامل", "فحص الأنظمة المدعومة"),
        Feature("أعطال المحرك", "قراءة رموز OBD-II"),
        Feature("البيانات المباشرة", "RPM والحرارة والحساسات"),
        Feature("معلومات السيارة", "VIN والبروتوكول"),
        Feature("سجل الفحوصات", "حفظ نتائج الفحص"),
        Feature("التقارير", "ملخص فني قابل للمشاركة"),
        Feature("ABS و SRS", "تظهر عند توفر دعم موثوق"),
        Feature("وظائف الصيانة", "تخضع للتحقق والترخيص")
    )

    MaterialTheme {
        Scaffold(topBar = {
            TopAppBar(title = {
                Column {
                    Text("AMEER DIAGNOSTICS", fontWeight = FontWeight.Bold)
                    Text("منصة تشخيص أعطال السيارات", style = MaterialTheme.typography.labelMedium)
                }
            })
        }) { insets ->
            Column(
                modifier = Modifier.fillMaxSize().padding(insets).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text("حالة جهاز الفحص", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(6.dp))
                        Text("غير متصل")
                        Text(
                            "اربط واجهة VCI مدعومة بعد إضافة تعريفها. الاتصال الحقيقي غير مفعّل في هذه النسخة.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text("أدوات التشخيص", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(features) { feature ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(14.dp)) {
                                Text(feature.title, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(5.dp))
                                Text(feature.description, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
                Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = MaterialTheme.shapes.medium) {
                    Text(
                        "وضع آمن: النسخة الحالية لا تمسح الأعطال ولا تنفذ اختبارات تشغيل أو برمجة لوحدات السيارة.",
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}
