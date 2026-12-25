package com.example.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.catalog.ExerciseCatalog
import com.example.data.catalog.ProgramCatalogMatcher
import com.example.data.model.AiProvider
import com.example.data.model.AiTone
import com.example.data.model.AnimationLevel
import com.example.data.model.AppLanguage
import com.example.data.model.AppSpeedLevel
import com.example.data.model.AthleteGender
import com.example.data.model.AttendanceLogDoc
import com.example.data.model.CardStyle
import com.example.data.model.AppDestination
import com.example.data.model.FitnessGoal
import com.example.data.model.MealLogDoc
import com.example.data.model.SettingsCategory
import com.example.data.model.MusicGenre
import com.example.data.model.ScannedProgramBundle
import com.example.data.model.ScannedProgramMetadata
import com.example.data.model.SfxPack
import com.example.data.model.SupplementLogDoc
import com.example.data.model.ThemeModeOption
import com.example.data.model.ThinkingDepth
import com.example.data.model.TtsAccent
import com.example.data.model.UiState
import com.example.data.model.UserProfileDoc
import com.example.data.model.WeatherTheme
import com.example.data.model.WorkoutExerciseEntry
import com.example.data.model.WorkoutPlanDoc
import com.example.data.preferences.AppPreferencesRepository
import com.example.data.preferences.AppSettingsState
import com.example.data.remote.DualAiRepository
import com.example.data.remote.GymFirestoreRepository
import com.example.data.remote.VpnConnectivityStatus
import com.example.system.DeltaUpdateManager
import com.example.system.DeltaUpdateUiState
import com.example.system.GymNotificationHelper
import com.example.system.HealthAndPdfManager
import com.example.system.HealthAppTarget
import com.example.system.SoundAndTtsEngine
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import com.example.ui.theme.AppFontOption
import com.example.util.JalaliCalendar
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "GymViewModel"

sealed interface AiResponseState {
    data object Idle : AiResponseState
    data object Loading : AiResponseState
    data class Success(val text: String) : AiResponseState
    data class Error(val message: String) : AiResponseState
}

class GymViewModel(
    private val appContext: Context,
    private val prefsRepo: AppPreferencesRepository,
    private val firestoreRepo: GymFirestoreRepository,
    private val aiRepo: DualAiRepository,
    val soundEngine: SoundAndTtsEngine,
    val healthPdfManager: HealthAndPdfManager,
    val deltaUpdateManager: DeltaUpdateManager = DeltaUpdateManager(appContext),
    private val currentUserId: String?,
    private val googleDisplayName: String?,
    val googleEmail: String? = null
) : ViewModel() {

    val isSignedIn: Boolean = !currentUserId.isNullOrBlank()

    val deltaUpdateState: StateFlow<DeltaUpdateUiState> = deltaUpdateManager.state

    val settings: StateFlow<AppSettingsState> = prefsRepo.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AppSettingsState())

    val workoutsState: StateFlow<UiState<List<WorkoutPlanDoc>>> = (
        if (currentUserId != null) {
            firestoreRepo.observeWorkouts(currentUserId)
        } else {
            prefsRepo.localWorkoutsFlow
        }
        ).map<List<WorkoutPlanDoc>, UiState<List<WorkoutPlanDoc>>> { UiState.Success(it) }
        .catch { error ->
            val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
            if (fsErr == null && error is CancellationException) throw error
            emit(UiState.Error((fsErr ?: error).message ?: "خطا در دریافت برنامه‌های تمرین"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val mealsState: StateFlow<UiState<List<MealLogDoc>>> = (
        if (currentUserId != null) {
            firestoreRepo.observeMeals(currentUserId)
        } else {
            prefsRepo.localMealsFlow
        }
        ).map<List<MealLogDoc>, UiState<List<MealLogDoc>>> { UiState.Success(it) }
        .catch { error ->
            val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
            if (fsErr == null && error is CancellationException) throw error
            emit(UiState.Error((fsErr ?: error).message ?: "خطا در دریافت وعده‌های غذایی"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val attendanceState: StateFlow<UiState<List<AttendanceLogDoc>>> = (
        if (currentUserId != null) {
            firestoreRepo.observeAttendance(currentUserId)
        } else {
            prefsRepo.localAttendanceFlow
        }
        ).map<List<AttendanceLogDoc>, UiState<List<AttendanceLogDoc>>> { UiState.Success(it) }
        .catch { error ->
            val fsErr = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
            if (fsErr == null && error is CancellationException) throw error
            emit(UiState.Error((fsErr ?: error).message ?: "خطا در دریافت تقویم باشگاه"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val supplementsState: StateFlow<List<SupplementLogDoc>> = prefsRepo.localSupplementsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val programMetaState: StateFlow<ScannedProgramMetadata?> = prefsRepo.scannedProgramMetaFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val workoutExercisesMapState: StateFlow<Map<String, List<WorkoutExerciseEntry>>> = prefsRepo.workoutExercisesMapFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyMap())

    val checkedExerciseIdsState: StateFlow<Set<String>> = prefsRepo.checkedExerciseIdsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptySet())

    val checkedMealIdsState: StateFlow<Set<String>> = prefsRepo.checkedMealIdsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptySet())

    private val _currentDestination = MutableStateFlow(AppDestination.HOME)
    val currentDestination: StateFlow<AppDestination> = _currentDestination.asStateFlow()

    private val _activeSettingsCategory = MutableStateFlow<SettingsCategory?>(null)
    val activeSettingsCategory: StateFlow<SettingsCategory?> = _activeSettingsCategory.asStateFlow()

    private val _liveSteps = MutableStateFlow(0)
    val liveSteps: StateFlow<Int> = _liveSteps.asStateFlow()

    private val _healthApps = MutableStateFlow<List<HealthAppTarget>>(emptyList())
    val healthApps: StateFlow<List<HealthAppTarget>> = _healthApps.asStateFlow()

    private val _pdfPages = MutableStateFlow<List<Bitmap>>(emptyList())
    val pdfPages: StateFlow<List<Bitmap>> = _pdfPages.asStateFlow()

    private val _pdfFileName = MutableStateFlow<String?>(null)
    val pdfFileName: StateFlow<String?> = _pdfFileName.asStateFlow()

    private val _pdfTotalPages = MutableStateFlow(0)
    val pdfTotalPages: StateFlow<Int> = _pdfTotalPages.asStateFlow()

    private val _aiState = MutableStateFlow<AiResponseState>(AiResponseState.Idle)
    val aiState: StateFlow<AiResponseState> = _aiState.asStateFlow()

    private val _vpnStatus = MutableStateFlow<VpnConnectivityStatus?>(null)
    val vpnStatus: StateFlow<VpnConnectivityStatus?> = _vpnStatus.asStateFlow()

    private val _latestGitHubTag = MutableStateFlow("v11")
    val latestGitHubTag: StateFlow<String> = _latestGitHubTag.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _showVictoryCelebration = MutableStateFlow(false)
    val showVictoryCelebration: StateFlow<Boolean> = _showVictoryCelebration.asStateFlow()

    private val _restTimerSeconds = MutableStateFlow(0)
    val restTimerSeconds: StateFlow<Int> = _restTimerSeconds.asStateFlow()
    private val _restTimerRunning = MutableStateFlow(false)
    val restTimerRunning: StateFlow<Boolean> = _restTimerRunning.asStateFlow()

    init {
        refreshHealthApps()
        observeSensors()
        syncInitialProfile()
        startEnergyRecoveryWatcher()
        viewModelScope.launch {
            settings.collect { s ->
                soundEngine.updateMusicState(s.musicEnabled, s.musicVolume, s.musicGenre)
            }
        }
    }

    private fun observeSensors() {
        viewModelScope.launch {
            healthPdfManager.observeStepCounter().collect { steps ->
                _liveSteps.value = steps
            }
        }
    }

    fun refreshHealthApps() {
        _healthApps.value = healthPdfManager.detectHealthApps()
    }

    private fun syncInitialProfile() {
        val uid = currentUserId ?: return
        viewModelScope.launch {
            val s = prefsRepo.settingsFlow.first()
            val name = googleDisplayName?.takeIf { it.isNotBlank() } ?: s.displayName
            if (name != s.displayName && s.displayName == "ورزشکار قهرمان") {
                prefsRepo.updateProfile(
                    displayName = name,
                    avatarId = s.avatarId,
                    gender = s.gender,
                    birthYear = s.birthYear,
                    birthMonth = s.birthMonth,
                    birthDay = s.birthDay,
                    heightCm = s.heightCm,
                    weightKg = s.weightKg,
                    goal = s.goal,
                    calorieGoal = s.dailyCalorieGoal,
                    photoUri = s.customPhotoUri
                )
            }
            // Migrate any offline guest data into Firestore upon sign-in
            val localWorkouts = prefsRepo.localWorkoutsFlow.first()
            val localMeals = prefsRepo.localMealsFlow.first()
            val localAttendance = prefsRepo.localAttendanceFlow.first()
            if (localWorkouts.isNotEmpty() || localMeals.isNotEmpty() || localAttendance.isNotEmpty()) {
                localWorkouts.forEach { firestoreRepo.addWorkout(it) }
                localMeals.forEach { firestoreRepo.addMeal(it) }
                localAttendance.forEach { firestoreRepo.upsertAttendance(it) }
                prefsRepo.clearLocalGuestRecords()
            }

            val remote = runCatching { firestoreRepo.observeProfile(uid).first() }.getOrNull()
            if (remote == null) {
                firestoreRepo.saveProfile(
                    UserProfileDoc(
                        userId = uid,
                        displayName = name,
                        avatarId = s.avatarId,
                        gender = s.gender.name,
                        birthYear = s.birthYear,
                        birthMonth = s.birthMonth,
                        birthDay = s.birthDay,
                        heightCm = s.heightCm,
                        weightKg = s.weightKg.toDouble(),
                        goal = s.goal.name,
                        coins = s.coins,
                        hearts = s.hearts,
                        coffeeEnergy = s.coffeeEnergy,
                        xp = s.xp,
                        level = s.level,
                        streakDays = s.streakDays
                    )
                )
            }
        }
    }

    private fun startEnergyRecoveryWatcher() {
        viewModelScope.launch {
            while (true) {
                val s = settings.value
                if (s.coffeeEnergy < 10) {
                    val step = s.energyRecoveryIntervalStep.coerceIn(0, 9)
                    val intervalMin = 1 + (step * 2) // 1, 3, 5, ..., 19 min
                    val elapsedMs = System.currentTimeMillis() - s.lastEnergyRefillMillis
                    if (elapsedMs >= intervalMin * 60_000L) {
                        val nextEnergy = (s.coffeeEnergy + 1).coerceAtMost(10)
                        prefsRepo.updateHud(
                            coffeeEnergy = nextEnergy,
                            lastRefillMs = System.currentTimeMillis(),
                            recoveryStep = (step + 1).coerceAtMost(9)
                        )
                    }
                }
                delay(15_000L)
            }
        }
    }

    fun navigateTo(destination: AppDestination) {
        playTap()
        if (destination != AppDestination.SETTINGS) {
            _activeSettingsCategory.value = null
        }
        _currentDestination.value = destination
    }

    fun openSettingsCategory(category: SettingsCategory?) {
        playTap()
        _activeSettingsCategory.value = category
        _currentDestination.value = AppDestination.SETTINGS
    }

    fun navigateBack() {
        playTap()
        when {
            _currentDestination.value == AppDestination.SETTINGS && _activeSettingsCategory.value != null -> {
                _activeSettingsCategory.value = null
            }
            _currentDestination.value != AppDestination.HOME -> {
                _currentDestination.value = AppDestination.HOME
            }
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    fun dismissCelebration() {
        _showVictoryCelebration.value = false
    }

    fun playTap() {
        val s = settings.value
        soundEngine.playSfx(s.sfxPack, s.sfxVolume, s.sfxEnabled, SoundAndTtsEngine.SfxKind.TAP)
        soundEngine.vibrateTap(s.hapticsEnabled)
    }

    fun playCoinSfx() {
        val s = settings.value
        soundEngine.playSfx(s.sfxPack, s.sfxVolume, s.sfxEnabled, SoundAndTtsEngine.SfxKind.COIN)
        soundEngine.vibrateTap(s.hapticsEnabled, strong = true)
    }

    fun nextLevelXpTarget(level: Int): Int = 500 + (level * 500)

    fun grantRewards(addCoins: Int = 0, addXp: Int = 0, addHearts: Int = 0, addEnergy: Int = 0) {
        viewModelScope.launch {
            val s = settings.value
            var newXp = s.xp + addXp
            var newLevel = s.level
            var newEnergy = (s.coffeeEnergy + addEnergy).coerceIn(0, 25)
            var leveledUp = false
            while (newXp >= nextLevelXpTarget(newLevel)) {
                newXp -= nextLevelXpTarget(newLevel)
                newLevel++
                newEnergy = maxOf(newEnergy, 10) // Auto-fill coffee energy to 10 on level up!
                leveledUp = true
            }
            val newCoins = (s.coins + addCoins).coerceAtLeast(0)
            val newHearts = (s.hearts + addHearts).coerceAtLeast(0)

            prefsRepo.updateHud(
                coins = newCoins,
                hearts = newHearts,
                coffeeEnergy = newEnergy,
                xp = newXp,
                level = newLevel
            )
            if (leveledUp) {
                soundEngine.playSfx(s.sfxPack, s.sfxVolume, s.sfxEnabled, SoundAndTtsEngine.SfxKind.VICTORY)
                _showVictoryCelebration.value = true
                _toastMessage.value = if (s.language == AppLanguage.EN) {
                    "Level Up! Reached Level $newLevel & Coffee Energy refilled to 10!"
                } else {
                    "لول‌آپ! رسیدی به سطح $newLevel و انرژی قهوه ۱۰ شد!"
                }
            } else if (addCoins > 0) {
                playCoinSfx()
            }
            syncHudToCloud(newCoins, newHearts, newEnergy, newXp, newLevel, s.streakDays)
        }
    }

    private suspend fun syncHudToCloud(coins: Int, hearts: Int, energy: Int, xp: Int, level: Int, streak: Int) {
        val uid = currentUserId ?: return
        val s = settings.value
        firestoreRepo.saveProfile(
            UserProfileDoc(
                userId = uid,
                displayName = s.displayName,
                avatarId = s.avatarId,
                gender = s.gender.name,
                birthYear = s.birthYear,
                birthMonth = s.birthMonth,
                birthDay = s.birthDay,
                heightCm = s.heightCm,
                weightKg = s.weightKg.toDouble(),
                goal = s.goal.name,
                coins = coins,
                hearts = hearts,
                coffeeEnergy = energy,
                xp = xp,
                level = level,
                streakDays = streak
            )
        )
    }

    fun claimDailyCoinPack(packIndex: Int) {
        viewModelScope.launch {
            val s = settings.value
            val already = when (packIndex) {
                0 -> s.bronzeClaimed
                1 -> s.silverClaimed
                else -> s.goldClaimed
            }
            if (already) {
                _toastMessage.value = "این بسته امروز دریافت شده! فردا بعد از نیمه‌شب دوباره فعال می‌شود."
                return@launch
            }
            val reward = when (packIndex) {
                0 -> 15
                1 -> 50
                else -> 100
            }
            prefsRepo.markDailyPackClaimed(packIndex, JalaliCalendar.today().formatKey())
            grantRewards(addCoins = reward, addXp = 25)
            _toastMessage.value = "+$reward سکه طلا به حسابت اضافه شد!"
        }
    }

    fun buyHearts(amount: Int, costCoins: Int) {
        viewModelScope.launch {
            val s = settings.value
            if (s.coins < costCoins) {
                soundEngine.playSfx(s.sfxPack, s.sfxVolume, s.sfxEnabled, SoundAndTtsEngine.SfxKind.ERROR)
                _toastMessage.value = "سکه کافی نداری! از بسته‌های روزانه یا تمرین سکه بگیر."
                return@launch
            }
            grantRewards(addCoins = -costCoins, addHearts = amount)
            _toastMessage.value = "+$amount قلب دریافت شد!"
        }
    }

    fun buyCoffeeOrEnergy(isEnergyDrink: Boolean) {
        viewModelScope.launch {
            val s = settings.value
            val cost = if (isEnergyDrink) 100 else 10
            val gain = if (isEnergyDrink) 15 else 1
            if (s.coins < cost) {
                soundEngine.playSfx(s.sfxPack, s.sfxVolume, s.sfxEnabled, SoundAndTtsEngine.SfxKind.ERROR)
                _toastMessage.value = "سکه کافی نداری ($cost سکه لازم است)."
                return@launch
            }
            val target = (s.coffeeEnergy + gain).coerceAtMost(if (isEnergyDrink) 25 else 15)
            prefsRepo.updateHud(coins = s.coins - cost, coffeeEnergy = target)
            playCoinSfx()
            _toastMessage.value = if (isEnergyDrink) "نوشابه انرژی‌زا +۱۵ فعال شد!" else "+۱ انرژی قهوه شارژ شد!"
        }
    }

    fun redeemPromoCode(rawCode: String) {
        viewModelScope.launch {
            val code = rawCode.trim().lowercase()
            val s = settings.value
            val used = s.redeemedPromos.split(",").filter { it.isNotBlank() }.toSet()
            if (code in used) {
                _toastMessage.value = "این کد جایزه قبلاً استفاده شده است."
                return@launch
            }
            when (code) {
                "new" -> {
                    prefsRepo.addRedeemedPromo(code)
                    grantRewards(addCoins = 100, addHearts = 5, addXp = 100)
                    _toastMessage.value = ExerciseCatalog.promoRewards[code]
                }
                "bashgah" -> {
                    prefsRepo.addRedeemedPromo(code)
                    grantRewards(addCoins = 80, addEnergy = 3)
                    _toastMessage.value = ExerciseCatalog.promoRewards[code]
                }
                "gold100" -> {
                    prefsRepo.addRedeemedPromo(code)
                    grantRewards(addCoins = 100)
                    _toastMessage.value = ExerciseCatalog.promoRewards[code]
                }
                "coffee10" -> {
                    prefsRepo.addRedeemedPromo(code)
                    grantRewards(addEnergy = 5)
                    _toastMessage.value = ExerciseCatalog.promoRewards[code]
                }
                "vipfit" -> {
                    prefsRepo.addRedeemedPromo(code)
                    grantRewards(addCoins = 150, addHearts = 5, addXp = 300)
                    _toastMessage.value = ExerciseCatalog.promoRewards[code]
                }
                else -> {
                    soundEngine.playSfx(s.sfxPack, s.sfxVolume, s.sfxEnabled, SoundAndTtsEngine.SfxKind.ERROR)
                    _toastMessage.value = "کد جایزه نامعتبر است. (کدهای نمونه: new , bashgah , vipfit)"
                }
            }
        }
    }

    // PDF & Photo Complete Program Import & AI Extraction (Workout + Diet + Supplements + Metadata)
    fun importPdfFromUri(uri: Uri) {
        viewModelScope.launch {
            _aiState.value = AiResponseState.Loading
            val rendered = healthPdfManager.renderPdfFromUri(uri, maxPages = 6)
            rendered.onFailure { err ->
                _aiState.value = AiResponseState.Error(err.localizedMessage ?: "خطا در خواندن فایل PDF")
            }.onSuccess { result ->
                _pdfFileName.value = result.fileName
                _pdfTotalPages.value = result.pageCount
                _pdfPages.value = result.bitmaps
                analyzeLoadedPdfWithAi(result.bitmaps, result.fileName)
            }
        }
    }

    fun generateAndImportSamplePdf() {
        viewModelScope.launch {
            healthPdfManager.generateSampleWorkoutPdf().onSuccess { uri ->
                importPdfFromUri(uri)
            }.onFailure { err ->
                _toastMessage.value = err.localizedMessage ?: "خطا در ساخت PDF نمونه"
            }
        }
    }

    fun importWorkoutImagesFromUris(uris: List<Uri>) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            _aiState.value = AiResponseState.Loading
            val decoded = healthPdfManager.decodeImageBitmapsFromUris(uris, maxImages = 6)
            decoded.onFailure { err ->
                _aiState.value = AiResponseState.Error(err.localizedMessage ?: "خطا در خواندن تصویر برنامه")
            }.onSuccess { bitmaps ->
                _pdfFileName.value = "اسکن عکس (${bitmaps.size} تصویر)"
                _pdfTotalPages.value = bitmaps.size
                _pdfPages.value = bitmaps
                val result = aiRepo.extractCompleteProgramFromMedia(
                    pages = bitmaps,
                    sourceLabel = "برنامه عکس",
                    sourceType = "AI",
                    athleteWeightKg = settings.value.weightKg,
                    language = settings.value.language
                )
                result.onSuccess { bundle ->
                    applyScannedBundle(bundle, isPdf = false, label = "تصویر برنامه")
                }.onFailure { err ->
                    Log.e(TAG, "Image AI analysis failed", err)
                    _aiState.value = AiResponseState.Error(err.localizedMessage ?: "خطا در تحلیل عکس برنامه")
                }
            }
        }
    }

    private suspend fun saveWorkoutRecord(workout: WorkoutPlanDoc): Result<String> {
        return if (currentUserId != null) {
            firestoreRepo.addWorkout(workout).map { workout.id.ifBlank { workout.title } }
        } else {
            val current = prefsRepo.localWorkoutsFlow.first().toMutableList()
            val generatedId = if (workout.id.isBlank()) "loc_${System.currentTimeMillis()}_${current.size}" else workout.id
            val withId = workout.copy(id = generatedId)
            current.add(0, withId)
            prefsRepo.saveLocalWorkouts(current)
            Result.success(generatedId)
        }
    }

    private suspend fun saveMealRecord(meal: MealLogDoc): Result<Unit> {
        return if (currentUserId != null) {
            firestoreRepo.addMeal(meal)
        } else {
            val current = prefsRepo.localMealsFlow.first().toMutableList()
            val withId = if (meal.id.isBlank()) meal.copy(id = "meal_${System.currentTimeMillis()}_${current.size}") else meal
            current.add(0, withId)
            prefsRepo.saveLocalMeals(current)
            Result.success(Unit)
        }
    }

    private suspend fun saveAttendanceRecord(log: AttendanceLogDoc): Result<Unit> {
        return if (currentUserId != null) {
            firestoreRepo.upsertAttendance(log)
        } else {
            val current = prefsRepo.localAttendanceFlow.first().toMutableList()
            val idx = current.indexOfFirst { it.dateKey == log.dateKey }
            val entry = log.copy(id = log.dateKey)
            if (idx >= 0) current[idx] = entry else current.add(0, entry)
            prefsRepo.saveLocalAttendance(current)
            Result.success(Unit)
        }
    }

    private suspend fun analyzeLoadedPdfWithAi(pages: List<Bitmap>, fileName: String) {
        val result = aiRepo.extractCompleteProgramFromPdfPages(
            pages = pages,
            fileName = fileName,
            athleteWeightKg = settings.value.weightKg,
            language = settings.value.language
        )
        result.onSuccess { bundle ->
            applyScannedBundle(bundle, isPdf = true, label = fileName)
        }.onFailure { err ->
            Log.e(TAG, "PDF AI analysis failed", err)
            _aiState.value = AiResponseState.Error(err.localizedMessage ?: "خطا در تحلیل PDF با جمینای")
        }
    }

    private suspend fun applyScannedBundle(bundle: ScannedProgramBundle, isPdf: Boolean, label: String) {
        // 1. Save extracted program metadata & auto-sync athlete profile (age, weight, height, name)
        prefsRepo.saveScannedProgramMeta(bundle.metadata)
        val s = settings.value
        val newName = bundle.metadata.athleteName.takeIf { it.isNotBlank() } ?: s.displayName
        val newWeight = bundle.metadata.weightKg ?: s.weightKg
        val newHeight = bundle.metadata.heightCm ?: s.heightCm
        val newBirthYear = bundle.metadata.age?.let { JalaliCalendar.today().year - it } ?: s.birthYear
        if (newName != s.displayName || newWeight != s.weightKg || newHeight != s.heightCm || newBirthYear != s.birthYear) {
            prefsRepo.updateProfile(
                displayName = newName,
                avatarId = s.avatarId,
                gender = s.gender,
                birthYear = newBirthYear.coerceIn(1300, 1405),
                birthMonth = s.birthMonth,
                birthDay = s.birthDay,
                heightCm = newHeight,
                weightKg = newWeight,
                goal = s.goal,
                calorieGoal = s.dailyCalorieGoal,
                photoUri = s.customPhotoUri
            )
        }

        // 2. Save workout days in reverse so Day 1 ends up at the top of list (index 0 prepend), & save structured exercises map
        val updatedMap = prefsRepo.workoutExercisesMapFlow.first().toMutableMap()
        bundle.workouts.asReversed().forEach { w ->
            val savedKey = saveWorkoutRecord(w).getOrNull().orEmpty()
            val entries = bundle.workoutItemsByTempTitle[w.title]
                ?: ProgramCatalogMatcher.parseExercisesFromSummary(savedKey.ifBlank { w.title }, w.exercisesSummary, newWeight)
            if (savedKey.isNotBlank()) updatedMap[savedKey] = entries
            updatedMap[w.title] = entries
        }
        prefsRepo.saveWorkoutExercisesMap(updatedMap)

        // 3. Save separated diet meals into Nutrition section
        bundle.meals.asReversed().forEach { meal ->
            saveMealRecord(meal)
        }

        // 4. Merge separated supplements & pharmacy drugs into Supplements section
        if (bundle.supplements.isNotEmpty()) {
            val existingSups = prefsRepo.localSupplementsFlow.first()
            val existingNames = existingSups.map { it.name.trim().lowercase() }.toSet()
            val freshSups = bundle.supplements.filterNot { it.name.trim().lowercase() in existingNames }
            if (freshSups.isNotEmpty()) {
                prefsRepo.saveLocalSupplements(freshSups + existingSups)
            }
        }

        grantRewards(addCoins = 35, addXp = 140)
        val metaSummary = buildList {
            if (bundle.metadata.programDate.isNotBlank()) add("تاریخ: ${bundle.metadata.programDate}")
            bundle.metadata.age?.let { add("سن: $it") }
            bundle.metadata.weightKg?.let { add("وزن: ${it.toInt()}kg") }
            bundle.metadata.heightCm?.let { add("قد: ${it}cm") }
        }.joinToString(" • ")

        val msg = buildString {
            append(if (isPdf) "فایل «$label» با موفقیت تفکیک و استخراج شد: " else "اسکن عکس با موفقیت انجام شد: ")
            append("${bundle.workouts.size} روز تمرین، ${bundle.meals.size} وعده غذایی و ${bundle.supplements.size} مکمل/دارو.")
            if (metaSummary.isNotBlank()) append("\nمشخصات استخراج‌شده: $metaSummary")
        }
        _aiState.value = AiResponseState.Success(msg)
        GymNotificationHelper.showNow(
            appContext,
            "برنامه کامل تفکیک و آماده شد!",
            "${bundle.workouts.size} روز تمرین + ${bundle.meals.size} وعده + ${bundle.supplements.size} مکمل ذخیره شد."
        )
    }

    fun toggleExerciseItemDone(workout: WorkoutPlanDoc, exerciseId: String) {
        viewModelScope.launch {
            val currentChecked = prefsRepo.checkedExerciseIdsFlow.first().toMutableSet()
            val nowChecked = if (exerciseId in currentChecked) {
                currentChecked.remove(exerciseId)
                false
            } else {
                currentChecked.add(exerciseId)
                true
            }
            prefsRepo.saveCheckedExerciseIds(currentChecked)
            if (nowChecked) {
                grantRewards(addCoins = 3, addXp = 15)
                val entries = workoutExercisesMapState.value[workout.id]
                    ?: workoutExercisesMapState.value[workout.title]
                    ?: ProgramCatalogMatcher.parseExercisesFromSummary(workout.id, workout.exercisesSummary, settings.value.weightKg)
                if (entries.isNotEmpty() && entries.all { it.id in currentChecked } && !workout.completed) {
                    toggleWorkoutDone(workout)
                }
            }
        }
    }

    fun toggleMealConsumed(mealId: String) {
        viewModelScope.launch {
            val currentChecked = prefsRepo.checkedMealIdsFlow.first().toMutableSet()
            val nowChecked = if (mealId in currentChecked) {
                currentChecked.remove(mealId)
                false
            } else {
                currentChecked.add(mealId)
                true
            }
            prefsRepo.saveCheckedMealIds(currentChecked)
            if (nowChecked) {
                grantRewards(addCoins = 2, addXp = 10)
            }
        }
    }

    fun seedStarterWorkouts() {
        viewModelScope.launch {
            val updatedMap = prefsRepo.workoutExercisesMapFlow.first().toMutableMap()
            val weight = settings.value.weightKg
            ExerciseCatalog.starterWorkouts.forEach { w ->
                val savedKey = saveWorkoutRecord(w).getOrNull() ?: w.id
                val entries = ProgramCatalogMatcher.parseExercisesFromSummary(savedKey, w.exercisesSummary, weight)
                updatedMap[savedKey] = entries
                updatedMap[w.title] = entries
            }
            prefsRepo.saveWorkoutExercisesMap(updatedMap)
            playCoinSfx()
            _toastMessage.value = "۳ برنامه استاندارد پوش/پول/پا اضافه شد!"
        }
    }

    fun addCustomWorkout(title: String, dayLabel: String, exercises: String, sets: Int, mins: Int, calories: Int) {
        viewModelScope.launch {
            val cleanTitle = title.ifBlank { "برنامه تمرینی جدید" }
            val cleanEx = exercises.ifBlank { "پرس سینه ۴×۱۰، زیربغل ۴×۱۰" }
            val doc = WorkoutPlanDoc(
                title = cleanTitle,
                sourceType = "CUSTOM",
                dayLabel = dayLabel.ifBlank { "امروز" },
                exercisesSummary = cleanEx,
                totalSets = sets.coerceIn(1, 200),
                estimatedMinutes = mins.coerceIn(5, 300),
                caloriesBurned = calories.coerceIn(50, 3000),
                completed = false
            )
            val res = saveWorkoutRecord(doc)
            res.onSuccess { savedKey ->
                val map = prefsRepo.workoutExercisesMapFlow.first().toMutableMap()
                val entries = ProgramCatalogMatcher.parseExercisesFromSummary(savedKey, cleanEx, settings.value.weightKg)
                map[savedKey] = entries
                map[cleanTitle] = entries
                prefsRepo.saveWorkoutExercisesMap(map)
                grantRewards(addCoins = 10, addXp = 30)
                _toastMessage.value = "برنامه تمرینی ذخیره شد!"
            }.onFailure {
                _toastMessage.value = it.localizedMessage ?: "خطا در ذخیره برنامه"
            }
        }
    }

    fun toggleWorkoutDone(workout: WorkoutPlanDoc) {
        viewModelScope.launch {
            val next = !workout.completed
            val todayJalali = JalaliCalendar.today().formatSlash()
            val todayKey = JalaliCalendar.today().formatKey()
            val res = if (currentUserId != null) {
                firestoreRepo.toggleWorkoutCompleted(workout.id, next, if (next) todayJalali else null)
            } else {
                val list = prefsRepo.localWorkoutsFlow.first().map { item ->
                    if (item.id == workout.id) item.copy(completed = next, completedDateJalali = if (next) todayJalali else null) else item
                }
                prefsRepo.saveLocalWorkouts(list)
                Result.success(Unit)
            }
            res.onSuccess {
                if (next) {
                    val s = settings.value
                    val energyCost = if (s.coffeeEnergy > 0) -1 else 0
                    grantRewards(addCoins = 25, addXp = 150, addEnergy = energyCost)
                    saveAttendanceRecord(
                        AttendanceLogDoc(
                            dateKey = todayKey,
                            jalaliDate = todayJalali,
                            durationMinutes = workout.estimatedMinutes,
                            caloriesBurned = workout.caloriesBurned,
                            stepsCount = _liveSteps.value,
                            syncedSource = if (_liveSteps.value > 0) "SENSOR" else "MANUAL",
                            notes = workout.title
                        )
                    )
                    _showVictoryCelebration.value = true
                    soundEngine.playSfx(s.sfxPack, s.sfxVolume, s.sfxEnabled, SoundAndTtsEngine.SfxKind.VICTORY)
                    GymNotificationHelper.showNow(
                        appContext,
                        "آفرین قهرمان! تمرین ثبت شد",
                        "${workout.title} تکمیل شد (+۲۵ سکه و +۱۵۰ XP)"
                    )
                }
            }.onFailure {
                _toastMessage.value = it.localizedMessage ?: "خطا در بروزرسانی تمرین"
            }
        }
    }

    fun deleteWorkout(workoutId: String) {
        viewModelScope.launch {
            if (currentUserId != null) {
                firestoreRepo.deleteWorkout(workoutId)
            } else {
                val list = prefsRepo.localWorkoutsFlow.first().filterNot { it.id == workoutId }
                prefsRepo.saveLocalWorkouts(list)
            }
        }
    }

    fun addMeal(title: String, mealType: String, calories: Int, protein: Int, carbs: Int, fat: Int) {
        viewModelScope.launch {
            val todayKey = JalaliCalendar.today().formatKey()
            val res = saveMealRecord(
                MealLogDoc(
                    title = title.ifBlank { "وعده غذایی" },
                    mealType = mealType,
                    calories = calories.coerceIn(0, 5000),
                    proteinGrams = protein.coerceIn(0, 400),
                    carbsGrams = carbs.coerceIn(0, 600),
                    fatGrams = fat.coerceIn(0, 300),
                    dateKey = todayKey
                )
            )
            res.onSuccess {
                grantRewards(addCoins = 5, addXp = 20)
                _toastMessage.value = "وعده غذایی ثبت شد!"
            }.onFailure {
                _toastMessage.value = it.localizedMessage ?: "خطا در ثبت وعده"
            }
        }
    }

    fun deleteMeal(mealId: String) {
        viewModelScope.launch {
            if (currentUserId != null) {
                firestoreRepo.deleteMeal(mealId)
            } else {
                val list = prefsRepo.localMealsFlow.first().filterNot { it.id == mealId }
                prefsRepo.saveLocalMeals(list)
            }
        }
    }

    fun logTodayGymAttendance(durationMinutes: Int, caloriesBurned: Int, source: String = "MANUAL") {
        viewModelScope.launch {
            val today = JalaliCalendar.today()
            val res = saveAttendanceRecord(
                AttendanceLogDoc(
                    dateKey = today.formatKey(),
                    jalaliDate = today.formatSlash(),
                    durationMinutes = durationMinutes.coerceIn(1, 360),
                    caloriesBurned = caloriesBurned.coerceIn(0, 3000),
                    stepsCount = _liveSteps.value,
                    syncedSource = source
                )
            )
            res.onSuccess {
                val s = settings.value
                prefsRepo.updateHud(streakDays = s.streakDays + 1)
                grantRewards(addCoins = 20, addXp = 100)
                _toastMessage.value = "حضور امروز (${today.formatSlash()}) در تقویم باشگاه ثبت شد!"
            }.onFailure {
                _toastMessage.value = it.localizedMessage ?: "خطا در ثبت حضور"
            }
        }
    }

    // Supplements & Pharmacy Drugs CRUD
    fun addSupplement(
        name: String,
        dosage: String,
        timingFa: String,
        timingEn: String,
        notes: String = "",
        category: String = "مکمل ورزشی",
        calories: Int = 0
    ) {
        viewModelScope.launch {
            val current = prefsRepo.localSupplementsFlow.first().toMutableList()
            val doc = SupplementLogDoc(
                id = "sup_${System.currentTimeMillis()}_${current.size}",
                name = name.ifBlank { "مکمل ورزشی" },
                dosage = dosage.ifBlank { "۱ سروینگ" },
                timingFa = timingFa.ifBlank { "بعد تمرین" },
                timingEn = timingEn.ifBlank { "Post-Workout" },
                notes = notes,
                takenDateKey = "",
                category = category.ifBlank { "مکمل ورزشی" },
                calories = calories.coerceIn(0, 1500)
            )
            current.add(0, doc)
            prefsRepo.saveLocalSupplements(current)
            grantRewards(addCoins = 5, addXp = 15)
            _toastMessage.value = "مکمل «${doc.name}» به برنامه اضافه شد!"
        }
    }

    fun toggleSupplementTaken(supId: String) {
        viewModelScope.launch {
            val todayKey = JalaliCalendar.today().formatKey()
            var markedNow = false
            val updated = prefsRepo.localSupplementsFlow.first().map { item ->
                if (item.id == supId) {
                    val already = item.takenDateKey == todayKey
                    markedNow = !already
                    item.copy(takenDateKey = if (already) "" else todayKey)
                } else {
                    item
                }
            }
            prefsRepo.saveLocalSupplements(updated)
            if (markedNow) {
                grantRewards(addCoins = 5, addXp = 15)
                _toastMessage.value = "مصرف مکمل امروز ثبت شد (+۵ سکه و +۱۵ XP)!"
            }
        }
    }

    fun deleteSupplement(supId: String) {
        viewModelScope.launch {
            val updated = prefsRepo.localSupplementsFlow.first().filterNot { it.id == supId }
            prefsRepo.saveLocalSupplements(updated)
        }
    }

    fun seedStarterSupplements() {
        viewModelScope.launch {
            val existing = prefsRepo.localSupplementsFlow.first()
            val existingNames = existing.map { it.name }.toSet()
            val toAdd = ExerciseCatalog.supplementPresets.take(4).filterNot { it.nameFa in existingNames }.mapIndexed { idx, p ->
                SupplementLogDoc(
                    id = "sup_seed_${System.currentTimeMillis()}_$idx",
                    name = p.nameFa,
                    dosage = p.dosage,
                    timingFa = p.timingFa,
                    timingEn = p.timingEn,
                    notes = p.benefitFa
                )
            }
            if (toAdd.isNotEmpty()) {
                prefsRepo.saveLocalSupplements(toAdd + existing)
                playCoinSfx()
                _toastMessage.value = "پکیج مکمل پایه (وی، کراتین، امگا ۳ و مولتی‌ویتامین) اضافه شد!"
            } else {
                _toastMessage.value = "مکمل‌های پایه از قبل در لیست شما موجود است."
            }
        }
    }

    // Rest timer
    fun startRestTimer(seconds: Int) {
        playTap()
        _restTimerSeconds.value = seconds
        if (_restTimerRunning.value) return
        _restTimerRunning.value = true
        viewModelScope.launch {
            while (_restTimerSeconds.value > 0 && _restTimerRunning.value) {
                delay(1000L)
                _restTimerSeconds.value = (_restTimerSeconds.value - 1).coerceAtLeast(0)
                if (_restTimerSeconds.value in 1..3) {
                    val s = settings.value
                    soundEngine.playSfx(s.sfxPack, s.sfxVolume, s.sfxEnabled, SoundAndTtsEngine.SfxKind.TIMER)
                }
            }
            if (_restTimerSeconds.value == 0 && _restTimerRunning.value) {
                _restTimerRunning.value = false
                val s = settings.value
                soundEngine.playSfx(s.sfxPack, s.sfxVolume, s.sfxEnabled, SoundAndTtsEngine.SfxKind.VICTORY)
                soundEngine.vibrateTap(s.hapticsEnabled, strong = true)
                GymNotificationHelper.showNow(appContext, "پایان استراحت!", "وقت ست بعدی تمرین رسیده!")
            }
        }
    }

    fun stopRestTimer() {
        _restTimerRunning.value = false
        _restTimerSeconds.value = 0
    }

    // Unified AI Calls
    fun askAi(prompt: String, speakResult: Boolean = false) {
        viewModelScope.launch {
            val s = settings.value
            _aiState.value = AiResponseState.Loading
            try {
                var full = ""
                aiRepo.streamPrompt(
                    prompt = prompt,
                    provider = s.aiProvider,
                    geminiModelName = s.geminiModelName,
                    openAiModelName = s.openAiModelName,
                    depth = s.thinkingDepth,
                    creativity = s.aiCreativity,
                    tone = s.aiTone,
                    language = s.language
                ).collect { full = it }
                _aiState.value = AiResponseState.Success(full)
                if (speakResult && s.ttsEnabled) {
                    soundEngine.speak(full, s.ttsAccent, s.ttsFemaleVoice, s.ttsSpeed, s.ttsPauseBetweenLines)
                }
            } catch (e: TimeoutCancellationException) {
                _aiState.value = AiResponseState.Error("زمان پاسخگویی هوش مصنوعی به پایان رسید. دوباره تلاش کنید.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI call failed", e)
                _aiState.value = AiResponseState.Error(e.localizedMessage ?: "خطا در ارتباط با هوش مصنوعی")
            }
        }
    }

    fun checkVpnAndGitHub() {
        viewModelScope.launch {
            _vpnStatus.value = aiRepo.checkConnectivityAndVpn()
            _latestGitHubTag.value = aiRepo.fetchLatestGitHubTag()
        }
    }

    fun speakGreeting() {
        val s = settings.value
        val msg = soundEngine.buildSmartGreeting(s.displayName, s.language == AppLanguage.EN)
        soundEngine.speak(msg, s.ttsAccent, s.ttsFemaleVoice, s.ttsSpeed, s.ttsPauseBetweenLines)
    }

    fun testTtsSample() {
        val s = settings.value
        val text = if (s.ttsAccent == TtsAccent.PERSIAN) {
            "سلام قهرمان! من گوینده هوشمند باشگاه چی هستم.\nامروز با تمرکز و انرژی تمرین رو کامل می‌کنیم."
        } else {
            "Hello champion! I am your BashgahChi voice coach.\nLet us crush every set with perfect form today."
        }
        soundEngine.speak(text, s.ttsAccent, s.ttsFemaleVoice, s.ttsSpeed, s.ttsPauseBetweenLines)
    }

    // Settings Mutations
    fun setLanguage(l: AppLanguage) = viewModelScope.launch { prefsRepo.setLanguage(l) }
    fun setPalette(id: String) = viewModelScope.launch { prefsRepo.setPalette(id) }
    fun setCustomColor(hex: Long) = viewModelScope.launch { prefsRepo.setCustomColor(hex) }
    fun setThemeMode(m: ThemeModeOption) = viewModelScope.launch { prefsRepo.setThemeMode(m) }
    fun setCardStyle(c: CardStyle) = viewModelScope.launch { prefsRepo.setCardStyle(c) }
    fun set3DEnabled(e: Boolean) = viewModelScope.launch { prefsRepo.set3DEnabled(e) }
    fun setCornerRadius(dp: Int) = viewModelScope.launch { prefsRepo.setCornerRadius(dp) }
    fun setWeather(w: WeatherTheme) = viewModelScope.launch { prefsRepo.setWeather(w) }
    fun setFontOption(f: AppFontOption) = viewModelScope.launch { prefsRepo.setFontOption(f) }
    fun importCustomFont(uri: Uri) = viewModelScope.launch {
        healthPdfManager.copyFontToInternalStorage(uri).onSuccess { path ->
            prefsRepo.setFontOption(AppFontOption.CUSTOM, path)
            _toastMessage.value = "فونت دلخواه با موفقیت اعمال شد!"
        }.onFailure {
            _toastMessage.value = it.localizedMessage ?: "خطا در بارگذاری فونت"
        }
    }
    fun setTextScale(scale: Float) = viewModelScope.launch { prefsRepo.setTextScale(scale) }

    fun setMusicEnabled(e: Boolean) = viewModelScope.launch { prefsRepo.setMusicEnabled(e) }
    fun setSfxEnabled(e: Boolean) = viewModelScope.launch { prefsRepo.setSfxEnabled(e) }
    fun setMusicVolume(v: Float) = viewModelScope.launch { prefsRepo.setMusicVolume(v) }
    fun setSfxVolume(v: Float) = viewModelScope.launch { prefsRepo.setSfxVolume(v) }
    fun setMusicTrack(genre: MusicGenre, trackId: String) = viewModelScope.launch { prefsRepo.setMusicTrack(genre, trackId) }
    fun setSfxPack(pack: SfxPack) = viewModelScope.launch {
        prefsRepo.setSfxPack(pack)
        soundEngine.playSfx(pack, settings.value.sfxVolume, true, SoundAndTtsEngine.SfxKind.COIN)
    }
    fun setHaptics(e: Boolean) = viewModelScope.launch { prefsRepo.setHaptics(e) }

    fun setSpeedLevel(s: AppSpeedLevel) = viewModelScope.launch { prefsRepo.setSpeedLevel(s) }
    fun setAnimationLevel(a: AnimationLevel) = viewModelScope.launch { prefsRepo.setAnimationLevel(a) }
    fun setHighQualityGraphics(e: Boolean) = viewModelScope.launch { prefsRepo.setHighQualityGraphics(e) }
    fun setSmartBatterySaver(e: Boolean) = viewModelScope.launch { prefsRepo.setSmartBatterySaver(e) }

    fun setAiConfig(
        provider: AiProvider? = null,
        geminiModel: String? = null,
        openAiModel: String? = null,
        depth: ThinkingDepth? = null,
        creativity: Float? = null,
        tone: AiTone? = null
    ) = viewModelScope.launch {
        prefsRepo.setAiConfig(provider, geminiModel, openAiModel, depth, creativity, tone)
    }

    fun setTtsConfig(
        enabled: Boolean? = null,
        accent: TtsAccent? = null,
        female: Boolean? = null,
        speed: Float? = null,
        pauseLines: Boolean? = null
    ) = viewModelScope.launch {
        prefsRepo.setTtsConfig(enabled, accent, female, speed, pauseLines)
    }

    fun setNotificationSchedule(enabled: Boolean, hour: Int, minute: Int, mealEnabled: Boolean) = viewModelScope.launch {
        prefsRepo.setNotificationConfig(enabled, hour, minute, mealEnabled)
        GymNotificationHelper.scheduleDailyReminder(appContext, hour, minute, enabled)
        _toastMessage.value = if (enabled) "یادآور روزانه برای ساعت $hour:${minute.toString().padStart(2, '0')} تنظیم شد." else "یادآور خودکار خاموش شد."
    }

    fun updateProfile(
        displayName: String,
        avatarId: String,
        gender: AthleteGender,
        birthYear: Int,
        birthMonth: Int,
        birthDay: Int,
        heightCm: Int,
        weightKg: Float,
        goal: FitnessGoal,
        calorieGoal: Int,
        photoUri: String?
    ) = viewModelScope.launch {
        prefsRepo.updateProfile(displayName, avatarId, gender, birthYear, birthMonth, birthDay, heightCm, weightKg, goal, calorieGoal, photoUri)
        val uid = currentUserId
        if (uid != null) {
            val s = settings.value
            firestoreRepo.saveProfile(
                UserProfileDoc(
                    userId = uid,
                    displayName = displayName,
                    avatarId = avatarId,
                    gender = gender.name,
                    birthYear = birthYear,
                    birthMonth = birthMonth,
                    birthDay = birthDay,
                    heightCm = heightCm,
                    weightKg = weightKg.toDouble(),
                    goal = goal.name,
                    coins = s.coins,
                    hearts = s.hearts,
                    coffeeEnergy = s.coffeeEnergy,
                    xp = s.xp,
                    level = s.level,
                    streakDays = s.streakDays
                )
            )
            _toastMessage.value = "پروفایل ورزشکار با موفقیت ذخیره و همگام‌سازی ابری شد!"
        } else {
            _toastMessage.value = "پروفایل ورزشکار در حافظه دستگاه ذخیره شد!"
        }
    }

    fun exportBackupAndShare() {
        val s = settings.value
        val workouts = (workoutsState.value as? UiState.Success)?.data.orEmpty()
        val meals = (mealsState.value as? UiState.Success)?.data.orEmpty()
        val attendance = (attendanceState.value as? UiState.Success)?.data.orEmpty()
        val supplements = supplementsState.value
        val report = buildString {
            appendLine("=== BashgahChi Backup v11 ===")
            appendLine("Athlete: ${s.displayName} | Level: ${s.level} | XP: ${s.xp} | Coins: ${s.coins}")
            appendLine("Workouts (${workouts.size}):")
            workouts.forEach { appendLine("- [${if (it.completed) "DONE" else "TODO"}] ${it.title} (${it.dayLabel})") }
            appendLine("Meals (${meals.size}):")
            meals.forEach { appendLine("- ${it.title}: ${it.calories} kcal (P:${it.proteinGrams}g)") }
            appendLine("Supplements (${supplements.size}):")
            supplements.forEach { appendLine("- ${it.name}: ${it.dosage} (${it.timingFa})") }
            appendLine("Gym Attendance (${attendance.size}):")
            attendance.forEach { appendLine("- ${it.jalaliDate}: ${it.durationMinutes}m | ${it.caloriesBurned} kcal | ${it.stepsCount} steps") }
        }
        healthPdfManager.shareTextOrExport("BashgahChi Gym Backup", report, "bashgahchi_backup.txt")
    }

    fun checkForDeltaUpdates() {
        playTap()
        deltaUpdateManager.checkForDeltaUpdate(settings.value.preferImmediateUpdate)
    }

    fun launchDeltaUpdate(launcher: ActivityResultLauncher<IntentSenderRequest>) {
        playTap()
        val launched = deltaUpdateManager.launchUpdateFlow(launcher, settings.value.preferImmediateUpdate)
        if (!launched) {
            _toastMessage.value = "دریافت پچ تفاضلی از گوگل‌پلی فقط روی نسخه نصب‌شده از استور فعال است."
        }
    }

    fun completeDeltaUpdate() {
        playCoinSfx()
        deltaUpdateManager.completeFlexibleUpdate()
    }

    fun shareCompactApk() {
        viewModelScope.launch {
            playTap()
            deltaUpdateManager.exportAndShareBaseApk().onFailure { err ->
                _toastMessage.value = err.localizedMessage ?: "خطا در اشتراک‌گذاری فایل APK"
            }
        }
    }

    fun openPlayStoreUpdates() {
        playTap()
        deltaUpdateManager.openPlayStoreListing()
    }

    fun setPreferImmediateUpdate(enabled: Boolean) = viewModelScope.launch {
        prefsRepo.setPreferImmediateUpdate(enabled)
    }

    fun resetAllSettings() = viewModelScope.launch {
        prefsRepo.resetAll()
        _toastMessage.value = "تمام تنظیمات به حالت پیش‌فرض بازنشانی شد."
    }

    override fun onCleared() {
        super.onCleared()
        soundEngine.release()
        deltaUpdateManager.release()
    }
}
