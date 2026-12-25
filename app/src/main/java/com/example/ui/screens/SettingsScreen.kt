package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FontDownload
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.BuildConfig
import com.example.data.catalog.ExerciseCatalog
import com.example.data.model.AiProvider
import com.example.data.model.AiTone
import com.example.data.model.AnimationLevel
import com.example.data.model.AppDestination
import com.example.data.model.AppLanguage
import com.example.data.model.AppSpeedLevel
import com.example.data.model.CardStyle
import com.example.data.model.MusicGenre
import com.example.data.model.SettingsCategory
import com.example.data.model.SfxPack
import com.example.data.model.ThemeModeOption
import com.example.data.model.ThinkingDepth
import com.example.data.model.TtsAccent
import com.example.data.model.WeatherTheme
import com.example.data.preferences.AppSettingsState
import com.example.data.remote.VpnConnectivityStatus
import com.example.firebase.getActiveAppCheckProviderLabel
import com.example.system.DeltaUpdatePhase
import com.example.system.DeltaUpdateUiState
import com.example.system.GymNotificationHelper
import com.example.system.SoundAndTtsEngine
import com.example.ui.components.Beveled3DButton
import com.example.ui.components.Beveled3DCard
import com.example.ui.components.SectionTopHeader
import com.example.ui.theme.AppFontOption
import com.example.ui.theme.AppPalettes
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.EnergyOrange
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.HeartCrimson
import com.example.ui.theme.QuizBluePrimary
import com.example.ui.theme.SkyBluePrimary
import com.example.util.toLocalizedString
import com.example.viewmodel.GymViewModel
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    vm: GymViewModel,
    settings: AppSettingsState,
    activeCategory: SettingsCategory?,
    vpnStatus: VpnConnectivityStatus?,
    deltaUpdateState: DeltaUpdateUiState,
    contentPaddingBottom: PaddingValues = PaddingValues(0.dp)
) {
    val context = LocalContext.current
    val isEn = settings.language == AppLanguage.EN

    var expandAi by remember { mutableStateOf(true) }
    var expandAppearance by remember { mutableStateOf(true) }
    var expandAudio by remember { mutableStateOf(true) }
    var expandSpeed by remember { mutableStateOf(true) }
    var expandLang by remember { mutableStateOf(true) }
    var expandShare by remember { mutableStateOf(true) }
    var showResetConfirm by remember { mutableStateOf(false) }

    val settingsUpdateLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { res ->
        if (res.resultCode == Activity.RESULT_OK) {
            vm.showToast(if (isEn) "Delta update started." else "آپدیت تفاضلی آغاز شد.")
        }
    }

    val fontPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) vm.importCustomFont(uri)
    }

    val notifPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            GymNotificationHelper.showNow(
                context,
                "ناتیفیکشن باشگاه چی فعال شد!",
                "از این پس یادآور تمرین، آب و وعده‌های غذایی ارسال می‌شود."
            )
        } else {
            vm.showToast("مجوز اعلان رد شد؛ می‌توانید بعداً از تنظیمات اندروید فعال کنید.")
        }
    }

    LaunchedEffect(Unit) {
        if (vpnStatus == null) vm.checkVpnAndGitHub()
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = Color(0xFF0B2545),
            title = { Text(if (isEn) "Reset All Settings?" else "بازنشانی تمام تنظیمات؟", color = GoldAccent, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    if (isEn) "Theme, audio, font, and AI preferences will revert to defaults." else "تنظیمات رنگ، فونت، صدا و هوش مصنوعی به حالت اولیه برمی‌گردد.",
                    color = Color.White
                )
            },
            confirmButton = {
                TextButton(onClick = { vm.resetAllSettings(); showResetConfirm = false }) {
                    Text(if (isEn) "Confirm Reset" else "تایید بازنشانی", color = HeartCrimson, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text(if (isEn) "Cancel" else "انصراف", color = Color.White) }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 12.dp,
            end = 12.dp,
            top = 10.dp,
            bottom = contentPaddingBottom.calculateBottomPadding() + 20.dp
        ),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            val hdrTitle = if (activeCategory == null) {
                if (isEn) "Organized Settings" else "تنظیمات بخش‌بندی‌شده"
            } else {
                if (isEn) activeCategory.titleEn else activeCategory.titleFa
            }
            val hdrSub = if (activeCategory == null) {
                if (isEn) "Version ${BuildConfig.VERSION_NAME} • Choose a section" else "نسخه ${BuildConfig.VERSION_NAME} • هر تنظیم داخل بخش خودش"
            } else {
                if (isEn) activeCategory.subtitleEn else activeCategory.subtitleFa
            }
            SectionTopHeader(
                title = hdrTitle,
                subtitle = hdrSub,
                onBack = { vm.navigateBack() }
            )
        }

        // Live Status Summary Header
        item {
            Beveled3DCard {
                Text(
                    text = if (isEn) "Live Studio Control Center" else "نوار وضعیت زنده تنظیمات باشگاه چی",
                    color = GoldAccent,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "${if (isEn) "Version" else "نسخه"}: ${BuildConfig.VERSION_NAME} (Code ${BuildConfig.VERSION_CODE})  •  " +
                        "${if (isEn) "Layout" else "چیدمان"}: ${if (isEn) "Single Hub (No Tabs)" else "منوی اصلی بدون تب"}  •  " +
                        "${if (isEn) "App Check" else "امنیت AI"}: ${getActiveAppCheckProviderLabel()}  •  " +
                        "${if (isEn) "Account" else "حساب"}: ${if (vm.isSignedIn) (if (isEn) "Google Cloud" else "گوگل متصل") else (if (isEn) "Offline Mode" else "آفلاین بدون ورود")}  •  " +
                        "${if (isEn) "Docs" else "مستندات"}: ${if (isEn) "Illustrated README" else "README مصور"}  •  " +
                        "${if (isEn) "AI" else "موتور"}: ${if (settings.aiProvider == AiProvider.GEMINI) settings.geminiModelName else settings.openAiModelName}",
                    color = Color.White.copy(alpha = 0.9f),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        // Organized Settings Category Menu (No Horizontal Tabs!)
        if (activeCategory == null) {
            items(SettingsCategory.entries) { category ->
                val (catIcon, catTint) = when (category) {
                    SettingsCategory.AI_TTS -> Icons.Default.AutoAwesome to GoldAccent
                    SettingsCategory.APPEARANCE -> Icons.Default.Palette to Color(0xFF4FC3F7)
                    SettingsCategory.AUDIO -> Icons.Default.MusicNote to EmeraldSuccess
                    SettingsCategory.SPEED_BATTERY -> Icons.Default.Speed to EnergyOrange
                    SettingsCategory.LANGUAGE_ALERTS -> Icons.Default.Language to Color(0xFFCE93D8)
                    SettingsCategory.BACKUP_UPDATES -> Icons.Default.SystemUpdate to Color(0xFFFF8A65)
                }
                Beveled3DCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_menu_${category.name.lowercase()}"),
                    onClick = { vm.openSettingsCategory(category) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(catTint.copy(alpha = 0.2f))
                                .border(1.dp, catTint.copy(alpha = 0.55f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(catIcon, contentDescription = null, tint = catTint, modifier = Modifier.size(22.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isEn) category.titleEn else category.titleFa,
                                color = Color.White,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isEn) category.subtitleEn else category.subtitleFa,
                                color = Color.White.copy(alpha = 0.78f),
                                fontSize = 11.sp
                            )
                        }
                        Icon(Icons.Default.ExpandMore, contentDescription = "باز کردن", tint = GoldAccent)
                    }
                }
            }
        }

        // Section 1: Dual AI Studio & Built-in TTS
        if (activeCategory == SettingsCategory.AI_TTS) {
            item {
                AccordionSettingsCard(
                    title = if (isEn) "Dual AI Studio & Voice Coach (TTS)" else "استودیو هوش مصنوعی دوگانه و گوینده داخلی",
                    icon = Icons.Default.AutoAwesome,
                    expanded = expandAi,
                    onToggle = { expandAi = !expandAi; vm.playTap() }
                ) {
                    // Live VPN & Connectivity Banner
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (vpnStatus?.geminiReachable == true) EmeraldSuccess.copy(alpha = 0.16f)
                                else EnergyOrange.copy(alpha = 0.2f)
                            )
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                Icons.Default.Wifi,
                                contentDescription = null,
                                tint = if (vpnStatus?.geminiReachable == true) EmeraldSuccess else EnergyOrange
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = vpnStatus?.detail ?: "در حال بررسی اتصال...",
                                color = Color.White,
                                fontSize = 11.sp
                            )
                        }
                        TextButton(onClick = { vm.checkVpnAndGitHub() }) {
                            Text(if (isEn) "Recheck" else "تست مجدد", color = GoldAccent, fontSize = 11.sp)
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (isEn) {
                            "Smart Program Splitter v${BuildConfig.VERSION_NAME}: Keyless Firebase AI (${getActiveAppCheckProviderLabel()}) extracts metadata, splits Workouts / Diet / Supplements up to 6 pages, and calculates MET & USDA calories."
                        } else {
                            "تفکیک‌گر هوشمند برنامه نسخه ${BuildConfig.VERSION_NAME} (${getActiveAppCheckProviderLabel()}): استخراج تاریخ/سن/وزن/قد، جداسازی خودکار روزهای تمرین، رژیم غذایی و مکمل/داروها تا ۶ صفحه با بازیابی خودکار توکن امنیتی."
                        },
                        color = EmeraldSuccess,
                        fontSize = 11.sp
                    )

                    Spacer(Modifier.height(8.dp))
                    Text(if (isEn) "AI Provider" else "انتخاب موتور هوش مصنوعی", color = GoldAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AiProvider.entries.forEach { prov ->
                            FilterChip(
                                selected = settings.aiProvider == prov,
                                onClick = { vm.setAiConfig(provider = prov); vm.playTap() },
                                label = { Text(if (isEn) prov.labelEn else prov.labelFa, fontSize = 11.sp) }
                            )
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    Text(if (isEn) "Model Selection" else "انتخاب مدل هوشمند", color = Color.White, fontSize = 12.sp)
                    val models = if (settings.aiProvider == AiProvider.GEMINI) {
                        listOf("gemini-4-hydrogen", "gemini-3.8-flash", "gemini-3.5-flash-lite")
                    } else {
                        listOf("gpt-4o-mini", "gpt-4o", "gpt-4.1-mini")
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(models) { m ->
                            val selected = if (settings.aiProvider == AiProvider.GEMINI) settings.geminiModelName == m else settings.openAiModelName == m
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    if (settings.aiProvider == AiProvider.GEMINI) vm.setAiConfig(geminiModel = m)
                                    else vm.setAiConfig(openAiModel = m)
                                },
                                label = { Text(m, fontSize = 11.sp) }
                            )
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    Text(if (isEn) "Thinking Depth" else "عمق تفکر مدل", color = Color.White, fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ThinkingDepth.entries.forEach { d ->
                            FilterChip(
                                selected = settings.thinkingDepth == d,
                                onClick = { vm.setAiConfig(depth = d) },
                                label = { Text(if (isEn) d.labelEn else d.labelFa, fontSize = 11.sp) }
                            )
                        }
                    }

                    Text(
                        if (isEn) "Creativity: ${(settings.aiCreativity * 100).roundToInt()}%"
                        else "خلاقیت و تنوع پاسخ: ${(settings.aiCreativity * 100).roundToInt()}%",
                        color = GoldAccent,
                        fontSize = 12.sp
                    )
                    Slider(
                        value = settings.aiCreativity,
                        onValueChange = { vm.setAiConfig(creativity = it) },
                        valueRange = 0.1f..1.2f,
                        colors = SliderDefaults.colors(thumbColor = GoldAccent, activeTrackColor = GoldAccent)
                    )

                    Text(if (isEn) "7 AI Conversation Tones" else "۷ لحن گفتگوی مربی", color = Color.White, fontSize = 12.sp)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(AiTone.entries) { tone ->
                            FilterChip(
                                selected = settings.aiTone == tone,
                                onClick = { vm.setAiConfig(tone = tone) },
                                label = { Text(if (isEn) tone.labelEn else tone.labelFa, fontSize = 11.sp) }
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.RecordVoiceOver, contentDescription = null, tint = EmeraldSuccess)
                            Spacer(Modifier.width(6.dp))
                            Text(if (isEn) "Built-in Voice Coach (TTS)" else "گوینده صوتی داخلی", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        Switch(checked = settings.ttsEnabled, onCheckedChange = { vm.setTtsConfig(enabled = it) })
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(TtsAccent.entries) { acc ->
                            FilterChip(
                                selected = settings.ttsAccent == acc,
                                onClick = { vm.setTtsConfig(accent = acc) },
                                label = { Text(if (isEn) acc.labelEn else acc.labelFa, fontSize = 11.sp) }
                            )
                        }
                    }

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(if (settings.ttsFemaleVoice) (if (isEn) "Voice: Female" else "نوع صدا: خانم") else (if (isEn) "Voice: Male" else "نوع صدا: آقا"), color = Color.White, fontSize = 12.sp)
                        Switch(checked = settings.ttsFemaleVoice, onCheckedChange = { vm.setTtsConfig(female = it) })
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(if (isEn) "Pause Between Lines" else "مکث بین خط‌های متن", color = Color.White, fontSize = 12.sp)
                        Switch(checked = settings.ttsPauseBetweenLines, onCheckedChange = { vm.setTtsConfig(pauseLines = it) })
                    }
                    Text(
                        if (isEn) "Voice Speed: ${"%.2f".format(settings.ttsSpeed)}x"
                        else "سرعت خواندن گوینده: ${"%.2f".format(settings.ttsSpeed)}x",
                        color = GoldAccent,
                        fontSize = 12.sp
                    )
                    Slider(
                        value = settings.ttsSpeed,
                        onValueChange = { vm.setTtsConfig(speed = it) },
                        valueRange = 0.6f..1.75f,
                        colors = SliderDefaults.colors(thumbColor = EmeraldSuccess, activeTrackColor = EmeraldSuccess)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Beveled3DButton(
                            text = if (isEn) "Test Voice" else "تست گوینده",
                            containerColor = QuizBluePrimary,
                            modifier = Modifier.weight(1f),
                            testTag = "test_tts_button",
                            onClick = { vm.testTtsSample() }
                        )
                        Beveled3DButton(
                            text = if (isEn) "Smart Greeting" else "خوش‌آمدگویی هوشمند",
                            containerColor = EmeraldSuccess,
                            contentColor = Color(0xFF042212),
                            modifier = Modifier.weight(1f),
                            testTag = "smart_greeting_tts_button",
                            onClick = { vm.speakGreeting() }
                        )
                    }
                }
            }
        }

        // Section 2: Appearance, 11 Palettes, 5 Card Styles, 6 Weather & 6 Fonts + Custom .ttf/.otf
        if (activeCategory == SettingsCategory.APPEARANCE) {
            item {
                AccordionSettingsCard(
                    title = if (isEn) "Appearance, 3D Styles, Weather & Fonts" else "استودیو ظاهر، کادر سه‌بعدی، آب‌وهوا و فونت",
                    icon = Icons.Default.Palette,
                    expanded = expandAppearance,
                    onToggle = { expandAppearance = !expandAppearance; vm.playTap() }
                ) {
                    Text(if (isEn) "Theme Mode" else "حالت روشنایی تم", color = GoldAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ThemeModeOption.entries.forEach { m ->
                            FilterChip(
                                selected = settings.themeMode == m,
                                onClick = { vm.setThemeMode(m) },
                                label = { Text(if (isEn) m.labelEn else m.labelFa, fontSize = 11.sp) }
                            )
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    Text(if (isEn) "11 Color Palettes & Live Picker" else "۱۱ پالت رنگی + انتخاب‌گر رنگ زنده", color = GoldAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(AppPalettes) { p ->
                            val selected = settings.paletteId == p.id && settings.customColorHex == null
                            Column(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) p.primary.copy(alpha = 0.4f) else Color.White.copy(alpha = 0.08f))
                                    .border(if (selected) 2.dp else 1.dp, if (selected) GoldAccent else Color.White.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                                    .clickable { vm.setPalette(p.id); vm.playTap() }
                                    .padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(Modifier.size(24.dp).clip(CircleShape).background(p.primary))
                                Spacer(Modifier.height(4.dp))
                                Text(if (isEn) p.nameEn else p.nameFa, color = Color.White, fontSize = 10.sp)
                            }
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    Text(if (isEn) "Live Custom Primary Color" else "رنگ دلخواه زنده:", color = Color.White, fontSize = 11.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 4.dp)) {
                        listOf(0xFF1565C0L, 0xFF00BFA5L, 0xFFE91E63L, 0xFFFF6D00L, 0xFF7C4DFFL, 0xFF2E7D32L).forEach { hex ->
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color(hex))
                                    .border(2.dp, if (settings.customColorHex == hex) GoldAccent else Color.White.copy(alpha = 0.4f), CircleShape)
                                    .clickable { vm.setCustomColor(hex); vm.playTap() }
                            )
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    Text(if (isEn) "5 Card Frame Styles" else "۵ مدل سبک کادر سه‌بعدی", color = GoldAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(CardStyle.entries) { cs ->
                            FilterChip(
                                selected = settings.cardStyle == cs,
                                onClick = { vm.setCardStyle(cs); vm.playTap() },
                                label = { Text(if (isEn) cs.labelEn else cs.labelFa, fontSize = 11.sp) }
                            )
                        }
                    }

                    Text(if (isEn) "Corner Radius: ${settings.cornerRadiusDp}dp" else "گردی گوشه کادرها: ${settings.cornerRadiusDp.toLocalizedString(settings.language)}dp", color = Color.White, fontSize = 12.sp)
                    Slider(
                        value = settings.cornerRadiusDp.toFloat(),
                        onValueChange = { vm.setCornerRadius(it.roundToInt()) },
                        valueRange = 6f..28f,
                        colors = SliderDefaults.colors(thumbColor = GoldAccent, activeTrackColor = GoldAccent)
                    )

                    Text(if (isEn) "6 Live Landscape & Weather Effects" else "۶ حالت منظره و آب‌وهوای زنده", color = GoldAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(WeatherTheme.entries) { wt ->
                            FilterChip(
                                selected = settings.weatherTheme == wt,
                                onClick = { vm.setWeather(wt); vm.playTap() },
                                label = { Text(if (isEn) wt.labelEn else wt.labelFa, fontSize = 11.sp) }
                            )
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    Text(if (isEn) "Fonts & Custom .ttf/.otf Import" else "فونت‌های داخلی و ایمپورت فونت .ttf / .otf", color = GoldAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(AppFontOption.entries) { fo ->
                            FilterChip(
                                selected = settings.fontOption == fo,
                                onClick = { vm.setFontOption(fo); vm.playTap() },
                                label = { Text(if (isEn) fo.labelEn else fo.labelFa, fontSize = 11.sp) }
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Beveled3DButton(
                        text = if (isEn) "Import Custom Font (.ttf / .otf)" else "انتخاب فایل فونت دلخواه از گوشی (.ttf / .otf)",
                        icon = Icons.Default.FontDownload,
                        containerColor = SkyBluePrimary,
                        testTag = "import_custom_font_button",
                        onClick = { fontPickerLauncher.launch(arrayOf("*/*")) }
                    )

                    Spacer(Modifier.height(4.dp))
                    Text(
                        if (isEn) "Font Scale: ${(settings.textScale * 100).roundToInt()}%"
                        else "اندازه متن کل برنامه: ${(settings.textScale * 100).roundToInt()}%",
                        color = Color.White,
                        fontSize = 12.sp
                    )
                    Slider(
                        value = settings.textScale,
                        onValueChange = { vm.setTextScale(it) },
                        valueRange = 0.85f..1.35f,
                        colors = SliderDefaults.colors(thumbColor = GoldAccent, activeTrackColor = GoldAccent)
                    )
                }
            }
        }

        // Section 3: Audio, 21 Tracks in 5 Genres, 8 SFX Packs, Live 0-100% Sliders (never hidden!), Mute/Unmute & Haptics
        if (activeCategory == SettingsCategory.AUDIO) {
            item {
                AccordionSettingsCard(
                    title = if (isEn) "Sound, 21 Music Tracks, 8 SFX Packs & Haptics" else "موتور صوتی، ۲۱ موزیک، ۸ پک افکت و لرزش",
                    icon = Icons.Default.MusicNote,
                    expanded = expandAudio,
                    onToggle = { expandAudio = !expandAudio; vm.playTap() }
                ) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(if (isEn) "Background Music" else "موسیقی پس‌زمینه باشگاه", color = Color.White, fontWeight = FontWeight.Bold)
                        Switch(checked = settings.musicEnabled, onCheckedChange = { vm.setMusicEnabled(it) })
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(if (isEn) "Sound Effects (SFX)" else "افکت‌های صوتی دکمه‌ها", color = Color.White, fontWeight = FontWeight.Bold)
                        Switch(checked = settings.sfxEnabled, onCheckedChange = { vm.setSfxEnabled(it) })
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Beveled3DButton(
                            text = if (isEn) "Mute All" else "بی‌صدا فوری",
                            icon = Icons.Default.VolumeOff,
                            containerColor = HeartCrimson,
                            modifier = Modifier.weight(1f),
                            testTag = "mute_all_audio_button",
                            onClick = { vm.setMusicEnabled(false); vm.setSfxEnabled(false) }
                        )
                        Beveled3DButton(
                            text = if (isEn) "Unmute All" else "وصل صدای کامل",
                            icon = Icons.Default.VolumeUp,
                            containerColor = EmeraldSuccess,
                            contentColor = Color(0xFF032312),
                            modifier = Modifier.weight(1f),
                            testTag = "unmute_all_audio_button",
                            onClick = { vm.setMusicEnabled(true); vm.setSfxEnabled(true) }
                        )
                    }

                    Spacer(Modifier.height(6.dp))
                    // Always visible 0-100% live sliders (even when muted)
                    Text(
                        if (isEn) "Music Volume: ${(settings.musicVolume * 100).roundToInt()}%"
                        else "ولوم زنده موسیقی: ${(settings.musicVolume * 100).roundToInt()}%",
                        color = GoldAccent,
                        fontSize = 12.sp
                    )
                    Slider(
                        value = settings.musicVolume,
                        onValueChange = { vm.setMusicVolume(it) },
                        valueRange = 0f..1f,
                        colors = SliderDefaults.colors(thumbColor = GoldAccent, activeTrackColor = GoldAccent)
                    )
                    Text(
                        if (isEn) "SFX Volume: ${(settings.sfxVolume * 100).roundToInt()}%"
                        else "ولوم زنده افکت صوتی: ${(settings.sfxVolume * 100).roundToInt()}%",
                        color = GoldAccent,
                        fontSize = 12.sp
                    )
                    Slider(
                        value = settings.sfxVolume,
                        onValueChange = { vm.setSfxVolume(it) },
                        valueRange = 0f..1f,
                        colors = SliderDefaults.colors(thumbColor = EmeraldSuccess, activeTrackColor = EmeraldSuccess)
                    )

                    Text(if (isEn) "5 Music Genres & 21 Tracks" else "۵ سبک موسیقی و ۲۱ قطعه", color = GoldAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(MusicGenre.entries) { g ->
                            FilterChip(
                                selected = settings.musicGenre == g,
                                onClick = { vm.setMusicTrack(g, settings.musicTrackId) },
                                label = { Text(if (isEn) g.labelEn else g.labelFa, fontSize = 11.sp) }
                            )
                        }
                    }
                    val genreTracks = ExerciseCatalog.musicTracks.filter { it.genre == settings.musicGenre }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(genreTracks) { t ->
                            FilterChip(
                                selected = settings.musicTrackId == t.id,
                                onClick = { vm.setMusicTrack(t.genre, t.id) },
                                label = { Text("${if (isEn) t.titleEn else t.titleFa} (${t.bpm} BPM)", fontSize = 11.sp) }
                            )
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    Text(if (isEn) "8 Sound Effect Packs" else "۸ پک افکت صوتی", color = GoldAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(SfxPack.entries) { p ->
                            FilterChip(
                                selected = settings.sfxPack == p,
                                onClick = { vm.setSfxPack(p) },
                                label = { Text(if (isEn) p.labelEn else p.labelFa, fontSize = 11.sp) }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(
                            "تپ" to SoundAndTtsEngine.SfxKind.TAP,
                            "سکه" to SoundAndTtsEngine.SfxKind.COIN,
                            "پیروزی" to SoundAndTtsEngine.SfxKind.VICTORY,
                            "تایمر" to SoundAndTtsEngine.SfxKind.TIMER
                        ).forEach { (lbl, kind) ->
                            FilterChip(
                                selected = false,
                                onClick = { vm.soundEngine.playSfx(settings.sfxPack, settings.sfxVolume, true, kind) },
                                leadingIcon = { Icon(Icons.Default.GraphicEq, contentDescription = null, modifier = Modifier.size(14.dp)) },
                                label = { Text("تست $lbl", fontSize = 10.sp) }
                            )
                        }
                    }

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(if (isEn) "Haptic Vibration Feedback" else "بازخورد لرزشی لمس (Haptics)", color = Color.White, fontSize = 12.sp)
                        Switch(checked = settings.hapticsEnabled, onCheckedChange = { vm.setHaptics(it) })
                    }
                }
            }
        }

        // Section 4: Speed, Battery & 3D Graphics Toggle
        if (activeCategory == SettingsCategory.SPEED_BATTERY) {
            item {
                AccordionSettingsCard(
                    title = if (isEn) "Speed, 3D Depth, Motion & Battery Saver" else "سرعت اجرا، حالت سه‌بعدی و صرفه‌جویی باتری",
                    icon = Icons.Default.Speed,
                    expanded = expandSpeed,
                    onToggle = { expandSpeed = !expandSpeed; vm.playTap() }
                ) {
                    Text(if (isEn) "App Animation Speed" else "سرعت اجرای انیمیشن‌ها", color = GoldAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AppSpeedLevel.entries.forEach { sp ->
                            FilterChip(
                                selected = settings.speedLevel == sp,
                                onClick = { vm.setSpeedLevel(sp) },
                                label = { Text(if (isEn) sp.labelEn else sp.labelFa, fontSize = 11.sp) }
                            )
                        }
                    }
                    Text(if (isEn) "Animation Density" else "تراکم انیمیشن‌ها", color = GoldAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AnimationLevel.entries.forEach { al ->
                            FilterChip(
                                selected = settings.animationLevel == al,
                                onClick = { vm.setAnimationLevel(al) },
                                label = { Text(if (isEn) al.labelEn else al.labelFa, fontSize = 11.sp) }
                            )
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(if (isEn) "3D Beveled UI Depth" else "حالت برجسته و سه‌بعدی کارت‌ها", color = Color.White)
                        Switch(checked = settings.is3DEnabled, onCheckedChange = { vm.set3DEnabled(it) })
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(if (isEn) "High Quality Graphics" else "گرافیک و شیدر باکیفیت بالا", color = Color.White)
                        Switch(checked = settings.highQualityGraphics, onCheckedChange = { vm.setHighQualityGraphics(it) })
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.BatteryChargingFull, contentDescription = null, tint = EmeraldSuccess)
                            Spacer(Modifier.width(6.dp))
                            Text(if (isEn) "Smart Battery Saver" else "ذخیره هوشمند باتری", color = Color.White)
                        }
                        Switch(checked = settings.smartBatterySaver, onCheckedChange = { vm.setSmartBatterySaver(it) })
                    }
                }
            }
        }

        // Section 5: 3-Mode Language & Notifications
        if (activeCategory == SettingsCategory.LANGUAGE_ALERTS) {
            item {
                AccordionSettingsCard(
                    title = if (isEn) "3-Mode Language & Daily Notifications" else "زبان سه‌حالته و یادآورهای هوشمند",
                    icon = Icons.Default.Language,
                    expanded = expandLang,
                    onToggle = { expandLang = !expandLang; vm.playTap() }
                ) {
                    Text(if (isEn) "UI Language & Tone (Instant Switch)" else "انتخاب زبان و لحن رابط کاربری (تغییر آنی بدون ری‌استارت)", color = GoldAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AppLanguage.entries.forEach { lang ->
                            FilterChip(
                                selected = settings.language == lang,
                                onClick = { vm.setLanguage(lang); vm.playTap() },
                                label = { Text(if (isEn) lang.labelEn else lang.labelFa, fontSize = 11.sp) },
                                modifier = Modifier.testTag("lang_${lang.name.lowercase()}")
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(if (isEn) "Daily Gym Reminders" else "یادآور روزانه ساعت تمرین", color = Color.White)
                        Switch(
                            checked = settings.notificationsEnabled,
                            onCheckedChange = {
                                vm.setNotificationSchedule(it, settings.workoutReminderHour, settings.workoutReminderMinute, settings.mealReminderEnabled)
                            }
                        )
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(if (isEn) "Meal & Hydration Reminders" else "یادآور تغذیه و پروتئین", color = Color.White)
                        Switch(
                            checked = settings.mealReminderEnabled,
                            onCheckedChange = {
                                vm.setNotificationSchedule(settings.notificationsEnabled, settings.workoutReminderHour, settings.workoutReminderMinute, it)
                            }
                        )
                    }
                    Text(
                        if (isEn) "Reminder Hour: ${settings.workoutReminderHour}:30"
                        else "ساعت یادآور روزانه: ${settings.workoutReminderHour.toLocalizedString(settings.language)}:۳۰",
                        color = GoldAccent,
                        fontSize = 12.sp
                    )
                    Slider(
                        value = settings.workoutReminderHour.toFloat(),
                        onValueChange = {
                            vm.setNotificationSchedule(settings.notificationsEnabled, it.roundToInt(), 30, settings.mealReminderEnabled)
                        },
                        valueRange = 6f..22f,
                        colors = SliderDefaults.colors(thumbColor = GoldAccent, activeTrackColor = GoldAccent)
                    )
                    Beveled3DButton(
                        text = if (isEn) "Test Notification Now" else "ارسال ناتیفیکشن آزمایشی همین الان",
                        icon = Icons.Default.NotificationsActive,
                        containerColor = QuizBluePrimary,
                        testTag = "settings_test_notif_button",
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                            ) {
                                notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                GymNotificationHelper.showNow(
                                    context,
                                    "یادآور آماده باش باشگاه چی!",
                                    "قهرمان، زمان تمرین و ثبت وعده‌های امروز رسیده است."
                                )
                            }
                        }
                    )
                }
            }
        }

        // Section 6: Delta Updates, Backup, Share & Reset
        if (activeCategory == SettingsCategory.BACKUP_UPDATES) {
            item {
                AccordionSettingsCard(
                    title = if (isEn) "Delta Updates, Backup, Quick Share & Reset" else "آپدیت کم‌حجم تفاضلی، پشتیبان و بازنشانی",
                    icon = Icons.Default.SystemUpdate,
                    expanded = expandShare,
                    onToggle = { expandShare = !expandShare; vm.playTap() }
                ) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            if (isEn) "Immediate Update Mode (Default: Flexible Delta)" else "آپدیت فوری (پیش‌فرض: دانلود پس‌زمینه تفاضلی)",
                            color = Color.White,
                            fontSize = 12.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(checked = settings.preferImmediateUpdate, onCheckedChange = { vm.setPreferImmediateUpdate(it) })
                    }
                    Text(
                        text = if (isEn) deltaUpdateState.statusDetailEn else deltaUpdateState.statusDetailFa,
                        color = GoldAccent,
                        fontSize = 11.sp
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Beveled3DButton(
                            text = if (isEn) "Check Delta Update" else "بررسی آپدیت تفاضلی",
                            icon = Icons.Default.SystemUpdate,
                            containerColor = QuizBluePrimary,
                            modifier = Modifier.weight(1f),
                            testTag = "settings_check_delta_button",
                            onClick = { vm.checkForDeltaUpdates() }
                        )
                        Beveled3DButton(
                            text = if (isEn) "Quick Share APK" else "ارسال APK کم‌حجم",
                            icon = Icons.Default.Share,
                            containerColor = SkyBluePrimary,
                            modifier = Modifier.weight(1f),
                            testTag = "settings_share_apk_button",
                            onClick = { vm.shareCompactApk() }
                        )
                    }
                    if (deltaUpdateState.phase == DeltaUpdatePhase.AVAILABLE) {
                        Spacer(Modifier.height(6.dp))
                        Beveled3DButton(
                            text = if (isEn) "Install Play Delta Patch" else "شروع دریافت پچ تفاضلی",
                            icon = Icons.Default.CloudDownload,
                            containerColor = EnergyOrange,
                            contentColor = Color(0xFF1A0E00),
                            onClick = { vm.launchDeltaUpdate(settingsUpdateLauncher) }
                        )
                    } else if (deltaUpdateState.phase == DeltaUpdatePhase.DOWNLOADED) {
                        Spacer(Modifier.height(6.dp))
                        Beveled3DButton(
                            text = if (isEn) "Complete & Restart" else "تکمیل نصب آپدیت",
                            icon = Icons.Default.RestartAlt,
                            containerColor = EmeraldSuccess,
                            contentColor = Color(0xFF032312),
                            onClick = { vm.completeDeltaUpdate() }
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (vm.isSignedIn) {
                            if (isEn) "Cloud Account: Signed in (${vm.googleEmail ?: "Google"}) • Backup includes Workouts, Meals & Supplements"
                            else "وضعیت حساب ابری: متصل به گوگل (${vm.googleEmail ?: "حساب شخصی"}) • خروجی شامل تمرین، تغذیه و مکمل"
                        } else {
                            if (isEn) "Account: Offline Mode • Export saves Workouts, Diet & Supplements cleanly"
                            else "حالت آفلاین فعال: بدون نیاز به ورود! خروجی پشتیبان شامل تمرین، رژیم غذایی و مکمل‌هاست."
                        },
                        color = EmeraldSuccess,
                        fontSize = 11.sp
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Beveled3DButton(
                            text = if (isEn) "Profile & Cloud Sync" else "حساب گوگل در پروفایل",
                            icon = Icons.Default.Person,
                            containerColor = QuizBluePrimary,
                            modifier = Modifier.weight(1f),
                            testTag = "settings_open_profile_sync_button",
                            onClick = { vm.navigateTo(AppDestination.PROFILE) }
                        )
                        Beveled3DButton(
                            text = if (isEn) "Export & Share Backup" else "خروجی پشتیبان",
                            icon = Icons.Default.Share,
                            containerColor = EmeraldSuccess,
                            contentColor = Color(0xFF032312),
                            modifier = Modifier.weight(1f),
                            testTag = "export_backup_button",
                            onClick = { vm.exportBackupAndShare() }
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Beveled3DButton(
                        text = if (isEn) "Reset All Preferences" else "بازنشانی کامل تنظیمات",
                        icon = Icons.Default.RestartAlt,
                        containerColor = HeartCrimson,
                        testTag = "reset_settings_button",
                        onClick = { showResetConfirm = true }
                    )
                }
            }
        }
    }
}

@Composable
private fun AccordionSettingsCard(
    title: String,
    icon: ImageVector,
    expanded: Boolean,
    onToggle: () -> Unit,
    content: @Composable () -> Unit
) {
    Beveled3DCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggle),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(icon, contentDescription = null, tint = GoldAccent)
                Spacer(Modifier.width(8.dp))
                Text(title, color = Color.White, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }
            Icon(
                imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = if (expanded) "بستن" else "باز کردن",
                tint = GoldAccent
            )
        }
        AnimatedVisibility(visible = expanded) {
            Column(modifier = Modifier.fillMaxWidth().padding(top = 10.dp)) {
                content()
            }
        }
    }
}
