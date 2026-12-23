package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.ImageSearch
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.catalog.ExerciseCatalog
import com.example.data.catalog.ProgramCatalogMatcher
import com.example.data.model.AppDestination
import com.example.data.model.AppLanguage
import com.example.data.model.AttendanceLogDoc
import com.example.data.model.ExerciseItem
import com.example.data.model.FitnessGoal
import com.example.data.model.MealLogDoc
import com.example.data.model.SettingsCategory
import com.example.data.model.SupplementLogDoc
import com.example.data.model.UiState
import com.example.data.model.WorkoutPlanDoc
import com.example.data.preferences.AppSettingsState
import com.example.system.GymNotificationHelper
import com.example.system.HealthAppTarget
import com.example.ui.components.Beveled3DButton
import com.example.ui.components.Beveled3DCard
import com.example.ui.components.DietGuidelinesCard
import com.example.ui.components.ExerciseMediaDialog
import com.example.ui.components.InteractiveMealCard
import com.example.ui.components.InteractiveSupplementCard
import com.example.ui.components.InteractiveWorkoutDayCard
import com.example.ui.components.ManualWorkoutBuilderDialog
import com.example.ui.components.ProgramMetadataBannerCard
import com.example.ui.components.SectionTopHeader
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.EnergyOrange
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.HeartCrimson
import com.example.ui.theme.QuizBlueLip
import com.example.ui.theme.QuizBluePrimary
import com.example.ui.theme.SkyBluePrimary
import com.example.util.JalaliCalendar
import com.example.util.toLocalizedString
import com.example.viewmodel.AiResponseState
import com.example.viewmodel.GymViewModel

@Composable
fun HomeGymScreen(
    vm: GymViewModel,
    focusedSection: AppDestination,
    settings: AppSettingsState,
    workoutsState: UiState<List<WorkoutPlanDoc>>,
    mealsState: UiState<List<MealLogDoc>>,
    attendanceState: UiState<List<AttendanceLogDoc>>,
    supplements: List<SupplementLogDoc>,
    liveSteps: Int,
    healthApps: List<HealthAppTarget>,
    aiState: AiResponseState,
    restSeconds: Int,
    restRunning: Boolean,
    contentPaddingBottom: PaddingValues = PaddingValues(0.dp)
) {
    val context = LocalContext.current
    val isEn = settings.language == AppLanguage.EN
    var showAddWorkout by remember { mutableStateOf(false) }
    var showAddMeal by remember { mutableStateOf(false) }
    var showAddSupplement by remember { mutableStateOf(false) }
    var showSectionSettings by remember { mutableStateOf(false) }
    var selectedExerciseForMedia by remember { mutableStateOf<ExerciseItem?>(null) }
    val scannedPages by vm.pdfPages.collectAsStateWithLifecycle()
    val scannedSourceName by vm.pdfFileName.collectAsStateWithLifecycle()
    val programMeta by vm.programMetaState.collectAsStateWithLifecycle()
    val workoutExercisesMap by vm.workoutExercisesMapState.collectAsStateWithLifecycle()
    val checkedExerciseIds by vm.checkedExerciseIdsState.collectAsStateWithLifecycle()
    val checkedMealIds by vm.checkedMealIdsState.collectAsStateWithLifecycle()

    val pdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let { vm.importPdfFromUri(it) }
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 6)
    ) { uris ->
        if (uris.isNotEmpty()) vm.importWorkoutImagesFromUris(uris)
    }

    val notifPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            GymNotificationHelper.showNow(context, "ناتیفیکشن باشگاه چی فعال شد!", "یادآورهای تمرین، تغذیه و مکمل به موقع ارسال می‌شوند.")
        } else {
            vm.showToast("دسترسی ناتیفیکشن داده نشد.")
        }
    }

    val activityPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) vm.showToast("گام‌شمار سخت‌افزاری فعال شد!")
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
        // Focused Section Header with Back and Dedicated Per-Section Settings Button
        item {
            val sectionTitle = when (settings.language) {
                AppLanguage.EN -> focusedSection.titleEn
                AppLanguage.FA_CASUAL -> focusedSection.titleCasual
                AppLanguage.FA_FORMAL -> focusedSection.titleFa
            }
            val sectionSub = when (focusedSection) {
                AppDestination.WORKOUT -> if (isEn) "PDF/Photo scan, sets checklist & rest timer" else "اسکن PDF و عکس، چک‌لیست ست‌ها و تایمر استراحت"
                AppDestination.NUTRITION -> if (isEn) "Meals checklist, USDA calories & macros" else "وعده‌ها، کالری‌شمار USDA و ماکروها"
                AppDestination.SUPPLEMENTS -> if (isEn) "Supplements, vitamins & daily timing" else "مکمل ورزشی، دارو/ویتامین و زمان مصرف"
                else -> if (isEn) "Gym attendance calendar & live steps" else "تقویم شمسی حضور، گام‌شمار و ساعت هوشمند"
            }
            SectionTopHeader(
                title = sectionTitle,
                subtitle = sectionSub,
                onBack = { vm.navigateBack() },
                onOpenSettings = { vm.playTap(); showSectionSettings = true },
                settingsContentDesc = "تنظیمات اختصاصی $sectionTitle",
                settingsTestTag = "home_section_settings_button"
            )
        }

        when (focusedSection) {
            AppDestination.WORKOUT -> {
                // Dedicated Realistic Workout Section Banner Card
                item {
                    SectionHeroPhotoCard(
                        imageRes = R.drawable.img_section_workout,
                        title = if (isEn) "Workout & Gym Training Plan" else "بخش برنامه ورزشی و تمرینات باشگاه",
                        subtitle = if (isEn) "Scan PDF or workout photos, build structured sets manually, and track rest times."
                        else "اسکن PDF یا عکس برنامه مربی، ساخت برنامه دستی با ست و تکرار و تایمر استراحت"
                    )
                }

                // PDF & Photo Scanner Card
                item {
                    Beveled3DCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = GoldAccent)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (isEn) "PDF & Photo Program Scanner (Gemini AI)" else "اسکن هوشمند PDF و عکس برنامه باشگاه",
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            if (isEn) "Pick a PDF or gallery photos; Gemini separates Workouts, Diet, Supplements/Drugs, and extracts Date/Age/Weight/Height."
                            else "فایل PDF یا عکس برنامه مربی را انتخاب کنید؛ هوش مصنوعی به‌صورت خودکار تاریخ، سن، وزن، قد، روزهای تمرینی، وعده‌های غذایی و مکمل/داروها را در بخش‌های جداگانه پر می‌کند.",
                            color = Color.White.copy(alpha = 0.88f),
                            style = MaterialTheme.typography.bodySmall
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Beveled3DButton(
                                text = if (isEn) "Scan PDF" else "اسکن فایل PDF",
                                icon = Icons.Default.PictureAsPdf,
                                modifier = Modifier.weight(1f),
                                testTag = "pick_pdf_button",
                                onClick = {
                                    vm.playTap()
                                    pdfPickerLauncher.launch(arrayOf("application/pdf"))
                                }
                            )
                            Beveled3DButton(
                                text = if (isEn) "Scan Photo" else "اسکن عکس برنامه",
                                icon = Icons.Default.ImageSearch,
                                containerColor = SkyBluePrimary,
                                lipColor = Color(0xFF01477A),
                                modifier = Modifier.weight(1f),
                                testTag = "pick_workout_photo_button",
                                onClick = {
                                    vm.playTap()
                                    imagePickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Beveled3DButton(
                            text = if (isEn) "Test Complete Sample PDF" else "تست PDF کامل نمونه (ورزش + تغذیه + مکمل)",
                            icon = Icons.Default.AutoAwesome,
                            containerColor = Color(0xFF00838F),
                            lipColor = Color(0xFF004D56),
                            testTag = "sample_pdf_button",
                            onClick = { vm.generateAndImportSamplePdf() }
                        )

                        if (scannedPages.isNotEmpty()) {
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = if (isEn) "Scanned preview (${scannedSourceName ?: "File"}):" else "پیش‌نمایش صفحات اسکن‌شده (${scannedSourceName ?: "فایل"}):",
                                color = GoldAccent,
                                style = MaterialTheme.typography.labelSmall
                            )
                            Spacer(Modifier.height(4.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(scannedPages.take(6)) { bmp ->
                                    Image(
                                        bitmap = bmp.asImageBitmap(),
                                        contentDescription = "صفحه اسکن‌شده",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(width = 68.dp, height = 92.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .border(1.dp, GoldAccent.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                                    )
                                }
                            }
                        }

                        when (aiState) {
                            is AiResponseState.Loading -> {
                                Spacer(Modifier.height(10.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = GoldAccent, strokeWidth = 2.dp)
                                    Spacer(Modifier.width(8.dp))
                                    Text("در حال تحلیل برنامه با هوش مصنوعی...", color = GoldAccent, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            is AiResponseState.Success -> {
                                Spacer(Modifier.height(8.dp))
                                Text(aiState.text, color = EmeraldSuccess, style = MaterialTheme.typography.bodySmall)
                            }
                            is AiResponseState.Error -> {
                                Spacer(Modifier.height(8.dp))
                                Text(aiState.message, color = Color(0xFFFF8A80), style = MaterialTheme.typography.bodySmall)
                            }
                            AiResponseState.Idle -> Unit
                        }
                    }
                }

                // Rest Timer Card
                item {
                    Beveled3DCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Timer, contentDescription = null, tint = if (restRunning) EnergyOrange else GoldAccent)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    if (isEn) "Rest Timer: ${restSeconds}s" else "تایمر استراحت بین ست: ${restSeconds.toLocalizedString(settings.language)} ثانیه",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (restRunning) {
                                IconButton(onClick = { vm.stopRestTimer() }) {
                                    Icon(Icons.Default.Stop, contentDescription = "توقف تایمر", tint = HeartCrimson)
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(45, 60, 90, 120).forEach { sec ->
                                Beveled3DButton(
                                    text = "${sec.toLocalizedString(settings.language)}s",
                                    containerColor = SkyBluePrimary,
                                    lipColor = Color(0xFF01477A),
                                    modifier = Modifier.weight(1f),
                                    onClick = { vm.startRestTimer(sec) }
                                )
                            }
                        }
                    }
                }

                // Structured Manual Entry + Starter Plans
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Beveled3DButton(
                            text = if (isEn) "Structured Manual" else "فرم دستی حرکات",
                            icon = Icons.Default.Add,
                            modifier = Modifier.weight(1f),
                            testTag = "add_workout_button",
                            onClick = { showAddWorkout = true }
                        )
                        Beveled3DButton(
                            text = if (isEn) "Starter Plans" else "۳ برنامه آماده باشگاه",
                            icon = Icons.Default.FitnessCenter,
                            containerColor = Color(0xFF2E7D32),
                            lipColor = Color(0xFF1B4D1E),
                            modifier = Modifier.weight(1f),
                            testTag = "seed_workouts_button",
                            onClick = { vm.seedStarterWorkouts() }
                        )
                    }
                }

                if (programMeta != null) {
                    item {
                        ProgramMetadataBannerCard(meta = programMeta, language = settings.language)
                    }
                }

                when (workoutsState) {
                    is UiState.Loading -> item {
                        Box(Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = GoldAccent)
                        }
                    }
                    is UiState.Error -> item {
                        Beveled3DCard { Text(workoutsState.message, color = Color(0xFFFF8A80)) }
                    }
                    is UiState.Success -> {
                        if (workoutsState.data.isEmpty()) {
                            item {
                                Beveled3DCard {
                                    Text(
                                        "هنوز برنامه تمرینی ثبت نشده! با «اسکن PDF/عکس» یا «فرم دستی حرکات» برنامه خود را بسازید.",
                                        color = Color.White
                                    )
                                }
                            }
                        } else {
                            items(workoutsState.data, key = { it.id }) { workout ->
                                val dayExercises = remember(workout.id, workout.exercisesSummary, workoutExercisesMap, settings.weightKg) {
                                    workoutExercisesMap[workout.id]
                                        ?: workoutExercisesMap[workout.title]
                                        ?: ProgramCatalogMatcher.parseExercisesFromSummary(
                                            workoutId = workout.id.ifBlank { workout.title },
                                            summary = workout.exercisesSummary,
                                            weightKg = settings.weightKg
                                        )
                                }
                                InteractiveWorkoutDayCard(
                                    workout = workout,
                                    exercises = dayExercises,
                                    checkedExerciseIds = checkedExerciseIds,
                                    language = settings.language,
                                    onToggleDayDone = { vm.toggleWorkoutDone(workout) },
                                    onDeleteDay = { vm.deleteWorkout(workout.id) },
                                    onToggleExerciseDone = { exId -> vm.toggleExerciseItemDone(workout, exId) },
                                    onOpenExerciseMedia = { exItem ->
                                        vm.playTap()
                                        selectedExerciseForMedia = exItem
                                    }
                                )
                            }
                        }
                    }
                }
            }

            AppDestination.NUTRITION -> {
                val meals = (mealsState as? UiState.Success)?.data.orEmpty()
                val todayKey = JalaliCalendar.today().formatKey()
                val todayMeals = meals.filter { it.dateKey == todayKey || it.dateKey.isBlank() }
                val totalPlannedCals = todayMeals.sumOf { it.calories }
                val consumedMeals = todayMeals.filter { it.consumed || it.id in checkedMealIds }
                val consumedCals = consumedMeals.sumOf { it.calories }
                val totalProtein = todayMeals.sumOf { it.proteinGrams }
                val totalCarbs = todayMeals.sumOf { it.carbsGrams }
                val totalFat = todayMeals.sumOf { it.fatGrams }
                val avgWorkoutBurn = (workoutsState as? UiState.Success)?.data
                    ?.map { it.caloriesBurned }
                    ?.takeIf { it.isNotEmpty() }
                    ?.average()
                    ?.toInt() ?: 0

                // Dedicated Realistic Nutrition Photo Card
                item {
                    SectionHeroPhotoCard(
                        imageRes = R.drawable.img_section_nutrition,
                        title = if (isEn) "Diet & Calorie Tracker (USDA)" else "بخش برنامه غذایی و رژیم ورزشی (کالری‌شمار USDA)",
                        subtitle = if (isEn) "Daily meals separated from scans with check-off tracking, USDA calories & macros."
                        else "وعده‌های استخراج‌شده از برنامه با چک‌لیست مصرف، محاسبه دقیق کالری (USDA) و توازن مصرف"
                    )
                }

                if (programMeta != null) {
                    item {
                        ProgramMetadataBannerCard(meta = programMeta, language = settings.language, compact = true)
                    }
                    if (programMeta?.dietGuidelines?.isNotEmpty() == true) {
                        item {
                            DietGuidelinesCard(guidelines = programMeta?.dietGuidelines.orEmpty(), isEn = isEn)
                        }
                    }
                }

                item {
                    Beveled3DCard {
                        Text(if (isEn) "Today's Calories, Consumed & Macros" else "تراز کالری دریافتی، مصرف‌شده و ماکروها", color = GoldAccent, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            if (isEn) "Consumed: $consumedCals / Planned: $totalPlannedCals / Goal: ${settings.dailyCalorieGoal} kcal"
                            else "میل‌شده: ${consumedCals.toLocalizedString(settings.language)} kcal • کل برنامه: ${totalPlannedCals.toLocalizedString(settings.language)} / هدف ${settings.dailyCalorieGoal.toLocalizedString(settings.language)} kcal",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodySmall
                        )
                        if (avgWorkoutBurn > 0) {
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = if (isEn) "Estimated workout burn: ~$avgWorkoutBurn kcal • Net: ${consumedCals - avgWorkoutBurn} kcal"
                                else "میانگین کالری‌سوزی روز تمرینی: ~$avgWorkoutBurn kcal • خالص امروز: ${(consumedCals - avgWorkoutBurn).toLocalizedString(settings.language)} kcal",
                                color = Color(0xFFFFCC80),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { (consumedCals.toFloat() / totalPlannedCals.coerceAtLeast(settings.dailyCalorieGoal).coerceAtLeast(1)).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                            color = EmeraldSuccess,
                            trackColor = Color.White.copy(alpha = 0.2f)
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "پروتئین کل: ${totalProtein}g | کربوهیدرات کل: ${totalCarbs}g | چربی کل: ${totalFat}g • تیک‌شده: ${consumedMeals.size}/${todayMeals.size}",
                            color = Color(0xFF90CAF9),
                            style = MaterialTheme.typography.labelSmall
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Beveled3DButton(
                                text = if (isEn) "Log Meal" else "ثبت وعده دلخواه",
                                icon = Icons.Default.Add,
                                modifier = Modifier.weight(1f),
                                testTag = "add_meal_button",
                                onClick = { showAddMeal = true }
                            )
                            Beveled3DButton(
                                text = if (isEn) "AI Diet Plan" else "برنامه غذایی AI",
                                icon = Icons.Default.AutoAwesome,
                                containerColor = Color(0xFF00838F),
                                lipColor = Color(0xFF004D56),
                                modifier = Modifier.weight(1f),
                                testTag = "ai_meal_plan_button",
                                onClick = {
                                    vm.askAi(
                                        "یک برنامه غذایی دقیق ۱ روزه با غذاهای ایرانی برای هدف ${settings.goal.labelFa} و کالری هدف ${settings.dailyCalorieGoal} بنویس (صبحانه، ناهار، شام، میان‌وعده همراه با گرم پروتئین و کالری بر اساس جدول USDA)."
                                    )
                                }
                            )
                        }
                        if (aiState is AiResponseState.Loading) {
                            Spacer(Modifier.height(8.dp))
                            CircularProgressIndicator(color = GoldAccent, modifier = Modifier.size(22.dp))
                        } else if (aiState is AiResponseState.Success) {
                            Spacer(Modifier.height(8.dp))
                            Text(aiState.text, color = Color.White, style = MaterialTheme.typography.bodySmall)
                        } else if (aiState is AiResponseState.Error) {
                            Spacer(Modifier.height(8.dp))
                            Text(aiState.message, color = Color(0xFFFF8A80), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                item {
                    Text(if (isEn) "Quick Add Healthy Foods:" else "افزودن سریع غذاهای ورزشی و ایرانی:", color = GoldAccent, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(ExerciseCatalog.foodPresets, key = { it.id }) { food ->
                            Beveled3DCard(
                                modifier = Modifier.width(190.dp),
                                onClick = {
                                    vm.addMeal(food.nameFa, food.mealType, food.calories, food.protein, food.carbs, food.fat)
                                }
                            ) {
                                Text(food.nameFa, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 2)
                                Spacer(Modifier.height(4.dp))
                                Text("${food.calories} kcal • ${food.protein}g P", color = GoldAccent, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }

                if (todayMeals.isEmpty()) {
                    item {
                        Beveled3DCard {
                            Text(
                                "هنوز وعده‌ای ثبت نشده؛ فایل PDF یا عکس برنامه مربی را اسکن کنید یا از دکمه‌های بالا غذا اضافه نمایید.",
                                color = Color.White
                            )
                        }
                    }
                } else {
                    items(todayMeals, key = { it.id }) { meal ->
                        val isConsumed = meal.consumed || (meal.id in checkedMealIds)
                        InteractiveMealCard(
                            meal = meal,
                            consumed = isConsumed,
                            language = settings.language,
                            onToggleConsumed = { vm.toggleMealConsumed(meal.id) },
                            onDelete = { vm.deleteMeal(meal.id) }
                        )
                    }
                }
            }

            AppDestination.SUPPLEMENTS -> {
                val todayKey = JalaliCalendar.today().formatKey()
                val takenCount = supplements.count { it.takenDateKey == todayKey }

                // Dedicated Realistic Supplements Photo Card
                item {
                    SectionHeroPhotoCard(
                        imageRes = R.drawable.img_section_supplements,
                        title = if (isEn) "Supplements Schedule & Stack" else "بخش تخصصی برنامه مکمل ورزشی",
                        subtitle = if (isEn) "Organize whey, creatine, vitamins & pre-workout timing with daily tracking."
                        else "مدیریت زمان مصرف، دوز و چک‌لیست روزانه وی پروتئین، کراتین، امگا ۳ و پمپ"
                    )
                }

                item {
                    Beveled3DCard {
                        Text(
                            text = if (isEn) "Today's Supplement Progress: $takenCount / ${supplements.size}"
                            else "وضعیت مصرف مکمل امروز: ${takenCount.toLocalizedString(settings.language)} از ${supplements.size.toLocalizedString(settings.language)}",
                            color = GoldAccent,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Beveled3DButton(
                                text = if (isEn) "Add Supplement" else "افزودن مکمل",
                                icon = Icons.Default.Add,
                                modifier = Modifier.weight(1f),
                                testTag = "add_supplement_button",
                                onClick = { showAddSupplement = true }
                            )
                            Beveled3DButton(
                                text = if (isEn) "Starter Stack" else "پکیج مکمل پایه",
                                icon = Icons.Default.Medication,
                                containerColor = Color(0xFF2E7D32),
                                lipColor = Color(0xFF1B4D1E),
                                modifier = Modifier.weight(1f),
                                testTag = "seed_supplements_button",
                                onClick = { vm.seedStarterSupplements() }
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Beveled3DButton(
                            text = if (isEn) "AI Supplement Stack Advice" else "پیشنهاد هوشمند برنامه مکمل با AI",
                            icon = Icons.Default.AutoAwesome,
                            containerColor = Color(0xFF00838F),
                            lipColor = Color(0xFF004D56),
                            testTag = "ai_supplement_plan_button",
                            onClick = {
                                vm.askAi(
                                    "برای ورزشکار با وزن ${settings.weightKg.toInt()} کیلوگرم و هدف ${settings.goal.labelFa} یک برنامه مکمل اصولی شامل دوز و زمان مصرف دقیق (قبل تمرین، بعد تمرین، همراه غذا، قبل خواب) پیشنهاد بده."
                                )
                            }
                        )
                        if (aiState is AiResponseState.Loading) {
                            Spacer(Modifier.height(8.dp))
                            CircularProgressIndicator(color = GoldAccent, modifier = Modifier.size(22.dp))
                        } else if (aiState is AiResponseState.Success) {
                            Spacer(Modifier.height(8.dp))
                            Text(aiState.text, color = Color.White, style = MaterialTheme.typography.bodySmall)
                        } else if (aiState is AiResponseState.Error) {
                            Spacer(Modifier.height(8.dp))
                            Text(aiState.message, color = Color(0xFFFF8A80), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                item {
                    Text(if (isEn) "Quick Add Standard Supplements:" else "افزودن سریع مکمل‌های استاندارد:", color = GoldAccent, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(ExerciseCatalog.supplementPresets, key = { it.id }) { preset ->
                            Beveled3DCard(
                                modifier = Modifier.width(210.dp),
                                onClick = {
                                    vm.addSupplement(preset.nameFa, preset.dosage, preset.timingFa, preset.timingEn, preset.benefitFa)
                                }
                            ) {
                                Text(preset.nameFa, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
                                Spacer(Modifier.height(4.dp))
                                Text("${preset.dosage} • ${preset.timingFa}", color = GoldAccent, style = MaterialTheme.typography.labelSmall)
                                Spacer(Modifier.height(2.dp))
                                Text(preset.benefitFa, color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp, maxLines = 2)
                            }
                        }
                    }
                }

                if (supplements.isEmpty()) {
                    item {
                        Beveled3DCard {
                            Text(
                                "هنوز مکمل یا دارویی در برنامه شما ثبت نشده! با اسکن PDF برنامه مربی یا زدن دکمه‌های بالا، مکمل‌ها و ویتامین‌ها خودکار اینجا اضافه می‌شوند.",
                                color = Color.White
                            )
                        }
                    }
                } else {
                    items(supplements, key = { it.id }) { sup ->
                        val takenToday = sup.takenDateKey == todayKey
                        InteractiveSupplementCard(
                            sup = sup,
                            takenToday = takenToday,
                            isEn = isEn,
                            onToggleTaken = { vm.toggleSupplementTaken(sup.id) },
                            onDelete = { vm.deleteSupplement(sup.id) }
                        )
                    }
                }
            }

            else -> {
                val attendance = (attendanceState as? UiState.Success)?.data.orEmpty()
                val checkedDates = attendance.map { it.dateKey }.toSet()
                val today = JalaliCalendar.today()
                val daysCount = JalaliCalendar.daysInMonth(today.year, today.month)

                item {
                    Beveled3DCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = GoldAccent)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "تقویم حضور در باشگاه (${today.monthName(isEn)} ${today.year.toLocalizedString(settings.language)})",
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        val rows = (1..daysCount).chunked(7)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            rows.forEach { week ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    week.forEach { dayNum ->
                                        val key = "${today.year}-${today.month.toString().padStart(2, '0')}-${dayNum.toString().padStart(2, '0')}"
                                        val attended = key in checkedDates
                                        val isToday = dayNum == today.day
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(36.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(
                                                    when {
                                                        attended -> EmeraldSuccess.copy(alpha = 0.85f)
                                                        isToday -> GoldAccent.copy(alpha = 0.35f)
                                                        else -> Color.White.copy(alpha = 0.10f)
                                                    }
                                                )
                                                .border(
                                                    width = if (isToday) 1.5.dp else 0.dp,
                                                    color = if (isToday) GoldAccent else Color.Transparent,
                                                    shape = RoundedCornerShape(8.dp)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = dayNum.toLocalizedString(settings.language),
                                                color = if (attended) Color(0xFF042614) else Color.White,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp
                                            )
                                        }
                                    }
                                    repeat(7 - week.size) {
                                        Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Beveled3DButton(
                            text = "ثبت حضور امروز در باشگاه (+۲۰ سکه و +۱۰۰ XP)",
                            icon = Icons.Default.CheckCircle,
                            containerColor = Color(0xFF2E7D32),
                            lipColor = Color(0xFF1B4D1E),
                            testTag = "log_attendance_today_button",
                            onClick = { vm.logTodayGymAttendance(60, 420, "MANUAL") }
                        )
                    }
                }

                item {
                    Beveled3DCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Watch, contentDescription = null, tint = GoldAccent)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "همگام‌سازی گوگل فیت و ساعت هوشمند",
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        val estCalories = (liveSteps * 0.045f).toInt()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.DirectionsWalk, contentDescription = null, tint = EmeraldSuccess)
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    "گام‌های زنده سنسور: ${liveSteps.toLocalizedString(settings.language)} (~$estCalories kcal)",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
                                ContextCompat.checkSelfPermission(context, Manifest.permission.ACTIVITY_RECOGNITION) != PackageManager.PERMISSION_GRANTED
                            ) {
                                TextButton(onClick = { activityPermLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION) }) {
                                    Text("فعال‌سازی سنسور", color = GoldAccent)
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        healthApps.forEach { appTarget ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.White.copy(alpha = 0.08f))
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(appTarget.labelFa, color = Color.White, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        if (appTarget.isInstalled) "نصب‌شده روی دستگاه ✓" else "آماده اتصال و همگام‌سازی",
                                        color = if (appTarget.isInstalled) EmeraldSuccess else Color.White.copy(alpha = 0.65f),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                                TextButton(onClick = {
                                    val launched = vm.healthPdfManager.launchHealthAppOrSettings(appTarget.packageName)
                                    if (!launched) vm.showToast("${appTarget.labelFa} روی این دستگاه نصب نیست؛ می‌توانید خروجی سلامت را با آن همگام کنید.")
                                }) {
                                    Text(if (appTarget.isInstalled) "باز کردن" else "وضعیت", color = GoldAccent)
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Beveled3DButton(
                            text = "ثبت گام‌ها و اشتراک‌گذاری گزارش سلامت",
                            icon = Icons.Default.Share,
                            onClick = {
                                vm.logTodayGymAttendance(45, estCalories.coerceAtLeast(150), "SENSOR")
                                vm.exportBackupAndShare()
                            }
                        )
                    }
                }
            }
        }
    }

    if (showAddWorkout) {
        ManualWorkoutBuilderDialog(
            isEn = isEn,
            onConfirm = { title, day, ex, sets, mins, cals ->
                vm.addCustomWorkout(title, day, ex, sets, mins, cals)
                showAddWorkout = false
            },
            onDismiss = { showAddWorkout = false }
        )
    }

    if (showAddMeal) {
        AddMealDialog(
            onConfirm = { title, type, cals, p, c, f ->
                vm.addMeal(title, type, cals, p, c, f)
                showAddMeal = false
            },
            onDismiss = { showAddMeal = false }
        )
    }

    if (showAddSupplement) {
        AddSupplementDialog(
            isEn = isEn,
            onConfirm = { name, dosage, timingFa, notes, category, calories ->
                vm.addSupplement(name, dosage, timingFa, timingFa, notes, category, calories)
                showAddSupplement = false
            },
            onDismiss = { showAddSupplement = false }
        )
    }

    selectedExerciseForMedia?.let { exItem ->
        ExerciseMediaDialog(
            exercise = exItem,
            isEn = isEn,
            onSpeakTip = {
                val tip = if (isEn) "${exItem.nameEn}. ${exItem.formTipEn}" else "${exItem.nameFa}. ${exItem.formTipFa}"
                vm.soundEngine.speak(tip, settings.ttsAccent, settings.ttsFemaleVoice, settings.ttsSpeed, settings.ttsPauseBetweenLines)
            },
            onDismiss = { selectedExerciseForMedia = null }
        )
    }

    if (showSectionSettings) {
        SectionSettingsDialog(
            section = focusedSection,
            settings = settings,
            isEn = isEn,
            onToggleNotifications = { enabled ->
                vm.setNotificationSchedule(enabled, settings.workoutReminderHour, settings.workoutReminderMinute, settings.mealReminderEnabled)
            },
            onToggleMealReminder = { enabled ->
                vm.setNotificationSchedule(settings.notificationsEnabled, settings.workoutReminderHour, settings.workoutReminderMinute, enabled)
            },
            onChangeReminderHour = { hour ->
                vm.setNotificationSchedule(settings.notificationsEnabled, hour, settings.workoutReminderMinute, settings.mealReminderEnabled)
            },
            onToggleTts = { enabled -> vm.setTtsConfig(enabled = enabled) },
            onUpdateCalorieAndGoal = { newGoal, newCalories ->
                vm.updateProfile(
                    displayName = settings.displayName,
                    avatarId = settings.avatarId,
                    gender = settings.gender,
                    birthYear = settings.birthYear,
                    birthMonth = settings.birthMonth,
                    birthDay = settings.birthDay,
                    heightCm = settings.heightCm,
                    weightKg = settings.weightKg,
                    goal = newGoal,
                    calorieGoal = newCalories,
                    photoUri = settings.customPhotoUri
                )
            },
            onRequestActivitySensor = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    activityPermLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
                }
            },
            onTestNotification = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !GymNotificationHelper.hasNotificationPermission(context)) {
                    notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    GymNotificationHelper.showNow(context, "یادآور باشگاه چی", "تنظیمات یادآور این بخش با موفقیت تست شد!")
                }
            },
            onExportBackup = { vm.exportBackupAndShare() },
            onOpenFullSettingsCategory = { cat ->
                showSectionSettings = false
                vm.openSettingsCategory(cat)
            },
            onDismiss = { showSectionSettings = false }
        )
    }
}

@Composable
private fun SectionSettingsDialog(
    section: AppDestination,
    settings: AppSettingsState,
    isEn: Boolean,
    onToggleNotifications: (Boolean) -> Unit,
    onToggleMealReminder: (Boolean) -> Unit,
    onChangeReminderHour: (Int) -> Unit,
    onToggleTts: (Boolean) -> Unit,
    onUpdateCalorieAndGoal: (FitnessGoal, Int) -> Unit,
    onRequestActivitySensor: () -> Unit,
    onTestNotification: () -> Unit,
    onExportBackup: () -> Unit,
    onOpenFullSettingsCategory: (SettingsCategory) -> Unit,
    onDismiss: () -> Unit
) {
    var localGoal by remember(settings.goal) { mutableStateOf(settings.goal) }
    var localCalories by remember(settings.dailyCalorieGoal) { mutableStateOf(settings.dailyCalorieGoal.toFloat()) }

    val dialogTitle = when (section) {
        AppDestination.WORKOUT -> if (isEn) "Workout Settings" else "تنظیمات اختصاصی برنامه ورزشی"
        AppDestination.NUTRITION -> if (isEn) "Nutrition & Calorie Settings" else "تنظیمات اختصاصی برنامه غذایی"
        AppDestination.SUPPLEMENTS -> if (isEn) "Supplements Reminder Settings" else "تنظیمات اختصاصی مکمل و دارو"
        else -> if (isEn) "Calendar & Sensor Settings" else "تنظیمات تقویم و ساعت هوشمند"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF0B2545),
        title = { Text(dialogTitle, color = GoldAccent, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                when (section) {
                    AppDestination.WORKOUT -> {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(if (isEn) "Daily workout reminder" else "یادآور روزانه تمرین", color = Color.White, fontSize = 13.sp)
                            Switch(checked = settings.notificationsEnabled, onCheckedChange = onToggleNotifications)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(if (isEn) "Voice coach tips (TTS)" else "خواندن صوتی نکات حرکت", color = Color.White, fontSize = 13.sp)
                            Switch(checked = settings.ttsEnabled, onCheckedChange = onToggleTts)
                        }
                        Text(
                            if (isEn) "Reminder hour: ${settings.workoutReminderHour}:30" else "ساعت یادآور: ${settings.workoutReminderHour.toLocalizedString(settings.language)}:۳۰",
                            color = GoldAccent,
                            fontSize = 12.sp
                        )
                        Slider(
                            value = settings.workoutReminderHour.toFloat(),
                            onValueChange = { onChangeReminderHour(it.toInt()) },
                            valueRange = 6f..22f,
                            colors = SliderDefaults.colors(thumbColor = GoldAccent, activeTrackColor = GoldAccent)
                        )
                        Beveled3DButton(
                            text = if (isEn) "AI & Scanner Settings" else "تنظیمات کامل هوش مصنوعی و اسکنر",
                            icon = Icons.Default.AutoAwesome,
                            containerColor = QuizBluePrimary,
                            onClick = { onOpenFullSettingsCategory(SettingsCategory.AI_TTS) }
                        )
                    }
                    AppDestination.NUTRITION -> {
                        Text(if (isEn) "Fitness Goal" else "هدف بدنی و تغذیه", color = GoldAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(FitnessGoal.entries) { g ->
                                FilterChip(
                                    selected = localGoal == g,
                                    onClick = { localGoal = g },
                                    label = { Text(if (isEn) g.labelEn else g.labelFa, fontSize = 11.sp) }
                                )
                            }
                        }
                        Text(
                            if (isEn) "Daily Calorie Goal: ${localCalories.toInt()} kcal" else "هدف کالری روزانه: ${localCalories.toInt().toLocalizedString(settings.language)} kcal",
                            color = GoldAccent,
                            fontSize = 12.sp
                        )
                        Slider(
                            value = localCalories,
                            onValueChange = { localCalories = it },
                            valueRange = 1200f..4500f,
                            colors = SliderDefaults.colors(thumbColor = EmeraldSuccess, activeTrackColor = EmeraldSuccess)
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(if (isEn) "Meal & water reminders" else "یادآور وعده و نوشیدن آب", color = Color.White, fontSize = 13.sp)
                            Switch(checked = settings.mealReminderEnabled, onCheckedChange = onToggleMealReminder)
                        }
                        Beveled3DButton(
                            text = if (isEn) "Save Calorie Goal" else "ذخیره هدف کالری",
                            containerColor = EmeraldSuccess,
                            contentColor = Color(0xFF042212),
                            onClick = {
                                onUpdateCalorieAndGoal(localGoal, localCalories.toInt())
                                onDismiss()
                            }
                        )
                    }
                    AppDestination.SUPPLEMENTS -> {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(if (isEn) "Supplement alerts" else "یادآور مصرف مکمل و دارو", color = Color.White, fontSize = 13.sp)
                            Switch(checked = settings.mealReminderEnabled, onCheckedChange = onToggleMealReminder)
                        }
                        Text(
                            if (isEn) "Alert hour: ${settings.workoutReminderHour}:30" else "ساعت ارسال یادآور: ${settings.workoutReminderHour.toLocalizedString(settings.language)}:۳۰",
                            color = GoldAccent,
                            fontSize = 12.sp
                        )
                        Slider(
                            value = settings.workoutReminderHour.toFloat(),
                            onValueChange = { onChangeReminderHour(it.toInt()) },
                            valueRange = 6f..22f,
                            colors = SliderDefaults.colors(thumbColor = EnergyOrange, activeTrackColor = EnergyOrange)
                        )
                        Beveled3DButton(
                            text = if (isEn) "Test Alert Now" else "تست ناتیفیکشن مکمل",
                            icon = Icons.Default.NotificationsActive,
                            containerColor = QuizBluePrimary,
                            onClick = onTestNotification
                        )
                    }
                    else -> {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(if (isEn) "Daily gym reminders" else "یادآور روزانه حضور در باشگاه", color = Color.White, fontSize = 13.sp)
                            Switch(checked = settings.notificationsEnabled, onCheckedChange = onToggleNotifications)
                        }
                        Beveled3DButton(
                            text = if (isEn) "Enable Step Sensor" else "فعال‌سازی مجوز گام‌شمار",
                            icon = Icons.Default.DirectionsWalk,
                            containerColor = QuizBluePrimary,
                            onClick = onRequestActivitySensor
                        )
                        Beveled3DButton(
                            text = if (isEn) "Export & Share Backup" else "خروجی پشتیبان و آمار",
                            icon = Icons.Default.Share,
                            containerColor = EmeraldSuccess,
                            contentColor = Color(0xFF042212),
                            onClick = onExportBackup
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isEn) "Done" else "بستن", color = GoldAccent, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun SectionHeroPhotoCard(
    imageRes: Int,
    title: String,
    subtitle: String
) {
    Beveled3DCard {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(146.dp)
                .clip(RoundedCornerShape(14.dp))
        ) {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color(0xCC06142B))
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp)
            ) {
                Text(title, color = GoldAccent, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(2.dp))
                Text(subtitle, color = Color.White.copy(alpha = 0.92f), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun AddMealDialog(
    onConfirm: (String, String, Int, Int, Int, Int) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var mealType by remember { mutableStateOf("LUNCH") }
    var calText by remember { mutableStateOf("450") }
    var pText by remember { mutableStateOf("35") }
    var cText by remember { mutableStateOf("45") }
    var fText by remember { mutableStateOf("12") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF0B2545),
        title = { Text("ثبت وعده غذایی", color = GoldAccent, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("نام غذا") }, colors = colors)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("BREAKFAST" to "صبحانه", "LUNCH" to "ناهار", "DINNER" to "شام", "SNACK" to "میان‌وعده").forEach { (id, fa) ->
                        FilterChip(selected = mealType == id, onClick = { mealType = id }, label = { Text(fa, fontSize = 10.sp) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = calText, onValueChange = { calText = it }, label = { Text("کالری") }, modifier = Modifier.weight(1f), colors = colors)
                    OutlinedTextField(value = pText, onValueChange = { pText = it }, label = { Text("پروتئین") }, modifier = Modifier.weight(1f), colors = colors)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = cText, onValueChange = { cText = it }, label = { Text("کربو") }, modifier = Modifier.weight(1f), colors = colors)
                    OutlinedTextField(value = fText, onValueChange = { fText = it }, label = { Text("چربی") }, modifier = Modifier.weight(1f), colors = colors)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onConfirm(
                    title,
                    mealType,
                    calText.toIntOrNull() ?: 450,
                    pText.toIntOrNull() ?: 35,
                    cText.toIntOrNull() ?: 45,
                    fText.toIntOrNull() ?: 12
                )
            }) { Text("ثبت", color = EmeraldSuccess, fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("لغو", color = Color.White) }
        }
    )
}

@Composable
private fun AddSupplementDialog(
    isEn: Boolean,
    onConfirm: (String, String, String, String, String, Int) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var dosage by remember { mutableStateOf("۱ اسکوپ / ۵ گرم") }
    var timing by remember { mutableStateOf("بعد از تمرین") }
    var category by remember { mutableStateOf("مکمل ورزشی") }
    var calText by remember { mutableStateOf("0") }
    var notes by remember { mutableStateOf("") }
    val timings = listOf("صبح ناشتا", "۲۰ دقیقه قبل تمرین", "حین تمرین", "بعد از تمرین", "همراه ناهار", "قبل خواب")
    val categories = listOf("مکمل ورزشی", "دارو و ویتامین")

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF0B2545),
        title = { Text(if (isEn) "Add Supplement / Drug" else "افزودن مکمل یا دارو به برنامه", color = GoldAccent, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    categories.forEach { cat ->
                        FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat, fontSize = 11.sp) })
                    }
                }
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("نام مکمل یا دارو (مثلاً کراتین، ویتامین D)") }, colors = colors)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = dosage, onValueChange = { dosage = it }, label = { Text("دوز مصرف") }, modifier = Modifier.weight(1.4f), colors = colors)
                    OutlinedTextField(value = calText, onValueChange = { calText = it.filter { ch -> ch.isDigit() } }, label = { Text("کالری") }, modifier = Modifier.weight(0.8f), colors = colors)
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(timings) { t ->
                        FilterChip(selected = timing == t, onClick = { timing = t }, label = { Text(t, fontSize = 10.sp) })
                    }
                }
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("توضیحات اختیاری") }, colors = colors)
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(name, dosage, timing, notes, category, calText.toIntOrNull() ?: 0) }) {
                Text(if (isEn) "Save" else "ثبت", color = EmeraldSuccess, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(if (isEn) "Cancel" else "لغو", color = Color.White) }
        }
    )
}
