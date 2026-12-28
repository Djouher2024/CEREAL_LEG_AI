package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.UiState
import com.example.data.ai.AgronomyAiService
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
import com.example.data.remote.FastApiConnector
import com.example.data.remote.FastApiPingResult
import com.example.data.repository.CerealLegRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import java.util.Locale

sealed interface AiStreamState {
    data object Idle : AiStreamState
    data object Loading : AiStreamState
    data class Streaming(val text: String) : AiStreamState
    data class Success(val text: String) : AiStreamState
    data class Error(val message: String) : AiStreamState
}

class CerealLegViewModel(
    private val repository: CerealLegRepository,
    val currentUserId: String,
    private val aiService: AgronomyAiService = AgronomyAiService(),
    private val fastApiConnector: FastApiConnector = FastApiConnector(),
) : ViewModel() {

    private var deliverablesSeeded = false

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val events: SharedFlow<String> = _events.asSharedFlow()

    private val _dssAiState = MutableStateFlow<AiStreamState>(AiStreamState.Idle)
    val dssAiState: StateFlow<AiStreamState> = _dssAiState.asStateFlow()

    private val _guideDraftState = MutableStateFlow<Map<BioclimaticZone, AiStreamState>>(emptyMap())
    val guideDraftState: StateFlow<Map<BioclimaticZone, AiStreamState>> = _guideDraftState.asStateFlow()

    private val _fastApiUrl = MutableStateFlow("")
    val fastApiUrl: StateFlow<String> = _fastApiUrl.asStateFlow()

    private val _fastApiStatus = MutableStateFlow<FastApiPingResult?>(null)
    val fastApiStatus: StateFlow<FastApiPingResult?> = _fastApiStatus.asStateFlow()

    private val _isPingingFastApi = MutableStateFlow(false)
    val isPingingFastApi: StateFlow<Boolean> = _isPingingFastApi.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private fun <T> Flow<List<T>>.toUiStateFlow(tag: String): StateFlow<UiState<List<T>>> =
        this.map<List<T>, UiState<List<T>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Erreur flux $tag", rootError)
                emit(UiState.Error(rootError.message ?: "Erreur de synchronisation $tag"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    val sitesState: StateFlow<UiState<List<AgroSite>>> =
        repository.observeSites(currentUserId).toUiStateFlow("sites")

    val trialsState: StateFlow<UiState<List<ExperimentalTrial>>> =
        repository.observeTrials(currentUserId).toUiStateFlow("trials")

    val rotationsState: StateFlow<UiState<List<CropRotation>>> =
        repository.observeRotations(currentUserId).toUiStateFlow("rotations")

    val nitrogenState: StateFlow<UiState<List<NitrogenRecord>>> =
        repository.observeNitrogenRecords(currentUserId).toUiStateFlow("nitrogen")

    val workshopsState: StateFlow<UiState<List<TrainingWorkshop>>> =
        repository.observeWorkshops(currentUserId).toUiStateFlow("workshops")

    val participantsState: StateFlow<UiState<List<WorkshopParticipant>>> =
        repository.observeParticipants(currentUserId).toUiStateFlow("participants")

    val oiacState: StateFlow<UiState<List<OiacActivity>>> =
        repository.observeOiacActivities(currentUserId).toUiStateFlow("oiac")

    val deliverablesState: StateFlow<UiState<List<PnrDeliverable>>> =
        repository.observeDeliverables(currentUserId)
            .onEach { list ->
                if (!deliverablesSeeded && list.size < 5) {
                    deliverablesSeeded = true
                    viewModelScope.launch {
                        repository.ensureDefaultDeliverables(list)
                    }
                }
            }
            .toUiStateFlow("deliverables")

    val dssLogsState: StateFlow<UiState<List<DssAnalysisLog>>> =
        repository.observeDssLogs(currentUserId).toUiStateFlow("dss_logs")

    private fun runMutation(successMessage: String, block: suspend () -> Result<*>) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                val res = block()
                res.onSuccess {
                    _events.tryEmit(successMessage)
                }.onFailure { err ->
                    _events.tryEmit("Erreur : ${err.localizedMessage ?: "opération refusée"}")
                }
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun addSite(site: AgroSite) = runMutation("Site pilote enregistré dans Firestore.") {
        repository.addSite(site)
    }

    fun deleteSite(id: String) = runMutation("Site supprimé.") {
        repository.deleteSite(id)
    }

    fun addTrial(trial: ExperimentalTrial) = runMutation("Essai expérimental enregistré.") {
        repository.addTrial(trial)
    }

    fun updateTrialValidation(id: String, status: ValidationStatus) =
        runMutation("Statut mis à jour : ${status.labelFr}.") {
            repository.updateTrialValidation(id, status)
        }

    fun deleteTrial(id: String) = runMutation("Essai supprimé.") {
        repository.deleteTrial(id)
    }

    fun importTrialsBatch(trials: List<ExperimentalTrial>) {
        if (trials.isEmpty()) {
            _events.tryEmit("Aucune ligne valide trouvée dans le CSV.")
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            var count = 0
            try {
                for (trial in trials.take(100)) {
                    if (repository.addTrial(trial).isSuccess) count++
                }
                _events.tryEmit("$count essai(s) importé(s) depuis le fichier CSV.")
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun addRotation(rotation: CropRotation) = runMutation("Rotation enregistrée.") {
        repository.addRotation(rotation)
    }

    fun deleteRotation(id: String) = runMutation("Rotation supprimée.") {
        repository.deleteRotation(id)
    }

    fun addNitrogenRecord(record: NitrogenRecord) = runMutation("Mesure azote enregistrée.") {
        repository.addNitrogenRecord(record)
    }

    fun deleteNitrogenRecord(id: String) = runMutation("Enregistrement azote supprimé.") {
        repository.deleteNitrogenRecord(id)
    }

    fun addWorkshop(workshop: TrainingWorkshop) = runMutation("Atelier enregistré.") {
        repository.addWorkshop(workshop)
    }

    fun updateWorkshopStatus(id: String, status: String, reportSummary: String?) =
        runMutation("Atelier mis à jour.") {
            repository.updateWorkshopStatus(id, status, reportSummary)
        }

    fun deleteWorkshop(id: String) = runMutation("Atelier supprimé.") {
        repository.deleteWorkshop(id)
    }

    fun addParticipant(participant: WorkshopParticipant) = runMutation("Participant ajouté.") {
        repository.addParticipant(participant)
    }

    fun toggleParticipantAttendance(id: String, attended: Boolean) =
        runMutation(if (attended) "Marqué présent." else "Marqué absent.") {
            repository.toggleParticipantAttendance(id, attended)
        }

    fun deleteParticipant(id: String) = runMutation("Participant retiré.") {
        repository.deleteParticipant(id)
    }

    fun addOiacActivity(activity: OiacActivity) = runMutation("Activité OIAC enregistrée.") {
        repository.addOiacActivity(activity)
    }

    fun deleteOiacActivity(id: String) = runMutation("Activité OIAC supprimée.") {
        repository.deleteOiacActivity(id)
    }

    fun updateDeliverable(
        deliverable: PnrDeliverable,
        status: String,
        progressPct: Long,
        activitiesDone: String,
        resultsObtained: String,
        evidenceNotes: String
    ) = runMutation("Livrable ${deliverable.code} mis à jour.") {
        repository.updateDeliverableProgress(
            id = deliverable.id.ifBlank { deliverable.code },
            status = status,
            progressPct = progressPct,
            activitiesDone = activitiesDone,
            resultsObtained = resultsObtained,
            evidenceNotes = evidenceNotes
        )
    }

    fun loadEducationalExamples() = runMutation(
        "Modèles pédagogiques chargés (tous marqués ESTIMÉ / Non mesuré)."
    ) {
        repository.loadEducationalExamples()
    }

    fun updateFastApiUrl(url: String) {
        _fastApiUrl.value = url
    }

    fun testFastApiConnection() {
        val url = _fastApiUrl.value
        viewModelScope.launch {
            _isPingingFastApi.value = true
            try {
                _fastApiStatus.value = fastApiConnector.pingHealthEndpoint(url)
            } finally {
                _isPingingFastApi.value = false
            }
        }
    }

    fun runDeepDssAnalysis(
        zone: BioclimaticZone,
        soilTexture: String,
        soilOmPct: Double,
        soilPh: Double,
        rainfallMm: Double,
        rotationSummary: String,
        systemType: SystemType,
        targetNReductionPct: Double,
        trials: List<ExperimentalTrial>,
        nitrogenRecords: List<NitrogenRecord>,
    ) {
        val measuredTrials = trials.filter { it.zone == zone.name && it.dataOrigin == DataOrigin.MEASURED.name }
        val measuredN = nitrogenRecords.filter { it.zone == zone.name && it.dataOrigin == DataOrigin.MEASURED.name }
        val dataUsed = buildString {
            append("Essais mesurés dans l'étage ${zone.labelFr} : ${measuredTrials.size}. ")
            append("Bilans azotés mesurés : ${measuredN.size}. ")
            if (measuredTrials.isNotEmpty()) {
                val avgY = measuredTrials.map { it.yieldQha }.average()
                val avgN = measuredTrials.map { it.nAppliedKgHa }.average()
                append(String.format(Locale.US, "Rendement moyen mesuré = %.1f q/ha, N moyen = %.0f kg/ha. ", avgY, avgN))
            }
            if (measuredN.isNotEmpty()) {
                val avgRed = measuredN.map { it.reductionPct }.average()
                append(String.format(Locale.US, "Réduction N mesurée moyenne = %.1f %%. ", avgRed))
            }
        }

        val prompt = """
            Analyse ce scénario agricole algérien pour le système d'aide à la décision CEREAL-LEG AI :
            - Étage bioclimatique : ${zone.labelFr} (${zone.rainfallRange}, wilayas : ${zone.representativeWilayas})
            - Contrainte dominante : ${zone.mainConstraint}
            - Sol : texture $soilTexture, matière organique ${String.format(Locale.US, "%.2f", soilOmPct)} %, pH ${String.format(Locale.US, "%.1f", soilPh)}
            - Pluviométrie annuelle saisie : ${String.format(Locale.US, "%.0f", rainfallMm)} mm
            - Système étudié : ${systemType.labelFr}
            - Séquence / Rotation : $rotationSummary
            - Scénario de réduction d'azote testé : -${String.format(Locale.US, "%.0f", targetNReductionPct)} % (objectif PNR non encore acquis)
            - Traçabilité des données locales fournies : $dataUsed

            Fournis une évaluation rigoureuse, prudente et actionnable sans inventer de mesures de terrain ni prétendre que les modèles ML sont déjà entraînés.
        """.trimIndent()

        viewModelScope.launch {
            _dssAiState.value = AiStreamState.Loading
            try {
                var latestText = ""
                withTimeout(HIGH_THINKING_TIMEOUT_MS) {
                    aiService.streamDeepAnalysis(prompt).collect { text ->
                        latestText = text
                        _dssAiState.value = AiStreamState.Streaming(text)
                    }
                }
                if (latestText.isNotBlank()) {
                    _dssAiState.value = AiStreamState.Success(latestText)
                    repository.addDssLog(
                        DssAnalysisLog(
                            scenarioTitle = "${zone.labelFr} • ${systemType.shortLabel}",
                            zone = zone.name,
                            rotationName = rotationSummary.take(140),
                            modelUsed = "gemini-4-carbon (ThinkingLevel.HIGH)",
                            validationQuality = if (measuredTrials.size >= 3) "Partielle (${measuredTrials.size} essais mesurés)" else "Exploratoire (données terrain insuffisantes)",
                            uncertaintySummary = if (measuredTrials.isEmpty()) "Élevée (±30–40 % : aucun essai local validé)" else "Modérée à élevée — validation pluriannuelle requise",
                            dataUsedSummary = dataUsed.take(1500),
                            recommendationText = latestText.take(12000),
                            limitsText = "Analyse générée par raisonnement IA exploratoire (Firebase AI Logic). Ne remplace pas la validation sur parcelles pilotes ni les prescriptions officielles."
                        )
                    )
                } else {
                    _dssAiState.value = AiStreamState.Error("Le modèle n'a renvoyé aucun texte.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "DSS high-thinking timeout", e)
                _dssAiState.value = AiStreamState.Error("Délai dépassé pour l'analyse approfondie. Réessayez.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "DSS AI error", e)
                _dssAiState.value = AiStreamState.Error(e.localizedMessage ?: "Erreur lors de l'analyse IA.")
            }
        }
    }

    fun generateGuideDraft(
        zone: BioclimaticZone,
        trials: List<ExperimentalTrial>,
        nitrogenRecords: List<NitrogenRecord>,
    ) {
        val zoneTrials = trials.filter { it.zone == zone.name }
        val zoneN = nitrogenRecords.filter { it.zone == zone.name && it.dataOrigin == DataOrigin.MEASURED.name }
        val prompt = """
            Rédige un brouillon synthétique de guide technique territorialisé pour l'étage bioclimatique **${zone.labelFr}** en Algérie (${zone.rainfallRange}, sols : ${zone.typicalSoil}, contrainte : ${zone.mainConstraint}).
            Céréales ciblées : ${zone.recommendedCereals.joinToString(", ")}.
            Légumineuses ciblées : ${zone.recommendedLegumes.joinToString(", ")}.
            Nombre d'essais enregistrés dans l'application : ${zoneTrials.size} (dont ${zoneTrials.count { it.dataOrigin == DataOrigin.MEASURED.name && it.validationStatus == ValidationStatus.VALIDE.name }} mesurés et validés).
            Bilans azotés mesurés : ${zoneN.size}.

            Présente :
            1) Contexte pédoclimatique et objectifs agronomiques
            2) Itinéraires de rotation céréales–légumineuses à tester prioritairement
            3) Principes de gestion de la fertilité des sols et de l'azote (sans affirmer -20 à -40 % comme acquis)
            4) Indicateurs de suivi terrain recommandés
            5) Limites actuelles et conditions de validation avant prescription
        """.trimIndent()

        viewModelScope.launch {
            _guideDraftState.value = _guideDraftState.value + (zone to AiStreamState.Loading)
            try {
                var latest = ""
                withTimeout(HIGH_THINKING_TIMEOUT_MS) {
                    aiService.streamDeepAnalysis(prompt).collect { text ->
                        latest = text
                        _guideDraftState.value = _guideDraftState.value + (zone to AiStreamState.Streaming(text))
                    }
                }
                if (latest.isNotBlank()) {
                    _guideDraftState.value = _guideDraftState.value + (zone to AiStreamState.Success(latest))
                } else {
                    _guideDraftState.value = _guideDraftState.value + (zone to AiStreamState.Error("Réponse vide."))
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Guide draft timeout", e)
                _guideDraftState.value = _guideDraftState.value + (zone to AiStreamState.Error("Délai dépassé."))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Guide draft error", e)
                _guideDraftState.value = _guideDraftState.value + (zone to AiStreamState.Error(e.localizedMessage ?: "Erreur IA."))
            }
        }
    }

    fun emitNotice(message: String) {
        _events.tryEmit(message)
    }

    private companion object {
        const val TAG = "CerealLegVM"
        const val HIGH_THINKING_TIMEOUT_MS = 120_000L
    }
}
