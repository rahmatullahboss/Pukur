package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Emergency
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.core.BengaliVoiceHelper
import com.example.core.configureAppCheck
import com.example.ui.MainViewModel
import com.example.ui.VoiceUiState
import com.example.ui.components.DawnCheckInDialog
import com.example.ui.components.PermissionRationaleDialog
import com.example.ui.components.VoiceAssistantDialog
import com.example.ui.screens.AddPondWizardDialog
import com.example.ui.screens.AiDoctorScreen
import com.example.ui.screens.GuideScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.SettingsDialog
import com.example.ui.screens.SosScreen
import com.example.ui.screens.ToolsScreen
import com.example.ui.theme.PukurBondhuTheme
import kotlinx.coroutines.launch

private enum class AppTab(
    val route: String,
    val labelBn: String,
    val icon: ImageVector,
    val isEmergency: Boolean = false
) {
    HOME("home", "হোম", Icons.Rounded.Home),
    GUIDE("guide", "গাইড", Icons.AutoMirrored.Rounded.MenuBook),
    AI_DOCTOR("ai_doctor", "AI ডক্টর", Icons.Rounded.AutoAwesome),
    TOOLS("tools", "হিসাব", Icons.Rounded.Calculate),
    SOS("sos", "SOS", Icons.Rounded.Emergency, isEmergency = true)
}

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels { MainViewModel.Factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        // AndroidX SplashScreen API integration
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before UI or ViewModel work
        configureAppCheck(this, intent)

        splashScreen.setKeepOnScreenCondition { !viewModel.prefsLoaded.value }

        enableEdgeToEdge()

        setContent {
            PukurBondhuTheme {
                PukurBondhuMainApp(viewModel = viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PukurBondhuMainApp(viewModel: MainViewModel) {
    val prefsLoaded by viewModel.prefsLoaded.collectAsStateWithLifecycle()
    val userPrefs by viewModel.userPrefs.collectAsStateWithLifecycle()
    val authState by viewModel.authState.collectAsStateWithLifecycle()
    val primaryPond by viewModel.primaryPond.collectAsStateWithLifecycle()

    if (!prefsLoaded) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    // First-launch Onboarding gate: never drop a new user into hardcoded dummy data!
    if (!userPrefs.onboardingCompleted || userPrefs.authMode == "NONE") {
        OnboardingScreen(
            authState = authState,
            hasExistingPondForUser = primaryPond != null && userPrefs.authMode != "NONE",
            onContinueGuest = { onReady -> viewModel.continueAsGuest(onReady) },
            onGoogleSignIn = { idToken, name, email, onReady ->
                viewModel.signInWithGoogle(idToken, name, email, onReady)
            },
            onGoogleError = { msg -> viewModel.setAuthError(msg) },
            onSignIn = { email, pass, onReady ->
                viewModel.signInWithAccount(email, pass, onReady)
            },
            onSignUp = { name, email, pass, onReady ->
                viewModel.signUpWithAccount(name, email, pass, onReady)
            },
            onClearAuthError = viewModel::clearAuthState,
            onCompletePondSetup = { pond -> viewModel.savePondFromWizard(pond, completeOnboarding = true) }
        )
        return
    }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: AppTab.HOME.route

    val ponds by viewModel.ponds.collectAsStateWithLifecycle()
    val roadmapSteps by viewModel.roadmapSteps.collectAsStateWithLifecycle()
    val hatcheryChecklist by viewModel.hatcheryChecklist.collectAsStateWithLifecycle()
    val biosecurityChecklist by viewModel.biosecurityChecklist.collectAsStateWithLifecycle()
    val duckVaccines by viewModel.duckVaccines.collectAsStateWithLifecycle()
    val weatherCache by viewModel.weatherCache.collectAsStateWithLifecycle()
    val weatherLoading by viewModel.weatherLoading.collectAsStateWithLifecycle()
    val weatherError by viewModel.weatherError.collectAsStateWithLifecycle()
    val checkInLogs by viewModel.checkInLogs.collectAsStateWithLifecycle()
    val growthLogs by viewModel.growthLogs.collectAsStateWithLifecycle()
    val expenseLogs by viewModel.expenseLogs.collectAsStateWithLifecycle()
    val mortalityLogs by viewModel.mortalityLogs.collectAsStateWithLifecycle()
    val diagnosisHistory by viewModel.diagnosisHistory.collectAsStateWithLifecycle()
    val emergencyContacts by viewModel.emergencyContacts.collectAsStateWithLifecycle()
    val cashflowScenarios by viewModel.cashflowScenarios.collectAsStateWithLifecycle()
    val feedMixLogs by viewModel.feedMixLogs.collectAsStateWithLifecycle()
    val marketPriceGrades by viewModel.marketPriceGrades.collectAsStateWithLifecycle()
    val academyProgress by viewModel.academyProgress.collectAsStateWithLifecycle()
    val quizAttempts by viewModel.quizAttempts.collectAsStateWithLifecycle()
    val lastCheckInEval by viewModel.lastCheckInEval.collectAsStateWithLifecycle()
    val aiDoctorState by viewModel.aiDoctorState.collectAsStateWithLifecycle()
    val aiQuotaState by viewModel.aiQuotaState.collectAsStateWithLifecycle()
    val voiceState by viewModel.voiceState.collectAsStateWithLifecycle()
    val syncInProgress by viewModel.syncInProgress.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()

    var showSettings by remember { mutableStateOf(false) }
    var showAddPondWizard by remember { mutableStateOf(false) }
    var showCheckIn by remember { mutableStateOf(false) }
    var showVoiceDialog by remember { mutableStateOf(false) }
    var showMicRationale by remember { mutableStateOf(false) }
    var partialTranscript by remember { mutableStateOf("") }
    var isSpeaking by remember { mutableStateOf(false) }

    val voiceHelper = remember {
        BengaliVoiceHelper(
            context = context,
            onListeningChanged = { listening ->
                if (listening) viewModel.setVoiceListening()
            },
            onPartialResult = { partialTranscript = it },
            onFinalResult = { text ->
                partialTranscript = text
                viewModel.askVoiceQuestion(text) {}
            },
            onSpeechError = { msg -> viewModel.setVoiceError(msg) },
            onSpeakingChanged = { speaking -> isSpeaking = speaking }
        )
    }

    DisposableEffect(Unit) {
        onDispose { voiceHelper.destroy() }
    }

    // Auto-read final voice answer in Bengali if enabled
    LaunchedEffect(voiceState) {
        val current = voiceState
        if (current is VoiceUiState.Success && userPrefs.voiceAutoRead && showVoiceDialog) {
            voiceHelper.speak(current.answerBn)
        }
    }

    val micPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            showVoiceDialog = true
            partialTranscript = ""
            voiceHelper.startListening()
        } else {
            showVoiceDialog = true
            viewModel.setVoiceError("মাইক্রোফোন অনুমতি না দিলেও নিচে লিখে প্রশ্ন করতে পারেন।")
        }
    }

    // SAF JSON Export & Import
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val json = viewModel.exportBackupJson()
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                }
                snackbarHostState.showSnackbar("ব্যাকআপ ফাইল সফলভাবে সংরক্ষিত হয়েছে।")
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val text = context.contentResolver.openInputStream(uri)?.use { input ->
                    input.bufferedReader().readText()
                }.orEmpty()
                if (text.isNotBlank()) viewModel.importBackupJson(text)
            }
        }
    }

    LaunchedEffect(statusMessage) {
        statusMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearStatusMessage()
        }
    }

    val navigateTab: (AppTab) -> Unit = { tab ->
        navController.navigate(tab.route) {
            popUpTo(AppTab.HOME.route) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    val triggerVoiceAssistant: () -> Unit = {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            showVoiceDialog = true
            partialTranscript = ""
            voiceHelper.startListening()
        } else {
            showMicRationale = true
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    val label = AppTab.entries.firstOrNull { it.route == currentRoute }?.labelBn ?: "পুকুরবন্ধু"
                    Text(
                        text = if (currentRoute == AppTab.HOME.route) "পুকুরবন্ধু" else label,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.primary
                ),
                actions = {
                    IconButton(
                        onClick = { showSettings = true },
                        modifier = Modifier.testTag("top_settings_button")
                    ) {
                        Icon(Icons.Rounded.Settings, contentDescription = "সেটিংস")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                AppTab.entries.forEach { tab ->
                    val selected = currentRoute == tab.route
                    NavigationBarItem(
                        selected = selected,
                        onClick = { navigateTab(tab) },
                        icon = { Icon(tab.icon, contentDescription = tab.labelBn) },
                        label = {
                            Text(
                                text = tab.labelBn,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = if (tab.isEmergency) {
                            NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.error,
                                selectedTextColor = MaterialTheme.colorScheme.error,
                                indicatorColor = MaterialTheme.colorScheme.errorContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.error.copy(alpha = 0.78f),
                                unselectedTextColor = MaterialTheme.colorScheme.error.copy(alpha = 0.78f)
                            )
                        } else {
                            NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        },
                        modifier = Modifier.testTag("nav_tab_${tab.route}")
                    )
                }
            }
        },
        floatingActionButton = {
            if (currentRoute == AppTab.HOME.route || currentRoute == AppTab.AI_DOCTOR.route) {
                FloatingActionButton(
                    onClick = triggerVoiceAssistant,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White,
                    modifier = Modifier.testTag("floating_mic_fab")
                ) {
                    Icon(Icons.Rounded.Mic, contentDescription = "বাংলা ভয়েস সহায়ক")
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = AppTab.HOME.route
            ) {
                composable(AppTab.HOME.route) {
                    HomeScreen(
                        pond = primaryPond,
                        allPonds = ponds,
                        weather = weatherCache,
                        weatherLoading = weatherLoading,
                        weatherError = weatherError,
                        roadmapSteps = roadmapSteps,
                        duckVaccines = duckVaccines,
                        checkInLogs = checkInLogs,
                        stockingReadyBadge = quizAttempts.any { it.passed },
                        onSwitchPond = viewModel::setPrimaryPond,
                        onAddPond = { showAddPondWizard = true },
                        onRefreshWeather = viewModel::refreshWeather,
                        onOpenCheckIn = {
                            viewModel.clearCheckInEval()
                            showCheckIn = true
                        },
                        onOpenGuide = { navigateTab(AppTab.GUIDE) },
                        onOpenAiDoctor = { navigateTab(AppTab.AI_DOCTOR) },
                        onOpenTools = { navigateTab(AppTab.TOOLS) },
                        onOpenSos = { navigateTab(AppTab.SOS) },
                        onOpenSettings = { showSettings = true }
                    )
                }
                composable(AppTab.GUIDE.route) {
                    GuideScreen(
                        pond = primaryPond,
                        roadmapSteps = roadmapSteps,
                        hatcheryChecklist = hatcheryChecklist,
                        biosecurityChecklist = biosecurityChecklist,
                        duckVaccines = duckVaccines,
                        academyProgress = academyProgress,
                        quizAttempts = quizAttempts,
                        onToggleRoadmap = viewModel::toggleRoadmapStep,
                        onToggleChecklist = viewModel::toggleChecklist,
                        onToggleVaccine = viewModel::toggleDuckVaccine,
                        onToggleLesson = viewModel::toggleLessonCompleted,
                        onQuizCompleted = viewModel::saveQuizAttempt
                    )
                }
                composable(AppTab.AI_DOCTOR.route) {
                    AiDoctorScreen(
                        pond = primaryPond,
                        quotaState = aiQuotaState,
                        state = aiDoctorState,
                        history = diagnosisHistory,
                        onAnalyze = viewModel::analyzeWithAi,
                        onRefreshQuota = viewModel::refreshAiQuota,
                        onDeleteHistory = viewModel::deleteDiagnosis,
                        onOpenVoice = triggerVoiceAssistant,
                        onOpenSos = { navigateTab(AppTab.SOS) },
                        onOpenGuide = { navigateTab(AppTab.GUIDE) },
                        onOpenSettings = { showSettings = true }
                    )
                }
                composable(AppTab.TOOLS.route) {
                    ToolsScreen(
                        pond = primaryPond,
                        weather = weatherCache,
                        marketPricePerKg = userPrefs.marketPricePerKg,
                        checkInLogs = checkInLogs,
                        growthLogs = growthLogs,
                        expenseLogs = expenseLogs,
                        mortalityLogs = mortalityLogs,
                        cashflowScenarios = cashflowScenarios,
                        feedMixLogs = feedMixLogs,
                        marketPriceGrades = marketPriceGrades,
                        onAddGrowthLog = viewModel::addGrowthLog,
                        onDeleteGrowthLog = viewModel::deleteGrowthLog,
                        onAddExpenseLog = viewModel::addExpenseLog,
                        onDeleteExpenseLog = viewModel::deleteExpenseLog,
                        onAddMortalityLog = viewModel::addMortalityLog,
                        onDeleteMortalityLog = viewModel::deleteMortalityLog,
                        onSaveScenario = viewModel::saveCashflowScenario,
                        onDeleteScenario = viewModel::deleteCashflowScenario,
                        onAddFeedLog = viewModel::addFeedMixLog,
                        onDeleteFeedLog = viewModel::deleteFeedMixLog,
                        onSaveMarketGrade = viewModel::saveMarketPriceGrade,
                        onUpdateMarketPrice = viewModel::updateMarketPrice,
                        onJumpAiDoctor = { navigateTab(AppTab.AI_DOCTOR) }
                    )
                }
                composable(AppTab.SOS.route) {
                    SosScreen(
                        pond = primaryPond,
                        contacts = emergencyContacts,
                        onSaveContact = viewModel::saveContact,
                        onDeleteContact = viewModel::deleteContact
                    )
                }
            }
        }
    }

    if (showSettings) {
        SettingsDialog(
            pond = primaryPond,
            allPonds = ponds,
            userPrefs = userPrefs,
            syncInProgress = syncInProgress,
            onSavePond = viewModel::savePond,
            onSwitchPond = viewModel::setPrimaryPond,
            onDeletePond = viewModel::deletePond,
            onUpdateNotification = viewModel::updateNotificationPrefs,
            onUpdateVoiceAutoRead = viewModel::updateVoiceAutoRead,
            onSyncNow = viewModel::syncNow,
            onSignOut = viewModel::signOutToOnboarding,
            onDeleteAccountAndData = viewModel::deleteAccountAndAllData,
            onExportJson = { exportLauncher.launch("pukurbondhu_backup.json") },
            onImportJson = { importLauncher.launch(arrayOf("application/json", "*/*")) },
            onDismiss = { showSettings = false }
        )
    }

    if (showCheckIn) {
        DawnCheckInDialog(
            evaluation = lastCheckInEval,
            onSubmit = viewModel::submitCheckIn,
            onJumpSos = { navigateTab(AppTab.SOS) },
            onJumpAiDoctor = { navigateTab(AppTab.AI_DOCTOR) },
            onDismiss = {
                viewModel.clearCheckInEval()
                showCheckIn = false
            }
        )
    }

    if (showAddPondWizard) {
        AddPondWizardDialog(
            onDismiss = { showAddPondWizard = false },
            onSavePond = { pond -> viewModel.savePondFromWizard(pond, completeOnboarding = false) }
        )
    }

    if (showVoiceDialog) {
        VoiceAssistantDialog(
            state = voiceState,
            partialTranscript = partialTranscript,
            isSpeaking = isSpeaking,
            onDismiss = {
                viewModel.resetVoiceState()
                showVoiceDialog = false
            },
            onStartListening = {
                partialTranscript = ""
                voiceHelper.startListening()
            },
            onStopListening = { voiceHelper.stopListening() },
            onSubmitTextQuestion = { q ->
                viewModel.askVoiceQuestion(q) {}
            },
            onSpeak = { voiceHelper.speak(it) },
            onStopSpeak = { voiceHelper.stopSpeaking() },
            onOpenSos = { navigateTab(AppTab.SOS) },
            onOpenGuide = { navigateTab(AppTab.GUIDE) },
            onOpenSettings = { showSettings = true }
        )
    }

    if (showMicRationale) {
        PermissionRationaleDialog(
            titleBn = "মাইক্রোফোনের অনুমতি প্রয়োজন",
            messageBn = "হাত ভেজা বা কাদা থাকলে মুখে বাংলায় প্রশ্ন করার জন্য মাইক্রোফোনের অনুমতি দিন। চাইলে অনুমতি না দিয়েও লিখে প্রশ্ন করতে পারবেন।",
            onConfirm = {
                showMicRationale = false
                micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
            },
            onDismiss = {
                showMicRationale = false
                showVoiceDialog = true
            }
        )
    }
}
