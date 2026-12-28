package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.core.UiState
import com.example.core.configureAppCheck
import com.example.core.performGoogleSignOut
import com.example.data.repository.CerealLegRepository
import com.example.ui.screens.AiAndDssScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.FieldDatabaseScreen
import com.example.ui.screens.GisAndNitrogenScreen
import com.example.ui.screens.GuidelinesAndTransferScreen
import com.example.ui.screens.PnrDashboardScreen
import com.example.ui.theme.CerealLegTheme
import com.example.ui.viewmodel.CerealLegViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent BEFORE setContent, ViewModels, or Firebase ops
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            CerealLegTheme {
                CerealLegRootApp()
            }
        }
    }
}

private enum class AppDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    DASHBOARD("dashboard", "PNR", Icons.Rounded.Dashboard, Icons.Outlined.Dashboard),
    FIELD("field", "Essais", Icons.Rounded.Science, Icons.Outlined.Science),
    GIS_NITROGEN("gis_nitrogen", "SIG / N", Icons.Rounded.Map, Icons.Outlined.Map),
    AI_DSS("ai_dss", "IA / DSS", Icons.Rounded.Psychology, Icons.Outlined.Psychology),
    GUIDELINES("guidelines_transfer", "Guides", Icons.Rounded.MenuBook, Icons.Outlined.MenuBook),
}

@Composable
private fun CerealLegRootApp() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            AuthenticatedWorkspace(
                currentUserId = user.uid,
                userEmail = user.email
            )
        }
    }
}

@Composable
private fun AuthenticatedWorkspace(
    currentUserId: String,
    userEmail: String?
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: CerealLegViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY manquant dans CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                CerealLegViewModel(
                    repository = CerealLegRepository(db),
                    currentUserId = currentUserId
                )
            }
        }
    )

    val sitesState by viewModel.sitesState.collectAsStateWithLifecycle()
    val trialsState by viewModel.trialsState.collectAsStateWithLifecycle()
    val rotationsState by viewModel.rotationsState.collectAsStateWithLifecycle()
    val nitrogenState by viewModel.nitrogenState.collectAsStateWithLifecycle()
    val workshopsState by viewModel.workshopsState.collectAsStateWithLifecycle()
    val participantsState by viewModel.participantsState.collectAsStateWithLifecycle()
    val oiacState by viewModel.oiacState.collectAsStateWithLifecycle()
    val deliverablesState by viewModel.deliverablesState.collectAsStateWithLifecycle()
    val dssLogsState by viewModel.dssLogsState.collectAsStateWithLifecycle()

    val dssAiState by viewModel.dssAiState.collectAsStateWithLifecycle()
    val guideDraftState by viewModel.guideDraftState.collectAsStateWithLifecycle()
    val fastApiUrl by viewModel.fastApiUrl.collectAsStateWithLifecycle()
    val fastApiStatus by viewModel.fastApiStatus.collectAsStateWithLifecycle()
    val isPingingFastApi by viewModel.isPingingFastApi.collectAsStateWithLifecycle()

    val sites = (sitesState as? UiState.Success)?.data.orEmpty()
    val trials = (trialsState as? UiState.Success)?.data.orEmpty()
    val rotations = (rotationsState as? UiState.Success)?.data.orEmpty()
    val nitrogenRecords = (nitrogenState as? UiState.Success)?.data.orEmpty()
    val workshops = (workshopsState as? UiState.Success)?.data.orEmpty()
    val participants = (participantsState as? UiState.Success)?.data.orEmpty()
    val oiacActivities = (oiacState as? UiState.Success)?.data.orEmpty()
    val deliverables = (deliverablesState as? UiState.Success)?.data.orEmpty()
    val dssLogs = (dssLogsState as? UiState.Success)?.data.orEmpty()

    var currentDest by remember { mutableStateOf(AppDestination.DASHBOARD) }
    val snackbarHostState = remember { SnackbarHostState() }

    BackHandler(enabled = currentDest != AppDestination.DASHBOARD) {
        currentDest = AppDestination.DASHBOARD
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 840.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar {
                        AppDestination.entries.forEach { dest ->
                            val selected = currentDest == dest
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentDest = dest },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label, maxLines = 1) },
                                modifier = Modifier.testTag("nav_${dest.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(modifier = Modifier.fillMaxHeight()) {
                        AppDestination.entries.forEach { dest ->
                            val selected = currentDest == dest
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentDest = dest },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = { Text(dest.label, maxLines = 1) },
                                modifier = Modifier.testTag("rail_${dest.route}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    when (currentDest) {
                        AppDestination.DASHBOARD -> PnrDashboardScreen(
                            userEmail = userEmail,
                            sites = sites,
                            trials = trials,
                            nitrogenRecords = nitrogenRecords,
                            workshops = workshops,
                            participants = participants,
                            oiacActivities = oiacActivities,
                            deliverables = deliverables,
                            onUpdateDeliverable = viewModel::updateDeliverable,
                            onLoadExamples = viewModel::loadEducationalExamples,
                            onNavigateToModule = { route ->
                                AppDestination.entries.firstOrNull { it.route == route }?.let {
                                    currentDest = it
                                }
                            },
                            onSignOut = {
                                performGoogleSignOut(credentialManager, scope)
                            },
                            onNotice = viewModel::emitNotice
                        )

                        AppDestination.FIELD -> FieldDatabaseScreen(
                            sites = sites,
                            trials = trials,
                            rotations = rotations,
                            onAddSite = viewModel::addSite,
                            onAddTrial = viewModel::addTrial,
                            onUpdateTrialValidation = viewModel::updateTrialValidation,
                            onDeleteTrial = viewModel::deleteTrial,
                            onImportTrialsCsv = viewModel::importTrialsBatch,
                            onAddRotation = viewModel::addRotation,
                            onDeleteRotation = viewModel::deleteRotation,
                            onNotice = viewModel::emitNotice
                        )

                        AppDestination.GIS_NITROGEN -> GisAndNitrogenScreen(
                            sites = sites,
                            nitrogenRecords = nitrogenRecords,
                            onAddNitrogenRecord = viewModel::addNitrogenRecord,
                            onDeleteNitrogenRecord = viewModel::deleteNitrogenRecord
                        )

                        AppDestination.AI_DSS -> AiAndDssScreen(
                            trials = trials,
                            rotations = rotations,
                            nitrogenRecords = nitrogenRecords,
                            dssLogs = dssLogs,
                            dssAiState = dssAiState,
                            fastApiUrl = fastApiUrl,
                            fastApiStatus = fastApiStatus,
                            isPingingFastApi = isPingingFastApi,
                            onFastApiUrlChange = viewModel::updateFastApiUrl,
                            onTestFastApi = viewModel::testFastApiConnection,
                            onRunDeepDss = { zone, texture, om, ph, rain, rot, sys, nRed ->
                                viewModel.runDeepDssAnalysis(
                                    zone = zone,
                                    soilTexture = texture,
                                    soilOmPct = om,
                                    soilPh = ph,
                                    rainfallMm = rain,
                                    rotationSummary = rot,
                                    systemType = sys,
                                    targetNReductionPct = nRed,
                                    trials = trials,
                                    nitrogenRecords = nitrogenRecords
                                )
                            }
                        )

                        AppDestination.GUIDELINES -> GuidelinesAndTransferScreen(
                            trials = trials,
                            nitrogenRecords = nitrogenRecords,
                            workshops = workshops,
                            participants = participants,
                            oiacActivities = oiacActivities,
                            guideDraftState = guideDraftState,
                            onGenerateGuideDraft = { zone ->
                                viewModel.generateGuideDraft(zone, trials, nitrogenRecords)
                            },
                            onAddWorkshop = viewModel::addWorkshop,
                            onDeleteWorkshop = viewModel::deleteWorkshop,
                            onAddParticipant = viewModel::addParticipant,
                            onToggleAttendance = viewModel::toggleParticipantAttendance,
                            onDeleteParticipant = viewModel::deleteParticipant,
                            onAddOiacActivity = viewModel::addOiacActivity,
                            onDeleteOiacActivity = viewModel::deleteOiacActivity,
                            onNotice = viewModel::emitNotice
                        )
                    }
                }
            }
        }
    }
}
