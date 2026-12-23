package com.example.ui.screens

import android.Manifest
import android.os.Build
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.ImageSearch
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.BuildConfig
import com.example.R
import com.example.data.model.AppDestination
import com.example.data.model.AppLanguage
import com.example.data.model.AttendanceLogDoc
import com.example.data.model.MealLogDoc
import com.example.data.model.SupplementLogDoc
import com.example.data.model.UiState
import com.example.data.model.WorkoutPlanDoc
import com.example.data.preferences.AppSettingsState
import com.example.system.GymNotificationHelper
import com.example.ui.components.Beveled3DButton
import com.example.ui.components.Beveled3DCard
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.EnergyOrange
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.QuizBluePrimary
import com.example.ui.theme.SkyBluePrimary
import com.example.util.JalaliCalendar
import com.example.util.toLocalizedString
import com.example.viewmodel.GymViewModel

@Composable
fun MainMenuHubScreen(
    vm: GymViewModel,
    settings: AppSettingsState,
    workoutsState: UiState<List<WorkoutPlanDoc>>,
    mealsState: UiState<List<MealLogDoc>>,
    attendanceState: UiState<List<AttendanceLogDoc>>,
    supplements: List<SupplementLogDoc>,
    liveSteps: Int,
    contentPaddingBottom: PaddingValues = PaddingValues(0.dp)
) {
    val context = LocalContext.current
    val isEn = settings.language == AppLanguage.EN
    val todayJalali = JalaliCalendar.today()
    val todayKey = todayJalali.formatKey()

    val checkedMealIds = vm.checkedMealIdsState.collectAsStateWithLifecycle().value
    val workouts = (workoutsState as? UiState.Success)?.data.orEmpty()
    val completedWorkouts = workouts.count { it.completed }
    val meals = (mealsState as? UiState.Success)?.data.orEmpty()
    val todayMeals = meals.filter { it.dateKey == todayKey || it.dateKey.isBlank() }
    val consumedCals = todayMeals.filter { it.consumed || it.id in checkedMealIds }.sumOf { it.calories }
    val takenSups = supplements.count { it.takenDateKey == todayKey }
    val attendanceCount = (attendanceState as? UiState.Success)?.data.orEmpty().size

    val pdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            vm.navigateTo(AppDestination.WORKOUT)
            vm.importPdfFromUri(uri)
        }
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 6)
    ) { uris ->
        if (uris.isNotEmpty()) {
            vm.navigateTo(AppDestination.WORKOUT)
            vm.importWorkoutImagesFromUris(uris)
        }
    }

    val notifPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            GymNotificationHelper.showNow(
                context,
                "ناتیفیکشن باشگاه چی فعال شد!",
                "یادآور تمرین، تغذیه و مکمل به موقع ارسال می‌شوند."
            )
        } else {
            vm.showToast("دسترسی ناتیفیکشن داده نشد.")
        }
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
        // 1. Clean Welcome Hero Banner (No Tabs!)
        item {
            Beveled3DCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_gym_hero),
                        contentDescription = "آواتار باشگاه چی",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .border(1.5.dp, GoldAccent.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                            .clickable { vm.navigateTo(AppDestination.PROFILE) }
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        val greeting = when (settings.language) {
                            AppLanguage.FA_FORMAL -> "سلام ${settings.displayName} عزیز"
                            AppLanguage.FA_CASUAL -> "چطوری ${settings.displayName} قهرمان؟"
                            AppLanguage.EN -> "Welcome, ${settings.displayName}"
                        }
                        Text(
                            text = greeting,
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isEn) "BashgahChi v${BuildConfig.VERSION_NAME} • ${todayJalali.formatSlash()} • Streak ${settings.streakDays}d"
                            else "باشگاه چی نسخه ${BuildConfig.VERSION_NAME.toIntOrNull()?.toLocalizedString(settings.language) ?: BuildConfig.VERSION_NAME} • ${todayJalali.formatSlash()} • استریک ${settings.streakDays.toLocalizedString(settings.language)} روز",
                            color = GoldAccent,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = if (isEn) "All tools organized in one place — no tabs!"
                            else "همه بخش‌ها یکجا و مرتب، هر بخش با تنظیمات اختصاصی خودش",
                            color = Color.White.copy(alpha = 0.78f),
                            fontSize = 10.5.sp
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
                                    "وقت گرم کردن و ثبت وعده‌های امروز رسیده! آب و مکمل فراموش نشه."
                                )
                            }
                        },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(GoldAccent.copy(alpha = 0.16f))
                            .testTag("home_quick_notify_button")
                    ) {
                        Icon(
                            Icons.Default.NotificationsActive,
                            contentDescription = "ارسال یادآور",
                            tint = GoldAccent
                        )
                    }
                }
            }
        }

        // 2. Live Today Status Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MiniStatTile(
                    icon = Icons.Default.FitnessCenter,
                    value = if (isEn) "$completedWorkouts/${workouts.size}" else "${completedWorkouts.toLocalizedString(settings.language)}/${workouts.size.toLocalizedString(settings.language)}",
                    label = if (isEn) "Workouts" else "تمرین",
                    accent = GoldAccent,
                    modifier = Modifier.weight(1f),
                    onClick = { vm.navigateTo(AppDestination.WORKOUT) }
                )
                MiniStatTile(
                    icon = Icons.Default.LocalFireDepartment,
                    value = consumedCals.toLocalizedString(settings.language),
                    label = if (isEn) "kcal" else "کالری",
                    accent = EnergyOrange,
                    modifier = Modifier.weight(1f),
                    onClick = { vm.navigateTo(AppDestination.NUTRITION) }
                )
                MiniStatTile(
                    icon = Icons.Default.Medication,
                    value = if (isEn) "$takenSups/${supplements.size}" else "${takenSups.toLocalizedString(settings.language)}/${supplements.size.toLocalizedString(settings.language)}",
                    label = if (isEn) "Supps" else "مکمل",
                    accent = EmeraldSuccess,
                    modifier = Modifier.weight(1f),
                    onClick = { vm.navigateTo(AppDestination.SUPPLEMENTS) }
                )
                MiniStatTile(
                    icon = Icons.Default.DirectionsWalk,
                    value = liveSteps.toLocalizedString(settings.language),
                    label = if (isEn) "Steps" else "گام",
                    accent = Color(0xFF4FC3F7),
                    modifier = Modifier.weight(1f),
                    onClick = { vm.navigateTo(AppDestination.CALENDAR_HEALTH) }
                )
            }
        }

        // 3. Quick AI PDF & Photo Program Import Card
        item {
            Beveled3DCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = GoldAccent)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isEn) "Quick Smart Scan (PDF & Photo)" else "اسکن هوشمند PDF و عکس برنامه",
                            color = Color.White,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isEn) "Auto-splits workouts, meals, supplements & profile stats"
                            else "تفکیک خودکار تمرین، رژیم غذایی، مکمل/دارو و سن/وزن/قد",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 11.sp
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Beveled3DButton(
                        text = if (isEn) "Scan PDF" else "اسکن PDF",
                        icon = Icons.Default.PictureAsPdf,
                        containerColor = QuizBluePrimary,
                        modifier = Modifier.weight(1f),
                        testTag = "hub_scan_pdf_button",
                        onClick = {
                            vm.playTap()
                            pdfPickerLauncher.launch(arrayOf("application/pdf"))
                        }
                    )
                    Beveled3DButton(
                        text = if (isEn) "Scan Photo" else "اسکن عکس",
                        icon = Icons.Default.ImageSearch,
                        containerColor = SkyBluePrimary,
                        lipColor = Color(0xFF01477A),
                        modifier = Modifier.weight(1f),
                        testTag = "hub_scan_photo_button",
                        onClick = {
                            vm.playTap()
                            imagePickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    )
                }
            }
        }

        // 4. Section Title: Main Menu
        item {
            Text(
                text = if (isEn) "Main Menu" else "منوی اصلی باشگاه",
                color = GoldAccent,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }

        // 5. Organized 2-Column 3D Module Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HubModuleCard(
                        title = if (isEn) "Workout Plan" else "برنامه ورزشی",
                        subtitle = if (isEn) "${workouts.size} days • Checklist" else "${workouts.size.toLocalizedString(settings.language)} روز • تایمر و چک‌لیست",
                        icon = Icons.Default.FitnessCenter,
                        accent = GoldAccent,
                        imageRes = R.drawable.img_section_workout,
                        modifier = Modifier.weight(1f),
                        testTag = "hub_card_workout",
                        onClick = { vm.navigateTo(AppDestination.WORKOUT) }
                    )
                    HubModuleCard(
                        title = if (isEn) "Diet & Calories" else "برنامه غذایی",
                        subtitle = if (isEn) "${todayMeals.size} meals • USDA" else "${todayMeals.size.toLocalizedString(settings.language)} وعده • کالری‌شمار USDA",
                        icon = Icons.Default.Restaurant,
                        accent = EmeraldSuccess,
                        imageRes = R.drawable.img_section_nutrition,
                        modifier = Modifier.weight(1f),
                        testTag = "hub_card_nutrition",
                        onClick = { vm.navigateTo(AppDestination.NUTRITION) }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HubModuleCard(
                        title = if (isEn) "Supplements" else "مکمل و دارو",
                        subtitle = if (isEn) "${supplements.size} items • Timing" else "${supplements.size.toLocalizedString(settings.language)} مورد • دوز و زمان مصرف",
                        icon = Icons.Default.Medication,
                        accent = EnergyOrange,
                        imageRes = R.drawable.img_section_supplements,
                        modifier = Modifier.weight(1f),
                        testTag = "hub_card_supplements",
                        onClick = { vm.navigateTo(AppDestination.SUPPLEMENTS) }
                    )
                    HubModuleCard(
                        title = if (isEn) "Calendar & Watch" else "تقویم و ساعت",
                        subtitle = if (isEn) "$attendanceCount days • Steps" else "${attendanceCount.toLocalizedString(settings.language)} جلسه • گام‌شمار زنده",
                        icon = Icons.Default.CalendarMonth,
                        accent = Color(0xFF4FC3F7),
                        modifier = Modifier.weight(1f),
                        testTag = "hub_card_calendar",
                        onClick = { vm.navigateTo(AppDestination.CALENDAR_HEALTH) }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HubModuleCard(
                        title = if (isEn) "Exercise Bank" else "بانک حرکات",
                        subtitle = if (isEn) "31+ moves • Video" else "۳۱+ حرکت با عکس و فیلم",
                        icon = Icons.Default.PlayCircle,
                        accent = Color(0xFF81D4FA),
                        modifier = Modifier.weight(1f),
                        testTag = "hub_card_database",
                        onClick = { vm.navigateTo(AppDestination.DATABASE) }
                    )
                    HubModuleCard(
                        title = if (isEn) "Profile & Cloud" else "پروفایل و حساب",
                        subtitle = if (vm.isSignedIn) (if (isEn) "Google Connected" else "حساب گوگل متصل") else (if (isEn) "Offline • Stats" else "حالت آفلاین • آمار بدن"),
                        icon = Icons.Default.Person,
                        accent = Color(0xFF69F0AE),
                        modifier = Modifier.weight(1f),
                        testTag = "hub_card_profile",
                        onClick = { vm.navigateTo(AppDestination.PROFILE) }
                    )
                }
            }
        }

        // 6. Section Title: Tools, Settings & Info
        item {
            Text(
                text = if (isEn) "Tools, Settings & Updates" else "ابزارها، تنظیمات و اطلاعات",
                color = GoldAccent,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
            )
        }

        // 7. Clean Stacked Management Rows
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                HubListRow(
                    title = if (isEn) "Guide, 1RM & Converters" else "راهنما، مبدل و محاسبه‌گر ۱RM",
                    subtitle = if (isEn) "Step-by-step usage, Finglish converter and AI coach"
                    else "آموزش کار با بخش‌ها، مبدل فینگلیش، ۱RM و پرسش از AI",
                    icon = Icons.Default.MenuBook,
                    accent = Color(0xFFFFB74D),
                    testTag = "hub_row_guide",
                    onClick = { vm.navigateTo(AppDestination.GUIDE) }
                )
                HubListRow(
                    title = if (isEn) "Organized Settings" else "تنظیمات بخش‌بندی‌شده",
                    subtitle = if (isEn) "AI/TTS, appearance, music, battery, language & backup"
                    else "هوش مصنوعی، ظاهر، صدا، باتری، زبان و آپدیت هر کدام جداگانه",
                    icon = Icons.Default.Settings,
                    accent = Color(0xFFCE93D8),
                    testTag = "hub_row_settings",
                    onClick = { vm.openSettingsCategory(null) }
                )
                HubListRow(
                    title = if (isEn) "About & Delta Updates" else "درباره ما، کد جایزه و آپدیت",
                    subtitle = if (isEn) "Version ${BuildConfig.VERSION_NAME} • Changelog, FAQ & Play Delta"
                    else "نسخه ${BuildConfig.VERSION_NAME.toIntOrNull()?.toLocalizedString(settings.language) ?: BuildConfig.VERSION_NAME} • تغییرات، سوالات متداول و پچ تفاضلی",
                    icon = Icons.Default.Info,
                    accent = Color(0xFFFF8A65),
                    testTag = "hub_row_about",
                    onClick = { vm.navigateTo(AppDestination.ABOUT) }
                )
            }
        }
    }
}

@Composable
private fun MiniStatTile(
    icon: ImageVector,
    value: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF0A2447).copy(alpha = 0.88f))
            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(18.dp))
        Spacer(Modifier.height(2.dp))
        Text(value, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1)
        Text(label, color = Color.White.copy(alpha = 0.72f), fontSize = 10.sp, maxLines = 1)
    }
}

@Composable
private fun HubModuleCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    imageRes: Int? = null,
    testTag: String = "",
    onClick: () -> Unit
) {
    Beveled3DCard(
        modifier = modifier
            .height(if (imageRes != null) 128.dp else 108.dp)
            .testTag(testTag),
        contentPadding = PaddingValues(0.dp),
        onClick = onClick
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (imageRes != null) {
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp))
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0x55061830), Color(0xDD041022))
                            )
                        )
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.22f))
                            .border(1.dp, accent.copy(alpha = 0.65f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(19.dp))
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column {
                    Text(
                        text = title,
                        color = Color.White,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 10.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun HubListRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Beveled3DCard(
        modifier = Modifier.fillMaxWidth().testTag(testTag),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.18f))
                    .border(1.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = Color.White,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    color = Color.White.copy(alpha = 0.78f),
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = GoldAccent
            )
        }
    }
}
