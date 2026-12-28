package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.example.data.model.AgroSite
import com.example.data.model.BioclimaticZone
import com.example.data.model.CropRotation
import com.example.data.model.DataOrigin
import com.example.data.model.DssAnalysisLog
import com.example.data.model.ExperimentalTrial
import com.example.data.model.NitrogenRecord
import com.example.data.model.OiacActivity
import com.example.data.model.PnrDeliverable
import com.example.data.model.SystemType
import com.example.data.model.TrainingWorkshop
import com.example.data.model.ValidationStatus
import com.example.data.model.WorkshopParticipant
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CerealLegRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Connexion Google requise pour accéder à Firestore.")

    private fun userCol(uid: String, subcollection: String) =
        db.collection("users").document(uid).collection(subcollection)

    private inline fun <reified T : Any> observeSubcollection(
        uid: String,
        subcollection: String
    ): Flow<List<T>> = flow {
        require(uid.isNotBlank()) { "UID requis" }
        val path = "users/$uid/$subcollection"
        emitAll(
            userCol(uid, subcollection)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        T::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeSites(uid: String): Flow<List<AgroSite>> = observeSubcollection(uid, "sites")
    fun observeTrials(uid: String): Flow<List<ExperimentalTrial>> = observeSubcollection(uid, "trials")
    fun observeRotations(uid: String): Flow<List<CropRotation>> = observeSubcollection(uid, "rotations")
    fun observeNitrogenRecords(uid: String): Flow<List<NitrogenRecord>> = observeSubcollection(uid, "nitrogen_records")
    fun observeWorkshops(uid: String): Flow<List<TrainingWorkshop>> = observeSubcollection(uid, "workshops")
    fun observeParticipants(uid: String): Flow<List<WorkshopParticipant>> = observeSubcollection(uid, "participants")
    fun observeOiacActivities(uid: String): Flow<List<OiacActivity>> = observeSubcollection(uid, "oiac_activities")
    fun observeDeliverables(uid: String): Flow<List<PnrDeliverable>> = observeSubcollection(uid, "deliverables")
    fun observeDssLogs(uid: String): Flow<List<DssAnalysisLog>> = observeSubcollection(uid, "dss_logs")

    private suspend fun createDoc(
        subcollection: String,
        docId: String? = null,
        payloadBuilder: (String) -> Map<String, Any>
    ): Result<String> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/$subcollection"
        return try {
            val uid = requireUserId()
            val ref = if (docId.isNullOrBlank()) {
                userCol(uid, subcollection).document()
            } else {
                userCol(uid, subcollection).document(docId)
            }
            path = ref.path
            ref.set(payloadBuilder(uid)).await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    private suspend fun updateDoc(
        subcollection: String,
        docId: String,
        fields: Map<String, Any>
    ): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/$subcollection/$docId"
        return try {
            val uid = requireUserId()
            require(docId.isNotBlank()) { "ID document requis" }
            val ref = userCol(uid, subcollection).document(docId)
            path = ref.path
            val payload = fields.toMutableMap().apply {
                put("updatedAt", FieldValue.serverTimestamp())
            }
            ref.update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    private suspend fun deleteDoc(subcollection: String, docId: String): Result<Unit> {
        var path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/$subcollection/$docId"
        return try {
            val uid = requireUserId()
            require(docId.isNotBlank()) { "ID document requis" }
            val ref = userCol(uid, subcollection).document(docId)
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun addSite(site: AgroSite): Result<String> =
        createDoc("sites") { uid -> site.toCreateMap(uid) }

    suspend fun deleteSite(id: String): Result<Unit> = deleteDoc("sites", id)

    suspend fun addTrial(trial: ExperimentalTrial): Result<String> =
        createDoc("trials") { uid -> trial.toCreateMap(uid) }

    suspend fun updateTrialValidation(id: String, status: ValidationStatus): Result<Unit> =
        updateDoc("trials", id, mapOf("validationStatus" to status.name))

    suspend fun deleteTrial(id: String): Result<Unit> = deleteDoc("trials", id)

    suspend fun addRotation(rotation: CropRotation): Result<String> =
        createDoc("rotations") { uid -> rotation.toCreateMap(uid) }

    suspend fun deleteRotation(id: String): Result<Unit> = deleteDoc("rotations", id)

    suspend fun addNitrogenRecord(record: NitrogenRecord): Result<String> =
        createDoc("nitrogen_records") { uid -> record.toCreateMap(uid) }

    suspend fun deleteNitrogenRecord(id: String): Result<Unit> = deleteDoc("nitrogen_records", id)

    suspend fun addWorkshop(workshop: TrainingWorkshop): Result<String> =
        createDoc("workshops") { uid -> workshop.toCreateMap(uid) }

    suspend fun updateWorkshopStatus(id: String, status: String, reportSummary: String? = null): Result<Unit> {
        val map = buildMap<String, Any> {
            put("status", status)
            if (!reportSummary.isNullOrBlank()) {
                put("reportSummary", reportSummary.trim().take(2000))
            }
        }
        return updateDoc("workshops", id, map)
    }

    suspend fun deleteWorkshop(id: String): Result<Unit> = deleteDoc("workshops", id)

    suspend fun addParticipant(participant: WorkshopParticipant): Result<String> =
        createDoc("participants") { uid -> participant.toCreateMap(uid) }

    suspend fun toggleParticipantAttendance(id: String, attended: Boolean): Result<Unit> =
        updateDoc("participants", id, mapOf("attended" to attended))

    suspend fun deleteParticipant(id: String): Result<Unit> = deleteDoc("participants", id)

    suspend fun addOiacActivity(activity: OiacActivity): Result<String> =
        createDoc("oiac_activities") { uid -> activity.toCreateMap(uid) }

    suspend fun deleteOiacActivity(id: String): Result<Unit> = deleteDoc("oiac_activities", id)

    suspend fun upsertDeliverable(deliverable: PnrDeliverable): Result<String> {
        val id = deliverable.code.trim().ifEmpty { "L1" }
        return createDoc("deliverables", id) { uid -> deliverable.toCreateMap(uid) }
    }

    suspend fun updateDeliverableProgress(
        id: String,
        status: String,
        progressPct: Long,
        activitiesDone: String,
        resultsObtained: String,
        evidenceNotes: String
    ): Result<Unit> = updateDoc(
        "deliverables",
        id,
        mapOf(
            "status" to status,
            "progressPct" to progressPct.coerceIn(0L, 100L),
            "activitiesDone" to activitiesDone.trim().take(2000),
            "resultsObtained" to resultsObtained.trim().take(2000),
            "evidenceNotes" to evidenceNotes.trim().take(1500),
        )
    )

    suspend fun addDssLog(log: DssAnalysisLog): Result<String> =
        createDoc("dss_logs") { uid -> log.toCreateMap(uid) }

    suspend fun ensureDefaultDeliverables(existing: List<PnrDeliverable>): Result<Unit> {
        return try {
            val uid = requireUserId()
            val existingCodes = existing.map { it.code }.toSet()
            for (tpl in PnrDeliverable.officialTemplates(uid)) {
                if (tpl.code !in existingCodes) {
                    userCol(uid, "deliverables").document(tpl.code).set(tpl.toCreateMap(uid)).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/${auth.currentUser?.uid}/deliverables")
            Result.failure(e)
        }
    }

    /**
     * Charge uniquement des MODÈLES PÉDAGOGIQUES clairement marqués ESTIMATED + demoFlag=true.
     * Aucune valeur n'est présentée comme une observation scientifique mesurée sur le terrain.
     */
    suspend fun loadEducationalExamples(): Result<Unit> {
        return try {
            val uid = requireUserId()
            val exampleSites = listOf(
                AgroSite(
                    name = "Modèle pilote Jijel (Exemple)",
                    wilaya = "Jijel",
                    zone = BioclimaticZone.HUMIDE.name,
                    latitude = 36.82,
                    longitude = 5.77,
                    altitudeM = 45.0,
                    rainfallMm = 920.0,
                    tempAvgC = 17.8,
                    soilTexture = "Argilo-limoneux",
                    dataOrigin = DataOrigin.ESTIMATED.name,
                    sentinelStatus = "Préparé API Sentinel-2 (non connecté)",
                    notes = "EXEMPLE PÉDAGOGIQUE NON MESURÉ — Remplacer par relevés GPS et analyses réelles."
                ),
                AgroSite(
                    name = "Modèle pilote Guelma (Exemple)",
                    wilaya = "Guelma",
                    zone = BioclimaticZone.SUBHUMIDE.name,
                    latitude = 36.46,
                    longitude = 7.43,
                    altitudeM = 280.0,
                    rainfallMm = 680.0,
                    tempAvgC = 16.9,
                    soilTexture = "Vertisol argileux",
                    dataOrigin = DataOrigin.ESTIMATED.name,
                    sentinelStatus = "Préparé API Sentinel-2 (non connecté)",
                    notes = "EXEMPLE PÉDAGOGIQUE NON MESURÉ."
                ),
                AgroSite(
                    name = "Modèle pilote Sétif (Exemple)",
                    wilaya = "Sétif",
                    zone = BioclimaticZone.SEMI_ARIDE.name,
                    latitude = 36.19,
                    longitude = 5.41,
                    altitudeM = 1096.0,
                    rainfallMm = 410.0,
                    tempAvgC = 14.2,
                    soilTexture = "Limono-argilo-calcaire",
                    dataOrigin = DataOrigin.ESTIMATED.name,
                    sentinelStatus = "Préparé API Sentinel-2 (non connecté)",
                    notes = "EXEMPLE PÉDAGOGIQUE NON MESURÉ."
                ),
                AgroSite(
                    name = "Modèle pilote Djelfa (Exemple)",
                    wilaya = "Djelfa",
                    zone = BioclimaticZone.ARIDE.name,
                    latitude = 34.67,
                    longitude = 3.26,
                    altitudeM = 1138.0,
                    rainfallMm = 260.0,
                    tempAvgC = 15.6,
                    soilTexture = "Limono-sableux gypso-calcaire",
                    dataOrigin = DataOrigin.ESTIMATED.name,
                    sentinelStatus = "Préparé API Sentinel-2 (non connecté)",
                    notes = "EXEMPLE PÉDAGOGIQUE NON MESURÉ."
                ),
            )
            exampleSites.forEach { site ->
                userCol(uid, "sites").document().set(site.toCreateMap(uid)).await()
            }

            val exampleRotations = listOf(
                CropRotation(
                    name = "Témoin monoculture (Exemple)",
                    zone = BioclimaticZone.SEMI_ARIDE.name,
                    systemType = SystemType.MONOCULTURE.name,
                    years = 3L,
                    crops = listOf("Blé dur", "Blé dur", "Orge"),
                    dataOrigin = DataOrigin.ESTIMATED.name,
                    validationStatus = ValidationStatus.EN_ATTENTE.name,
                    productivityScore = 62.0,
                    soilFertilityScore = 38.0,
                    fertilizerSavingPct = 0.0,
                    phytosanitarySavingPct = 0.0,
                    waterSavingPct = 5.0,
                    climateResilienceScore = 40.0,
                    profitabilityScore = 48.0,
                    uncertaintyPct = 28.0,
                    notes = "EXEMPLE INDICATIF — Non issu d'essais validés."
                ),
                CropRotation(
                    name = "Blé dur – Pois chiche – Orge (Exemple)",
                    zone = BioclimaticZone.SEMI_ARIDE.name,
                    systemType = SystemType.CEREALE_LEGUMINEUSE.name,
                    years = 3L,
                    crops = listOf("Blé dur", "Pois chiche", "Orge"),
                    dataOrigin = DataOrigin.ESTIMATED.name,
                    validationStatus = ValidationStatus.A_VALIDER.name,
                    productivityScore = 71.0,
                    soilFertilityScore = 74.0,
                    fertilizerSavingPct = 22.0,
                    phytosanitarySavingPct = 18.0,
                    waterSavingPct = 14.0,
                    climateResilienceScore = 72.0,
                    profitabilityScore = 68.0,
                    uncertaintyPct = 22.0,
                    notes = "EXEMPLE INDICATIF — À valider sur les parcelles pilotes."
                ),
                CropRotation(
                    name = "Diversifiée 4 ans (Exemple)",
                    zone = BioclimaticZone.SUBHUMIDE.name,
                    systemType = SystemType.DIVERSIFIEE.name,
                    years = 4L,
                    crops = listOf("Blé dur", "Féverole", "Blé tendre", "Vesce"),
                    dataOrigin = DataOrigin.ESTIMATED.name,
                    validationStatus = ValidationStatus.A_VALIDER.name,
                    productivityScore = 76.0,
                    soilFertilityScore = 82.0,
                    fertilizerSavingPct = 28.0,
                    phytosanitarySavingPct = 25.0,
                    waterSavingPct = 16.0,
                    climateResilienceScore = 78.0,
                    profitabilityScore = 74.0,
                    uncertaintyPct = 24.0,
                    notes = "EXEMPLE INDICATIF — Non validé scientifiquement."
                )
            )
            exampleRotations.forEach { rot ->
                userCol(uid, "rotations").document().set(rot.toCreateMap(uid)).await()
            }

            val exampleNitrogen = listOf(
                NitrogenRecord(
                    zone = BioclimaticZone.HUMIDE.name,
                    siteName = "Modèle Jijel (Exemple)",
                    campaign = "2025/2026",
                    systemType = SystemType.CEREALE_LEGUMINEUSE.name,
                    refNitrogenKgHa = 140.0,
                    optNitrogenKgHa = 105.0,
                    refYieldQha = 42.0,
                    optYieldQha = 41.0,
                    nUptakeKgHa = 82.0,
                    dataOrigin = DataOrigin.ESTIMATED.name,
                    validationStatus = ValidationStatus.EN_ATTENTE.name,
                    demoFlag = true,
                    notes = "EXEMPLE PÉDAGOGIQUE — Ne constitue pas un résultat PNR acquis."
                ),
                NitrogenRecord(
                    zone = BioclimaticZone.SUBHUMIDE.name,
                    siteName = "Modèle Guelma (Exemple)",
                    campaign = "2025/2026",
                    systemType = SystemType.CEREALE_LEGUMINEUSE.name,
                    refNitrogenKgHa = 120.0,
                    optNitrogenKgHa = 90.0,
                    refYieldQha = 36.0,
                    optYieldQha = 35.5,
                    nUptakeKgHa = 68.0,
                    dataOrigin = DataOrigin.ESTIMATED.name,
                    validationStatus = ValidationStatus.EN_ATTENTE.name,
                    demoFlag = true,
                    notes = "EXEMPLE PÉDAGOGIQUE — Ne constitue pas un résultat PNR acquis."
                ),
                NitrogenRecord(
                    zone = BioclimaticZone.SEMI_ARIDE.name,
                    siteName = "Modèle Sétif (Exemple)",
                    campaign = "2025/2026",
                    systemType = SystemType.CEREALE_LEGUMINEUSE.name,
                    refNitrogenKgHa = 90.0,
                    optNitrogenKgHa = 70.0,
                    refYieldQha = 22.0,
                    optYieldQha = 21.8,
                    nUptakeKgHa = 49.0,
                    dataOrigin = DataOrigin.ESTIMATED.name,
                    validationStatus = ValidationStatus.EN_ATTENTE.name,
                    demoFlag = true,
                    notes = "EXEMPLE PÉDAGOGIQUE — Ne constitue pas un résultat PNR acquis."
                ),
            )
            exampleNitrogen.forEach { nr ->
                userCol(uid, "nitrogen_records").document().set(nr.toCreateMap(uid)).await()
            }

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/${auth.currentUser?.uid}/demo")
            Result.failure(e)
        }
    }
}
