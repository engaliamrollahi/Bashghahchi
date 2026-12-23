package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.model.AnimationLevel
import com.example.data.model.AppDestination
import com.example.data.model.ThemeModeOption
import com.example.data.preferences.AppPreferencesRepository
import com.example.data.remote.DualAiRepository
import com.example.data.remote.GymFirestoreRepository
import com.example.firebase.configureAppCheck
import com.example.system.GymNotificationHelper
import com.example.system.HealthAndPdfManager
import com.example.system.SoundAndTtsEngine
import com.example.ui.components.LiveWeatherBackdrop
import com.example.ui.components.TopHudBar
import com.example.ui.components.VictoryConfettiOverlay
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.CoffeeEnergyDialog
import com.example.ui.screens.DailyCoinPacksDialog
import com.example.ui.screens.DatabaseScreen
import com.example.ui.screens.GuideScreen
import com.example.ui.screens.HeartShopDialog
import com.example.ui.screens.HomeGymScreen
import com.example.ui.screens.MainMenuHubScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.BashgahChiTheme
import com.example.viewmodel.GymViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        GymNotificationHelper.ensureChannels(this)

        setContent {
            BashgahChiRoot()
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        configureAppCheck(this, intent)
    }
}

private fun authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val auth = Firebase.auth
    trySend(auth.currentUser)
    val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        trySend(firebaseAuth.currentUser)
    }
    auth.addAuthStateListener(listener)
    awaitClose { auth.removeAuthStateListener(listener) }
}

@Composable
private fun BashgahChiRoot() {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val prefsRepo = remember(appContext) { AppPreferencesRepository(appContext) }
    val currentUser by remember { authStateFlow() }.collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    val authScopeKey = currentUser?.uid ?: "guest"
    key(authScopeKey) {
        val vm: GymViewModel = viewModel(
            key = authScopeKey,
            factory = viewModelFactory {
                initializer {
                    GymViewModel(
                        appContext = appContext,
                        prefsRepo = prefsRepo,
                        firestoreRepo = GymFirestoreRepository(appContext),
                        aiRepo = DualAiRepository(appContext),
                        soundEngine = SoundAndTtsEngine(appContext),
                        healthPdfManager = HealthAndPdfManager(appContext),
                        currentUserId = currentUser?.uid,
                        googleDisplayName = currentUser?.displayName,
                        googleEmail = currentUser?.email
                    )
                }
            }
        )
        BashgahChiAuthenticatedShell(vm = vm)
    }
}

@Composable
private fun BashgahChiAuthenticatedShell(vm: GymViewModel) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val currentDestination by vm.currentDestination.collectAsStateWithLifecycle()
    val activeSettingsCategory by vm.activeSettingsCategory.collectAsStateWithLifecycle()
    val workoutsState by vm.workoutsState.collectAsStateWithLifecycle()
    val mealsState by vm.mealsState.collectAsStateWithLifecycle()
    val attendanceState by vm.attendanceState.collectAsStateWithLifecycle()
    val supplementsState by vm.supplementsState.collectAsStateWithLifecycle()
    val liveSteps by vm.liveSteps.collectAsStateWithLifecycle()
    val healthApps by vm.healthApps.collectAsStateWithLifecycle()
    val aiState by vm.aiState.collectAsStateWithLifecycle()
    val vpnStatus by vm.vpnStatus.collectAsStateWithLifecycle()
    val latestGitHubTag by vm.latestGitHubTag.collectAsStateWithLifecycle()
    val deltaUpdateState by vm.deltaUpdateState.collectAsStateWithLifecycle()
    val toastMessage by vm.toastMessage.collectAsStateWithLifecycle()
    val showVictory by vm.showVictoryCelebration.collectAsStateWithLifecycle()
    val restSeconds by vm.restTimerSeconds.collectAsStateWithLifecycle()
    val restRunning by vm.restTimerRunning.collectAsStateWithLifecycle()

    var showCoinsDialog by remember { mutableStateOf(false) }
    var showHeartsDialog by remember { mutableStateOf(false) }
    var showCoffeeDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(toastMessage) {
        val msg = toastMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            vm.clearToast()
        }
    }

    BackHandler(enabled = currentDestination != AppDestination.HOME) {
        vm.navigateBack()
    }

    val isDark = when (settings.themeMode) {
        ThemeModeOption.DARK -> true
        ThemeModeOption.LIGHT -> false
        ThemeModeOption.SYSTEM -> isSystemInDarkTheme()
    }

    BashgahChiTheme(
        paletteId = settings.paletteId,
        customPrimaryColorHex = settings.customColorHex,
        themeMode = settings.themeMode,
        cardStyle = settings.cardStyle,
        is3DEnabled = settings.is3DEnabled,
        cornerRadiusDp = settings.cornerRadiusDp,
        fontOption = settings.fontOption,
        customFontPath = settings.customFontPath,
        textScale = settings.textScale,
        language = settings.language
    ) {
        if (showCoinsDialog) {
            DailyCoinPacksDialog(
                settings = settings,
                onClaimPack = { vm.claimDailyCoinPack(it) },
                onDismiss = { showCoinsDialog = false }
            )
        }
        if (showHeartsDialog) {
            HeartShopDialog(
                coins = settings.coins,
                onBuyHearts = { amt, cost -> vm.buyHearts(amt, cost) },
                onDismiss = { showHeartsDialog = false }
            )
        }
        if (showCoffeeDialog) {
            CoffeeEnergyDialog(
                settings = settings,
                onBuyCoffee = { vm.buyCoffeeOrEnergy(isEnergyDrink = false) },
                onBuyEnergyDrink = { vm.buyCoffeeOrEnergy(isEnergyDrink = true) },
                onDismiss = { showCoffeeDialog = false }
            )
        }
        VictoryConfettiOverlay(
            visible = showVictory,
            onDismiss = { vm.dismissCelebration() }
        )

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val navBarPadding = WindowInsets.navigationBars.asPaddingValues()

            LiveWeatherBackdrop(
                weatherTheme = settings.weatherTheme,
                animationLevel = settings.animationLevel,
                isDark = isDark
            )

            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = {
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier.padding(bottom = navBarPadding.calculateBottomPadding())
                    )
                },
                topBar = {
                    TopHudBar(
                        coins = settings.coins,
                        hearts = settings.hearts,
                        coffeeEnergy = settings.coffeeEnergy,
                        xp = settings.xp,
                        level = settings.level,
                        nextXp = vm.nextLevelXpTarget(settings.level),
                        language = settings.language,
                        onCoinsClick = { vm.playTap(); showCoinsDialog = true },
                        onHeartsClick = { vm.playTap(); showHeartsDialog = true },
                        onCoffeeClick = { vm.playTap(); showCoffeeDialog = true }
                    )
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 760.dp)
                    ) {
                        val animDuration = if (settings.animationLevel == AnimationLevel.OFF) 0
                        else (260 * settings.speedLevel.multiplier).toInt().coerceAtLeast(80)

                        AnimatedContent(
                            targetState = currentDestination,
                            transitionSpec = {
                                if (animDuration == 0) {
                                    fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                                } else {
                                    val forward = targetState.ordinal >= initialState.ordinal
                                    val inSlide = slideInHorizontally(tween(animDuration)) { w -> if (forward) w / 4 else -w / 4 }
                                    val outSlide = slideOutHorizontally(tween(animDuration)) { w -> if (forward) -w / 4 else w / 4 }
                                    (inSlide + fadeIn(tween(animDuration))) togetherWith (outSlide + fadeOut(tween(animDuration)))
                                }
                            },
                            label = "screenTransition"
                        ) { dest ->
                            val bottomPad = PaddingValues(bottom = navBarPadding.calculateBottomPadding())
                            when (dest) {
                                AppDestination.HOME -> MainMenuHubScreen(
                                    vm = vm,
                                    settings = settings,
                                    workoutsState = workoutsState,
                                    mealsState = mealsState,
                                    attendanceState = attendanceState,
                                    supplements = supplementsState,
                                    liveSteps = liveSteps,
                                    contentPaddingBottom = bottomPad
                                )
                                AppDestination.WORKOUT,
                                AppDestination.NUTRITION,
                                AppDestination.SUPPLEMENTS,
                                AppDestination.CALENDAR_HEALTH -> HomeGymScreen(
                                    vm = vm,
                                    focusedSection = dest,
                                    settings = settings,
                                    workoutsState = workoutsState,
                                    mealsState = mealsState,
                                    attendanceState = attendanceState,
                                    supplements = supplementsState,
                                    liveSteps = liveSteps,
                                    healthApps = healthApps,
                                    aiState = aiState,
                                    restSeconds = restSeconds,
                                    restRunning = restRunning,
                                    contentPaddingBottom = bottomPad
                                )
                                AppDestination.DATABASE -> DatabaseScreen(
                                    vm = vm,
                                    settings = settings,
                                    aiState = aiState,
                                    contentPaddingBottom = bottomPad
                                )
                                AppDestination.PROFILE -> ProfileScreen(
                                    vm = vm,
                                    settings = settings,
                                    workoutsState = workoutsState,
                                    mealsState = mealsState,
                                    attendanceState = attendanceState,
                                    aiState = aiState,
                                    contentPaddingBottom = bottomPad
                                )
                                AppDestination.GUIDE -> GuideScreen(
                                    vm = vm,
                                    settings = settings,
                                    aiState = aiState,
                                    contentPaddingBottom = bottomPad
                                )
                                AppDestination.SETTINGS -> SettingsScreen(
                                    vm = vm,
                                    settings = settings,
                                    activeCategory = activeSettingsCategory,
                                    vpnStatus = vpnStatus,
                                    deltaUpdateState = deltaUpdateState,
                                    contentPaddingBottom = bottomPad
                                )
                                AppDestination.ABOUT -> AboutScreen(
                                    vm = vm,
                                    settings = settings,
                                    latestGitHubTag = latestGitHubTag,
                                    deltaUpdateState = deltaUpdateState,
                                    aiState = aiState,
                                    contentPaddingBottom = bottomPad
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
