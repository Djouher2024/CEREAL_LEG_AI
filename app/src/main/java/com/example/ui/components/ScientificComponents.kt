package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BioclimaticZone
import com.example.data.model.CropRotation
import com.example.data.model.DataOrigin
import com.example.data.model.ExperimentalTrial
import com.example.data.model.NitrogenRecord
import com.example.ui.theme.DataMonoFontFamily
import java.util.Locale
import kotlin.math.max

@Composable
fun ProvenanceBadge(origin: DataOrigin, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = origin.bgColor,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(0.5.dp, origin.color.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(origin.color)
            )
            Text(
                text = origin.labelFr,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = origin.color,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.sp
                ),
                maxLines = 1
            )
        }
    }
}

@Composable
fun StatusPill(
    text: String,
    color: Color,
    bgColor: Color = color.copy(alpha = 0.14f),
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = bgColor,
        shape = RoundedCornerShape(999.dp)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall.copy(
                color = color,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.5.sp
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun ZoneChip(zone: BioclimaticZone, modifier: Modifier = Modifier) {
    StatusPill(
        text = zone.labelFr,
        color = zone.color,
        bgColor = zone.color.copy(alpha = 0.14f),
        modifier = modifier
    )
}

@Composable
fun IntegrityBanner(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Outlined.Info,
    tint: Color = MaterialTheme.colorScheme.secondary,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = tint.copy(alpha = 0.12f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = "Notice scientifique",
                tint = tint,
                modifier = Modifier
                    .padding(top = 1.dp)
                    .size(18.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = 17.sp
                )
            )
        }
    }
}

@Composable
fun MetricCard(
    label: String,
    value: String,
    unit: String = "",
    subtitle: String? = null,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier
                    .width(24.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(accentColor)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = DataMonoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                if (unit.isNotEmpty()) {
                    Text(
                        text = unit,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 3.dp)
                    )
                }
            }
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction) {
                Text(actionLabel)
            }
        }
    }
}

@Composable
fun EmptyScientificCard(
    title: String,
    message: String,
    icon: ImageVector = Icons.Rounded.Science,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(14.dp))
                Button(onClick = onAction) {
                    Text(actionLabel)
                }
            }
        }
    }
}

@Composable
fun NitrogenComparisonChart(
    records: List<NitrogenRecord>,
    modifier: Modifier = Modifier
) {
    val refColor = MaterialTheme.colorScheme.outline
    val optColor = MaterialTheme.colorScheme.primary
    val targetLineColor = MaterialTheme.colorScheme.secondary
    val grouped = BioclimaticZone.entries.map { zone ->
        val list = records.filter { it.zone == zone.name }
        Triple(
            zone,
            if (list.isNotEmpty()) list.map { it.refNitrogenKgHa }.average() else 0.0,
            if (list.isNotEmpty()) list.map { it.optNitrogenKgHa }.average() else 0.0
        )
    }
    val maxVal = max(160.0, grouped.maxOfOrNull { max(it.second, it.third) } ?: 160.0)

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(168.dp)
                .padding(horizontal = 8.dp)
        ) {
            val groupCount = grouped.size
            val slotW = size.width / groupCount
            val chartH = size.height - 16f
            val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)

            // Reference horizontal grid lines
            listOf(0.25f, 0.5f, 0.75f, 1f).forEach { frac ->
                val y = chartH * (1f - frac)
                drawLine(
                    color = refColor.copy(alpha = 0.25f),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1f,
                    pathEffect = dash
                )
            }

            grouped.forEachIndexed { idx, (zone, refAvg, optAvg) ->
                val centerX = slotW * idx + slotW / 2f
                val barW = slotW * 0.24f
                val refH = (refAvg / maxVal).toFloat() * chartH
                val optH = (optAvg / maxVal).toFloat() * chartH

                if (refAvg > 0) {
                    // Target -20% to -40% marker band next to reference bar
                    val bandTop = chartH - refH * 0.80f
                    val bandBottom = chartH - refH * 0.60f
                    drawRect(
                        color = targetLineColor.copy(alpha = 0.22f),
                        topLeft = Offset(centerX - barW * 1.15f, bandTop),
                        size = Size(barW * 2.3f, bandBottom - bandTop)
                    )
                    drawRoundRect(
                        color = refColor.copy(alpha = 0.75f),
                        topLeft = Offset(centerX - barW - 3f, chartH - refH),
                        size = Size(barW, refH),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                }
                if (optAvg > 0) {
                    drawRoundRect(
                        color = zone.color,
                        topLeft = Offset(centerX + 3f, chartH - optH),
                        size = Size(barW, optH),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                }
            }
            drawLine(
                color = refColor.copy(alpha = 0.6f),
                start = Offset(0f, chartH),
                end = Offset(size.width, chartH),
                strokeWidth = 2f
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            grouped.forEach { (zone, refAvg, optAvg) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = zone.labelFr,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    val redTxt = if (refAvg > 0) {
                        String.format(Locale.US, "%+.0f%%", ((optAvg - refAvg) / refAvg) * 100.0)
                    } else "—"
                    Text(
                        text = redTxt,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (refAvg > 0) zone.color else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LegendDot(refColor.copy(alpha = 0.75f), "Dose réf. (kg N/ha)")
            LegendDot(optColor, "Dose optimisée")
            LegendDot(targetLineColor.copy(alpha = 0.65f), "Zone cible -20 à -40 %")
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(color)
        )
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun MultiCriteriaTradeoffChart(
    rotation: CropRotation,
    modifier: Modifier = Modifier
) {
    val uncertainty = (rotation.uncertaintyPct ?: 25.0).coerceIn(0.0, 45.0)
    val items = listOf(
        "Productivité" to (rotation.productivityScore ?: 0.0),
        "Fertilité sols" to (rotation.soilFertilityScore ?: 0.0),
        "Économie engrais" to (rotation.fertilizerSavingPct ?: 0.0).coerceIn(0.0, 100.0),
        "Réduction phyto" to (rotation.phytosanitarySavingPct ?: 0.0).coerceIn(0.0, 100.0),
        "Économie eau" to (rotation.waterSavingPct ?: 0.0).coerceIn(0.0, 100.0),
        "Résilience climat" to (rotation.climateResilienceScore ?: 0.0),
        "Rentabilité" to (rotation.profitabilityScore ?: 0.0),
    )
    val primary = MaterialTheme.colorScheme.primary
    val track = MaterialTheme.colorScheme.surfaceContainerHighest
    val whisker = MaterialTheme.colorScheme.secondary

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items.forEach { (label, score) ->
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                    Text(
                        text = String.format(Locale.US, "%.0f/100 (±%.0f)", score, uncertainty * 0.6),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                ) {
                    val h = size.height
                    drawRoundRect(
                        color = track,
                        size = Size(size.width, h),
                        cornerRadius = CornerRadius(h / 2f, h / 2f)
                    )
                    val barW = (score.toFloat() / 100f).coerceIn(0f, 1f) * size.width
                    drawRoundRect(
                        color = primary,
                        size = Size(barW, h),
                        cornerRadius = CornerRadius(h / 2f, h / 2f)
                    )
                    // Uncertainty interval whisker
                    val errPx = ((uncertainty * 0.6) / 100.0).toFloat() * size.width
                    val lowX = (barW - errPx).coerceAtLeast(2f)
                    val highX = (barW + errPx).coerceAtMost(size.width - 2f)
                    drawLine(
                        color = whisker,
                        start = Offset(lowX, h / 2f),
                        end = Offset(highX, h / 2f),
                        strokeWidth = 3f
                    )
                }
            }
        }
    }
}

@Composable
fun SoilBeforeAfterChart(
    trial: ExperimentalTrial,
    modifier: Modifier = Modifier
) {
    val rows = listOf(
        Triple("MO (%)", trial.organicMatterBefore, trial.organicMatterAfter),
        Triple("Carbone (%)", trial.organicCarbonBefore, trial.organicCarbonAfter),
        Triple("N total (%)", trial.totalNBefore * 10.0, trial.totalNAfter * 10.0),
        Triple("pH (÷2)", trial.soilPhBefore / 2.0, trial.soilPhAfter / 2.0),
    )
    val beforeColor = MaterialTheme.colorScheme.outline
    val afterColor = MaterialTheme.colorScheme.tertiary

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        val maxV = max(5.0, rows.maxOf { max(it.second, it.third) })
        rows.forEach { (label, before, after) ->
            Column {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(label, style = MaterialTheme.typography.bodySmall)
                    val dispBefore = if (label.startsWith("N total")) before / 10.0 else if (label.startsWith("pH")) before * 2.0 else before
                    val dispAfter = if (label.startsWith("N total")) after / 10.0 else if (label.startsWith("pH")) after * 2.0 else after
                    Text(
                        String.format(Locale.US, "%.2f → %.2f", dispBefore, dispAfter),
                        style = MaterialTheme.typography.labelSmall,
                        color = afterColor
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Canvas(modifier = Modifier.fillMaxWidth().height(12.dp)) {
                    val bh = 5f
                    drawRoundRect(
                        color = beforeColor.copy(alpha = 0.55f),
                        size = Size(((before / maxV).toFloat().coerceIn(0f, 1f)) * size.width, bh),
                        cornerRadius = CornerRadius(3f, 3f)
                    )
                    drawRoundRect(
                        color = afterColor,
                        topLeft = Offset(0f, bh + 3f),
                        size = Size(((after / maxV).toFloat().coerceIn(0f, 1f)) * size.width, bh),
                        cornerRadius = CornerRadius(3f, 3f)
                    )
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            LegendDot(beforeColor.copy(alpha = 0.65f), "Avant culture")
            LegendDot(afterColor, "Après culture")
        }
    }
}
