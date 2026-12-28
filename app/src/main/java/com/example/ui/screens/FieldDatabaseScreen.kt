package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddLocationAlt
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Grass
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.export.CsvAndPdfExporter
import com.example.data.model.AgroSite
import com.example.data.model.BioclimaticZone
import com.example.data.model.CropCatalog
import com.example.data.model.CropRotation
import com.example.data.model.DataOrigin
import com.example.data.model.ExperimentalTrial
import com.example.data.model.SystemType
import com.example.data.model.ValidationStatus
import com.example.ui.components.EmptyScientificCard
import com.example.ui.components.IntegrityBanner
import com.example.ui.components.MultiCriteriaTradeoffChart
import com.example.ui.components.ProvenanceBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.SoilBeforeAfterChart
import com.example.ui.components.StatusPill
import com.example.ui.components.ZoneChip
import com.example.ui.theme.DurumAmber
import com.example.ui.theme.ForestEmerald
import com.example.ui.theme.SageLegume
import java.util.Locale

@Composable
fun FieldDatabaseScreen(
    sites: List<AgroSite>,
    trials: List<ExperimentalTrial>,
    rotations: List<CropRotation>,
    onAddSite: (AgroSite) -> Unit,
    onAddTrial: (ExperimentalTrial) -> Unit,
    onUpdateTrialValidation: (String, ValidationStatus) -> Unit,
    onDeleteTrial: (String) -> Unit,
    onImportTrialsCsv: (List<ExperimentalTrial>) -> Unit,
    onAddRotation: (CropRotation) -> Unit,
    onDeleteRotation: (String) -> Unit,
    onNotice: (String) -> Unit,
) {
    val context = LocalContext.current
    var activeTab by remember { mutableIntStateOf(0) }
    var zoneFilter by remember { mutableStateOf<BioclimaticZone?>(null) }
    var showAddTrial by remember { mutableStateOf(false) }
    var showAddSite by remember { mutableStateOf(false) }
    var showAddRotation by remember { mutableStateOf(false) }

    val exportCsvLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            val csv = CsvAndPdfExporter.buildTrialsCsv(trials)
            CsvAndPdfExporter.writeTextToUri(context, uri, csv)
                .onSuccess { onNotice("Essais exportés en CSV (${trials.size} lignes).") }
                .onFailure { onNotice("Erreur export CSV : ${it.localizedMessage}") }
        }
    }

    val importCsvLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            CsvAndPdfExporter.parseTrialsCsv(context, uri)
                .onSuccess { parsed -> onImportTrialsCsv(parsed) }
                .onFailure { onNotice("Erreur lecture CSV : ${it.localizedMessage}") }
        }
    }

    val filteredTrials = remember(trials, zoneFilter) {
        if (zoneFilter == null) trials else trials.filter { it.zone == zoneFilter!!.name }
    }
    val filteredRotations = remember(rotations, zoneFilter) {
        if (zoneFilter == null) rotations else rotations.filter { it.zone == zoneFilter!!.name }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Text(
                text = "Base agroécologique & Livrable 1",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Essais pilotes, rotations 3–5 ans et fertilité des sols",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        PrimaryTabRow(selectedTabIndex = activeTab) {
            Tab(
                selected = activeTab == 0,
                onClick = { activeTab = 0 },
                text = { Text("Essais (L1)") },
                modifier = Modifier.testTag("tab_trials")
            )
            Tab(
                selected = activeTab == 1,
                onClick = { activeTab = 1 },
                text = { Text("Rotations") },
                modifier = Modifier.testTag("tab_rotations")
            )
            Tab(
                selected = activeTab == 2,
                onClick = { activeTab = 2 },
                text = { Text("Sols") },
                modifier = Modifier.testTag("tab_soils")
            )
        }

        // Zone Filter Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = zoneFilter == null,
                onClick = { zoneFilter = null },
                label = { Text("Toutes zones") }
            )
            BioclimaticZone.entries.forEach { z ->
                FilterChip(
                    selected = zoneFilter == z,
                    onClick = { zoneFilter = z },
                    label = { Text(z.labelFr) }
                )
            }
        }

        when (activeTab) {
            0 -> TrialsListTab(
                sites = sites,
                trials = filteredTrials,
                onAddTrialClick = { showAddTrial = true },
                onAddSiteClick = { showAddSite = true },
                onImportCsvClick = { importCsvLauncher.launch(arrayOf("text/*", "application/csv")) },
                onExportCsvClick = { exportCsvLauncher.launch("cereal_leg_essais.csv") },
                onCycleValidation = { trial ->
                    val next = when (trial.validation) {
                        ValidationStatus.EN_ATTENTE -> ValidationStatus.A_VALIDER
                        ValidationStatus.A_VALIDER -> ValidationStatus.VALIDE
                        ValidationStatus.VALIDE -> ValidationStatus.EN_ATTENTE
                    }
                    onUpdateTrialValidation(trial.id, next)
                },
                onDeleteTrial = onDeleteTrial
            )

            1 -> RotationsTab(
                rotations = filteredRotations,
                onAddRotationClick = { showAddRotation = true },
                onDeleteRotation = onDeleteRotation
            )

            2 -> SoilsAssessmentTab(trials = filteredTrials)
        }
    }

    if (showAddSite) {
        AddSiteDialog(
            onDismiss = { showAddSite = false },
            onSave = {
                onAddSite(it)
                showAddSite = false
            }
        )
    }

    if (showAddTrial) {
        AddTrialDialog(
            sites = sites,
            onDismiss = { showAddTrial = false },
            onSave = {
                onAddTrial(it)
                showAddTrial = false
            }
        )
    }

    if (showAddRotation) {
        AddRotationDialog(
            onDismiss = { showAddRotation = false },
            onSave = {
                onAddRotation(it)
                showAddRotation = false
            }
        )
    }
}

@Composable
private fun TrialsListTab(
    sites: List<AgroSite>,
    trials: List<ExperimentalTrial>,
    onAddTrialClick: () -> Unit,
    onAddSiteClick: () -> Unit,
    onImportCsvClick: () -> Unit,
    onExportCsvClick: () -> Unit,
    onCycleValidation: (ExperimentalTrial) -> Unit,
    onDeleteTrial: (String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onAddTrialClick,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("add_trial_button")
                ) {
                    Icon(Icons.Rounded.Add, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Essai")
                }
                FilledTonalButton(
                    onClick = onAddSiteClick,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("add_site_button")
                ) {
                    Icon(Icons.Rounded.AddLocationAlt, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Site (${sites.size})")
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onImportCsvClick,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("import_csv_button")
                ) {
                    Icon(Icons.Rounded.UploadFile, null, Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Importer CSV")
                }
                OutlinedButton(
                    onClick = onExportCsvClick,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("export_csv_button")
                ) {
                    Icon(Icons.Rounded.Download, null, Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Exporter CSV")
                }
            }
        }

        if (trials.isEmpty()) {
            item {
                EmptyScientificCard(
                    title = "Aucun essai enregistré",
                    message = "Ajoutez une parcelle pilote (bloc, répétition, sol avant/après, rendement, NPK) ou importez un fichier CSV structuré.",
                    icon = Icons.Rounded.Science,
                    actionLabel = "Enregistrer un essai",
                    onAction = onAddTrialClick
                )
            }
        } else {
            items(trials, key = { it.id }) { trial ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${trial.siteName} • ${trial.plotCode}/${trial.blockName} R${trial.replication}",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "${trial.campaign} — ${trial.cropSpecies} (${trial.variety})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { onDeleteTrial(trial.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Supprimer essai")
                            }
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.horizontalScroll(rememberScrollState())
                        ) {
                            ZoneChip(trial.bioclimaticZone)
                            ProvenanceBadge(trial.origin)
                            StatusPill(
                                text = trial.system.shortLabel,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            MiniStat("Rendement", String.format(Locale.US, "%.1f q/ha", trial.yieldQha))
                            MiniStat("Biomasse", String.format(Locale.US, "%.1f t/ha", trial.biomassTMsHa))
                            MiniStat("N-P-K", "${trial.nAppliedKgHa.toInt()}-${trial.pAppliedKgHa.toInt()}-${trial.kAppliedKgHa.toInt()}")
                            MiniStat("Irrig.", "${trial.irrigationMm.toInt()} mm")
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = String.format(
                                    Locale.US,
                                    "ΔMO : %+.2f %% • NUE : %.1f kg/kg N",
                                    trial.deltaOm,
                                    trial.calculatedNueKgGrainPerKgN
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                            TextButton(onClick = { onCycleValidation(trial) }) {
                                Text(trial.validation.labelFr)
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun RotationsTab(
    rotations: List<CropRotation>,
    onAddRotationClick: () -> Unit,
    onDeleteRotation: (String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Rotations 3 à 5 ans",
                subtitle = "Comparez monoculture, céréale–légumineuse et rotation diversifiée",
                actionLabel = "+ Créer",
                onAction = onAddRotationClick
            )
            Spacer(modifier = Modifier.height(6.dp))
            IntegrityBanner(
                text = "Les scores multicritères affichent des intervalles d'incertitude (±) et restent indicatifs tant que les essais de terrain ne sont pas validés."
            )
        }
        if (rotations.isEmpty()) {
            item {
                EmptyScientificCard(
                    title = "Aucune rotation enregistrée",
                    message = "Créez des séquences de 3 à 5 ans associant blé dur, blé tendre, orge et légumineuses (pois chiche, lentille, féverole, pois fourrager, vesce).",
                    icon = Icons.Rounded.Autorenew,
                    actionLabel = "Créer une rotation",
                    onAction = onAddRotationClick
                )
            }
        } else {
            items(rotations, key = { it.id }) { rotation ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(rotation.name, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "${rotation.system.labelFr} • ${rotation.years} ans",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { onDeleteRotation(rotation.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Supprimer rotation")
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            ZoneChip(rotation.bioclimaticZone)
                            ProvenanceBadge(rotation.origin)
                            StatusPill(rotation.validation.labelFr, MaterialTheme.colorScheme.secondary)
                        }
                        // Multi-year visual crop timeline strip
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            rotation.crops.forEachIndexed { idx, crop ->
                                val isLeg = CropCatalog.isLegume(crop)
                                val bg = if (isLeg) SageLegume else DurumAmber
                                Surface(
                                    color = bg.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, bg.copy(alpha = 0.5f)),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            "A${idx + 1}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = bg
                                        )
                                        Text(
                                            crop,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                        if (rotation.productivityScore != null) {
                            MultiCriteriaTradeoffChart(rotation = rotation)
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun SoilsAssessmentTab(trials: List<ExperimentalTrial>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Évaluation de la fertilité des sols",
                subtitle = "9 indicateurs physico-chimiques et biologiques suivis"
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DataOrigin.entries.forEach { ProvenanceBadge(it) }
            }
        }

        if (trials.isEmpty()) {
            item {
                EmptyScientificCard(
                    title = "Aucune analyse de sol saisie",
                    message = "Les indicateurs de matière organique, carbone organique, N total/disponible, P, K, pH, salinité, densité apparente et activité biologique apparaîtront dès la saisie d'un essai (L1).",
                    icon = Icons.Rounded.Grass
                )
            }
        } else {
            items(trials, key = { it.id }) { trial ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${trial.siteName} • ${trial.plotCode}", style = MaterialTheme.typography.titleMedium)
                                Text("${trial.campaign} — ${trial.cropSpecies}", style = MaterialTheme.typography.bodySmall)
                            }
                            ProvenanceBadge(trial.origin)
                        }
                        SoilBeforeAfterChart(trial = trial)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            MiniStat("P assim.", "${trial.phosphorusPpm.toInt()} ppm")
                            MiniStat("K échang.", "${trial.potassiumPpm.toInt()} ppm")
                            MiniStat("CE salin.", String.format(Locale.US, "%.2f dS/m", trial.salinityDsM))
                            MiniStat("Densité", String.format(Locale.US, "%.2f", trial.bulkDensity))
                        }
                        Text(
                            text = String.format(Locale.US, "Activité biologique (indice microbiologique) : %.0f / 100 • N disp. %.0f → %.0f mg/kg", trial.bioActivityIndex, trial.availNBefore, trial.availNAfter),
                            style = MaterialTheme.typography.labelSmall,
                            color = ForestEmerald
                        )
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun MiniStat(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            value,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddSiteDialog(
    onDismiss: () -> Unit,
    onSave: (AgroSite) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var wilaya by remember { mutableStateOf("Sétif") }
    var zone by remember { mutableStateOf(BioclimaticZone.SEMI_ARIDE) }
    var lat by remember { mutableStateOf("36.19") }
    var lon by remember { mutableStateOf("5.41") }
    var rain by remember { mutableStateOf("410") }
    var texture by remember { mutableStateOf("Limono-argileux") }
    var origin by remember { mutableStateOf(DataOrigin.MEASURED) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nouveau site pilote") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nom du site *") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = wilaya, onValueChange = { wilaya = it }, label = { Text("Wilaya *") }, modifier = Modifier.fillMaxWidth())
                Text("Étage bioclimatique", style = MaterialTheme.typography.labelMedium)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    BioclimaticZone.entries.forEach { z ->
                        FilterChip(selected = zone == z, onClick = {
                            zone = z
                            lat = z.defaultLat.toString()
                            lon = z.defaultLon.toString()
                        }, label = { Text(z.labelFr) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = lat, onValueChange = { lat = it }, label = { Text("Latitude") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = lon, onValueChange = { lon = it }, label = { Text("Longitude") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = rain, onValueChange = { rain = it }, label = { Text("Pluviométrie (mm/an)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = texture, onValueChange = { texture = it }, label = { Text("Texture du sol") }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    DataOrigin.entries.forEach { o ->
                        FilterChip(selected = origin == o, onClick = { origin = o }, label = { Text(o.badgeShort) })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank() && wilaya.isNotBlank()) {
                        onSave(
                            AgroSite(
                                name = name,
                                wilaya = wilaya,
                                zone = zone.name,
                                latitude = lat.toDoubleOrNull() ?: zone.defaultLat,
                                longitude = lon.toDoubleOrNull() ?: zone.defaultLon,
                                rainfallMm = rain.toDoubleOrNull() ?: 400.0,
                                soilTexture = texture.ifBlank { "Limono-argileux" },
                                dataOrigin = origin.name,
                                sentinelStatus = "Préparé pour API Sentinel-1/2"
                            )
                        )
                    }
                }
            ) { Text("Enregistrer") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Annuler") } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddTrialDialog(
    sites: List<AgroSite>,
    onDismiss: () -> Unit,
    onSave: (ExperimentalTrial) -> Unit
) {
    var siteName by remember { mutableStateOf(sites.firstOrNull()?.name ?: "") }
    var zone by remember { mutableStateOf(sites.firstOrNull()?.bioclimaticZone ?: BioclimaticZone.SEMI_ARIDE) }
    var campaign by remember { mutableStateOf("2025/2026") }
    var plotCode by remember { mutableStateOf("P1") }
    var blockName by remember { mutableStateOf("B1") }
    var rep by remember { mutableStateOf("1") }
    var system by remember { mutableStateOf(SystemType.CEREALE_LEGUMINEUSE) }
    var crop by remember { mutableStateOf(CropCatalog.allCrops.first()) }
    var variety by remember { mutableStateOf("Waha") }
    var origin by remember { mutableStateOf(DataOrigin.MEASURED) }
    var yieldQha by remember { mutableStateOf("24.0") }
    var biomass by remember { mutableStateOf("5.8") }
    var nApp by remember { mutableStateOf("65") }
    var pApp by remember { mutableStateOf("45") }
    var kApp by remember { mutableStateOf("30") }
    var irrig by remember { mutableStateOf("0") }
    var omBefore by remember { mutableStateOf("1.25") }
    var omAfter by remember { mutableStateOf("1.38") }
    var ph by remember { mutableStateOf("7.8") }
    var cropExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nouvel essai expérimental (L1)") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = siteName, onValueChange = { siteName = it }, label = { Text("Site pilote *") }, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    BioclimaticZone.entries.forEach { z ->
                        FilterChip(selected = zone == z, onClick = { zone = z }, label = { Text(z.labelFr) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = campaign, onValueChange = { campaign = it }, label = { Text("Campagne") }, modifier = Modifier.weight(1.4f))
                    OutlinedTextField(value = plotCode, onValueChange = { plotCode = it }, label = { Text("Parcelle") }, modifier = Modifier.weight(0.9f))
                    OutlinedTextField(value = blockName, onValueChange = { blockName = it }, label = { Text("Bloc") }, modifier = Modifier.weight(0.8f))
                }
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SystemType.entries.forEach { s ->
                        FilterChip(selected = system == s, onClick = { system = s }, label = { Text(s.shortLabel) })
                    }
                }
                ExposedDropdownMenuBox(expanded = cropExpanded, onExpandedChange = { cropExpanded = !cropExpanded }) {
                    OutlinedTextField(
                        value = crop,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Espèce cultivée") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(cropExpanded) },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = cropExpanded, onDismissRequest = { cropExpanded = false }) {
                        CropCatalog.allCrops.forEach { c ->
                            DropdownMenuItem(
                                text = { Text(c) },
                                onClick = { crop = c; cropExpanded = false }
                            )
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = variety, onValueChange = { variety = it }, label = { Text("Variété") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = rep, onValueChange = { rep = it }, label = { Text("Rép.") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(0.6f))
                }
                Text("Origine des données", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DataOrigin.entries.forEach { o ->
                        FilterChip(selected = origin == o, onClick = { origin = o }, label = { Text(o.labelFr) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = yieldQha, onValueChange = { yieldQha = it }, label = { Text("Rdt (q/ha)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = biomass, onValueChange = { biomass = it }, label = { Text("Biom. (t/ha)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = nApp, onValueChange = { nApp = it }, label = { Text("N kg/ha") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = pApp, onValueChange = { pApp = it }, label = { Text("P kg/ha") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = kApp, onValueChange = { kApp = it }, label = { Text("K kg/ha") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = omBefore, onValueChange = { omBefore = it }, label = { Text("MO av.%") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = omAfter, onValueChange = { omAfter = it }, label = { Text("MO ap.%") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = ph, onValueChange = { ph = it }, label = { Text("pH") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(0.8f))
                }
                OutlinedTextField(value = irrig, onValueChange = { irrig = it }, label = { Text("Irrigation (mm)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val safeSite = siteName.ifBlank { "Site pilote" }
                    val omB = omBefore.toDoubleOrNull() ?: 1.3
                    val omA = omAfter.toDoubleOrNull() ?: omB
                    onSave(
                        ExperimentalTrial(
                            siteId = sites.firstOrNull { it.name == safeSite }?.id ?: "site_manuel",
                            siteName = safeSite,
                            zone = zone.name,
                            campaign = campaign.ifBlank { "2025/2026" },
                            plotCode = plotCode.ifBlank { "P1" },
                            blockName = blockName.ifBlank { "B1" },
                            replication = (rep.toLongOrNull() ?: 1L).coerceIn(1L, 50L),
                            systemType = system.name,
                            cropSpecies = crop,
                            variety = variety.ifBlank { "Standard" },
                            dataOrigin = origin.name,
                            validationStatus = ValidationStatus.A_VALIDER.name,
                            yieldQha = yieldQha.toDoubleOrNull() ?: 0.0,
                            biomassTMsHa = biomass.toDoubleOrNull() ?: 0.0,
                            nAppliedKgHa = nApp.toDoubleOrNull() ?: 0.0,
                            pAppliedKgHa = pApp.toDoubleOrNull() ?: 0.0,
                            kAppliedKgHa = kApp.toDoubleOrNull() ?: 0.0,
                            irrigationMm = irrig.toDoubleOrNull() ?: 0.0,
                            soilPhBefore = ph.toDoubleOrNull() ?: 7.5,
                            soilPhAfter = ph.toDoubleOrNull() ?: 7.5,
                            organicMatterBefore = omB,
                            organicMatterAfter = omA,
                            organicCarbonBefore = omB * 0.58,
                            organicCarbonAfter = omA * 0.58,
                        )
                    )
                },
                modifier = Modifier.testTag("save_trial_button")
            ) { Text("Enregistrer") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Annuler") } }
    )
}

@Composable
private fun AddRotationDialog(
    onDismiss: () -> Unit,
    onSave: (CropRotation) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var zone by remember { mutableStateOf(BioclimaticZone.SEMI_ARIDE) }
    var system by remember { mutableStateOf(SystemType.CEREALE_LEGUMINEUSE) }
    var years by remember { mutableIntStateOf(3) }
    val selectedCrops = remember {
        mutableStateListOf("Blé dur", "Pois chiche", "Orge", "Lentille", "Blé tendre")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Créer une rotation (3–5 ans)") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nom de la rotation *") }, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    BioclimaticZone.entries.forEach { z ->
                        FilterChip(selected = zone == z, onClick = { zone = z }, label = { Text(z.labelFr) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(3, 4, 5).forEach { y ->
                        FilterChip(selected = years == y, onClick = { years = y }, label = { Text("$y ans") })
                    }
                }
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SystemType.entries.forEach { s ->
                        FilterChip(selected = system == s, onClick = { system = s }, label = { Text(s.shortLabel) })
                    }
                }
                for (i in 0 until years) {
                    Text("Année ${i + 1} : ${selectedCrops[i]}", style = MaterialTheme.typography.labelMedium)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CropCatalog.allCrops.forEach { crop ->
                            FilterChip(
                                selected = selectedCrops[i] == crop,
                                onClick = { selectedCrops[i] = crop },
                                label = { Text(crop) }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val crops = selectedCrops.take(years)
                    val legumeRatio = crops.count { CropCatalog.isLegume(it) }.toDouble() / crops.size
                    val autoName = name.ifBlank { crops.joinToString(" – ") }
                    onSave(
                        CropRotation(
                            name = autoName,
                            zone = zone.name,
                            systemType = system.name,
                            years = years.toLong(),
                            crops = crops,
                            dataOrigin = DataOrigin.ESTIMATED.name,
                            validationStatus = ValidationStatus.A_VALIDER.name,
                            productivityScore = 60.0 + legumeRatio * 20.0,
                            soilFertilityScore = 40.0 + legumeRatio * 55.0,
                            fertilizerSavingPct = legumeRatio * 40.0,
                            phytosanitarySavingPct = legumeRatio * 35.0,
                            waterSavingPct = 8.0 + legumeRatio * 14.0,
                            climateResilienceScore = 45.0 + legumeRatio * 40.0,
                            profitabilityScore = 52.0 + legumeRatio * 30.0,
                            uncertaintyPct = 25.0,
                            notes = "Indices préliminaires calculés — À valider par essais pluriannuels."
                        )
                    )
                },
                modifier = Modifier.testTag("save_rotation_button")
            ) { Text("Enregistrer") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Annuler") } }
    )
}
