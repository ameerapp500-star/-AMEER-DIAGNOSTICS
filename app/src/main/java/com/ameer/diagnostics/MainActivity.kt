package com.ameer.diagnostics

import android.content.Context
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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.ameer.diagnostics.i18n.LanguageCatalog

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val savedLanguage = getSharedPreferences("ameer_settings", Context.MODE_PRIVATE)
            .getString("language", "ar") ?: "ar"
        setContent { AmeerDiagnosticsApp(savedLanguage) }
    }
}

private data class Feature(val title: String, val description: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AmeerDiagnosticsApp(initialLanguage: String) {
    var languageTag by remember { mutableStateOf(LanguageCatalog.normalize(initialLanguage)) }
    var languageMenuExpanded by remember { mutableStateOf(false) }
    val context = androidx.compose.ui.platform.LocalContext.current
    val strings = LanguageCatalog.strings(languageTag)
    val selectedLanguage = LanguageCatalog.language(languageTag)
    val features = listOf(
        Feature(strings.fullScan, strings.fullScanDescription),
        Feature(strings.engineFaults, strings.engineFaultsDescription),
        Feature(strings.liveData, strings.liveDataDescription),
        Feature(strings.vehicleInfo, strings.vehicleInfoDescription),
        Feature(strings.scanHistory, strings.scanHistoryDescription),
        Feature(strings.reports, strings.reportsDescription),
        Feature(strings.absSrs, strings.absSrsDescription),
        Feature(strings.serviceFunctions, strings.serviceFunctionsDescription)
    )

    MaterialTheme {
        androidx.compose.runtime.CompositionLocalProvider(
            LocalLayoutDirection provides if (selectedLanguage.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
        ) {
            Scaffold(topBar = {
                TopAppBar(title = {
                    Column {
                        Text("AMEER DIAGNOSTICS", fontWeight = FontWeight.Bold)
                        Text(strings.appSubtitle, style = MaterialTheme.typography.labelMedium)
                    }
                }, actions = {
                    Column {
                        TextButton(onClick = { languageMenuExpanded = true }) {
                            Text(selectedLanguage.nativeName)
                        }
                        DropdownMenu(
                            expanded = languageMenuExpanded,
                            onDismissRequest = { languageMenuExpanded = false }
                        ) {
                            LanguageCatalog.languages.forEach { language ->
                                DropdownMenuItem(
                                    text = { Text(language.nativeName) },
                                    onClick = {
                                        languageTag = language.tag
                                        languageMenuExpanded = false
                                        context.getSharedPreferences("ameer_settings", Context.MODE_PRIVATE)
                                            .edit().putString("language", language.tag).apply()
                                    }
                                )
                            }
                        }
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
                            Text(strings.connectionTitle, style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(6.dp))
                            Text(strings.disconnected)
                            Text(strings.connectionHelp, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text(strings.toolsTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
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
                        Text(strings.safetyNotice, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
