package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.PukurBondhuApp
import com.example.core.BanglaUtils
import com.example.core.BangladeshDistricts
import com.example.data.local.AcademyProgressEntity
import com.example.data.local.AppPreferences
import com.example.data.local.CashflowScenarioEntity
import com.example.data.local.CheckInLogEntity
import com.example.data.local.ChecklistItemEntity
import com.example.data.local.DiagnosisHistoryEntity
import com.example.data.local.DuckVaccineEntity
import com.example.data.local.EmergencyContactEntity
import com.example.data.local.ExpenseLogEntity
import com.example.data.local.FeedMixLogEntity
import com.example.data.local.GUEST_USER_ID
import com.example.data.local.GrowthLogEntity
import com.example.data.local.MarketPriceGradeEntity
import com.example.data.local.MortalityLogEntity
import com.example.data.local.PondProfile
import com.example.data.local.QuizAttemptEntity
import com.example.data.local.RoadmapStepEntity
import com.example.data.local.UserPrefs
import com.example.data.local.WeatherCacheEntity
import com.example.data.remote.AiQuotaInfo
import com.example.data.remote.AuthRepository
import com.example.data.remote.AuthResult
import com.example.data.remote.CloudSyncService
import com.example.data.remote.GeminiAiService
import com.example.data.remote.OpenMeteoClient
import com.example.data.remote.StructuredDiagnosisResult
import com.example.data.remote.WeatherRiskAssessment
import com.example.data.remote.WorkerNotConfiguredException
import com.example.data.remote.WorkerRateLimitException
import com.example.data.repository.PukurRepository
import com.example.domain.CheckInEvaluation
import com.example.domain.CheckInRiskEngine
import com.example.domain.FarmingSystem
import com.example.domain.WaterType
import com.example.work.WorkScheduler
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.json.JSONObject

private const val TAG = "MainViewModel"

sealed interface AiQuotaState {
    data object Idle : AiQuotaState
    data object Unconfigured : AiQuotaState
    data object Loading : AiQuotaState
    data class Available(val info: AiQuotaInfo) : AiQuotaState
    data class Offline(val messageBn: String) : AiQuotaState
}

sealed interface AiDoctorUiState {
    data object Idle : AiDoctorUiState
    data object Loading : AiDoctorUiState
    data class Success(val result: StructuredDiagnosisResult, val modeBn: String) : AiDoctorUiState
    data class RateLimited(val messageBn: String) : AiDoctorUiState
    data class NotConfigured(val messageBn: String) : AiDoctorUiState
    data class Error(val messageBn: String) : AiDoctorUiState
}

sealed interface VoiceUiState {
    data object Idle : VoiceUiState
    data object Listening : VoiceUiState
    data object Thinking : VoiceUiState
    data class Streaming(val questionBn: String, val answerBn: String) : VoiceUiState
    data class Success(val questionBn: String, val answerBn: String) : VoiceUiState
    data class RateLimited(val messageBn: String) : VoiceUiState
    data class NotConfigured(val messageBn: String) : VoiceUiState
    data class Error(val messageBn: String) : VoiceUiState
}

sealed interface AuthUiState {
    data object Idle : AuthUiState
    data object Loading : AuthUiState
    data class Error(val messageBn: String) : AuthUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(
    private val app: Application,
    private val repo: PukurRepository,
    private val prefs: AppPreferences,
    private val authRepo: AuthRepository,
    private val aiService: GeminiAiService,
    private val cloudSync: CloudSyncService
) : AndroidViewModel(app) {

    val userPrefs: StateFlow<UserPrefs> = prefs.prefsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPrefs())

    private val activeUserIdFlow = userPrefs
        .map { it.activeUserId.ifBlank { GUEST_USER_ID } }
        .distinctUntilChanged()

    private val _prefsLoaded = MutableStateFlow(false)
    val prefsLoaded: StateFlow<Boolean> = _prefsLoaded.asStateFlow()

    val ponds: StateFlow<List<PondProfile>> = activeUserIdFlow
        .flatMapLatest { uid -> repo.observePonds(uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val primaryPond: StateFlow<PondProfile?> = activeUserIdFlow
        .flatMapLatest { uid -> repo.observePrimaryPond(uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val roadmapSteps: StateFlow<List<RoadmapStepEntity>> = repo.roadmapSteps
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val hatcheryChecklist: StateFlow<List<ChecklistItemEntity>> = repo.hatcheryChecklist
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val biosecurityChecklist: StateFlow<List<ChecklistItemEntity>> = repo.biosecurityChecklist
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val duckVaccines: StateFlow<List<DuckVaccineEntity>> = repo.duckVaccines
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val checkInLogs: StateFlow<List<CheckInLogEntity>> = activeUserIdFlow
        .flatMapLatest { uid -> repo.observeCheckInLogs(uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val growthLogs: StateFlow<List<GrowthLogEntity>> = activeUserIdFlow
        .flatMapLatest { uid -> repo.observeGrowthLogs(uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val expenseLogs: StateFlow<List<ExpenseLogEntity>> = activeUserIdFlow
        .flatMapLatest { uid -> repo.observeExpenseLogs(uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val mortalityLogs: StateFlow<List<MortalityLogEntity>> = activeUserIdFlow
        .flatMapLatest { uid -> repo.observeMortalityLogs(uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val diagnosisHistory: StateFlow<List<DiagnosisHistoryEntity>> = activeUserIdFlow
        .flatMapLatest { uid -> repo.observeDiagnosisHistory(uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val emergencyContacts: StateFlow<List<EmergencyContactEntity>> = activeUserIdFlow
        .flatMapLatest { uid -> repo.observeEmergencyContacts(uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Phase 4 reactive flows (user-scoped)
    val cashflowScenarios: StateFlow<List<CashflowScenarioEntity>> = activeUserIdFlow
        .flatMapLatest { uid -> repo.observeCashflowScenarios(uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val feedMixLogs: StateFlow<List<FeedMixLogEntity>> = activeUserIdFlow
        .flatMapLatest { uid -> repo.observeFeedMixLogs(uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val marketPriceGrades: StateFlow<List<MarketPriceGradeEntity>> = repo.marketPriceGrades
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val academyProgress: StateFlow<List<AcademyProgressEntity>> = activeUserIdFlow
        .flatMapLatest { uid -> repo.observeAcademyProgress(uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val quizAttempts: StateFlow<List<QuizAttemptEntity>> = activeUserIdFlow
        .flatMapLatest { uid -> repo.observeQuizAttempts(uid) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val weatherCache: StateFlow<WeatherCacheEntity?> = primaryPond
        .flatMapLatest { pond ->
            if (pond == null) flowOf(null) else repo.observeWeather(pond.districtId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _weatherLoading = MutableStateFlow(false)
    val weatherLoading: StateFlow<Boolean> = _weatherLoading.asStateFlow()

    private val _weatherError = MutableStateFlow<String?>(null)
    val weatherError: StateFlow<String?> = _weatherError.asStateFlow()

    private val _lastCheckInEval = MutableStateFlow<CheckInEvaluation?>(null)
    val lastCheckInEval: StateFlow<CheckInEvaluation?> = _lastCheckInEval.asStateFlow()

    private val _aiDoctorState = MutableStateFlow<AiDoctorUiState>(AiDoctorUiState.Idle)
    val aiDoctorState: StateFlow<AiDoctorUiState> = _aiDoctorState.asStateFlow()

    private val _aiQuotaState = MutableStateFlow<AiQuotaState>(AiQuotaState.Idle)
    val aiQuotaState: StateFlow<AiQuotaState> = _aiQuotaState.asStateFlow()

    private val _voiceState = MutableStateFlow<VoiceUiState>(VoiceUiState.Idle)
    val voiceState: StateFlow<VoiceUiState> = _voiceState.asStateFlow()

    private val _authState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val authState: StateFlow<AuthUiState> = _authState.asStateFlow()

    private val _syncInProgress = MutableStateFlow(false)
    val syncInProgress: StateFlow<Boolean> = _syncInProgress.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    init {
        viewModelScope.launch {
            repo.ensureSeeded()
            val curPrefs = prefs.current()
            _prefsLoaded.value = true
            val pond = repo.getPrimaryPond(curPrefs.activeUserId)
            if (pond != null && repo.getCachedWeather(pond.districtId) == null) {
                refreshWeather()
            }
            refreshAiQuota()
        }
    }

    private suspend fun activeUserId(): String = prefs.current().activeUserId.ifBlank { GUEST_USER_ID }

    fun clearStatusMessage() { _statusMessage.value = null }
    fun clearCheckInEval() { _lastCheckInEval.value = null }
    fun clearAuthState() { _authState.value = AuthUiState.Idle }
    fun setAuthError(messageBn: String) { _authState.value = AuthUiState.Error(messageBn) }

    // ==================== Onboarding & Auth ====================

    fun continueAsGuest(onSuccess: () -> Unit) {
        viewModelScope.launch {
            _authState.value = AuthUiState.Loading
            authRepo.continueAsGuest()
            _authState.value = AuthUiState.Idle
            onSuccess()
        }
    }

    fun signInWithGoogle(
        idToken: String,
        displayNameHint: String,
        emailHint: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _authState.value = AuthUiState.Loading
            when (val res = authRepo.signInWithGoogle(idToken, displayNameHint, emailHint)) {
                is AuthResult.Success -> {
                    _authState.value = AuthUiState.Idle
                    pullCloudDataIfAvailable(res.session.userId)
                    val existing = repo.getPrimaryPond(res.session.userId)
                    if (existing != null) {
                        prefs.setOnboardingCompleted(true)
                        refreshWeather()
                    }
                    onSuccess()
                }
                is AuthResult.Error -> _authState.value = AuthUiState.Error(res.messageBn)
            }
        }
    }

    fun signInWithAccount(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _authState.value = AuthUiState.Loading
            when (val res = authRepo.signIn(email, password)) {
                is AuthResult.Success -> {
                    _authState.value = AuthUiState.Idle
                    pullCloudDataIfAvailable(res.session.userId)
                    val existing = repo.getPrimaryPond(res.session.userId)
                    if (existing != null) {
                        prefs.setOnboardingCompleted(true)
                        refreshWeather()
                    }
                    onSuccess()
                }
                is AuthResult.Error -> _authState.value = AuthUiState.Error(res.messageBn)
            }
        }
    }

    fun signUpWithAccount(name: String, email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _authState.value = AuthUiState.Loading
            when (val res = authRepo.signUp(name, email, password)) {
                is AuthResult.Success -> {
                    _authState.value = AuthUiState.Idle
                    onSuccess()
                }
                is AuthResult.Error -> _authState.value = AuthUiState.Error(res.messageBn)
            }
        }
    }

    private suspend fun pullCloudDataIfAvailable(userId: String) {
        val cur = prefs.current()
        if (cur.authMode != "ACCOUNT" || cur.sessionToken.isBlank()) return
        if (!cloudSync.isCloudSyncConfigured()) return
        val remoteSnap = cloudSync.pullSnapshot(cur.sessionToken).getOrNull()
        if (!remoteSnap.isNullOrBlank()) {
            repo.importBackupJson(userId, remoteSnap)
            prefs.markSyncCompleted(System.currentTimeMillis())
        }
    }

    private suspend fun markDirtyAndScheduleSync() {
        val cur = prefs.current()
        if (cur.authMode == "ACCOUNT" && cur.activeUserId != GUEST_USER_ID) {
            prefs.markPendingSync(true)
            if (cloudSync.isCloudSyncConfigured()) {
                WorkScheduler.scheduleCloudSync(app)
            }
        }
    }

    fun syncNow() {
        viewModelScope.launch {
            val cur = prefs.current()
            if (cur.authMode != "ACCOUNT" || cur.activeUserId == GUEST_USER_ID || cur.sessionToken.isBlank()) {
                _statusMessage.value = "অফলাইন Guest মোডে সব তথ্য ফোনেই সংরক্ষিত আছে।"
                return@launch
            }
            if (!cloudSync.isCloudSyncConfigured()) {
                _statusMessage.value = "ক্লাউড সিঙ্ক সেবা এখনো চালু হয়নি। আপনার সব তথ্য ফোনে নিরাপদ আছে।"
                return@launch
            }
            _syncInProgress.value = true
            val snapshot = repo.exportBackupJson(cur.activeUserId)
            val res = cloudSync.pushSnapshot(cur.activeUserId, cur.sessionToken, snapshot)
            _syncInProgress.value = false
            res.onSuccess {
                _statusMessage.value = "ক্লাউড সিঙ্ক সফল হয়েছে!"
            }.onFailure {
                prefs.markPendingSync(true)
                WorkScheduler.scheduleCloudSync(app)
                _statusMessage.value = "এখন ইন্টারনেট নেই — তথ্য ফোনে সেভ আছে, নেট ফিরলেই স্বয়ংক্রিয়ভাবে সিঙ্ক হবে।"
            }
        }
    }

    fun savePondFromWizard(pond: PondProfile, completeOnboarding: Boolean) {
        viewModelScope.launch {
            val uid = activeUserId()
            val now = System.currentTimeMillis()
            val sys = FarmingSystem.fromCode(pond.farmingSystem)
            val effectiveDuck = sys.hasDucks && pond.duckEnabled
            repo.savePond(
                pond.copy(
                    id = 0L,
                    name = pond.name.trim(),
                    duckEnabled = effectiveDuck,
                    startDateMillis = now,
                    duckArrivalDateMillis = if (effectiveDuck) now else null,
                    isPrimary = true,
                    userId = uid
                )
            )
            if (effectiveDuck) {
                repo.rescheduleDuckVaccines(now)
            }
            if (completeOnboarding) {
                prefs.setOnboardingCompleted(true)
                _statusMessage.value = "স্বাগতম! '${pond.name.trim()}' (${sys.shortTitleBn}) সফলভাবে যুক্ত হয়েছে।"
            } else {
                _statusMessage.value = "নতুন পুকুর '${pond.name.trim()}' যুক্ত ও সক্রিয় করা হয়েছে।"
            }
            markDirtyAndScheduleSync()
            refreshWeather()
        }
    }

    fun deleteAccountAndAllData() {
        viewModelScope.launch {
            val curPrefs = prefs.current()
            val uid = curPrefs.activeUserId.ifBlank { GUEST_USER_ID }
            if (curPrefs.authMode == "ACCOUNT" && curPrefs.sessionToken.isNotBlank()) {
                val remoteRes = authRepo.deleteRemoteAccount(curPrefs.sessionToken)
                if (remoteRes.isFailure) {
                    _statusMessage.value = "সার্ভার থেকে অ্যাকাউন্ট মোছা যায়নি: ইন্টারনেট সংযোগ পরীক্ষা করুন।"
                    return@launch
                }
            }
            repo.deleteAllDataForUser(uid)
            WorkScheduler.scheduleAll(app, weatherHour = 17, enabled = false)
            prefs.clearSessionAndReset()
            _aiDoctorState.value = AiDoctorUiState.Idle
            _voiceState.value = VoiceUiState.Idle
            _statusMessage.value = "আপনার অ্যাকাউন্ট ও সকল স্থানীয় ডেটা স্থায়ীভাবে মুছে ফেলা হয়েছে।"
        }
    }

    fun signOutToOnboarding() {
        viewModelScope.launch {
            authRepo.signOut()
            _statusMessage.value = "সাইন-আউট সম্পন্ন হয়েছে।"
        }
    }

    fun refreshAiQuota() {
        viewModelScope.launch {
            if (!aiService.isProxyConfigured()) {
                _aiQuotaState.value = AiQuotaState.Unconfigured
                return@launch
            }
            _aiQuotaState.value = AiQuotaState.Loading
            aiService.fetchQuota()
                .onSuccess { info -> _aiQuotaState.value = AiQuotaState.Available(info) }
                .onFailure { err ->
                    _aiQuotaState.value = AiQuotaState.Offline(
                        err.message?.takeIf { it.isNotBlank() } ?: "কোটা তথ্য পাওয়া যায়নি (অফলাইন)।"
                    )
                }
        }
    }

    // ==================== Weather & Pond ====================

    fun refreshWeather() {
        viewModelScope.launch {
            val uid = activeUserId()
            val pond = repo.getPrimaryPond(uid) ?: return@launch
            _weatherLoading.value = true
            _weatherError.value = null
            val res = repo.refreshWeather(pond)
            _weatherLoading.value = false
            res.onFailure {
                _weatherError.value = "আবহাওয়া আপডেট করা যায়নি (অফলাইন মোড চালু আছে)।"
            }
        }
    }

    fun savePond(pond: PondProfile) {
        viewModelScope.launch {
            val uid = activeUserId()
            val sys = FarmingSystem.fromCode(pond.farmingSystem)
            val effectiveDuck = sys.hasDucks && pond.duckEnabled
            repo.savePond(pond.copy(userId = uid, duckEnabled = effectiveDuck))
            if (effectiveDuck) {
                pond.duckArrivalDateMillis?.let { repo.rescheduleDuckVaccines(it) }
            }
            markDirtyAndScheduleSync()
            _statusMessage.value = "পুকুরের তথ্য সংরক্ষণ করা হয়েছে।"
            refreshWeather()
        }
    }

    fun setPrimaryPond(pondId: Long) {
        viewModelScope.launch {
            repo.setPrimaryPond(activeUserId(), pondId)
            markDirtyAndScheduleSync()
            refreshWeather()
        }
    }

    fun deletePond(pond: PondProfile) {
        viewModelScope.launch {
            repo.deletePond(pond)
            markDirtyAndScheduleSync()
            _statusMessage.value = "'${pond.name}' পুকুরটি মুছে ফেলা হয়েছে।"
            refreshWeather()
        }
    }

    fun toggleRoadmapStep(step: RoadmapStepEntity) {
        viewModelScope.launch {
            repo.toggleRoadmapStep(step)
            markDirtyAndScheduleSync()
        }
    }

    fun toggleChecklist(item: ChecklistItemEntity) {
        viewModelScope.launch {
            repo.toggleChecklist(item.id, !item.isChecked)
            markDirtyAndScheduleSync()
        }
    }

    fun toggleDuckVaccine(vaccine: DuckVaccineEntity) {
        viewModelScope.launch {
            repo.toggleDuckVaccine(vaccine.id, !vaccine.isDone)
            markDirtyAndScheduleSync()
        }
    }

    fun submitCheckIn(
        weatherBn: String,
        waterColorBn: String,
        secchiInches: Int,
        smellSurfaceBn: String,
        fishBehaviorBn: String
    ) {
        val eval = CheckInRiskEngine.evaluate(
            weatherBn, waterColorBn, secchiInches, smellSurfaceBn, fishBehaviorBn
        )
        _lastCheckInEval.value = eval
        viewModelScope.launch {
            val uid = activeUserId()
            val pondId = repo.getPrimaryPond(uid)?.id ?: 0L
            repo.insertCheckIn(
                CheckInLogEntity(
                    pondId = pondId,
                    timestampMillis = System.currentTimeMillis(),
                    weatherBn = weatherBn,
                    waterColorBn = waterColorBn,
                    secchiInches = secchiInches,
                    smellSurfaceBn = smellSurfaceBn,
                    fishBehaviorBn = fishBehaviorBn,
                    riskLevel = eval.riskLevel,
                    summaryBn = eval.headlineBn,
                    userId = uid
                )
            )
            markDirtyAndScheduleSync()
        }
    }

    fun addGrowthLog(speciesBn: String, avgWeightGrams: Double, sampleCount: Int) {
        viewModelScope.launch {
            val uid = activeUserId()
            val pondId = repo.getPrimaryPond(uid)?.id ?: 0L
            repo.insertGrowthLog(
                GrowthLogEntity(
                    pondId = pondId,
                    timestampMillis = System.currentTimeMillis(),
                    speciesBn = speciesBn,
                    avgWeightGrams = avgWeightGrams,
                    sampleCount = sampleCount,
                    userId = uid
                )
            )
            markDirtyAndScheduleSync()
            _statusMessage.value = "নমুনা ওজন সংরক্ষণ করা হয়েছে।"
        }
    }

    fun deleteGrowthLog(log: GrowthLogEntity) {
        viewModelScope.launch {
            repo.deleteGrowthLog(log)
            markDirtyAndScheduleSync()
        }
    }

    fun addExpenseLog(type: String, categoryBn: String, amountBdt: Double, noteBn: String) {
        viewModelScope.launch {
            val uid = activeUserId()
            val pondId = repo.getPrimaryPond(uid)?.id ?: 0L
            repo.insertExpenseLog(
                ExpenseLogEntity(
                    pondId = pondId,
                    timestampMillis = System.currentTimeMillis(),
                    type = type,
                    categoryBn = categoryBn,
                    amountBdt = amountBdt,
                    noteBn = noteBn,
                    userId = uid
                )
            )
            markDirtyAndScheduleSync()
            _statusMessage.value = if (type == "EXPENSE") "খরচ যুক্ত হয়েছে।" else "সাশ্রয়ের হিসাব যুক্ত হয়েছে।"
        }
    }

    fun deleteExpenseLog(log: ExpenseLogEntity) {
        viewModelScope.launch {
            repo.deleteExpenseLog(log)
            markDirtyAndScheduleSync()
        }
    }

    fun addMortalityLog(speciesBn: String, count: Int, symptomsBn: String) {
        viewModelScope.launch {
            val uid = activeUserId()
            val pondId = repo.getPrimaryPond(uid)?.id ?: 0L
            repo.insertMortalityLog(
                MortalityLogEntity(
                    pondId = pondId,
                    timestampMillis = System.currentTimeMillis(),
                    speciesBn = speciesBn,
                    count = count,
                    symptomsBn = symptomsBn,
                    userId = uid
                )
            )
            markDirtyAndScheduleSync()
        }
    }

    fun deleteMortalityLog(log: MortalityLogEntity) {
        viewModelScope.launch {
            repo.deleteMortalityLog(log)
            markDirtyAndScheduleSync()
        }
    }

    fun saveContact(contact: EmergencyContactEntity) {
        viewModelScope.launch {
            repo.saveContact(contact.copy(userId = activeUserId()))
            markDirtyAndScheduleSync()
            _statusMessage.value = "জরুরি নম্বর সংরক্ষিত হয়েছে।"
        }
    }

    fun deleteContact(contact: EmergencyContactEntity) {
        viewModelScope.launch {
            repo.deleteContact(contact)
            markDirtyAndScheduleSync()
        }
    }

    fun deleteDiagnosis(item: DiagnosisHistoryEntity) {
        viewModelScope.launch {
            repo.deleteDiagnosis(item)
            markDirtyAndScheduleSync()
        }
    }

    // Phase 4 Actions
    fun saveCashflowScenario(nameBn: String, areaDec: Double, budget: Double, fishPrice: Double, eggPrice: Double, mode: Int) {
        viewModelScope.launch {
            repo.saveCashflowScenario(
                CashflowScenarioEntity(
                    nameBn = nameBn,
                    areaDecimal = areaDec,
                    budgetBdt = budget,
                    fishPricePerKg = fishPrice,
                    eggPricePerPiece = eggPrice,
                    farmingMode = mode,
                    savedAtMillis = System.currentTimeMillis(),
                    userId = activeUserId()
                )
            )
            markDirtyAndScheduleSync()
            _statusMessage.value = "ক্যাশফ্লো পরিকল্পনা সংরক্ষণ করা হয়েছে।"
        }
    }

    fun deleteCashflowScenario(item: CashflowScenarioEntity) {
        viewModelScope.launch {
            repo.deleteCashflowScenario(item)
            markDirtyAndScheduleSync()
        }
    }

    fun addFeedMixLog(feedTypeBn: String, qtyKg: Double, costBdt: Double, soaked24h: Boolean, noteBn: String) {
        viewModelScope.launch {
            val uid = activeUserId()
            val pondId = repo.getPrimaryPond(uid)?.id ?: 0L
            repo.insertFeedMixLog(
                FeedMixLogEntity(
                    pondId = pondId,
                    timestampMillis = System.currentTimeMillis(),
                    feedTypeBn = feedTypeBn,
                    quantityKg = qtyKg,
                    costBdt = costBdt,
                    soaked24h = soaked24h,
                    noteBn = noteBn,
                    userId = uid
                )
            )
            markDirtyAndScheduleSync()
            _statusMessage.value = "খাবারের লগ যুক্ত হয়েছে।"
        }
    }

    fun deleteFeedMixLog(item: FeedMixLogEntity) {
        viewModelScope.launch {
            repo.deleteFeedMixLog(item)
            markDirtyAndScheduleSync()
        }
    }

    fun saveMarketPriceGrade(item: MarketPriceGradeEntity) {
        viewModelScope.launch {
            repo.upsertMarketPriceGrade(item.copy(updatedAtMillis = System.currentTimeMillis()))
            markDirtyAndScheduleSync()
            _statusMessage.value = "${item.speciesBn}-এর বাজার দর হালনাগাদ হয়েছে।"
        }
    }

    fun toggleLessonCompleted(lessonId: String, level: Int, completed: Boolean) {
        viewModelScope.launch {
            repo.setLessonCompleted(activeUserId(), lessonId, level, completed)
            markDirtyAndScheduleSync()
        }
    }

    fun saveQuizAttempt(score: Int, total: Int) {
        viewModelScope.launch {
            repo.insertQuizAttempt(activeUserId(), score, total)
            markDirtyAndScheduleSync()
            if (total > 0 && (score * 100 / total) >= 80) {
                _statusMessage.value = "অভিনন্দন! আপনি 'প্রস্তুত খামারি' ব্যাজ অর্জন করেছেন!"
            }
        }
    }

    fun analyzeWithAi(bitmap: Bitmap?, modeBn: String, noteBn: String) {
        viewModelScope.launch {
            _aiDoctorState.value = AiDoctorUiState.Loading
            try {
                val uid = activeUserId()
                val contextJson = buildPondContextJson()
                val contextStr = buildPondContextString()
                val res = aiService.analyzePhoto(bitmap, modeBn, noteBn, contextJson, contextStr)
                _aiDoctorState.value = AiDoctorUiState.Success(res, modeBn)
                if (res.remainingQuota != null && res.quotaLimit != null) {
                    _aiQuotaState.value = AiQuotaState.Available(
                        AiQuotaInfo(remaining = res.remainingQuota, limit = res.quotaLimit)
                    )
                } else {
                    refreshAiQuota()
                }
                repo.insertDiagnosis(
                    DiagnosisHistoryEntity(
                        timestampMillis = System.currentTimeMillis(),
                        modeBn = modeBn,
                        questionOrNoteBn = noteBn.ifBlank { modeBn },
                        diagnosisBn = res.diagnosisBn,
                        riskBadgeBn = res.riskBadgeBn,
                        actionStepsBn = res.actionStepsBn.joinToString("\n"),
                        dontsBn = res.dontsBn.joinToString("\n"),
                        userId = uid
                    )
                )
            } catch (e: WorkerRateLimitException) {
                Log.w(TAG, "AI daily quota exceeded", e)
                _aiDoctorState.value = AiDoctorUiState.RateLimited(
                    e.message ?: "আজকের AI ব্যবহারের সীমা শেষ হয়েছে।"
                )
                refreshAiQuota()
            } catch (e: WorkerNotConfiguredException) {
                Log.w(TAG, "AI Worker URL not configured", e)
                _aiDoctorState.value = AiDoctorUiState.NotConfigured(
                    e.message ?: "AI সেবা এখনো চালু হয়নি।"
                )
                _aiQuotaState.value = AiQuotaState.Unconfigured
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI photo analysis timed out", e)
                _aiDoctorState.value = AiDoctorUiState.Error(
                    "সার্ভার থেকে উত্তর আসতে দেরি হয়েছে। ইন্টারনেট সংযোগ দেখে আবার চেষ্টা করুন।"
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI photo analysis failed", e)
                _aiDoctorState.value = AiDoctorUiState.Error(
                    e.message?.takeIf { it.isNotBlank() }
                        ?: "বিশ্লেষণ করা যায়নি। ইন্টারনেট সংযোগ বা সার্ভার সেটিংস পরীক্ষা করুন।"
                )
            }
        }
    }

    fun resetAiDoctorState() { _aiDoctorState.value = AiDoctorUiState.Idle }
    fun setVoiceListening() { _voiceState.value = VoiceUiState.Listening }
    fun setVoiceError(msgBn: String) { _voiceState.value = VoiceUiState.Error(msgBn) }
    fun resetVoiceState() { _voiceState.value = VoiceUiState.Idle }

    fun askVoiceQuestion(questionBn: String, onFinishedAnswer: (String) -> Unit) {
        if (questionBn.isBlank()) return
        viewModelScope.launch {
            _voiceState.value = VoiceUiState.Thinking
            try {
                val uid = activeUserId()
                val contextJson = buildPondContextJson()
                val contextStr = buildPondContextString()
                val res = aiService.askVoiceQuestion(questionBn, contextJson, contextStr)
                val answer = res.answerBn
                _voiceState.value = VoiceUiState.Success(questionBn, answer)
                if (res.remainingQuota != null && res.quotaLimit != null) {
                    _aiQuotaState.value = AiQuotaState.Available(
                        AiQuotaInfo(remaining = res.remainingQuota, limit = res.quotaLimit)
                    )
                } else {
                    refreshAiQuota()
                }
                repo.insertDiagnosis(
                    DiagnosisHistoryEntity(
                        timestampMillis = System.currentTimeMillis(),
                        modeBn = "ভয়েস প্রশ্ন",
                        questionOrNoteBn = questionBn,
                        diagnosisBn = answer,
                        riskBadgeBn = "কম",
                        actionStepsBn = "",
                        dontsBn = "",
                        userId = uid
                    )
                )
                onFinishedAnswer(answer)
            } catch (e: WorkerRateLimitException) {
                Log.w(TAG, "Voice AI daily quota exceeded", e)
                _voiceState.value = VoiceUiState.RateLimited(
                    e.message ?: "আজকের AI ব্যবহারের সীমা শেষ হয়েছে।"
                )
                refreshAiQuota()
            } catch (e: WorkerNotConfiguredException) {
                Log.w(TAG, "Voice AI Worker URL not configured", e)
                _voiceState.value = VoiceUiState.NotConfigured(
                    e.message ?: "AI সেবা এখনো চালু হয়নি।"
                )
                _aiQuotaState.value = AiQuotaState.Unconfigured
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Voice AI timed out", e)
                _voiceState.value = VoiceUiState.Error("সময় বেশি লেগেছে। আবার চেষ্টা করুন।")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Voice AI failed", e)
                _voiceState.value = VoiceUiState.Error(
                    e.message?.takeIf { it.isNotBlank() }
                        ?: "উত্তর পাওয়া যায়নি। ইন্টারনেট সংযোগ পরীক্ষা করুন।"
                )
            }
        }
    }

    fun updateNotificationPrefs(enabled: Boolean, hour: Int) {
        viewModelScope.launch {
            prefs.setNotificationsEnabled(enabled)
            prefs.setWeatherCheckHour(hour)
            WorkScheduler.scheduleAll(app, weatherHour = hour, enabled = enabled)
            _statusMessage.value = if (enabled) "রিমাইন্ডার চালু করা হয়েছে।" else "রিমাইন্ডার বন্ধ করা হয়েছে।"
        }
    }

    fun updateMarketPrice(price: Double) {
        viewModelScope.launch { prefs.setMarketPricePerKg(price) }
    }

    fun updateVoiceAutoRead(enabled: Boolean) {
        viewModelScope.launch { prefs.setVoiceAutoRead(enabled) }
    }

    suspend fun exportBackupJson(): String = repo.exportBackupJson(activeUserId())

    fun importBackupJson(json: String) {
        viewModelScope.launch {
            val res = repo.importBackupJson(activeUserId(), json)
            res.onSuccess { count ->
                markDirtyAndScheduleSync()
                _statusMessage.value = "ব্যাকআপ সফল! মোট ${BanglaUtils.toBn(count)}টি রেকর্ড রিস্টোর হয়েছে।"
                refreshWeather()
            }.onFailure {
                _statusMessage.value = "ব্যাকআপ ফাইল পড়া যায়নি: সঠিক JSON ফাইল নির্বাচন করুন।"
            }
        }
    }

    fun currentWeatherRisk(): WeatherRiskAssessment = OpenMeteoClient.assessRisk(weatherCache.value)

    private fun buildPondContextJson(): JSONObject {
        val pond = primaryPond.value
        val w = weatherCache.value
        return JSONObject().apply {
            if (pond != null) {
                val sys = FarmingSystem.fromCode(pond.farmingSystem)
                val water = WaterType.fromCode(pond.waterType)
                val district = BangladeshDistricts.findById(pond.districtId)
                put("pondName", pond.name)
                put("districtBn", district.nameBn)
                put("farmingSystem", sys.code)
                put("farmingSystemTitleBn", sys.titleBn)
                put("species", pond.currentSpeciesBn.ifBlank { sys.defaultSpeciesBn })
                put("areaDecimal", pond.areaDecimal)
                put("avgDepthFeet", pond.avgDepthFeet)
                put("waterType", water.code)
                put("waterTypeBn", water.labelBn)
                put("salinityPpt", pond.salinityPpt)
                put("duckEnabled", sys.hasDucks && pond.duckEnabled)
                put("electricityAvailable", pond.electricityAvailable)
                put("isActiveFarmTakeover", pond.isActiveFarmTakeover)
                put("fishAgeMonths", pond.fishAgeMonths)
                put("avgWeightG", pond.currentAvgWeightG)
                put("currentDailyFeedKg", pond.currentDailyFeedKg)
                put("currentFeedTypeBn", pond.currentFeedTypeBn)
                put("currentWaterConditionBn", pond.currentWaterConditionBn)
            }
            if (w != null) {
                put("weather", JSONObject().apply {
                    put("tempC", w.currentTempC)
                    put("humidity", w.currentHumidity)
                    put("cloudCover", w.currentCloudCover)
                    put("rain24hMm", w.precipitation24hMm)
                })
            }
        }
    }

    private fun buildPondContextString(): String {
        val pond = primaryPond.value
        val w = weatherCache.value
        val pondPart = if (pond != null) {
            val sys = FarmingSystem.fromCode(pond.farmingSystem)
            val water = WaterType.fromCode(pond.waterType)
            val district = BangladeshDistricts.findById(pond.districtId).nameBn
            val area = BanglaUtils.formatDecimal(pond.areaDecimal, 1)
            val depth = BanglaUtils.formatDecimal(pond.avgDepthFeet, 1)
            val species = pond.currentSpeciesBn.ifBlank { sys.defaultSpeciesBn }
            val extra = buildString {
                if (sys.needsSalinityMolting || pond.salinityPpt > 0.0) {
                    append(", লবণাক্ততা: ${BanglaUtils.formatDecimal(pond.salinityPpt, 1)} ppt")
                }
                if (pond.isActiveFarmTakeover) {
                    append(", চলমান খামার (মাছের বয়স: ${BanglaUtils.toBn(pond.fishAgeMonths)} মাস, গড় ওজন: ${BanglaUtils.formatDecimal(pond.currentAvgWeightG, 0)} গ্রাম, দৈনিক ফিড: ${BanglaUtils.formatDecimal(pond.currentDailyFeedKg, 1)} কেজি)")
                }
            }
            "জেলা: $district, পুকুর: ${pond.name}, পদ্ধতি: ${sys.titleBn}, মাছ: $species, পানি: ${water.labelBn}, আয়তন: $area শতাংশ, গভীরতা: $depth ফুট$extra।"
        } else {
            "চাষি এখনো পুকুরের আয়তন ও গভীরতা যুক্ত করেননি। নির্দিষ্ট ডোজ দেওয়ার আগে পুকুরের মাপ জিজ্ঞাসা করুন।"
        }
        val weatherPart = if (w != null) {
            "তাপমাত্রা ${BanglaUtils.formatDecimal(w.currentTempC, 1)}° সেঃ, আর্দ্রতা ${BanglaUtils.toBn(w.currentHumidity)}%, মেঘ ${BanglaUtils.toBn(w.currentCloudCover)}%, ২৪ ঘণ্টায় বৃষ্টি ${BanglaUtils.formatDecimal(w.precipitation24hMm, 0)} মিমি।"
        } else {
            "আবহাওয়ার লাইভ তথ্য নেই।"
        }
        return "$pondPart আবহাওয়া: $weatherPart"
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as PukurBondhuApp
                MainViewModel(
                    app = app,
                    repo = app.container.repository,
                    prefs = app.container.preferences,
                    authRepo = app.container.authRepository,
                    aiService = app.container.geminiAiService,
                    cloudSync = app.container.cloudSyncService
                )
            }
        }
    }
}
