package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.SatelliteAlt
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AgroSite
import com.example.data.model.BioclimaticZone
import com.example.data.model.DataOrigin
import com.example.data.model.NitrogenRecord
import com.example.data.model.SystemType
import com.example.data.model.ValidationStatus
import com.example.ui.components.EmptyScientificCard
import com.example.ui.components.IntegrityBanner
import com.example.ui.components.MetricCard
import com.example.ui.components.NitrogenComparisonChart
import com.example.ui.components.ProvenanceBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.ZoneChip
import com.example.ui.theme.DataMonoFontFamily
import com.example.ui.theme.OriginEstimatedColor
import com.example.ui.theme.OriginMeasuredColor
import java.util.Locale

@Composable
fun GisAndNitrogenScreen(
    sites: List<AgroSite>,
    nitrogenRecords: List<NitrogenRecord>,
    onAddNitrogenRecord: (NitrogenRecord) -> Unit,
    onDeleteNitrogenRecord: (String) -> Unit,
) {
    var activeTab by remember { mutableIntStateOf(0) }
    var showAddN by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Text(
                text = "SIG, Satellite & Azote (L3)",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Télédétection Algérie et optimisation des apports azotés",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        PrimaryTabRow(selectedTabIndex = activeTab) {
            Tab(
                selected = activeTab == 0,
                onClick = { activeTab = 0 },
                text = { Text("SIG & Satellite") },
                modifier = Modifier.testTag("tab_gis")
            )
            Tab(
                selected = activeTab == 1,
                onClick = { activeTab = 1 },
                text = { Text("Azote (L3)") },
                modifier = Modifier.testTag("tab_nitrogen")
            )
        }

        when (activeTab) {
            0 -> GisMapTab(sites = sites)
            1 -> NitrogenOptimizationTab(
                records = nitrogenRecords,
                onAddClick = { showAddN = true },
                onDelete = onDeleteNitrogenRecord
            )
        }
    }

    if (showAddN) {
        AddNitrogenDialog(
            onDismiss = { showAddN = false },
            onSave = {
                onAddNitrogenRecord(it)
                showAddN = false
            }
        )
    }
}

@Composable
private fun GisMapTab(sites: List<AgroSite>) {
    var showZones by remember { mutableStateOf(true) }
    var showPins by remember { mutableStateOf(true) }
    var showSentinel2 by remember { mutableStateOf(false) }
    var showSentinel1 by remember { mutableStateOf(false) }
    var selectedSite by remember { mutableStateOf<AgroSite?>(sites.firstOrNull()) }

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_algeria_bioclimate_1798480897803)
    } else null

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            IntegrityBanner(
                text = "Couches Sentinel-1 / Sentinel-2 prêtes pour l'intégration API Copernicus. Aucune valeur NDVI/EVI/NDMI fictive n'est affichée sans acquisition satellitaire réelle.",
                icon = Icons.Rounded.SatelliteAlt
            )
        }

        // Layer toggles
        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(selected = showZones, onClick = { showZones = !showZones }, label = { Text("Étages") })
                FilterChip(selected = showPins, onClick = { showPins = !showPins }, label = { Text("Sites (${sites.size})") })
                FilterChip(selected = showSentinel2, onClick = { showSentinel2 = !showSentinel2 }, label = { Text("Sentinel-2") })
                FilterChip(selected = showSentinel1, onClick = { showSentinel1 = !showSentinel1 }, label = { Text("Sentinel-1 SAR") })
            }
        }

        // Interactive stylized Algeria Map
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f)
                    .clip(RoundedCornerShape(20.dp))
            ) {
                AsyncImage(
                    model = R.drawable.img_algeria_bioclimate_1798480897803,
                    contentDescription = "Carte bioclimatique du Nord de l'Algérie",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Canvas(modifier = Modifier.fillMaxSize()) {
                    if (showZones) {
                        val bands = listOf(
                            BioclimaticZone.HUMIDE to 0.22f,
                            BioclimaticZone.SUBHUMIDE to 0.36f,
                            BioclimaticZone.SEMI_ARIDE to 0.58f,
                            BioclimaticZone.ARIDE to 0.85f
                        )
                        bands.forEach { (zone, yFrac) ->
                            drawLine(
                                color = zone.color.copy(alpha = 0.72f),
                                start = Offset(0f, size.height * yFrac),
                                end = Offset(size.width, size.height * yFrac),
                                strokeWidth = 3f
                            )
                        }
                    }
                    if (showSentinel2) {
                        drawRect(color = Color(0x2836A868))
                    }
                    if (showSentinel1) {
                        drawRect(color = Color(0x262962FF))
                    }
                    if (showPins) {
                        sites.forEach { site ->
                            val xNorm = ((site.longitude + 2.2) / 11.2).coerceIn(0.08, 0.92).toFloat()
                            val yNorm = ((37.2 - site.latitude) / 4.2).coerceIn(0.14, 0.88).toFloat()
                            val center = Offset(xNorm * size.width, yNorm * size.height)
                            drawCircle(color = Color.White, radius = 13f, center = center)
                            drawCircle(color = site.bioclimaticZone.color, radius = 9f, center = center)
                        }
                    }
                }
                Surface(
                    color = Color.Black.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                ) {
                    Text(
                        text = buildString {
                            append("Algérie • Nord & Hauts Plateaux")
                            if (showSentinel2) append(" • S2")
                            if (showSentinel1) append(" • S1")
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // Sites clickable list
        if (sites.isNotEmpty()) {
            item {
                SectionHeader(title = "Sites pilotes géolocalisés", subtitle = "Touchez un site pour inspecter ses coordonnées")
            }
            items(sites, key = { it.id }) { site ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedSite = site },
                    colors = CardDefaults.cardColors(
                        containerColor = if (selectedSite?.id == site.id) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        else MaterialTheme.colorScheme.surfaceContainerLowest
                    ),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(site.bioclimaticZone.color.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.LocationOn, null, tint = site.bioclimaticZone.color)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(site.name, style = MaterialTheme.typography.titleSmall)
                            Text(
                                String.format(Locale.US, "%s • %.2f°N, %.2f°E • %.0f mm/an", site.wilaya, site.latitude, site.longitude, site.rainfallMm),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        ProvenanceBadge(site.origin)
                    }
                }
            }
        }

        // Bioclimatic Atlas cards
        item {
            SectionHeader(title = "Les 4 étages bioclimatiques", subtitle = "Référentiel national CEREAL-LEG AI")
        }
        items(BioclimaticZone.entries) { zone ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, zone.color.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        ZoneChip(zone)
                        Text(zone.rainfallRange, style = MaterialTheme.typography.labelSmall)
                    }
                    Text("Wilayas : ${zone.representativeWilayas}", style = MaterialTheme.typography.bodySmall)
                    Text("Sols : ${zone.typicalSoil}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Contrainte : ${zone.mainConstraint}", style = MaterialTheme.typography.bodySmall, color = zone.color)
                }
            }
        }

        // Remote Sensing Indices Readiness
        item {
            SectionHeader(title = "Indices spectraux préparés", subtitle = "Formules standard Sentinel-2 & Radar Sentinel-1")
            Spacer(modifier = Modifier.height(6.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                IndexCard("NDVI", "(B8 - B4) / (B8 + B4)", "Vigueur végétative et biomasse foliaire", "En attente API")
                IndexCard("EVI", "2.5 × (B8-B4) / (B8+6·B4-7.5·B2+1)", "Sensible aux couverts denses (Tell / subhumide)", "En attente API")
                IndexCard("NDMI", "(B8 - B11) / (B8 + B11)", "Stress hydrique des cultures (semi-aride / aride)", "En attente API")
                IndexCard("Sentinel-1 SAR", "VV / VH (rétrodiffusion C-band)", "Suivi structural même sous couverture nuageuse", "Préparé")
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun IndexCard(code: String, formula: String, desc: String, status: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(code, style = MaterialTheme.typography.titleSmall.copy(fontFamily = DataMonoFontFamily, fontWeight = FontWeight.Bold))
                Text(formula, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            StatusPill(status, MaterialTheme.colorScheme.secondary)
        }
    }
}

@Composable
private fun NitrogenOptimizationTab(
    records: List<NitrogenRecord>,
    onAddClick: () -> Unit,
    onDelete: (String) -> Unit,
) {
    val measured = remember(records) { records.filter { it.dataOrigin == DataOrigin.MEASURED.name } }
    val avgMeasuredRed = if (measured.isNotEmpty()) measured.map { it.reductionPct }.average() else null
    val avgNue = if (measured.isNotEmpty()) measured.map { it.nueOptKgGrainPerKgN }.average() else null
    val avgUptake = if (measured.isNotEmpty()) measured.map { it.nUptakeKgHa }.average() else null

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            IntegrityBanner(
                text = if (measured.isEmpty()) {
                    "OBJECTIF PNR : -20 à -40 % d'apports azotés. Cet objectif N'EST PAS ACQUIS tant qu'aucun essai comparatif mesuré et validé n'est saisi."
                } else {
                    String.format(
                        Locale.US,
                        "Réduction mesurée moyenne : %.1f %% (n=%d essai(s) mesuré(s)). Objectif cible PNR : -20 à -40 %% (validation pluriannuelle requise).",
                        avgMeasuredRed,
                        measured.size
                    )
                },
                icon = Icons.Rounded.WarningAmber,
                tint = if (measured.isEmpty()) OriginEstimatedColor else OriginMeasuredColor
            )
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MetricCard(
                    label = "Réduction mesurée",
                    value = avgMeasuredRed?.let { String.format(Locale.US, "%.1f", it) } ?: "—",
                    unit = "%",
                    subtitle = if (measured.isEmpty()) "0 essai mesuré" else "Cible: 20–40 %",
                    accentColor = OriginMeasuredColor,
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    label = "NUE moyenne",
                    value = avgNue?.let { String.format(Locale.US, "%.1f", it) } ?: "—",
                    unit = "kg/kg",
                    subtitle = avgUptake?.let { String.format(Locale.US, "Abs. %.0f kg N", it) } ?: "Non mesuré",
                    accentColor = MaterialTheme.colorScheme.secondary,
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
                Column(modifier = Modifier.padding(14.dp)) {
                    SectionHeader(
                        title = "Référence vs Optimisé par étage",
                        subtitle = "Toutes entrées affichées (badges MES / EST distincts)"
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    NitrogenComparisonChart(records = records)
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Comparaisons enregistrées", style = MaterialTheme.typography.titleMedium)
                Button(
                    onClick = onAddClick,
                    modifier = Modifier.testTag("add_nitrogen_button")
                ) {
                    Icon(Icons.Rounded.Add, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Ajouter")
                }
            }
        }

        if (records.isEmpty()) {
            item {
                EmptyScientificCard(
                    title = "Aucune comparaison azotée",
                    message = "Comparez une dose de référence et une dose optimisée pour calculer automatiquement le % de réduction, l'absorption d'azote et la NUE.",
                    icon = Icons.Rounded.Eco,
                    actionLabel = "Saisir une comparaison",
                    onAction = onAddClick
                )
            }
        } else {
            items(records, key = { it.id }) { rec ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(rec.siteName, style = MaterialTheme.typography.titleSmall)
                                Text("${rec.campaign} • ${rec.system.shortLabel}", style = MaterialTheme.typography.bodySmall)
                            }
                            IconButton(onClick = { onDelete(rec.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Supprimer")
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            ZoneChip(rec.bioclimaticZone)
                            ProvenanceBadge(rec.origin)
                            val redColor = if (rec.reductionPct in 20.0..40.0) OriginMeasuredColor else MaterialTheme.colorScheme.secondary
                            StatusPill(String.format(Locale.US, "ΔN : %.1f %%", -rec.reductionPct), redColor)
                        }
                        Text(
                            text = String.format(
                                Locale.US,
                                "N : %.0f → %.0f kg/ha | Rdt : %.1f → %.1f q/ha | NUE : %.1f kg/kg N | Abs. : %.0f kg/ha (%.0f %%)",
                                rec.refNitrogenKgHa, rec.optNitrogenKgHa,
                                rec.refYieldQha, rec.optYieldQha,
                                rec.nueOptKgGrainPerKgN, rec.nUptakeKgHa, rec.recoveryEfficiencyPct
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun AddNitrogenDialog(
    onDismiss: () -> Unit,
    onSave: (NitrogenRecord) -> Unit
) {
    var siteName by remember { mutableStateOf("") }
    var zone by remember { mutableStateOf(BioclimaticZone.SEMI_ARIDE) }
    var campaign by remember { mutableStateOf("2025/2026") }
    var system by remember { mutableStateOf(SystemType.CEREALE_LEGUMINEUSE) }
    var refN by remember { mutableStateOf("100") }
    var optN by remember { mutableStateOf("75") }
    var refY by remember { mutableStateOf("26.0") }
    var optY by remember { mutableStateOf("25.8") }
    var uptake by remember { mutableStateOf("55") }
    var origin by remember { mutableStateOf(DataOrigin.MEASURED) }

    val rN = refN.toDoubleOrNull() ?: 100.0
    val oN = optN.toDoubleOrNull() ?: 75.0
    val autoPct = if (rN > 0) ((rN - oN) / rN) * 100.0 else 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Comparaison azote (Livrable 3)") },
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
                    OutlinedTextField(value = campaign, onValueChange = { campaign = it }, label = { Text("Campagne") }, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = refN, onValueChange = { refN = it }, label = { Text("N réf. kg/ha") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = optN, onValueChange = { optN = it }, label = { Text("N opt. kg/ha") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                }
                Text(
                    String.format(Locale.US, "Réduction calculée automatiquement : %.1f %%", autoPct),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = refY, onValueChange = { refY = it }, label = { Text("Rdt réf. q/ha") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = optY, onValueChange = { optY = it }, label = { Text("Rdt opt. q/ha") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = uptake, onValueChange = { uptake = it }, label = { Text("N absorbé (kg/ha)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DataOrigin.entries.forEach { o ->
                        FilterChip(selected = origin == o, onClick = { origin = o }, label = { Text(o.labelFr) })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        NitrogenRecord(
                            zone = zone.name,
                            siteName = siteName.ifBlank { "Site pilote" },
                            campaign = campaign.ifBlank { "2025/2026" },
                            systemType = system.name,
                            refNitrogenKgHa = rN.coerceAtLeast(1.0),
                            optNitrogenKgHa = oN.coerceAtLeast(0.0),
                            refYieldQha = refY.toDoubleOrNull() ?: 0.0,
                            optYieldQha = optY.toDoubleOrNull() ?: 0.0,
                            nUptakeKgHa = uptake.toDoubleOrNull() ?: 0.0,
                            dataOrigin = origin.name,
                            validationStatus = ValidationStatus.A_VALIDER.name
                        )
                    )
                },
                modifier = Modifier.testTag("save_nitrogen_button")
            ) { Text("Enregistrer") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Annuler") } }
    )
}
