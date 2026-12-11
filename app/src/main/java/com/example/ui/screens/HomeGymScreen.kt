package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PlayArrow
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.R
import com.example.data.catalog.ExerciseCatalog
import com.example.data.model.AppLanguage
import com.example.data.model.AttendanceLogDoc
import com.example.data.model.MealLogDoc
import com.example.data.model.UiState
import com.example.data.model.WorkoutPlanDoc
import com.example.data.preferences.AppSettingsState
import com.example.system.GymNotificationHelper
import com.example.system.HealthAppTarget
import com.example.ui.components.Beveled3DButton
import com.example.ui.components.Beveled3DCard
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

private enum class HomeSubSection(val labelFa: String, val labelEn: String) {
    WORKOUT("تمرین و PDF", "Workout & PDF"),
    NUTRITION("تغذیه و کالری", "Meals & Calories"),
    CALENDAR_HEALTH("تقویم و ساعت", "Calendar & Health")
}

@Composable
fun HomeGymScreen(
    vm: GymViewModel,
    settings: AppSettingsState,
    workoutsState: UiState<List<WorkoutPlanDoc>>,
    mealsState: UiState<List<MealLogDoc>>,
    attendanceState: UiState<List<AttendanceLogDoc>>,
    liveSteps: Int,
    healthApps: List<HealthAppTarget>,
    aiState: AiResponseState,
    restSeconds: Int,
    restRunning: Boolean
) {
    val context = LocalContext.current
    val isEn = settings.language == AppLanguage.EN
    var activeSection by remember { mutableStateOf(HomeSubSection.WORKOUT) }
    var showAddWorkout by remember { mutableStateOf(false) }
    var showAddMeal by remember { mutableStateOf(false) }

    val pdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let { vm.importPdfFromUri(it) }
    }

    val notifPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            GymNotificationHelper.showNow(context, "ناتیفیکشن باشگاه چی فعال شد!", "یادآورهای تمرین و تغذیه به موقع ارسال می‌شوند.")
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
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Hero Banner + Quick Tone Welcome
        item {
            Beveled3DCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_gym_hero),
                        contentDescription = "بنر باشگاه چی",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(74.dp).clip(RoundedCornerShape(14.dp))
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        val greeting = when (settings.language) {
                            AppLanguage.FA_FORMAL -> "سلام ${settings.displayName} عزیز، آماده تمرین امروز هستید؟"
                            AppLanguage.FA_CASUAL -> "چطوری ${settings.displayName} قهرمان؟ امروز بریم باشگاه بترکونیم!"
                            AppLanguage.EN -> "Hey ${settings.displayName}, ready to crush today's session?"
                        }
                        Text(greeting, color = Color.White, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        val todayJalali = JalaliCalendar.today()
                        Text(
                            text = if (isEn) "Today: ${todayJalali.formatSlash()} | Streak: ${settings.streakDays}d"
                            else "امروز: ${todayJalali.formatSlash().replace('0', '۰').let { todayJalali.formatSlash() }} | استریک: ${settings.streakDays.toLocalizedString(settings.language)} روز",
                            color = GoldAccent,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    IconButton(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !GymNotificationHelper.hasNotificationPermission(context)) {
                                notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                GymNotificationHelper.showNow(
                                    context,
                                    "یادآور باشگاه چی",
                                    "وقت گرم کردن و شروع تمرین امروز رسیده! آب فراموش نشه."
                                )
                            }
                        },
                        modifier = Modifier.testTag("quick_notify_button")
                    ) {
                        Icon(Icons.Default.NotificationsActive, contentDescription = "ارسال ناتیفیکشن یادآور", tint = GoldAccent)
                    }
                }
            }
        }

        // 3 Sub-section Switcher Chips
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HomeSubSection.entries.forEach { sec ->
                    FilterChip(
                        selected = activeSection == sec,
                        onClick = { vm.playTap(); activeSection = sec },
                        label = {
                            Text(
                                if (isEn) sec.labelEn else sec.labelFa,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1
                            )
                        },
                        modifier = Modifier.weight(1f).testTag("home_section_${sec.name.lowercase()}")
                    )
                }
            }
        }

        when (activeSection) {
            HomeSubSection.WORKOUT -> {
                // PDF Workout Importer Card
                item {
                    Beveled3DCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = GoldAccent)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (isEn) "PDF Workout Scanner (Gemini AI)" else "دریافت و تحلیل PDF برنامه باشگاه",
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            if (isEn) "Pick any gym workout PDF or generate a sample PDF; Gemini extracts days, sets & reps automatically."
                            else "فایل PDF برنامه مربی را انتخاب کنید تا هوش مصنوعی جمینای تمام روزها، حرکات و ست‌ها را استخراج کند.",
                            color = Color.White.copy(alpha = 0.85f),
                            style = MaterialTheme.typography.bodySmall
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Beveled3DButton(
                                text = if (isEn) "Pick PDF" else "انتخاب فایل PDF",
                                icon = Icons.Default.PictureAsPdf,
                                modifier = Modifier.weight(1f),
                                testTag = "pick_pdf_button",
                                onClick = {
                                    vm.playTap()
                                    pdfPickerLauncher.launch(arrayOf("application/pdf"))
                                }
                            )
                            Beveled3DButton(
                                text = if (isEn) "Sample PDF" else "تست PDF نمونه",
                                icon = Icons.Default.AutoAwesome,
                                containerColor = Color(0xFF00838F),
                                lipColor = Color(0xFF004D56),
                                modifier = Modifier.weight(1f),
                                testTag = "sample_pdf_button",
                                onClick = { vm.generateAndImportSamplePdf() }
                            )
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

                // Workout Actions Header
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Beveled3DButton(
                            text = if (isEn) "Add Workout" else "ثبت برنامه دستی",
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

                // Workouts List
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
                                        "هنوز برنامه تمرینی ثبت نشده! یک PDF بارگذاری کنید یا دکمه «۳ برنامه آماده باشگاه» را بزنید.",
                                        color = Color.White
                                    )
                                }
                            }
                        } else {
                            items(workoutsState.data, key = { it.id }) { workout ->
                                Beveled3DCard(
                                    onClick = { vm.toggleWorkoutDone(workout) }
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                            Icon(
                                                imageVector = if (workout.completed) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                                contentDescription = "تغییر وضعیت انجام تمرین",
                                                tint = if (workout.completed) EmeraldSuccess else GoldAccent
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Column {
                                                Text(workout.title, color = Color.White, fontWeight = FontWeight.Bold)
                                                Text(
                                                    "${workout.dayLabel} • ${workout.sourceType} • ${workout.totalSets} ست • ${workout.caloriesBurned} kcal",
                                                    color = GoldAccent,
                                                    style = MaterialTheme.typography.labelSmall
                                                )
                                            }
                                        }
                                        IconButton(onClick = { vm.deleteWorkout(workout.id) }) {
                                            Icon(Icons.Default.Delete, contentDescription = "حذف برنامه", tint = Color.White.copy(alpha = 0.7f))
                                        }
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(workout.exercisesSummary, color = Color.White.copy(alpha = 0.88f), style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }

            HomeSubSection.NUTRITION -> {
                val meals = (mealsState as? UiState.Success)?.data.orEmpty()
                val todayKey = JalaliCalendar.today().formatKey()
                val todayMeals = meals.filter { it.dateKey == todayKey }
                val totalCals = todayMeals.sumOf { it.calories }
                val totalProtein = todayMeals.sumOf { it.proteinGrams }
                val totalCarbs = todayMeals.sumOf { it.carbsGrams }
                val totalFat = todayMeals.sumOf { it.fatGrams }

                item {
                    Beveled3DCard {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Image(
                                painter = painterResource(id = R.drawable.img_nutrition_bowl),
                                contentDescription = "بشقاب تغذیه ورزشی",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(74.dp).clip(RoundedCornerShape(14.dp))
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text("کالری‌شمار امروز", color = GoldAccent, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    "${totalCals.toLocalizedString(settings.language)} / ${settings.dailyCalorieGoal.toLocalizedString(settings.language)} kcal",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { (totalCals.toFloat() / settings.dailyCalorieGoal.coerceAtLeast(1)).coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                                    color = EmeraldSuccess,
                                    trackColor = Color.White.copy(alpha = 0.2f)
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "پروتئین: ${totalProtein}g | کربوهیدرات: ${totalCarbs}g | چربی: ${totalFat}g",
                                    color = Color(0xFF90CAF9),
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Beveled3DButton(
                                text = "ثبت وعده دلخواه",
                                icon = Icons.Default.Add,
                                modifier = Modifier.weight(1f),
                                testTag = "add_meal_button",
                                onClick = { showAddMeal = true }
                            )
                            Beveled3DButton(
                                text = "برنامه غذایی AI",
                                icon = Icons.Default.AutoAwesome,
                                containerColor = Color(0xFF00838F),
                                lipColor = Color(0xFF004D56),
                                modifier = Modifier.weight(1f),
                                testTag = "ai_meal_plan_button",
                                onClick = {
                                    vm.askAi(
                                        "یک برنامه غذایی دقیق ۱ روزه با غذاهای ایرانی برای هدف ${settings.goal.labelFa} و کالری هدف ${settings.dailyCalorieGoal} بنویس (صبحانه، ناهار، شام، میان‌وعده همراه با گرم پروتئین)."
                                    )
                                }
                            )
                        }
                        if (aiState is AiResponseState.Success) {
                            Spacer(Modifier.height(8.dp))
                            Text(aiState.text, color = Color.White, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                item {
                    Text("افزودن سریع غذاهای ورزشی و ایرانی:", color = GoldAccent, fontWeight = FontWeight.Bold)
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

                items(todayMeals, key = { it.id }) { meal ->
                    Beveled3DCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(meal.title, color = Color.White, fontWeight = FontWeight.Bold)
                                Text(
                                    "${meal.calories} kcal • P:${meal.proteinGrams}g C:${meal.carbsGrams}g F:${meal.fatGrams}g",
                                    color = EmeraldSuccess,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                            IconButton(onClick = { vm.deleteMeal(meal.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "حذف وعده", tint = Color.White.copy(alpha = 0.7f))
                            }
                        }
                    }
                }
            }

            HomeSubSection.CALENDAR_HEALTH -> {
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
                        // 7-column Jalali month grid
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

                // Live Step Counter & Google Fit / Smartwatch Sync Card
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
        AddWorkoutDialog(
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
}

@Composable
private fun AddWorkoutDialog(
    onConfirm: (String, String, String, Int, Int, Int) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var day by remember { mutableStateOf("شنبه") }
    var exercises by remember { mutableStateOf("") }
    var setsText by remember { mutableStateOf("16") }
    var minsText by remember { mutableStateOf("55") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF0B2545),
        title = { Text("افزودن برنامه تمرین", color = GoldAccent, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("عنوان برنامه") }, colors = colors)
                OutlinedTextField(value = day, onValueChange = { day = it }, label = { Text("روز هفته") }, colors = colors)
                OutlinedTextField(value = exercises, onValueChange = { exercises = it }, label = { Text("حرکات و ست‌ها") }, colors = colors)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = setsText, onValueChange = { setsText = it }, label = { Text("تعداد ست") }, modifier = Modifier.weight(1f), colors = colors)
                    OutlinedTextField(value = minsText, onValueChange = { minsText = it }, label = { Text("دقیقه") }, modifier = Modifier.weight(1f), colors = colors)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val sets = setsText.toIntOrNull() ?: 16
                val mins = minsText.toIntOrNull() ?: 55
                onConfirm(title, day, exercises, sets, mins, mins * 7)
            }) { Text("ذخیره", color = EmeraldSuccess, fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("لغو", color = Color.White) }
        }
    )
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
