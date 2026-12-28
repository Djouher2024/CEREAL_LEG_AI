package com.example.data.export

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import com.example.data.model.BioclimaticZone
import com.example.data.model.DataOrigin
import com.example.data.model.ExperimentalTrial
import com.example.data.model.NitrogenRecord
import com.example.data.model.PnrDeliverable
import com.example.data.model.SystemType
import com.example.data.model.TrainingWorkshop
import com.example.data.model.ValidationStatus
import com.example.data.model.WorkshopParticipant
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.Locale

object CsvAndPdfExporter {

    private fun csvEscape(raw: String): String =
        if (raw.contains(';') || raw.contains(',') || raw.contains('"') || raw.contains('\n')) {
            "\"${raw.replace("\"", "\"\"")}\""
        } else {
            raw
        }

    fun buildTrialsCsv(trials: List<ExperimentalTrial>): String {
        val sb = StringBuilder()
        sb.appendLine(
            "siteName;zone;campaign;plotCode;blockName;replication;systemType;cropSpecies;variety;dataOrigin;validationStatus;yieldQha;biomassTMsHa;nAppliedKgHa;pAppliedKgHa;kAppliedKgHa;irrigationMm;residuesTMsHa;soilPhBefore;soilPhAfter;organicMatterBefore;organicMatterAfter;organicCarbonBefore;organicCarbonAfter;totalNBefore;totalNAfter;availNBefore;availNAfter;phosphorusPpm;potassiumPpm;salinityDsM;bulkDensity;bioActivityIndex;notes"
        )
        trials.forEach { t ->
            sb.appendLine(
                listOf(
                    t.siteName, t.zone, t.campaign, t.plotCode, t.blockName, t.replication.toString(),
                    t.systemType, t.cropSpecies, t.variety, t.dataOrigin, t.validationStatus,
                    String.format(Locale.US, "%.2f", t.yieldQha),
                    String.format(Locale.US, "%.2f", t.biomassTMsHa),
                    String.format(Locale.US, "%.2f", t.nAppliedKgHa),
                    String.format(Locale.US, "%.2f", t.pAppliedKgHa),
                    String.format(Locale.US, "%.2f", t.kAppliedKgHa),
                    String.format(Locale.US, "%.2f", t.irrigationMm),
                    String.format(Locale.US, "%.2f", t.residuesTMsHa),
                    String.format(Locale.US, "%.2f", t.soilPhBefore),
                    String.format(Locale.US, "%.2f", t.soilPhAfter),
                    String.format(Locale.US, "%.2f", t.organicMatterBefore),
                    String.format(Locale.US, "%.2f", t.organicMatterAfter),
                    String.format(Locale.US, "%.2f", t.organicCarbonBefore),
                    String.format(Locale.US, "%.2f", t.organicCarbonAfter),
                    String.format(Locale.US, "%.3f", t.totalNBefore),
                    String.format(Locale.US, "%.3f", t.totalNAfter),
                    String.format(Locale.US, "%.2f", t.availNBefore),
                    String.format(Locale.US, "%.2f", t.availNAfter),
                    String.format(Locale.US, "%.2f", t.phosphorusPpm),
                    String.format(Locale.US, "%.2f", t.potassiumPpm),
                    String.format(Locale.US, "%.2f", t.salinityDsM),
                    String.format(Locale.US, "%.2f", t.bulkDensity),
                    String.format(Locale.US, "%.1f", t.bioActivityIndex),
                    t.notes.orEmpty()
                ).joinToString(";") { csvEscape(it) }
            )
        }
        return sb.toString()
    }

    fun parseTrialsCsv(context: Context, uri: Uri): Result<List<ExperimentalTrial>> = runCatching {
        val result = mutableListOf<ExperimentalTrial>()
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BufferedReader(InputStreamReader(stream)).useLines { lines ->
                val list = lines.filter { it.isNotBlank() }.toList()
                if (list.size <= 1) return@useLines
                val header = list.first()
                val sep = if (header.count { it == ';' } >= header.count { it == ',' }) ';' else ','
                list.drop(1).forEach { line ->
                    val cols = line.split(sep).map { it.trim().trim('"') }
                    if (cols.size >= 14) {
                        fun dbl(idx: Int, fallback: Double): Double =
                            cols.getOrNull(idx)?.replace(',', '.')?.toDoubleOrNull() ?: fallback
                        result.add(
                            ExperimentalTrial(
                                siteId = "csv_import",
                                siteName = cols.getOrNull(0).orEmpty().ifBlank { "Site importé" },
                                zone = BioclimaticZone.fromRaw(cols.getOrNull(1)).name,
                                campaign = cols.getOrNull(2).orEmpty().ifBlank { "2025/2026" },
                                plotCode = cols.getOrNull(3).orEmpty().ifBlank { "P1" },
                                blockName = cols.getOrNull(4).orEmpty().ifBlank { "B1" },
                                replication = (cols.getOrNull(5)?.toLongOrNull() ?: 1L).coerceIn(1L, 50L),
                                systemType = SystemType.fromRaw(cols.getOrNull(6)).name,
                                cropSpecies = cols.getOrNull(7).orEmpty().ifBlank { "Blé dur" },
                                variety = cols.getOrNull(8).orEmpty().ifBlank { "Standard" },
                                dataOrigin = DataOrigin.fromRaw(cols.getOrNull(9)).name,
                                validationStatus = ValidationStatus.fromRaw(cols.getOrNull(10)).name,
                                yieldQha = dbl(11, 0.0),
                                biomassTMsHa = dbl(12, 0.0),
                                nAppliedKgHa = dbl(13, 0.0),
                                pAppliedKgHa = dbl(14, 0.0),
                                kAppliedKgHa = dbl(15, 0.0),
                                irrigationMm = dbl(16, 0.0),
                                residuesTMsHa = dbl(17, 0.0),
                                soilPhBefore = dbl(18, 7.5),
                                soilPhAfter = dbl(19, 7.5),
                                organicMatterBefore = dbl(20, 1.4),
                                organicMatterAfter = dbl(21, 1.4),
                                organicCarbonBefore = dbl(22, 0.8),
                                organicCarbonAfter = dbl(23, 0.8),
                                totalNBefore = dbl(24, 0.09),
                                totalNAfter = dbl(25, 0.09),
                                availNBefore = dbl(26, 25.0),
                                availNAfter = dbl(27, 25.0),
                                phosphorusPpm = dbl(28, 18.0),
                                potassiumPpm = dbl(29, 200.0),
                                salinityDsM = dbl(30, 0.8),
                                bulkDensity = dbl(31, 1.32),
                                bioActivityIndex = dbl(32, 50.0),
                                notes = cols.getOrNull(33)?.takeIf { it.isNotBlank() }
                            )
                        )
                    }
                }
            }
        } ?: error("Impossible d'ouvrir le fichier CSV sélectionné.")
        result
    }

    fun writeTextToUri(context: Context, uri: Uri, text: String): Result<Unit> = runCatching {
        context.contentResolver.openOutputStream(uri)?.use { out ->
            out.write(text.toByteArray(Charsets.UTF_8))
        } ?: error("Impossible d'écrire le fichier.")
    }

    fun writeBioclimaticGuidePdf(
        context: Context,
        uri: Uri,
        zone: BioclimaticZone,
        trials: List<ExperimentalTrial>,
        nitrogenRecords: List<NitrogenRecord>,
        draftAiText: String?,
    ): Result<Unit> = runCatching {
        val zoneTrials = trials.filter { it.zone == zone.name }
        val validatedTrials = zoneTrials.filter { it.validationStatus == ValidationStatus.VALIDE.name && it.dataOrigin == DataOrigin.MEASURED.name }
        val zoneN = nitrogenRecords.filter { it.zone == zone.name }

        val lines = mutableListOf<PdfLine>()
        lines.add(PdfLine("CEREAL-LEG AI — PROJET PNR SÉCURITÉ ALIMENTAIRE", true, 13f))
        lines.add(PdfLine("GUIDE TECHNIQUE TERRITORIALISÉ : ÉTAGE ${zone.labelFr.uppercase()}", true, 15f))
        lines.add(PdfLine("Pluviométrie : ${zone.rainfallRange} | Wilayas : ${zone.representativeWilayas}", false, 10f))
        lines.add(PdfLine("Sols typiques : ${zone.typicalSoil}", false, 10f))
        lines.add(PdfLine("Contrainte majeure : ${zone.mainConstraint}", false, 10f))
        lines.add(PdfLine(" ", false, 6f))
        lines.add(PdfLine("1. ESPÈCES RECOMMANDÉES POUR L'ÉTUDE", true, 12f))
        lines.add(PdfLine("Céréales : ${zone.recommendedCereals.joinToString(", ")}", false, 10f))
        lines.add(PdfLine("Légumineuses : ${zone.recommendedLegumes.joinToString(", ")}", false, 10f))
        lines.add(PdfLine(" ", false, 6f))
        lines.add(PdfLine("2. BILAN DES ESSAIS ENREGISTRÉS (${zoneTrials.size} essais, dont ${validatedTrials.size} mesurés et validés)", true, 12f))
        if (zoneTrials.isEmpty()) {
            lines.add(PdfLine("Aucun essai terrain enregistré pour cet étage. Ce document demeure un cadre méthodologique.", false, 10f))
        } else {
            val avgYield = zoneTrials.map { it.yieldQha }.average()
            val avgOmAfter = zoneTrials.map { it.organicMatterAfter }.average()
            lines.add(PdfLine(String.format(Locale.US, "Rendement moyen (toutes entrées) : %.1f q/ha | MO moyenne après culture : %.2f %%", avgYield, avgOmAfter), false, 10f))
            zoneTrials.take(15).forEach { t ->
                lines.add(PdfLine("• ${t.siteName} (${t.campaign}) — ${t.cropSpecies} / ${t.system.shortLabel} : ${String.format(Locale.US, "%.1f", t.yieldQha)} q/ha, N=${String.format(Locale.US, "%.0f", t.nAppliedKgHa)} kg/ha [${t.origin.labelFr} / ${t.validation.labelFr}]", false, 9f))
            }
        }
        lines.add(PdfLine(" ", false, 6f))
        lines.add(PdfLine("3. STRATÉGIE DE FERTILISATION AZOTÉE (OBJECTIF PNR : -20 À -40 %)", true, 12f))
        val measuredN = zoneN.filter { it.dataOrigin == DataOrigin.MEASURED.name }
        if (measuredN.isEmpty()) {
            lines.add(PdfLine("Aucune donnée mesurée d'optimisation N validée. L'objectif de -20 à -40 % n'est PAS considéré comme acquis.", false, 10f))
        } else {
            val avgRed = measuredN.map { it.reductionPct }.average()
            val avgNue = measuredN.map { it.nueOptKgGrainPerKgN }.average()
            lines.add(PdfLine(String.format(Locale.US, "Réduction moyenne mesurée : %.1f %% | NUE moyenne : %.1f kg grain/kg N (n=%d)", avgRed, avgNue, measuredN.size), false, 10f))
        }
        lines.add(PdfLine(" ", false, 6f))
        lines.add(PdfLine("4. LIMITES DES RECOMMANDATIONS & INTÉGRITÉ SCIENTIFIQUE", true, 12f))
        lines.add(PdfLine("• Les résultats non validés ou marqués Estimé/Indicatif ne doivent pas servir de prescription agricole ferme.", false, 9.5f))
        lines.add(PdfLine("• Validation pluriannuelle (3 campagnes) et multi-sites requise avant diffusion à grande échelle.", false, 9.5f))
        if (!draftAiText.isNullOrBlank()) {
            lines.add(PdfLine(" ", false, 6f))
            lines.add(PdfLine("5. COMMENTAIRE EXPLORATOIRE IA (BROUILLON À VALIDER PAR LE COMITÉ SCIENTIFIQUE)", true, 11f))
            draftAiText.lines().forEach { line ->
                if (line.isNotBlank()) lines.add(PdfLine(line, false, 9f))
            }
        }

        renderPdfLines(context, uri, lines)
    }

    fun writeWorkshopReportPdf(
        context: Context,
        uri: Uri,
        workshop: TrainingWorkshop,
        participants: List<WorkshopParticipant>
    ): Result<Unit> = runCatching {
        val wp = participants.filter { it.workshopId == workshop.id }
        val present = wp.count { it.attended }
        val scored = wp.mapNotNull { it.assessmentScore }
        val avgScore = if (scored.isNotEmpty()) scored.average() else null

        val lines = mutableListOf(
            PdfLine("CEREAL-LEG AI — LIVRABLE 5 : FORMATION ET TRANSFERT", true, 13f),
            PdfLine("FEUILLE DE PRÉSENCE & RAPPORT D'ATELIER", true, 15f),
            PdfLine("Atelier : ${workshop.title}", true, 11f),
            PdfLine("Date : ${workshop.dateStr} | Wilaya : ${workshop.wilaya} | Étage : ${workshop.bioclimaticZone.labelFr}", false, 10f),
            PdfLine("Thème : ${workshop.theme}", false, 10f),
            PdfLine("Formateur(s) : ${workshop.trainer} | Statut : ${workshop.workshopStatus.labelFr}", false, 10f),
            PdfLine("Présents : $present / ${wp.size}" + (avgScore?.let { String.format(Locale.US, " | Score moyen d'évaluation : %.1f/20", it) } ?: ""), false, 10f),
            PdfLine(" ", false, 6f),
            PdfLine("LISTE DES PARTICIPANTS", true, 12f),
        )
        if (wp.isEmpty()) {
            lines.add(PdfLine("Aucun participant enregistré pour cet atelier.", false, 10f))
        } else {
            wp.forEachIndexed { i, p ->
                val scoreStr = p.assessmentScore?.let { String.format(Locale.US, "%.1f/20", it) } ?: "N/E"
                lines.add(
                    PdfLine(
                        "${i + 1}. ${p.fullName} — ${p.role.labelFr} (${p.organization}) | ${if (p.attended) "PRÉSENT" else "ABSENT"} | Éval : $scoreStr",
                        false,
                        9.5f
                    )
                )
            }
        }
        if (!workshop.reportSummary.isNullOrBlank()) {
            lines.add(PdfLine(" ", false, 6f))
            lines.add(PdfLine("SYNTHÈSE DU RAPPORT", true, 12f))
            workshop.reportSummary.lines().forEach { lines.add(PdfLine(it, false, 9.5f)) }
        }
        renderPdfLines(context, uri, lines)
    }

    fun writePnrAnnualReportPdf(
        context: Context,
        uri: Uri,
        deliverables: List<PnrDeliverable>,
        sitesCount: Int,
        trialsCount: Int,
        measuredTrialsCount: Int,
        workshopsCount: Int,
        trainedCount: Int
    ): Result<Unit> = runCatching {
        val lines = mutableListOf(
            PdfLine("CEREAL-LEG AI — RAPPORT ANNUEL PNR (36 MOIS)", true, 14f),
            PdfLine("Optimisation des rotations céréales–légumineuses par intelligence artificielle", false, 10f),
            PdfLine("Synthèse : $sitesCount sites | $trialsCount essais ($measuredTrialsCount mesurés) | $workshopsCount ateliers | $trainedCount participants présents", false, 10f),
            PdfLine(" ", false, 6f),
        )
        deliverables.sortedBy { it.code }.forEach { d ->
            lines.add(PdfLine("${d.code} — ${d.title} (Année cible ${d.targetYear})", true, 12f))
            lines.add(PdfLine("Statut : ${d.deliverableStatus.labelFr} | Avancement : ${d.progressPct} %", false, 10f))
            lines.add(PdfLine("Objectif : ${d.objective}", false, 9.5f))
            lines.add(PdfLine("Indicateurs : ${d.kpiSummary}", false, 9.5f))
            lines.add(PdfLine("Activités réalisées : ${d.activitiesDone}", false, 9.5f))
            lines.add(PdfLine("Résultats obtenus : ${d.resultsObtained}", false, 9.5f))
            lines.add(PdfLine("Pièces justificatives : ${d.evidenceNotes}", false, 9.5f))
            lines.add(PdfLine(" ", false, 6f))
        }
        renderPdfLines(context, uri, lines)
    }

    private data class PdfLine(val text: String, val bold: Boolean, val size: Float)

    private fun renderPdfLines(context: Context, uri: Uri, rawLines: List<PdfLine>) {
        val pageW = 595
        val pageH = 842
        val marginX = 42f
        val maxWidth = pageW - marginX * 2
        val pdf = PdfDocument()
        var pageNum = 1
        var page = pdf.startPage(PdfDocument.PageInfo.Builder(pageW, pageH, pageNum).create())
        var canvas = page.canvas
        var y = 52f

        val barPaint = Paint().apply { color = Color.rgb(22, 56, 44) }
        canvas.drawRect(0f, 0f, pageW.toFloat(), 14f, barPaint)

        fun newPage() {
            pdf.finishPage(page)
            pageNum++
            page = pdf.startPage(PdfDocument.PageInfo.Builder(pageW, pageH, pageNum).create())
            canvas = page.canvas
            canvas.drawRect(0f, 0f, pageW.toFloat(), 10f, barPaint)
            y = 44f
        }

        rawLines.forEach { item ->
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (item.bold) Color.rgb(22, 56, 44) else Color.rgb(34, 42, 38)
                textSize = item.size
                isFakeBoldText = item.bold
            }
            val words = item.text.split(" ")
            var current = ""
            words.forEach { word ->
                val test = if (current.isEmpty()) word else "$current $word"
                if (paint.measureText(test) > maxWidth && current.isNotEmpty()) {
                    if (y > pageH - 48f) newPage()
                    canvas.drawText(current, marginX, y, paint)
                    y += item.size + 5f
                    current = word
                } else {
                    current = test
                }
            }
            if (y > pageH - 48f) newPage()
            canvas.drawText(current, marginX, y, paint)
            y += item.size + 6f
        }

        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(110, 120, 114)
            textSize = 8f
        }
        canvas.drawText("CEREAL-LEG AI — Document scientifique généré (vérifier les statuts de validation avant prescription).", marginX, pageH - 22f, footerPaint)
        pdf.finishPage(page)

        context.contentResolver.openOutputStream(uri)?.use { out ->
            pdf.writeTo(out)
        } ?: error("Impossible de créer le document PDF.")
        pdf.close()
    }
}
