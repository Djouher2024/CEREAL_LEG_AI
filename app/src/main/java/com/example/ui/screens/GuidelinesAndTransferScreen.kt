package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.export.CsvAndPdfExporter
import com.example.data.model.BioclimaticZone
import com.example.data.model.DataOrigin
import com.example.data.model.ExperimentalTrial
import com.example.data.model.NitrogenRecord
import com.example.data.model.OiacActivity
import com.example.data.model.OiacStatus
import com.example.data.model.ParticipantRole
import com.example.data.model.TrainingWorkshop
import com.example.data.model.ValidationStatus
import com.example.data.model.WorkshopParticipant
import com.example.data.model.WorkshopStatus
import com.example.ui.components.EmptyScientificCard
import com.example.ui.components.IntegrityBanner
import com.example.ui.components.MetricCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.ZoneChip
import com.example.ui.theme.OriginEstimatedColor
import com.example.ui.theme.OriginMeasuredColor
import com.example.ui.viewmodel.AiStreamState
import java.util.Locale

@Composable
fun GuidelinesAndTransferScreen(
    trials: List<ExperimentalTrial>,
    nitrogenRecords: List<NitrogenRecord>,
    workshops: List<TrainingWorkshop>,
    participants: List<WorkshopParticipant>,
    oiacActivities: List<OiacActivity>,
    guideDraftState: Map<BioclimaticZone, AiStreamState>,
    onGenerateGuideDraft: (BioclimaticZone) -> Unit,
    onAddWorkshop: (TrainingWorkshop) -> Unit,
    onDeleteWorkshop: (String) -> Unit,
    onAddParticipant: (WorkshopParticipant) -> Unit,
    onToggleAttendance: (String, Boolean) -> Unit,
    onDeleteParticipant: (String) -> Unit,
    onAddOiacActivity: (OiacActivity) -> Unit,
    onDeleteOiacActivity: (String) -> Unit,
    onNotice: (String) -> Unit,
) {
    var activeTab by remember { mutableIntStateOf(0) }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Text(
                text = "Guides (L4) & Transfert (L5)",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Guides PDF territorialisés, formations et partenariat OIAC",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        PrimaryTabRow(selectedTabIndex = activeTab) {
            Tab(
                selected = activeTab == 0,
                onClick = { activeTab = 0 },
                text = { Text("Guides (L4)") },
                modifier = Modifier.testTag("tab_guides")
            )
            Tab(
                selected = activeTab == 1,
                onClick = { activeTab = 1 },
                text = { Text("Formation") },
                modifier = Modifier.testTag("tab_training")
            )
            Tab(
                selected = activeTab == 2,
                onClick = { activeTab = 2 },
                text = { Text("OIAC") },
                modifier = Modifier.testTag("tab_oiac")
            )
        }

        when (activeTab) {
            0 -> TechnicalGuidelinesTab(
                trials = trials,
                nitrogenRecords = nitrogenRecords,
                draftMap = guideDraftState,
                onGenerateDraft = onGenerateGuideDraft,
                onNotice = onNotice
            )
            1 -> TrainingTab(
                workshops = workshops,
                participants = participants,
                onAddWorkshop = onAddWorkshop,
                onDeleteWorkshop = onDeleteWorkshop,
                onAddParticipant = onAddParticipant,
                onToggleAttendance = onToggleAttendance,
                onDeleteParticipant = onDeleteParticipant,
                onNotice = onNotice
            )
            2 -> OiacPartnerTab(
                activities = oiacActivities,
                onAdd = onAddOiacActivity,
                onDelete = onDeleteOiacActivity
            )
        }
    }
}

@Composable
private fun TechnicalGuidelinesTab(
    trials: List<ExperimentalTrial>,
    nitrogenRecords: List<NitrogenRecord>,
    draftMap: Map<BioclimaticZone, AiStreamState>,
    onGenerateDraft: (BioclimaticZone) -> Unit,
    onNotice: (String) -> Unit,
) {
    val context = LocalContext.current
    var selectedZone by remember { mutableStateOf(BioclimaticZone.SEMI_ARIDE) }
    val draftState = draftMap[selectedZone] ?: AiStreamState.Idle
    val draftText = when (draftState) {
        is AiStreamState.Success -> draftState.text
        is AiStreamState.Streaming -> draftState.text
        else -> null
    }

    val pdfLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null) {
            CsvAndPdfExporter.writeBioclimaticGuidePdf(
                context = context,
                uri = uri,
                zone = selectedZone,
                trials = trials,
                nitrogenRecords = nitrogenRecords,
                draftAiText = draftText
            ).onSuccess {
                onNotice("Guide technique PDF (${selectedZone.labelFr}) exporté.")
            }.onFailure {
                onNotice("Erreur export PDF : ${it.localizedMessage}")
            }
        }
    }

    val zoneTrials = trials.filter { it.zone == selectedZone.name }
    val validatedCount = zoneTrials.count {
        it.dataOrigin == DataOrigin.MEASURED.name && it.validationStatus == ValidationStatus.VALIDE.name
    }
    val zoneMeasuredN = nitrogenRecords.filter {
        it.zone == selectedZone.name && it.dataOrigin == DataOrigin.MEASURED.name
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BioclimaticZone.entries.forEach { z ->
                    FilterChip(
                        selected = selectedZone == z,
                        onClick = { selectedZone = z },
                        label = { Text(z.labelFr) },
                        modifier = Modifier.testTag("guide_zone_${z.name}")
                    )
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, selectedZone.color.copy(alpha = 0.45f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.MenuBook, null, tint = selectedZone.color)
                        Text(
                            "Guide technique : Étage ${selectedZone.labelFr}",
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ZoneChip(selectedZone)
                        StatusPill(selectedZone.rainfallRange, MaterialTheme.colorScheme.primary)
                    }
                    Text("Wilayas représentatives : ${selectedZone.representativeWilayas}", style = MaterialTheme.typography.bodySmall)
                    Text("Sols typiques : ${selectedZone.typicalSoil}", style = MaterialTheme.typography.bodySmall)
                    Text("Contrainte majeure : ${selectedZone.mainConstraint}", style = MaterialTheme.typography.bodySmall, color = selectedZone.color)
                    Text("Céréales : ${selectedZone.recommendedCereals.joinToString(", ")}", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium))
                    Text("Légumineuses : ${selectedZone.recommendedLegumes.joinToString(", ")}", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium))
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricCard(
                    label = "Essais validés",
                    value = "$validatedCount/${zoneTrials.size}",
                    subtitle = "Mesurés & validés",
                    accentColor = selectedZone.color,
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    label = "Bilans N mesurés",
                    value = zoneMeasuredN.size.toString(),
                    subtitle = if (zoneMeasuredN.isEmpty()) "Cible non acquise" else String.format(Locale.US, "Moy %.1f %%", zoneMeasuredN.map { it.reductionPct }.average()),
                    accentColor = if (zoneMeasuredN.isEmpty()) OriginEstimatedColor else OriginMeasuredColor,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { pdfLauncher.launch("Guide_CEREAL_LEG_${selectedZone.name}.pdf") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("export_guide_pdf_button")
                ) {
                    Icon(Icons.Rounded.PictureAsPdf, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Exporter PDF")
                }
                FilledTonalButton(
                    onClick = { onGenerateDraft(selectedZone) },
                    enabled = draftState !is AiStreamState.Loading && draftState !is AiStreamState.Streaming,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("draft_guide_ai_button")
                ) {
                    Icon(Icons.Rounded.AutoAwesome, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Brouillon IA")
                }
            }
        }

        if (draftState !is AiStreamState.Idle) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        StatusPill("Brouillon IA (HIGH) — À valider scientifiquement", OriginEstimatedColor)
                        when (draftState) {
                            is AiStreamState.Loading -> LinearProgressIndicator(Modifier.fillMaxWidth())
                            is AiStreamState.Streaming -> {
                                LinearProgressIndicator(Modifier.fillMaxWidth())
                                Text(draftState.text, style = MaterialTheme.typography.bodySmall)
                            }
                            is AiStreamState.Success -> Text(draftState.text, style = MaterialTheme.typography.bodySmall)
                            is AiStreamState.Error -> Text(draftState.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                            AiStreamState.Idle -> Unit
                        }
                    }
                }
            }
        }

        item {
            IntegrityBanner(
                text = "Limites : toute prescription technique doit s'appuyer sur des résultats pluriannuels validés (Année 3). Tant que les essais restent insuffisants, le PDF est marqué « Cadre méthodologique »."
            )
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun TrainingTab(
    workshops: List<TrainingWorkshop>,
    participants: List<WorkshopParticipant>,
    onAddWorkshop: (TrainingWorkshop) -> Unit,
    onDeleteWorkshop: (String) -> Unit,
    onAddParticipant: (WorkshopParticipant) -> Unit,
    onToggleAttendance: (String, Boolean) -> Unit,
    onDeleteParticipant: (String) -> Unit,
    onNotice: (String) -> Unit,
) {
    val context = LocalContext.current
    var showAddWorkshop by remember { mutableStateOf(false) }
    var addParticipantFor by remember { mutableStateOf<TrainingWorkshop?>(null) }
    var pendingPdfWorkshop by remember { mutableStateOf<TrainingWorkshop?>(null) }

    val workshopPdfLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        val ws = pendingPdfWorkshop
        if (uri != null && ws != null) {
            CsvAndPdfExporter.writeWorkshopReportPdf(context, uri, ws, participants)
                .onSuccess { onNotice("Feuille de présence & rapport PDF exportés.") }
                .onFailure { onNotice("Erreur PDF : ${it.localizedMessage}") }
        }
    }

    val farmersCount = participants.count { it.roleType == ParticipantRole.AGRICULTEUR.name && it.attended }
    val techCount = participants.count { it.roleType == ParticipantRole.TECHNICIEN.name && it.attended }
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_training_workshop_1798480897986)
    } else null

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            AsyncImage(
                model = R.drawable.img_training_workshop_1798480897986,
                contentDescription = "Atelier de formation terrain avec agriculteurs et techniciens",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 8.5f)
                    .clip(RoundedCornerShape(18.dp))
            )
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricCard("Ateliers", workshops.size.toString(), "", "Livrable 5", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                MetricCard("Agriculteurs", farmersCount.toString(), "prés.", "Formés", OriginMeasuredColor, Modifier.weight(1f))
                MetricCard("Techniciens", techCount.toString(), "prés.", "Formés", MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
            }
        }

        item {
            SectionHeader(
                title = "Ateliers & listes de présence",
                subtitle = "Suivi des thèmes, participants et évaluations /20",
                actionLabel = "+ Atelier",
                onAction = { showAddWorkshop = true }
            )
        }

        if (workshops.isEmpty()) {
            item {
                EmptyScientificCard(
                    title = "Aucun atelier enregistré",
                    message = "Planifiez vos ateliers terrain, inscrivez agriculteurs et techniciens, saisissez les évaluations et générez les listes de présence PDF.",
                    icon = Icons.Rounded.Groups,
                    actionLabel = "Créer un atelier",
                    onAction = { showAddWorkshop = true }
                )
            }
        } else {
            items(workshops, key = { it.id }) { ws ->
                val wsParts = participants.filter { it.workshopId == ws.id }
                val avgScore = wsParts.mapNotNull { it.assessmentScore }.takeIf { it.isNotEmpty() }?.average()
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ws.title, style = MaterialTheme.typography.titleMedium)
                                Text("${ws.dateStr} • ${ws.wilaya} • ${ws.trainer}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { onDeleteWorkshop(ws.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Supprimer atelier")
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            ZoneChip(ws.bioclimaticZone)
                            StatusPill(ws.workshopStatus.labelFr, MaterialTheme.colorScheme.primary)
                            avgScore?.let {
                                StatusPill(String.format(Locale.US, "Moy %.1f/20", it), OriginMeasuredColor)
                            }
                        }
                        Text("Thème : ${ws.theme}", style = MaterialTheme.typography.bodySmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { addParticipantFor = ws },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.PersonAdd, null, Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Participant (${wsParts.size})")
                            }
                            FilledTonalButton(
                                onClick = {
                                    pendingPdfWorkshop = ws
                                    val safeDate = ws.dateStr.replace(Regex("[^a-zA-Z0-9_-]"), "_")
                                    val safeWilaya = ws.wilaya.replace(Regex("[^a-zA-Z0-9_-]"), "_")
                                    workshopPdfLauncher.launch("Presence_${safeDate}_${safeWilaya}.pdf")
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.PictureAsPdf, null, Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Rapport PDF")
                            }
                        }
                        if (wsParts.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                wsParts.forEach { p ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Checkbox(
                                            checked = p.attended,
                                            onCheckedChange = { onToggleAttendance(p.id, it) }
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(p.fullName, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium))
                                            Text(
                                                "${p.role.labelFr} • ${p.organization}" + (p.assessmentScore?.let { String.format(Locale.US, " • %.1f/20", it) } ?: ""),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(onClick = { onDeleteParticipant(p.id) }) {
                                            Icon(Icons.Rounded.DeleteOutline, "Retirer participant", Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }

    if (showAddWorkshop) {
        AddWorkshopDialog(
            onDismiss = { showAddWorkshop = false },
            onSave = {
                onAddWorkshop(it)
                showAddWorkshop = false
            }
        )
    }

    addParticipantFor?.let { ws ->
        AddParticipantDialog(
            workshopId = ws.id,
            workshopTitle = ws.title,
            onDismiss = { addParticipantFor = null },
            onSave = {
                onAddParticipant(it)
                addParticipantFor = null
            }
        )
    }
}

@Composable
private fun OiacPartnerTab(
    activities: List<OiacActivity>,
    onAdd: (OiacActivity) -> Unit,
    onDelete: (String) -> Unit,
) {
    var showAdd by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Handshake, null, tint = MaterialTheme.colorScheme.primary)
                        Text("Espace partenaire socio-économique — OIAC", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        "Documentation des activités conjointes de démonstration, partage de références techniques, co-organisation d'ateliers et valorisation des acquis PNR.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Button(
                        onClick = { showAdd = true },
                        modifier = Modifier.testTag("add_oiac_button")
                    ) {
                        Icon(Icons.Rounded.Add, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Documenter une activité OIAC")
                    }
                }
            }
        }

        if (activities.isEmpty()) {
            item {
                EmptyScientificCard(
                    title = "Aucune activité OIAC enregistrée",
                    message = "Tracez ici les réunions techniques, essais co-hébergés, journées de démonstration et références documentaires avec l'OIAC.",
                    icon = Icons.Rounded.Handshake,
                    actionLabel = "Ajouter une activité",
                    onAction = { showAdd = true }
                )
            }
        } else {
            items(activities, key = { it.id }) { act ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(act.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                            IconButton(onClick = { onDelete(act.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, "Supprimer")
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StatusPill(act.activityType, MaterialTheme.colorScheme.primary)
                            StatusPill(act.oiacStatus.labelFr, if (act.oiacStatus == OiacStatus.VALIDE) OriginMeasuredColor else MaterialTheme.colorScheme.secondary)
                        }
                        Text("${act.dateStr} • ${act.partnerUnit}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        act.outcomes?.let { Text("Résultats : $it", style = MaterialTheme.typography.bodySmall) }
                        act.evidenceRef?.let { Text("Pièce / Réf. : $it", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary) }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }

    if (showAdd) {
        AddOiacDialog(
            onDismiss = { showAdd = false },
            onSave = {
                onAdd(it)
                showAdd = false
            }
        )
    }
}

@Composable
private fun AddWorkshopDialog(
    onDismiss: () -> Unit,
    onSave: (TrainingWorkshop) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var dateStr by remember { mutableStateOf("2026-04-20") }
    var wilaya by remember { mutableStateOf("Sétif") }
    var zone by remember { mutableStateOf(BioclimaticZone.SEMI_ARIDE) }
    var theme by remember { mutableStateOf("Conduite des rotations céréales–légumineuses") }
    var trainer by remember { mutableStateOf("") }
    var status by remember { mutableStateOf(WorkshopStatus.PLANIFIE) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nouvel atelier (Livrable 5)") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Titre *") }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = dateStr, onValueChange = { dateStr = it }, label = { Text("Date") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = wilaya, onValueChange = { wilaya = it }, label = { Text("Wilaya") }, modifier = Modifier.weight(1f))
                }
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    BioclimaticZone.entries.forEach { z ->
                        FilterChip(selected = zone == z, onClick = { zone = z }, label = { Text(z.labelFr) })
                    }
                }
                OutlinedTextField(value = theme, onValueChange = { theme = it }, label = { Text("Thème abordé") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = trainer, onValueChange = { trainer = it }, label = { Text("Formateur(s)") }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    WorkshopStatus.entries.forEach { st ->
                        FilterChip(selected = status == st, onClick = { status = st }, label = { Text(st.labelFr) })
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (title.isNotBlank()) {
                    onSave(
                        TrainingWorkshop(
                            title = title,
                            dateStr = dateStr.ifBlank { "2026-04-20" },
                            wilaya = wilaya.ifBlank { "Alger" },
                            zone = zone.name,
                            theme = theme.ifBlank { "Transfert agroécologique" },
                            trainer = trainer.ifBlank { "Équipe PNR" },
                            status = status.name
                        )
                    )
                }
            }) { Text("Enregistrer") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Annuler") } }
    )
}

@Composable
private fun AddParticipantDialog(
    workshopId: String,
    workshopTitle: String,
    onDismiss: () -> Unit,
    onSave: (WorkshopParticipant) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var org by remember { mutableStateOf("") }
    var role by remember { mutableStateOf(ParticipantRole.AGRICULTEUR) }
    var score by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Participant — $workshopTitle") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nom complet *") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = org, onValueChange = { org = it }, label = { Text("Organisme / Exploitation") }, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ParticipantRole.entries.forEach { r ->
                        FilterChip(selected = role == r, onClick = { role = r }, label = { Text(r.labelFr) })
                    }
                }
                OutlinedTextField(
                    value = score,
                    onValueChange = { score = it },
                    label = { Text("Évaluation des acquis (/20, optionnel)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                if (name.isNotBlank()) {
                    onSave(
                        WorkshopParticipant(
                            workshopId = workshopId,
                            fullName = name,
                            roleType = role.name,
                            organization = org.ifBlank { "Exploitation locale" },
                            attended = true,
                            assessmentScore = score.replace(',', '.').toDoubleOrNull()?.coerceIn(0.0, 20.0)
                        )
                    )
                }
            }) { Text("Ajouter") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Annuler") } }
    )
}

@Composable
private fun AddOiacDialog(
    onDismiss: () -> Unit,
    onSave: (OiacActivity) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("Journée de démonstration") }
    var dateStr by remember { mutableStateOf("2026-05-10") }
    var unit by remember { mutableStateOf("OIAC") }
    var outcomes by remember { mutableStateOf("") }
    var evidence by remember { mutableStateOf("") }
    var status by remember { mutableStateOf(OiacStatus.PLANIFIE) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Activité partenaire OIAC") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Intitulé *") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = type, onValueChange = { type = it }, label = { Text("Type d'activité") }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = dateStr, onValueChange = { dateStr = it }, label = { Text("Date") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = unit, onValueChange = { unit = it }, label = { Text("Unité") }, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OiacStatus.entries.forEach { s ->
                        FilterChip(selected = status == s, onClick = { status = s }, label = { Text(s.labelFr) })
                    }
                }
                OutlinedTextField(value = outcomes, onValueChange = { outcomes = it }, label = { Text("Résultats / retombées") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = evidence, onValueChange = { evidence = it }, label = { Text("Réf. pièce justificative") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = {
                if (title.isNotBlank()) {
                    onSave(
                        OiacActivity(
                            title = title,
                            activityType = type.ifBlank { "Collaboration" },
                            dateStr = dateStr.ifBlank { "2026-05-10" },
                            partnerUnit = unit.ifBlank { "OIAC" },
                            status = status.name,
                            outcomes = outcomes.takeIf { it.isNotBlank() },
                            evidenceRef = evidence.takeIf { it.isNotBlank() }
                        )
                    )
                }
            }) { Text("Enregistrer") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Annuler") } }
    )
}
