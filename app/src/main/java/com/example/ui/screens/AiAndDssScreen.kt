package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.BioclimaticZone
import com.example.data.model.CropRotation
import com.example.data.model.DataOrigin
import com.example.data.model.DssAnalysisLog
import com.example.data.model.ExperimentalTrial
import com.example.data.model.NitrogenRecord
import com.example.data.model.SystemType
import com.example.data.remote.FastApiPingResult
import com.example.ui.components.IntegrityBanner
import com.example.ui.components.MetricCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.ZoneChip
import com.example.ui.theme.DataMonoFontFamily
import com.example.ui.theme.OriginEstimatedColor
import com.example.ui.theme.OriginMeasuredColor
import com.example.ui.viewmodel.AiStreamState
import java.util.Locale

@Composable
fun AiAndDssScreen(
    trials: List<ExperimentalTrial>,
    rotations: List<CropRotation>,
    nitrogenRecords: List<NitrogenRecord>,
    dssLogs: List<DssAnalysisLog>,
    dssAiState: AiStreamState,
    fastApiUrl: String,
    fastApiStatus: FastApiPingResult?,
    isPingingFastApi: Boolean,
    onFastApiUrlChange: (String) -> Unit,
    onTestFastApi: () -> Unit,
    onRunDeepDss: (
        zone: BioclimaticZone,
        soilTexture: String,
        soilOmPct: Double,
        soilPh: Double,
        rainfallMm: Double,
        rotationSummary: String,
        systemType: SystemType,
        targetNReductionPct: Double,
    ) -> Unit,
) {
    var activeTab by remember { mutableIntStateOf(0) }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Text(
                text = "IA Prédictive (L2) & DSS",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Modèles ML, connecteur FastAPI et raisonnement gemini-4-carbon (HIGH)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        PrimaryTabRow(selectedTabIndex = activeTab) {
            Tab(
                selected = activeTab == 0,
                onClick = { activeTab = 0 },
                text = { Text("Moteur IA (L2)") },
                modifier = Modifier.testTag("tab_ai_engine")
            )
            Tab(
                selected = activeTab == 1,
                onClick = { activeTab = 1 },
                text = { Text("DSS (HIGH)") },
                modifier = Modifier.testTag("tab_dss")
            )
        }

        when (activeTab) {
            0 -> AiPredictionEngineTab(
                trials = trials,
                fastApiUrl = fastApiUrl,
                fastApiStatus = fastApiStatus,
                isPinging = isPingingFastApi,
                onUrlChange = onFastApiUrlChange,
                onTestClick = onTestFastApi
            )
            1 -> DecisionSupportTab(
                rotations = rotations,
                dssLogs = dssLogs,
                aiState = dssAiState,
                onRunAnalysis = onRunDeepDss
            )
        }
    }
}

@Composable
private fun AiPredictionEngineTab(
    trials: List<ExperimentalTrial>,
    fastApiUrl: String,
    fastApiStatus: FastApiPingResult?,
    isPinging: Boolean,
    onUrlChange: (String) -> Unit,
    onTestClick: () -> Unit,
) {
    val measuredCount = trials.count { it.dataOrigin == DataOrigin.MEASURED.name }

    val models = listOf(
        ModelSpec("Random Forest", "Rendement, biomasse, fertilité, bilan N", "Non entraîné"),
        ModelSpec("XGBoost", "Rendement céréalier, NUE, besoins N minéral", "Non entraîné"),
        ModelSpec("ANN (Réseaux de neurones)", "Relations non linéaires climat–sol–NDVI", "Non entraîné"),
        ModelSpec("Modèles mixtes", "Effets aléatoires site / campagne / bloc", "Non entraîné"),
        ModelSpec("SHAP (Explicabilité)", "Contribution marginale de chaque variable", "En attente modèle"),
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            IntegrityBanner(
                text = "Aucun modèle ML n'est déclaré opérationnel avant son entraînement et sa validation indépendante sur des données expérimentales réelles. Les métriques R², RMSE et MAE restent volontairement à « — ».",
                icon = Icons.Rounded.WarningAmber,
                tint = OriginEstimatedColor
            )
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricCard(
                    label = "Jeux mesurés",
                    value = measuredCount.toString(),
                    unit = "lignes",
                    subtitle = if (measuredCount < 30) "Insuffisant pour ML" else "Prêt pour test pilote",
                    accentColor = if (measuredCount < 30) OriginEstimatedColor else OriginMeasuredColor,
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    label = "Validation R²",
                    value = "—",
                    unit = "",
                    subtitle = "RMSE: — • MAE: —",
                    accentColor = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.CloudSync, null, tint = MaterialTheme.colorScheme.primary)
                        Text("Connecteur Backend Python / FastAPI", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        text = "Connectez votre serveur FastAPI hébergeant scikit-learn, XGBoost, PyTorch et SHAP (endpoints attendus : GET /health, POST /train, POST /predict, POST /shap).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = fastApiUrl,
                        onValueChange = onUrlChange,
                        label = { Text("URL serveur FastAPI (ex: https://api.cereal-leg.dz)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedButton(
                        onClick = onTestClick,
                        enabled = !isPinging,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("test_fastapi_button")
                    ) {
                        if (isPinging) {
                            CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                        }
                        Text("Tester la connexion /health")
                    }
                    fastApiStatus?.let { res ->
                        StatusPill(
                            text = res.message,
                            color = if (res.reachable) OriginMeasuredColor else MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }

        item {
            SectionHeader(
                title = "Pipeline des modèles préparés",
                subtitle = "Variables : sol, climat, rotation, NPK, irrigation, NDVI/EVI/NDMI"
            )
        }

        items(models) { m ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(m.name, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                        StatusPill(m.status, OriginEstimatedColor)
                    }
                    Text("Cibles : ${m.targets}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = "R² : —   |   RMSE : —   |   MAE : —   |   SHAP : en attente",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = DataMonoFontFamily),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

private data class ModelSpec(val name: String, val targets: String, val status: String)

@Composable
private fun DecisionSupportTab(
    rotations: List<CropRotation>,
    dssLogs: List<DssAnalysisLog>,
    aiState: AiStreamState,
    onRunAnalysis: (
        zone: BioclimaticZone,
        soilTexture: String,
        soilOmPct: Double,
        soilPh: Double,
        rainfallMm: Double,
        rotationSummary: String,
        systemType: SystemType,
        targetNReductionPct: Double,
    ) -> Unit,
) {
    var zone by remember { mutableStateOf(BioclimaticZone.SEMI_ARIDE) }
    var soilTexture by remember { mutableStateOf("Limono-argilo-calcaire") }
    var soilOm by remember { mutableStateOf("1.30") }
    var soilPh by remember { mutableStateOf("7.9") }
    var rainfall by remember { mutableStateOf("400") }
    var system by remember { mutableStateOf(SystemType.CEREALE_LEGUMINEUSE) }
    var rotationText by remember {
        mutableStateOf(rotations.firstOrNull()?.crops?.joinToString(" → ") ?: "Blé dur → Pois chiche → Orge")
    }
    var nReductionSlider by remember { mutableFloatStateOf(25f) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            IntegrityBanner(
                text = "Raisonnement avancé propulsé par gemini-4-carbon (ThinkingLevel.HIGH) via Firebase AI Logic. Analyse exploratoire : vérifiez toujours les limites et validez sur parcelles pilotes.",
                icon = Icons.Rounded.Psychology,
                tint = MaterialTheme.colorScheme.primary
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Paramètres du scénario", style = MaterialTheme.typography.titleMedium)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        BioclimaticZone.entries.forEach { z ->
                            FilterChip(selected = zone == z, onClick = { zone = z }, label = { Text(z.labelFr) })
                        }
                    }
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SystemType.entries.forEach { s ->
                            FilterChip(selected = system == s, onClick = { system = s }, label = { Text(s.shortLabel) })
                        }
                    }
                    OutlinedTextField(
                        value = rotationText,
                        onValueChange = { rotationText = it },
                        label = { Text("Rotation étudiée (3–5 ans)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = soilTexture,
                        onValueChange = { soilTexture = it },
                        label = { Text("Texture du sol") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = soilOm, onValueChange = { soilOm = it }, label = { Text("MO (%)") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = soilPh, onValueChange = { soilPh = it }, label = { Text("pH") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = rainfall, onValueChange = { rainfall = it }, label = { Text("Pluie mm") }, modifier = Modifier.weight(1f))
                    }
                    Text(
                        text = String.format(Locale.US, "Hypothèse de réduction d'azote testée : -%.0f %%", nReductionSlider),
                        style = MaterialTheme.typography.labelMedium
                    )
                    Slider(
                        value = nReductionSlider,
                        onValueChange = { nReductionSlider = it },
                        valueRange = 0f..50f
                    )
                    Button(
                        onClick = {
                            onRunAnalysis(
                                zone,
                                soilTexture.ifBlank { "Limono-argileux" },
                                soilOm.replace(',', '.').toDoubleOrNull() ?: 1.3,
                                soilPh.replace(',', '.').toDoubleOrNull() ?: 7.8,
                                rainfall.replace(',', '.').toDoubleOrNull() ?: 400.0,
                                rotationText.ifBlank { "Blé dur → Pois chiche → Orge" },
                                system,
                                nReductionSlider.toDouble()
                            )
                        },
                        enabled = aiState !is AiStreamState.Loading && aiState !is AiStreamState.Streaming,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("run_dss_analysis_button")
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Analyser avec gemini-4-carbon (HIGH)")
                    }
                }
            }
        }

        // Streaming / Result output card
        if (aiState !is AiStreamState.Idle) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Résultat d'aide à la décision", style = MaterialTheme.typography.titleMedium)
                            StatusPill("gemini-4-carbon • HIGH", MaterialTheme.colorScheme.primary)
                        }
                        when (aiState) {
                            is AiStreamState.Loading -> {
                                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                                Text(
                                    "Réflexion scientifique approfondie en cours…",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            is AiStreamState.Streaming -> {
                                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                                Text(aiState.text, style = MaterialTheme.typography.bodySmall)
                            }
                            is AiStreamState.Success -> {
                                Text(aiState.text, style = MaterialTheme.typography.bodySmall)
                                StatusPill("Enregistré dans le journal de traçabilité", OriginMeasuredColor)
                            }
                            is AiStreamState.Error -> {
                                Surface(
                                    color = MaterialTheme.colorScheme.errorContainer,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = aiState.message,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }
                            AiStreamState.Idle -> Unit
                        }
                    }
                }
            }
        }

        // Traceability Log
        if (dssLogs.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Journal traçable DSS (${dssLogs.size})",
                    subtitle = "Analyses sauvegardées dans Firestore"
                )
            }
            items(dssLogs, key = { it.id }) { log ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.History, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                            Text(log.scenarioTitle, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                            ZoneChip(log.bioclimaticZone)
                        }
                        Text("Rotation : ${log.rotationName}", style = MaterialTheme.typography.bodySmall)
                        Text("Modèle : ${log.modelUsed} • ${log.validationQuality}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Text("Incertitude : ${log.uncertaintySummary}", style = MaterialTheme.typography.labelSmall, color = OriginEstimatedColor)
                        Text("Données : ${log.dataUsedSummary}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 3)
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}
