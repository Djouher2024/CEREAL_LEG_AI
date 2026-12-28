package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class AgroSite(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val wilaya: String = "",
    val zone: String = BioclimaticZone.SEMI_ARIDE.name,
    val latitude: Double = 36.19,
    val longitude: Double = 5.41,
    val altitudeM: Double = 1000.0,
    val rainfallMm: Double = 400.0,
    val tempAvgC: Double = 15.5,
    val soilTexture: String = "Limono-argileux",
    val dataOrigin: String = DataOrigin.MEASURED.name,
    val notes: String? = null,
    val ndviLatest: Double? = null,
    val eviLatest: Double? = null,
    val ndmiLatest: Double? = null,
    val sentinelStatus: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val bioclimaticZone: BioclimaticZone get() = BioclimaticZone.fromRaw(zone)
    val origin: DataOrigin get() = DataOrigin.fromRaw(dataOrigin)

    fun toCreateMap(uid: String): Map<String, Any> = buildMap<String, Any?> {
        put("userId", uid)
        put("name", name.trim().take(120))
        put("wilaya", wilaya.trim().take(80))
        put("zone", zone)
        put("latitude", latitude.coerceIn(18.0, 38.0))
        put("longitude", longitude.coerceIn(-9.0, 13.0))
        put("altitudeM", altitudeM.coerceIn(-100.0, 3500.0))
        put("rainfallMm", rainfallMm.coerceIn(0.0, 2500.0))
        put("tempAvgC", tempAvgC.coerceIn(-5.0, 50.0))
        put("soilTexture", soilTexture.trim().take(100))
        put("dataOrigin", dataOrigin)
        put("notes", notes?.trim()?.takeIf { it.isNotEmpty() }?.take(1000))
        put("ndviLatest", ndviLatest?.coerceIn(-1.0, 1.0))
        put("eviLatest", eviLatest?.coerceIn(-1.0, 1.5))
        put("ndmiLatest", ndmiLatest?.coerceIn(-1.0, 1.0))
        put("sentinelStatus", sentinelStatus?.trim()?.takeIf { it.isNotEmpty() }?.take(120))
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }.filterValues { it != null }.mapValues { it.value!! }
}

@Keep
@IgnoreExtraProperties
data class ExperimentalTrial(
    @DocumentId val id: String = "",
    val userId: String = "",
    val siteId: String = "",
    val siteName: String = "",
    val zone: String = BioclimaticZone.SEMI_ARIDE.name,
    val campaign: String = "2025/2026",
    val plotCode: String = "P1",
    val blockName: String = "B1",
    val replication: Long = 1L,
    val systemType: String = SystemType.CEREALE_LEGUMINEUSE.name,
    val cropSpecies: String = "Blé dur",
    val variety: String = "Waha",
    val dataOrigin: String = DataOrigin.MEASURED.name,
    val validationStatus: String = ValidationStatus.A_VALIDER.name,
    val yieldQha: Double = 0.0,
    val biomassTMsHa: Double = 0.0,
    val nAppliedKgHa: Double = 0.0,
    val pAppliedKgHa: Double = 0.0,
    val kAppliedKgHa: Double = 0.0,
    val irrigationMm: Double = 0.0,
    val residuesTMsHa: Double = 0.0,
    val soilPhBefore: Double = 7.5,
    val soilPhAfter: Double = 7.5,
    val organicMatterBefore: Double = 1.4,
    val organicMatterAfter: Double = 1.4,
    val organicCarbonBefore: Double = 0.81,
    val organicCarbonAfter: Double = 0.81,
    val totalNBefore: Double = 0.09,
    val totalNAfter: Double = 0.09,
    val availNBefore: Double = 25.0,
    val availNAfter: Double = 25.0,
    val phosphorusPpm: Double = 18.0,
    val potassiumPpm: Double = 210.0,
    val salinityDsM: Double = 0.8,
    val bulkDensity: Double = 1.32,
    val bioActivityIndex: Double = 55.0,
    val culturalPractices: String? = null,
    val notes: String? = null,
    val demoFlag: Boolean? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val bioclimaticZone: BioclimaticZone get() = BioclimaticZone.fromRaw(zone)
    val origin: DataOrigin get() = DataOrigin.fromRaw(dataOrigin)
    val system: SystemType get() = SystemType.fromRaw(systemType)
    val validation: ValidationStatus get() = ValidationStatus.fromRaw(validationStatus)
    val deltaOm: Double get() = organicMatterAfter - organicMatterBefore
    val deltaTotalN: Double get() = totalNAfter - totalNBefore
    val calculatedNueKgGrainPerKgN: Double
        get() = if (nAppliedKgHa > 0.0) (yieldQha * 100.0) / nAppliedKgHa else 0.0

    fun toCreateMap(uid: String): Map<String, Any> = buildMap<String, Any?> {
        put("userId", uid)
        put("siteId", siteId.trim().ifEmpty { "site_local" }.take(128))
        put("siteName", siteName.trim().ifEmpty { "Site non nommé" }.take(120))
        put("zone", zone)
        put("campaign", campaign.trim().take(32))
        put("plotCode", plotCode.trim().ifEmpty { "P1" }.take(40))
        put("blockName", blockName.trim().ifEmpty { "B1" }.take(40))
        put("replication", replication.coerceIn(1L, 50L))
        put("systemType", systemType)
        put("cropSpecies", cropSpecies.trim().take(80))
        put("variety", variety.trim().ifEmpty { "Standard" }.take(80))
        put("dataOrigin", dataOrigin)
        put("validationStatus", validationStatus)
        put("yieldQha", yieldQha.coerceIn(0.0, 250.0))
        put("biomassTMsHa", biomassTMsHa.coerceIn(0.0, 100.0))
        put("nAppliedKgHa", nAppliedKgHa.coerceIn(0.0, 600.0))
        put("pAppliedKgHa", pAppliedKgHa.coerceIn(0.0, 500.0))
        put("kAppliedKgHa", kAppliedKgHa.coerceIn(0.0, 500.0))
        put("irrigationMm", irrigationMm.coerceIn(0.0, 2000.0))
        put("residuesTMsHa", residuesTMsHa.coerceIn(0.0, 50.0))
        put("soilPhBefore", soilPhBefore.coerceIn(3.0, 11.0))
        put("soilPhAfter", soilPhAfter.coerceIn(3.0, 11.0))
        put("organicMatterBefore", organicMatterBefore.coerceIn(0.0, 30.0))
        put("organicMatterAfter", organicMatterAfter.coerceIn(0.0, 30.0))
        put("organicCarbonBefore", organicCarbonBefore.coerceIn(0.0, 20.0))
        put("organicCarbonAfter", organicCarbonAfter.coerceIn(0.0, 20.0))
        put("totalNBefore", totalNBefore.coerceIn(0.0, 20.0))
        put("totalNAfter", totalNAfter.coerceIn(0.0, 20.0))
        put("availNBefore", availNBefore.coerceIn(0.0, 500.0))
        put("availNAfter", availNAfter.coerceIn(0.0, 500.0))
        put("phosphorusPpm", phosphorusPpm.coerceIn(0.0, 500.0))
        put("potassiumPpm", potassiumPpm.coerceIn(0.0, 2000.0))
        put("salinityDsM", salinityDsM.coerceIn(0.0, 30.0))
        put("bulkDensity", bulkDensity.coerceIn(0.5, 2.5))
        put("bioActivityIndex", bioActivityIndex.coerceIn(0.0, 100.0))
        put("culturalPractices", culturalPractices?.trim()?.takeIf { it.isNotEmpty() }?.take(500))
        put("notes", notes?.trim()?.takeIf { it.isNotEmpty() }?.take(1000))
        put("demoFlag", demoFlag)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }.filterValues { it != null }.mapValues { it.value!! }
}

@Keep
@IgnoreExtraProperties
data class CropRotation(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val zone: String = BioclimaticZone.SEMI_ARIDE.name,
    val systemType: String = SystemType.CEREALE_LEGUMINEUSE.name,
    val years: Long = 3L,
    val crops: List<String> = listOf("Blé dur", "Pois chiche", "Orge"),
    val dataOrigin: String = DataOrigin.ESTIMATED.name,
    val validationStatus: String = ValidationStatus.A_VALIDER.name,
    val productivityScore: Double? = null,
    val soilFertilityScore: Double? = null,
    val fertilizerSavingPct: Double? = null,
    val phytosanitarySavingPct: Double? = null,
    val waterSavingPct: Double? = null,
    val climateResilienceScore: Double? = null,
    val profitabilityScore: Double? = null,
    val uncertaintyPct: Double? = null,
    val notes: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val bioclimaticZone: BioclimaticZone get() = BioclimaticZone.fromRaw(zone)
    val origin: DataOrigin get() = DataOrigin.fromRaw(dataOrigin)
    val system: SystemType get() = SystemType.fromRaw(systemType)
    val validation: ValidationStatus get() = ValidationStatus.fromRaw(validationStatus)

    fun toCreateMap(uid: String): Map<String, Any> = buildMap<String, Any?> {
        val safeCrops = crops.take(5).ifEmpty { listOf("Blé dur", "Pois chiche", "Orge") }
        val finalCrops = if (safeCrops.size < 3) safeCrops + List(3 - safeCrops.size) { "Blé dur" } else safeCrops
        put("userId", uid)
        put("name", name.trim().take(120))
        put("zone", zone)
        put("systemType", systemType)
        put("years", finalCrops.size.toLong().coerceIn(3L, 5L))
        put("crops", finalCrops)
        put("dataOrigin", dataOrigin)
        put("validationStatus", validationStatus)
        put("productivityScore", productivityScore?.coerceIn(0.0, 100.0))
        put("soilFertilityScore", soilFertilityScore?.coerceIn(0.0, 100.0))
        put("fertilizerSavingPct", fertilizerSavingPct?.coerceIn(-50.0, 100.0))
        put("phytosanitarySavingPct", phytosanitarySavingPct?.coerceIn(-50.0, 100.0))
        put("waterSavingPct", waterSavingPct?.coerceIn(-50.0, 100.0))
        put("climateResilienceScore", climateResilienceScore?.coerceIn(0.0, 100.0))
        put("profitabilityScore", profitabilityScore?.coerceIn(0.0, 100.0))
        put("uncertaintyPct", uncertaintyPct?.coerceIn(0.0, 100.0))
        put("notes", notes?.trim()?.takeIf { it.isNotEmpty() }?.take(1000))
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }.filterValues { it != null }.mapValues { it.value!! }
}

@Keep
@IgnoreExtraProperties
data class NitrogenRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val zone: String = BioclimaticZone.SEMI_ARIDE.name,
    val siteName: String = "",
    val campaign: String = "2025/2026",
    val systemType: String = SystemType.CEREALE_LEGUMINEUSE.name,
    val refNitrogenKgHa: Double = 120.0,
    val optNitrogenKgHa: Double = 90.0,
    val refYieldQha: Double = 0.0,
    val optYieldQha: Double = 0.0,
    val nUptakeKgHa: Double = 0.0,
    val dataOrigin: String = DataOrigin.MEASURED.name,
    val validationStatus: String = ValidationStatus.A_VALIDER.name,
    val notes: String? = null,
    val demoFlag: Boolean? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val bioclimaticZone: BioclimaticZone get() = BioclimaticZone.fromRaw(zone)
    val origin: DataOrigin get() = DataOrigin.fromRaw(dataOrigin)
    val system: SystemType get() = SystemType.fromRaw(systemType)
    val validation: ValidationStatus get() = ValidationStatus.fromRaw(validationStatus)

    /** Réduction automatique en %: ((Ref - Opt) / Ref) * 100 */
    val reductionPct: Double
        get() = if (refNitrogenKgHa > 0.0) ((refNitrogenKgHa - optNitrogenKgHa) / refNitrogenKgHa) * 100.0 else 0.0

    /** Efficience d'utilisation de l'azote (kg grain / kg N apporté) */
    val nueOptKgGrainPerKgN: Double
        get() = if (optNitrogenKgHa > 0.0) (optYieldQha * 100.0) / optNitrogenKgHa else 0.0

    /** Efficience d'absorption (%) : (N absorbé / N apporté) * 100 */
    val recoveryEfficiencyPct: Double
        get() = if (optNitrogenKgHa > 0.0) (nUptakeKgHa / optNitrogenKgHa) * 100.0 else 0.0

    fun toCreateMap(uid: String): Map<String, Any> = buildMap<String, Any?> {
        put("userId", uid)
        put("zone", zone)
        put("siteName", siteName.trim().ifEmpty { "Site" }.take(120))
        put("campaign", campaign.trim().take(32))
        put("systemType", systemType)
        put("refNitrogenKgHa", refNitrogenKgHa.coerceIn(1.0, 600.0))
        put("optNitrogenKgHa", optNitrogenKgHa.coerceIn(0.0, 600.0))
        put("refYieldQha", refYieldQha.coerceIn(0.0, 250.0))
        put("optYieldQha", optYieldQha.coerceIn(0.0, 250.0))
        put("nUptakeKgHa", nUptakeKgHa.coerceIn(0.0, 600.0))
        put("dataOrigin", dataOrigin)
        put("validationStatus", validationStatus)
        put("notes", notes?.trim()?.takeIf { it.isNotEmpty() }?.take(1000))
        put("demoFlag", demoFlag)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }.filterValues { it != null }.mapValues { it.value!! }
}

@Keep
@IgnoreExtraProperties
data class TrainingWorkshop(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val dateStr: String = "2026-03-15",
    val wilaya: String = "",
    val zone: String = BioclimaticZone.SEMI_ARIDE.name,
    val theme: String = "",
    val trainer: String = "",
    val status: String = WorkshopStatus.PLANIFIE.name,
    val reportSummary: String? = null,
    val notes: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val bioclimaticZone: BioclimaticZone get() = BioclimaticZone.fromRaw(zone)
    val workshopStatus: WorkshopStatus get() = WorkshopStatus.fromRaw(status)

    fun toCreateMap(uid: String): Map<String, Any> = buildMap<String, Any?> {
        put("userId", uid)
        put("title", title.trim().take(160))
        put("dateStr", dateStr.trim().take(32))
        put("wilaya", wilaya.trim().take(80))
        put("zone", zone)
        put("theme", theme.trim().take(200))
        put("trainer", trainer.trim().take(120))
        put("status", status)
        put("reportSummary", reportSummary?.trim()?.takeIf { it.isNotEmpty() }?.take(2000))
        put("notes", notes?.trim()?.takeIf { it.isNotEmpty() }?.take(1000))
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }.filterValues { it != null }.mapValues { it.value!! }
}

@Keep
@IgnoreExtraProperties
data class WorkshopParticipant(
    @DocumentId val id: String = "",
    val userId: String = "",
    val workshopId: String = "",
    val fullName: String = "",
    val roleType: String = ParticipantRole.AGRICULTEUR.name,
    val organization: String = "",
    val attended: Boolean = true,
    val assessmentScore: Double? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val role: ParticipantRole get() = ParticipantRole.fromRaw(roleType)

    fun toCreateMap(uid: String): Map<String, Any> = buildMap<String, Any?> {
        put("userId", uid)
        put("workshopId", workshopId.trim().take(128))
        put("fullName", fullName.trim().take(120))
        put("roleType", roleType)
        put("organization", organization.trim().ifEmpty { "Indépendant" }.take(120))
        put("attended", attended)
        put("assessmentScore", assessmentScore?.coerceIn(0.0, 20.0))
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }.filterValues { it != null }.mapValues { it.value!! }
}

@Keep
@IgnoreExtraProperties
data class OiacActivity(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val activityType: String = "Co-expérimentation",
    val dateStr: String = "2026-04-01",
    val partnerUnit: String = "OIAC",
    val status: String = OiacStatus.PLANIFIE.name,
    val outcomes: String? = null,
    val evidenceRef: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val oiacStatus: OiacStatus get() = OiacStatus.fromRaw(status)

    fun toCreateMap(uid: String): Map<String, Any> = buildMap<String, Any?> {
        put("userId", uid)
        put("title", title.trim().take(160))
        put("activityType", activityType.trim().take(100))
        put("dateStr", dateStr.trim().take(32))
        put("partnerUnit", partnerUnit.trim().take(120))
        put("status", status)
        put("outcomes", outcomes?.trim()?.takeIf { it.isNotEmpty() }?.take(1500))
        put("evidenceRef", evidenceRef?.trim()?.takeIf { it.isNotEmpty() }?.take(500))
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }.filterValues { it != null }.mapValues { it.value!! }
}

@Keep
@IgnoreExtraProperties
data class PnrDeliverable(
    @DocumentId val id: String = "",
    val userId: String = "",
    val code: String = "L1",
    val title: String = "",
    val targetYear: Long = 1L,
    val status: String = DeliverableStatus.EN_COURS.name,
    val progressPct: Long = 0L,
    val objective: String = "",
    val kpiSummary: String = "",
    val activitiesDone: String = "",
    val resultsObtained: String = "",
    val evidenceNotes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val deliverableStatus: DeliverableStatus get() = DeliverableStatus.fromRaw(status)

    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "code" to code.trim().take(16),
        "title" to title.trim().take(160),
        "targetYear" to targetYear.coerceIn(1L, 3L),
        "status" to status,
        "progressPct" to progressPct.coerceIn(0L, 100L),
        "objective" to objective.trim().take(1000),
        "kpiSummary" to kpiSummary.trim().take(1000),
        "activitiesDone" to activitiesDone.trim().take(2000),
        "resultsObtained" to resultsObtained.trim().take(2000),
        "evidenceNotes" to evidenceNotes.trim().take(1500),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
    )

    companion object {
        fun officialTemplates(uid: String = ""): List<PnrDeliverable> = listOf(
            PnrDeliverable(
                id = "L1",
                userId = uid,
                code = "L1",
                title = "Essais pluriannuels en parcelles pilotes",
                targetYear = 1L,
                status = DeliverableStatus.EN_COURS.name,
                progressPct = 15L,
                objective = "Installer et suivre des dispositifs expérimentaux dans les 4 étages bioclimatiques algériens (Humide, Subhumide, Semi-aride, Aride).",
                kpiSummary = "4 étages couverts • Blocs/répétitions documentés • Analyses sols avant/après",
                activitiesDone = "Architecture de la base agroécologique et fiches protocoles prêtes pour la Campagne 1.",
                resultsObtained = "En attente de saisie des premières observations de terrain validées.",
                evidenceNotes = "Protocoles d'essais et fiches GPS à joindre."
            ),
            PnrDeliverable(
                id = "L2",
                userId = uid,
                code = "L2",
                title = "Modèles prédictifs IA opérationnels",
                targetYear = 2L,
                status = DeliverableStatus.NON_DEMARRE.name,
                progressPct = 10L,
                objective = "Développer, valider (R², RMSE, MAE) et interpréter (SHAP) des modèles Random Forest, XGBoost, ANN et modèles mixtes.",
                kpiSummary = "Jeux de données réels importés • Validation indépendante • API Python/FastAPI connectée",
                activitiesDone = "Cadre d'interface IA, connecteur FastAPI et analyse DSS Gemini préparés.",
                resultsObtained = "Aucun modèle ML n'est déclaré opérationnel avant entraînement sur données réelles.",
                evidenceNotes = "Notebooks, jeux CSV et métriques de validation à annexer."
            ),
            PnrDeliverable(
                id = "L3",
                userId = uid,
                code = "L3",
                title = "Réduction de 20 à 40 % des apports azotés",
                targetYear = 3L,
                status = DeliverableStatus.NON_DEMARRE.name,
                progressPct = 5L,
                objective = "Comparer les doses de référence et optimisées en mesurant rendements, absorption N et efficience NUE dans les 4 zones.",
                kpiSummary = "Objectif cible : -20 à -40 % N • Rendement maintenu • NUE mesurée",
                activitiesDone = "Module de calcul automatique de réduction et NUE déployé.",
                resultsObtained = "Objectif non acquis à ce stade — en attente d'essais comparatifs validés.",
                evidenceNotes = "Tableaux de bilans azotés et certificats d'analyses à joindre."
            ),
            PnrDeliverable(
                id = "L4",
                userId = uid,
                code = "L4",
                title = "Guides techniques territorialisés",
                targetYear = 3L,
                status = DeliverableStatus.EN_COURS.name,
                progressPct = 10L,
                objective = "Produire 4 guides techniques exportables en PDF (Humide, Subhumide, Semi-aride, Aride) intégrant résultats validés et limites.",
                kpiSummary = "4 guides régionaux PDF • Recommandations traçables • Limites explicites",
                activitiesDone = "Générateur PDF structuré pour les 4 étages bioclimatiques opérationnel.",
                resultsObtained = "Brouillons structurels prêts — en attente de résultats validés pour prescription.",
                evidenceNotes = "Versions finales validées par le comité scientifique."
            ),
            PnrDeliverable(
                id = "L5",
                userId = uid,
                code = "L5",
                title = "Formation, transfert et partenariat OIAC",
                targetYear = 3L,
                status = DeliverableStatus.NON_DEMARRE.name,
                progressPct = 5L,
                objective = "Organiser des ateliers pratiques pour agriculteurs et techniciens, évaluer les acquis et documenter les actions avec l'OIAC.",
                kpiSummary = "Ateliers réalisés • Listes de présence PDF • Évaluations /20 • Activités OIAC",
                activitiesDone = "Module de gestion des ateliers, participants et espace OIAC déployés.",
                resultsObtained = "En attente de planification des premiers ateliers pilotes.",
                evidenceNotes = "Listes de présence signées et rapports de formation à archiver."
            )
        )
    }
}

@Keep
@IgnoreExtraProperties
data class DssAnalysisLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val scenarioTitle: String = "",
    val zone: String = BioclimaticZone.SEMI_ARIDE.name,
    val rotationName: String = "",
    val modelUsed: String = "gemini-4-carbon (HIGH)",
    val validationQuality: String = "Exploratoire — À valider par essais",
    val uncertaintySummary: String = "",
    val dataUsedSummary: String = "",
    val recommendationText: String = "",
    val limitsText: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val bioclimaticZone: BioclimaticZone get() = BioclimaticZone.fromRaw(zone)

    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "scenarioTitle" to scenarioTitle.trim().take(160),
        "zone" to zone,
        "rotationName" to rotationName.trim().take(140),
        "modelUsed" to modelUsed.trim().take(120),
        "validationQuality" to validationQuality.trim().take(200),
        "uncertaintySummary" to uncertaintySummary.trim().take(600),
        "dataUsedSummary" to dataUsedSummary.trim().take(1500),
        "recommendationText" to recommendationText.trim().take(12000),
        "limitsText" to limitsText.trim().take(2000),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
    )
}
