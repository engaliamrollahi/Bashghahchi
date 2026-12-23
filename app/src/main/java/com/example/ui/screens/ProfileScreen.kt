package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import coil.compose.AsyncImage
import com.example.R
import com.example.data.catalog.ExerciseCatalog
import com.example.data.model.AppLanguage
import com.example.data.model.AthleteGender
import com.example.data.model.AttendanceLogDoc
import com.example.data.model.FitnessGoal
import com.example.data.model.MealLogDoc
import com.example.data.model.SettingsCategory
import com.example.data.model.UiState
import com.example.data.model.WorkoutPlanDoc
import com.example.data.preferences.AppSettingsState
import com.example.ui.components.Beveled3DButton
import com.example.ui.components.Beveled3DCard
import com.example.ui.components.SectionTopHeader
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.HeartCrimson
import com.example.ui.theme.QuizBlueLip
import com.example.ui.theme.QuizBluePrimary
import com.example.ui.theme.SkyBluePrimary
import com.example.util.JalaliCalendar
import com.example.util.SmartConverters
import com.example.util.toLocalizedString
import com.example.viewmodel.AiResponseState
import com.example.viewmodel.GymViewModel
import kotlin.math.roundToInt

@Composable
fun ProfileScreen(
    vm: GymViewModel,
    settings: AppSettingsState,
    workoutsState: UiState<List<WorkoutPlanDoc>>,
    mealsState: UiState<List<MealLogDoc>>,
    attendanceState: UiState<List<AttendanceLogDoc>>,
    aiState: AiResponseState,
    contentPaddingBottom: PaddingValues = PaddingValues(0.dp)
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val isEn = settings.language == AppLanguage.EN

    var nameInput by remember(settings.displayName) { mutableStateOf(settings.displayName) }
    var selectedAvatarId by remember(settings.avatarId) { mutableStateOf(settings.avatarId) }
    var selectedGender by remember(settings.gender) { mutableStateOf(settings.gender) }
    var birthYear by remember(settings.birthYear) { mutableIntStateOf(settings.birthYear) }
    var birthMonth by remember(settings.birthMonth) { mutableIntStateOf(settings.birthMonth) }
    var birthDay by remember(settings.birthDay) { mutableIntStateOf(settings.birthDay) }
    var heightCm by remember(settings.heightCm) { mutableIntStateOf(settings.heightCm) }
    var weightKg by remember(settings.weightKg) { mutableFloatStateOf(settings.weightKg) }
    var goal by remember(settings.goal) { mutableStateOf(settings.goal) }
    var customPhotoUri by remember(settings.customPhotoUri) { mutableStateOf(settings.customPhotoUri) }

    var avatarGenreFilter by remember { mutableStateOf("اکشن / Action") }
    var showAllAchievements by remember { mutableStateOf(false) }
    var showProfileSettings by remember { mutableStateOf(false) }
    var isSigningIn by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            customPhotoUri = uri.toString()
            vm.playCoinSfx()
        }
    }

    val age = JalaliCalendar.calculateAge(birthYear, birthMonth, birthDay)
    val bmi = SmartConverters.calculateBmi(weightKg, heightCm)
    val recommendedTdee = SmartConverters.calculateTdee(
        weightKg = weightKg,
        heightCm = heightCm,
        age = age,
        isMale = selectedGender != AthleteGender.FEMALE,
        goalDelta = goal.calorieDelta
    )

    val workouts = (workoutsState as? UiState.Success)?.data.orEmpty()
    val completedWorkouts = workouts.count { it.completed }
    val meals = (mealsState as? UiState.Success)?.data.orEmpty()
    val attendance = (attendanceState as? UiState.Success)?.data.orEmpty()
    val activeHero = ExerciseCatalog.heroAvatars.firstOrNull { it.id == selectedAvatarId }
        ?: ExerciseCatalog.heroAvatars.first()

    val filteredAvatars = remember(avatarGenreFilter) {
        ExerciseCatalog.heroAvatars.filter { it.genre == avatarGenreFilter }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 12.dp,
            end = 12.dp,
            top = 10.dp,
            bottom = contentPaddingBottom.calculateBottomPadding() + 20.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionTopHeader(
                title = if (isEn) "Profile & Google Cloud" else "پروفایل ورزشکار و حساب گوگل",
                subtitle = if (vm.isSignedIn) (vm.googleEmail ?: "حساب گوگل متصل") else (if (isEn) "Offline mode • Optional sync" else "حالت آفلاین • همگام‌سازی اختیاری"),
                onBack = { vm.navigateBack() },
                onOpenSettings = { vm.playTap(); showProfileSettings = true },
                settingsContentDesc = "تنظیمات زبان و پشتیبان پروفایل",
                settingsTestTag = "profile_settings_button"
            )
        }
        // 1. Compact Athlete Header
        item {
            Beveled3DCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(Color(activeHero.colorHex), Color(0xFF0A1D38))
                                )
                            )
                            .border(2.dp, GoldAccent, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!customPhotoUri.isNullOrBlank()) {
                            AsyncImage(
                                model = customPhotoUri,
                                contentDescription = "عکس پروفایل ورزشکار",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize().clip(CircleShape)
                            )
                        } else {
                            Image(
                                painter = painterResource(id = R.drawable.img_coach_avatar),
                                contentDescription = activeHero.nameFa,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize().clip(CircleShape)
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = nameInput.ifBlank { "ورزشکار" },
                            style = MaterialTheme.typography.titleLarge,
                            color = GoldAccent,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${if (isEn) activeHero.nameEn else activeHero.nameFa} • ${
                                if (isEn) "Age ${age}" else "سن: ${age.toLocalizedString(settings.language)} سال"
                            }",
                            color = Color.White,
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = if (isEn) {
                                "Level ${settings.level} • Streak ${settings.streakDays}d • BMI ${"%.1f".format(bmi)}"
                            } else {
                                "سطح ${settings.level.toLocalizedString(settings.language)} • استریک ${settings.streakDays.toLocalizedString(settings.language)} روز • BMI ${"%.1f".format(bmi)}"
                            },
                            color = EmeraldSuccess,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Beveled3DButton(
                        text = if (isEn) "Pick Photo" else "انتخاب عکس گالری",
                        icon = Icons.Default.AddPhotoAlternate,
                        containerColor = SkyBluePrimary,
                        modifier = Modifier.weight(1f),
                        testTag = "pick_profile_photo_button",
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    )
                    Beveled3DButton(
                        text = if (isEn) "Voice Greet" else "خوش‌آمد صوتی",
                        containerColor = QuizBluePrimary,
                        modifier = Modifier.weight(1f),
                        testTag = "profile_voice_greet_button",
                        onClick = { vm.speakGreeting() }
                    )
                }
            }
        }

        // 1.5 Optional Google Account & Cloud Sync Card
        item {
            Beveled3DCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (vm.isSignedIn) Icons.Default.CloudDone else Icons.Default.CloudOff,
                        contentDescription = null,
                        tint = if (vm.isSignedIn) EmeraldSuccess else GoldAccent
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (vm.isSignedIn) {
                            if (isEn) "Google Account Connected (Cloud Sync Active)" else "حساب گوگل متصل (همگام‌سازی ابری فعال)"
                        } else {
                            if (isEn) "Optional Google Sign-In & Cloud Backup" else "ورود اختیاری گوگل و همگام‌سازی ابری"
                        },
                        color = if (vm.isSignedIn) EmeraldSuccess else GoldAccent,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(6.dp))
                if (vm.isSignedIn) {
                    Text(
                        text = if (isEn) {
                            "Signed in as: ${vm.googleEmail ?: nameInput}. Workouts, meals, and attendance sync automatically to Firestore."
                        } else {
                            "حساب فعال: ${vm.googleEmail ?: nameInput}. تمام تمرین‌ها، وعده‌ها و تقویم شما به صورت امن در Firestore ذخیره می‌شود."
                        },
                        color = Color.White.copy(alpha = 0.9f),
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(Modifier.height(8.dp))
                    Beveled3DButton(
                        text = if (isEn) "Sign Out (Keep Offline Mode)" else "خروج از حساب گوگل (ادامه آفلاین)",
                        icon = Icons.AutoMirrored.Filled.Logout,
                        containerColor = HeartCrimson,
                        lipColor = Color(0xFF8C0022),
                        testTag = "profile_sign_out_top_button",
                        onClick = {
                            signOutUser(credentialManager, scope) {
                                vm.showToast(if (isEn) "Signed out. Switched to offline storage." else "از حساب گوگل خارج شدید (حالت آفلاین فعال است).")
                            }
                        }
                    )
                } else {
                    Text(
                        text = if (isEn) {
                            "You are using offline-first device storage. Sign in anytime with Google to back up and sync your local workouts & meals to the cloud."
                        } else {
                            "هم‌اکنون در حالت آفلاین سریع هستید و تمام اطلاعات روی گوشی ذخیره می‌شود. برای پشتیبان‌گیری ابری و همگام‌سازی چنددستگاهی می‌توانید وارد حساب گوگل شوید:"
                        },
                        color = Color.White.copy(alpha = 0.88f),
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(Modifier.height(8.dp))
                    if (isSigningIn) {
                        CircularProgressIndicator(color = GoldAccent, modifier = Modifier.size(30.dp))
                    } else {
                        Beveled3DButton(
                            text = if (isEn) "Sign in with Google" else "ورود امن با گوگل (Google Sign-In)",
                            icon = Icons.Default.Login,
                            containerColor = QuizBluePrimary,
                            lipColor = QuizBlueLip,
                            testTag = "profile_google_sign_in_button",
                            onClick = {
                                authError = null
                                isSigningIn = true
                                onGoogleSignInClicked(
                                    context = context,
                                    credentialManager = credentialManager,
                                    onAuthSuccess = {
                                        isSigningIn = false
                                        vm.showToast(if (isEn) "Google account connected & data synced!" else "ورود گوگل انجام شد و داده‌ها همگام‌سازی شدند!")
                                    },
                                    onAuthError = { msg ->
                                        isSigningIn = false
                                        authError = msg
                                    },
                                    scope = scope,
                                    onAuthCancelled = { isSigningIn = false }
                                )
                            }
                        )
                    }
                    if (!authError.isNullOrBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(authError!!, color = Color(0xFFFF8A80), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        // 2. Hero Avatar Catalog (93 Heroes across 3 Genres)
        item {
            Beveled3DCard {
                Text(
                    text = if (isEn) "93 Athletic Hero Avatars" else "کاتالوگ ۹۳ قهرمان ورزشی (انتخاب آواتار)",
                    color = GoldAccent,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("اکشن / Action", "استراتژیک / Strategy", "ماجراجویی / Adventure").forEach { g ->
                        FilterChip(
                            selected = avatarGenreFilter == g,
                            onClick = { avatarGenreFilter = g; vm.playTap() },
                            label = { Text(g.substringBefore(" /"), fontSize = 11.sp) }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filteredAvatars, key = { it.id }) { hero ->
                        val isSelected = hero.id == selectedAvatarId
                        Column(
                            modifier = Modifier
                                .width(84.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (isSelected) Color(hero.colorHex).copy(alpha = 0.85f)
                                    else Color.White.copy(alpha = 0.08f)
                                )
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) GoldAccent else Color.White.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable {
                                    selectedAvatarId = hero.id
                                    customPhotoUri = null
                                    vm.playTap()
                                }
                                .padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(hero.colorHex)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Shield, contentDescription = hero.nameFa, tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (isEn) hero.nameEn else hero.nameFa,
                                color = Color.White,
                                fontSize = 10.sp,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // 3. Athlete Info, Jalali Birthdate & Body Metrics Editor
        item {
            Beveled3DCard {
                Text(
                    text = if (isEn) "Athlete Metrics & Jalali Birthdate" else "مشخصات ورزشکار، تاریخ تولد شمسی و هدف",
                    color = GoldAccent,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    label = { Text(if (isEn) "Nickname" else "نام یا لقب ورزشکار", color = Color.White.copy(alpha = 0.8f)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = GoldAccent,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.3f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))

                Text(if (isEn) "Gender" else "جنسیت", color = Color.White, style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AthleteGender.entries.forEach { g ->
                        FilterChip(
                            selected = selectedGender == g,
                            onClick = { selectedGender = g; vm.playTap() },
                            label = { Text(if (isEn) g.labelEn else g.labelFa, fontSize = 11.sp) }
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))
                Text(
                    text = if (isEn) {
                        "Jalali Birthdate: $birthYear/$birthMonth/$birthDay (Age: $age)"
                    } else {
                        "تاریخ تولد شمسی: ${birthYear.toLocalizedString(settings.language)}/${birthMonth.toLocalizedString(settings.language)}/${birthDay.toLocalizedString(settings.language)} (سن: ${age.toLocalizedString(settings.language)})"
                    },
                    color = GoldAccent,
                    style = MaterialTheme.typography.labelLarge
                )
                Slider(
                    value = birthYear.toFloat(),
                    onValueChange = { birthYear = it.roundToInt() },
                    valueRange = 1345f..1396f,
                    colors = SliderDefaults.colors(thumbColor = GoldAccent, activeTrackColor = GoldAccent)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text(if (isEn) "Month: $birthMonth" else "ماه: ${birthMonth.toLocalizedString(settings.language)}", color = Color.White, fontSize = 11.sp)
                        Slider(
                            value = birthMonth.toFloat(),
                            onValueChange = { birthMonth = it.roundToInt().coerceIn(1, 12) },
                            valueRange = 1f..12f,
                            colors = SliderDefaults.colors(thumbColor = EmeraldSuccess, activeTrackColor = EmeraldSuccess)
                        )
                    }
                    Column(Modifier.weight(1f)) {
                        Text(if (isEn) "Day: $birthDay" else "روز: ${birthDay.toLocalizedString(settings.language)}", color = Color.White, fontSize = 11.sp)
                        Slider(
                            value = birthDay.toFloat(),
                            onValueChange = { birthDay = it.roundToInt().coerceIn(1, 30) },
                            valueRange = 1f..30f,
                            colors = SliderDefaults.colors(thumbColor = EmeraldSuccess, activeTrackColor = EmeraldSuccess)
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text(if (isEn) "Height: ${heightCm}cm" else "قد: ${heightCm.toLocalizedString(settings.language)} سانت", color = Color.White, fontSize = 12.sp)
                        Slider(
                            value = heightCm.toFloat(),
                            onValueChange = { heightCm = it.roundToInt() },
                            valueRange = 140f..215f,
                            colors = SliderDefaults.colors(thumbColor = GoldAccent, activeTrackColor = GoldAccent)
                        )
                    }
                    Column(Modifier.weight(1f)) {
                        Text(if (isEn) "Weight: ${weightKg.roundToInt()}kg" else "وزن: ${weightKg.roundToInt().toLocalizedString(settings.language)} کیلو", color = Color.White, fontSize = 12.sp)
                        Slider(
                            value = weightKg,
                            onValueChange = { weightKg = it },
                            valueRange = 40f..160f,
                            colors = SliderDefaults.colors(thumbColor = GoldAccent, activeTrackColor = GoldAccent)
                        )
                    }
                }

                Text(if (isEn) "Fitness Goal" else "هدف ورزشی", color = Color.White, style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(FitnessGoal.entries) { fg ->
                        FilterChip(
                            selected = goal == fg,
                            onClick = { goal = fg; vm.playTap() },
                            label = { Text(if (isEn) fg.labelEn else fg.labelFa, fontSize = 11.sp) }
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (isEn) {
                        "Recommended Daily Calorie Target (TDEE): $recommendedTdee kcal"
                    } else {
                        "کالری پیشنهادی روزانه بر اساس سن، قد و هدف: ${recommendedTdee.toLocalizedString(settings.language)} کیلوکالری"
                    },
                    color = EmeraldSuccess,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                Beveled3DButton(
                    text = if (isEn) "Save & Sync Profile" else "ذخیره و همگام‌سازی پروفایل",
                    icon = Icons.Default.Save,
                    containerColor = EmeraldSuccess,
                    lipColor = Color(0xFF007A3D),
                    contentColor = Color(0xFF032312),
                    testTag = "save_profile_button",
                    onClick = {
                        vm.updateProfile(
                            displayName = nameInput.ifBlank { "ورزشکار قهرمان" },
                            avatarId = selectedAvatarId,
                            gender = selectedGender,
                            birthYear = birthYear,
                            birthMonth = birthMonth,
                            birthDay = birthDay,
                            heightCm = heightCm,
                            weightKg = weightKg,
                            goal = goal,
                            calorieGoal = recommendedTdee,
                            photoUri = customPhotoUri
                        )
                    }
                )
            }
        }

        // 4. Analytics & AI Coach Performance Analysis
        item {
            Beveled3DCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Analytics, contentDescription = null, tint = GoldAccent)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isEn) "Athletic Analytics & AI Coach" else "آمار عملکرد و مربی تحلیلگر هوش مصنوعی",
                        color = GoldAccent,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        if (isEn) "Workouts: $completedWorkouts/${workouts.size}" else "تمرین تکمیل‌شده: $completedWorkouts از ${workouts.size}",
                        color = Color.White,
                        fontSize = 12.sp
                    )
                    Text(
                        if (isEn) "Meals: ${meals.size}" else "وعده‌ها: ${meals.size}",
                        color = Color.White,
                        fontSize = 12.sp
                    )
                    Text(
                        if (isEn) "Gym Days: ${attendance.size}" else "حضور باشگاه: ${attendance.size} روز",
                        color = EmeraldSuccess,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(8.dp))
                Beveled3DButton(
                    text = if (isEn) "Analyze My Progress with AI" else "تحلیل پیشرفت من با هوش مصنوعی",
                    icon = Icons.Default.AutoAwesome,
                    containerColor = QuizBluePrimary,
                    lipColor = QuizBlueLip,
                    testTag = "ai_analyze_progress_button",
                    onClick = {
                        vm.askAi(
                            "وضعیت ورزشکار ${nameInput} (سن $age، قد $heightCm، وزن ${weightKg.roundToInt()} کیلوگرم، هدف ${goal.labelFa}، $completedWorkouts تمرین تکمیل‌شده، ${attendance.size} روز حضور) را تحلیل کن و ۳ پیشنهاد کلیدی برای رشد عضله و ریکاوری بده.",
                            speakResult = true
                        )
                    }
                )
                if (aiState is AiResponseState.Loading) {
                    Spacer(Modifier.height(8.dp))
                    CircularProgressIndicator(color = GoldAccent, modifier = Modifier.size(26.dp))
                } else if (aiState is AiResponseState.Success) {
                    Spacer(Modifier.height(8.dp))
                    Text(aiState.text, color = Color.White.copy(alpha = 0.92f), style = MaterialTheme.typography.bodySmall)
                } else if (aiState is AiResponseState.Error) {
                    Spacer(Modifier.height(8.dp))
                    Text(aiState.message, color = Color(0xFFFF8A80), style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        // 5. 8 Honor Badges
        item {
            Beveled3DCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.MilitaryTech, contentDescription = null, tint = GoldAccent)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isEn) "8 Honor Badges" else "۸ نشان افتخار باشگاه چی",
                        color = GoldAccent,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(8.dp))
                ExerciseCatalog.badges.chunked(2).forEachIndexed { rowIdx, pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pair.forEachIndexed { colIdx, (fa, en) ->
                            val idx = rowIdx * 2 + colIdx
                            val unlocked = settings.level >= idx + 1 || completedWorkouts >= idx
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (unlocked) EmeraldSuccess.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.06f))
                                    .border(1.dp, if (unlocked) EmeraldSuccess else Color.White.copy(alpha = 0.15f), RoundedCornerShape(10.dp))
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.MilitaryTech,
                                    contentDescription = null,
                                    tint = if (unlocked) GoldAccent else Color.White.copy(alpha = 0.35f),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (isEn) en else fa,
                                    color = if (unlocked) Color.White else Color.White.copy(alpha = 0.55f),
                                    fontSize = 11.sp,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }
            }
        }

        // 6. Hall of 100 Achievements
        item {
            Beveled3DCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = GoldAccent)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isEn) "100 Achievements Hall" else "تالار ۱۰۰ دستاورد ورزشکار",
                            color = GoldAccent,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    FilterChip(
                        selected = showAllAchievements,
                        onClick = { showAllAchievements = !showAllAchievements },
                        label = { Text(if (showAllAchievements) (if (isEn) "Compact" else "خلاصه") else (if (isEn) "Show All 100" else "نمایش همه ۱۰۰"), fontSize = 11.sp) }
                    )
                }
                Spacer(Modifier.height(6.dp))
                val visibleItems = if (showAllAchievements) ExerciseCatalog.achievements else ExerciseCatalog.achievements.take(8)
                visibleItems.forEach { item ->
                    val progress = ((completedWorkouts + attendance.size + settings.level).toFloat() / item.targetCount).coerceIn(0f, 1f)
                    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(if (isEn) item.titleEn else item.titleFa, color = Color.White, fontSize = 12.sp)
                            Text("${(progress * 100).roundToInt()}%", color = GoldAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        LinearProgressIndicator(
                            progress = { progress },
                            color = if (progress >= 1f) EmeraldSuccess else GoldAccent,
                            trackColor = Color.White.copy(alpha = 0.14f),
                            modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(4.dp))
                        )
                    }
                }
            }
        }

        // 7. Bottom Account Quick Action
        if (vm.isSignedIn) {
            item {
                Beveled3DButton(
                    text = if (isEn) "Sign Out (Google Account)" else "خروج از حساب کاربری گوگل",
                    icon = Icons.AutoMirrored.Filled.Logout,
                    containerColor = HeartCrimson,
                    lipColor = Color(0xFF8C0022),
                    testTag = "sign_out_button",
                    onClick = {
                        signOutUser(credentialManager, scope)
                    }
                )
            }
        }
    }

    if (showProfileSettings) {
        AlertDialog(
            onDismissRequest = { showProfileSettings = false },
            containerColor = Color(0xFF0B2545),
            title = { Text(if (isEn) "Profile & Language Settings" else "تنظیمات پروفایل و زبان", color = GoldAccent, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(if (isEn) "App Language (Instant Switch)" else "زبان و لحن برنامه (تغییر آنی)", color = GoldAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(AppLanguage.entries) { lang ->
                            FilterChip(
                                selected = settings.language == lang,
                                onClick = { vm.setLanguage(lang); vm.playTap() },
                                label = { Text(if (isEn) lang.labelEn else lang.labelFa, fontSize = 11.sp) }
                            )
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(if (isEn) "Immediate delta updates" else "آپدیت فوری (به جای پس‌زمینه)", color = Color.White, fontSize = 12.sp)
                        Switch(checked = settings.preferImmediateUpdate, onCheckedChange = { vm.setPreferImmediateUpdate(it) })
                    }
                    Beveled3DButton(
                        text = if (isEn) "Export & Share Backup" else "خروجی پشتیبان اطلاعات",
                        containerColor = EmeraldSuccess,
                        contentColor = Color(0xFF042212),
                        onClick = { vm.exportBackupAndShare() }
                    )
                    Beveled3DButton(
                        text = if (isEn) "All Language & Alert Settings" else "تنظیمات کامل زبان و یادآورها",
                        containerColor = QuizBluePrimary,
                        onClick = {
                            showProfileSettings = false
                            vm.openSettingsCategory(SettingsCategory.LANGUAGE_ALERTS)
                        }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showProfileSettings = false }) { Text(if (isEn) "Done" else "بستن", color = GoldAccent, fontWeight = FontWeight.Bold) }
            }
        )
    }
}
