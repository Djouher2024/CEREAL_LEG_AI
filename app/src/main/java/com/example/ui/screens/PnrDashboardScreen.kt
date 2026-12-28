package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Dataset
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.export.CsvAndPdfExporter
import com.example.data.model.AgroSite
import com.example.data.model.DataOrigin
import com.example.data.model.DeliverableStatus
import com.example.data.model.ExperimentalTrial
import com.example.data.model.NitrogenRecord
import com.example.data.model.OiacActivity
import com.example.data.model.PnrDeliverable
import com.example.data.model.TrainingWorkshop
import com.example.data.model.WorkshopParticipant
import com.example.ui.components.IntegrityBanner
import com.example.ui.components.MetricCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.DurumAmber
import com.example.ui.theme.OriginMeasuredColor
import com.example.ui.theme.SageLegume
import kotlin.math.roundToInt

@Composable
fun PnrDashboardScreen(
    userEmail: String?,
    sites: List<AgroSite>,
    trials: List<ExperimentalTrial>,
    nitrogenRecords: List<NitrogenRecord>,
    workshops: List<TrainingWorkshop>,
    participants: List<WorkshopParticipant>,
    oiacActivities: List<OiacActivity>,
    deliverables: List<PnrDeliverable>,
    onUpdateDeliverable: (PnrDeliverable, String, Long, String, String, String) -> Unit,
    onLoadExamples: () -> Unit,
    onNavigateToModule: (String) -> Unit,
    onSignOut: () -> Unit,
    onNotice: (String) -> Unit,
) {
    val context = LocalContext.current
    var selectedYear by remember { mutableIntStateOf(1) }
    var expandedCode by remember { mutableStateOf<String?>("L1") }
    var editingDeliverable by remember { mutableStateOf<PnrDeliverable?>(null) }

    val displayDeliverables = remember(deliverables) {
        if (deliverables.isNotEmpty()) deliverables.sortedBy { it.code }
        else PnrDeliverable.officialTemplates()
    }
    val measuredTrials = trials.count { it.dataOrigin == DataOrigin.MEASURED.name }
    val trainedCount = participants.count { it.attended }
    val globalProgress = if (displayDeliverables.isNotEmpty()) {
        displayDeliverables.map { it.progressPct }.average().roundToInt()
    } else 0

    val pdfReportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null) {
            CsvAndPdfExporter.writePnrAnnualReportPdf(
                context = context,
                uri = uri,
                deliverables = displayDeliverables,
                sitesCount = sites.size,
                trialsCount = trials.size,
                measuredTrialsCount = measuredTrials,
                workshopsCount = workshops.size,
                trainedCount = trainedCount
            ).onSuccess {
                onNotice("Rapport annuel PNR exporté en PDF.")
            }.onFailure { err ->
                onNotice("Échec export PDF : ${err.localizedMessage}")
            }
        }
    }

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hero_cereal_legume_1798480897437)
    } else null

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "CEREAL-LEG AI",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = userEmail ?: "Espace chercheur PNR",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onSignOut,
                    modifier = Modifier.testTag("sign_out_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = "Se déconnecter",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 8.5f)
                    .clip(RoundedCornerShape(22.dp))
            ) {
                AsyncImage(
                    model = R.drawable.img_hero_cereal_legume_1798480897437,
                    contentDescription = "Bandeau du projet PNR CEREAL-LEG AI",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Black.copy(alpha = 0.15f), DeepEmerald.copy(alpha = 0.9f))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    StatusPill(
                        text = "PNR SÉCURITÉ ALIMENTAIRE • 36 MOIS",
                        color = DeepEmerald,
                        bgColor = DurumAmber
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Optimisation des rotations céréales–légumineuses par l'IA",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { (globalProgress / 100f).coerceIn(0f, 1f) },
                        color = DurumAmber,
                        trackColor = Color.White.copy(alpha = 0.28f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Avancement global déclaré des 5 livrables : $globalProgress %",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                }
            }
        }

        // Integrity Banner
        item {
            IntegrityBanner(
                text = "Rigueur scientifique : les observations mesurées, indicateurs calculés et estimations sont strictement séparés. Aucun modèle IA ni objectif -20 à -40 % N n'est déclaré acquis avant validation terrain.",
                icon = Icons.Rounded.Verified,
                tint = SageLegume
            )
        }

        // Live KPI Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricCard(
                        label = "Sites pilotes",
                        value = sites.size.toString(),
                        unit = "sites",
                        subtitle = "${sites.map { it.zone }.distinct().size}/4 étages couverts",
                        accentColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        label = "Essais (L1)",
                        value = trials.size.toString(),
                        unit = "parcelles",
                        subtitle = "$measuredTrials mesuré(s)",
                        accentColor = OriginMeasuredColor,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricCard(
                        label = "Bilans azote (L3)",
                        value = nitrogenRecords.size.toString(),
                        unit = "essais N",
                        subtitle = "Cible : -20 à -40 %",
                        accentColor = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        label = "Transfert & OIAC",
                        value = trainedCount.toString(),
                        unit = "formés",
                        subtitle = "${workshops.size} ateliers • ${oiacActivities.size} OIAC",
                        accentColor = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Quick Actions
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilledTonalButton(
                    onClick = { pdfReportLauncher.launch("CEREAL_LEG_AI_Rapport_PNR.pdf") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("export_pnr_pdf_button")
                ) {
                    Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Rapport PDF", maxLines = 1)
                }
                OutlinedButton(
                    onClick = onLoadExamples,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("load_examples_button")
                ) {
                    Icon(Icons.Rounded.Dataset, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Exemples (EST)", maxLines = 1)
                }
            }
        }

        // 36-Month Roadmap
        item {
            SectionHeader(
                title = "Organisation temporelle (36 mois)",
                subtitle = "Plan de recherche Année 1 à Année 3"
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(1, 2, 3).forEach { year ->
                    FilterChip(
                        selected = selectedYear == year,
                        onClick = { selectedYear = year },
                        label = { Text("Année $year") },
                        modifier = Modifier.testTag("roadmap_year_$year")
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                val milestones = when (selectedYear) {
                    1 -> listOf(
                        "Architecture & prototype CEREAL-LEG AI",
                        "Installation des essais pilotes (4 étages bioclimatiques)",
                        "État initial des sols (analyses physico-chimiques & biologiques)",
                        "Première campagne agricole et harmonisation historique"
                    )
                    2 -> listOf(
                        "Deuxième campagne & acquisition terrain continue",
                        "Analyse des effets rotations sur la fertilité des sols",
                        "Intégration Sentinel-1 / Sentinel-2 (NDVI, EVI, NDMI)",
                        "Développement des modèles Random Forest, XGBoost, ANN et SHAP"
                    )
                    else -> listOf(
                        "Troisième campagne & validation indépendante des modèles",
                        "Validation de l'optimisation azotée (objectif -20 à -40 %)",
                        "Publication des 4 guides techniques territorialisés PDF",
                        "Ateliers de formation agriculteurs/techniciens & bilan OIAC"
                    )
                }
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    milestones.forEach { m ->
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(16.dp)
                            )
                            Text(m, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        // 5 Mandatory PNR Deliverables
        item {
            SectionHeader(
                title = "Les 5 livrables obligatoires PNR",
                subtitle = "Suivi des objectifs, résultats et pièces justificatives"
            )
        }

        items(displayDeliverables, key = { it.code }) { deliv ->
            val isExpanded = expandedCode == deliv.code
            val statusColor = when (deliv.deliverableStatus) {
                DeliverableStatus.ATTEINT -> OriginMeasuredColor
                DeliverableStatus.EN_VALIDATION -> MaterialTheme.colorScheme.secondary
                DeliverableStatus.EN_COURS -> MaterialTheme.colorScheme.primary
                DeliverableStatus.NON_DEMARRE -> MaterialTheme.colorScheme.outline
            }
            val moduleRoute = when (deliv.code) {
                "L1" -> "field"
                "L2" -> "ai_dss"
                "L3" -> "gis_nitrogen"
                "L4", "L5" -> "guidelines_transfer"
                else -> "dashboard"
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expandedCode = if (isExpanded) null else deliv.code },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            StatusPill(
                                text = deliv.code,
                                color = Color.White,
                                bgColor = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = deliv.title,
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Icon(
                            imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = "Déplier le livrable",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatusPill(text = deliv.deliverableStatus.labelFr, color = statusColor)
                        Text(
                            text = "Cible A${deliv.targetYear} • ${deliv.progressPct} %",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { (deliv.progressPct / 100f).coerceIn(0f, 1f) },
                        color = statusColor,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                    AnimatedVisibility(visible = isExpanded) {
                        Column(
                            modifier = Modifier.padding(top = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            DetailLine("Objectif", deliv.objective)
                            DetailLine("Indicateurs", deliv.kpiSummary)
                            DetailLine("Activités réalisées", deliv.activitiesDone)
                            DetailLine("Résultats obtenus", deliv.resultsObtained)
                            DetailLine("Pièces justificatives", deliv.evidenceNotes)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { editingDeliverable = deliv },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("edit_deliv_${deliv.code}")
                                ) {
                                    Icon(Icons.Rounded.Edit, null, Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Mettre à jour")
                                }
                                Button(
                                    onClick = { onNavigateToModule(moduleRoute) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("open_deliv_${deliv.code}")
                                ) {
                                    Text("Ouvrir")
                                    Spacer(Modifier.width(4.dp))
                                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }

    editingDeliverable?.let { target ->
        EditDeliverableDialog(
            deliverable = target,
            onDismiss = { editingDeliverable = null },
            onSave = { status, progress, activities, results, evidence ->
                onUpdateDeliverable(target, status, progress, activities, results, evidence)
                editingDeliverable = null
            }
        )
    }
}

@Composable
private fun DetailLine(label: String, content: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = content.ifBlank { "Non renseigné" },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun EditDeliverableDialog(
    deliverable: PnrDeliverable,
    onDismiss: () -> Unit,
    onSave: (String, Long, String, String, String) -> Unit
) {
    var status by remember { mutableStateOf(deliverable.deliverableStatus) }
    var progress by remember { mutableStateOf(deliverable.progressPct.toFloat()) }
    var activities by remember { mutableStateOf(deliverable.activitiesDone) }
    var results by remember { mutableStateOf(deliverable.resultsObtained) }
    var evidence by remember { mutableStateOf(deliverable.evidenceNotes) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Suivi ${deliverable.code} — ${deliverable.title}") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Statut", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DeliverableStatus.entries.forEach { st ->
                        FilterChip(
                            selected = status == st,
                            onClick = { status = st },
                            label = { Text(st.labelFr, maxLines = 1) }
                        )
                    }
                }
                Text(
                    "Avancement : ${progress.roundToInt()} %",
                    style = MaterialTheme.typography.labelMedium
                )
                Slider(
                    value = progress,
                    onValueChange = { progress = it },
                    valueRange = 0f..100f
                )
                OutlinedTextField(
                    value = activities,
                    onValueChange = { activities = it },
                    label = { Text("Activités réalisées") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = results,
                    onValueChange = { results = it },
                    label = { Text("Résultats obtenus") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = evidence,
                    onValueChange = { evidence = it },
                    label = { Text("Pièces justificatives") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(status.name, progress.roundToInt().toLong(), activities, results, evidence)
                },
                modifier = Modifier.testTag("save_deliverable_button")
            ) {
                Icon(Icons.Rounded.AddCircleOutline, null, Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Enregistrer")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuler") }
        }
    )
}
