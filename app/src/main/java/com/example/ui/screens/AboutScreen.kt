package com.example.ui.screens

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.NewReleases
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.StarRate
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.data.catalog.ExerciseCatalog
import com.example.data.model.AppLanguage
import com.example.data.model.SettingsCategory
import com.example.data.preferences.AppSettingsState
import com.example.system.DeltaUpdatePhase
import com.example.system.DeltaUpdateUiState
import com.example.ui.components.Beveled3DButton
import com.example.ui.components.Beveled3DCard
import com.example.ui.components.SectionTopHeader
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.EnergyOrange
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.QuizBlueLip
import com.example.ui.theme.QuizBluePrimary
import com.example.ui.theme.SkyBluePrimary
import com.example.util.toLocalizedString
import com.example.viewmodel.AiResponseState
import com.example.viewmodel.GymViewModel

@Composable
fun AboutScreen(
    vm: GymViewModel,
    settings: AppSettingsState,
    latestGitHubTag: String,
    deltaUpdateState: DeltaUpdateUiState,
    aiState: AiResponseState,
    contentPaddingBottom: PaddingValues = PaddingValues(0.dp)
) {
    val context = LocalContext.current
    val isEn = settings.language == AppLanguage.EN

    val updateLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            vm.showToast(if (isEn) "Delta update started." else "فرآیند آپدیت تفاضلی آغاز شد.")
        } else {
            vm.showToast(if (isEn) "Update prompt dismissed." else "پنجره آپدیت بسته شد.")
        }
    }

    var showRulesDialog by remember { mutableStateOf(false) }
    var showPromoDialog by remember { mutableStateOf(false) }
    var showFaqDialog by remember { mutableStateOf(false) }
    var promoInput by remember { mutableStateOf("") }

    var expandPermissions by remember { mutableStateOf(false) }
    var expandFeatures by remember { mutableStateOf(false) }
    var expandChangelog by remember { mutableStateOf(true) }

    fun openExternalUrl(url: String) {
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.onFailure {
            vm.showToast("مرورگر برای باز کردن لینک پیدا نشد.")
        }
    }

    if (showRulesDialog) {
        AlertDialog(
            onDismissRequest = { showRulesDialog = false },
            containerColor = Color(0xFF0B2545),
            title = { Text(if (isEn) "Rules & Medical Disclaimer" else "قوانین و راهنمای سلامت", color = GoldAccent, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "۱. برنامه‌های استخراج‌شده از PDF و توصیه‌های هوش مصنوعی جنبه کمک‌آموزشی ورزشی دارند و جایگزین پزشک یا فیزیوتراپ نیستند.\n" +
                        "۲. تمام تمرین‌ها، وعده‌ها و سوابق شما به صورت پیش‌فرض و بدون نیاز به ورود اجباری در حافظه آفلاین دستگاه ذخیره می‌شود و در صورت ورود اختیاری با گوگل در تب پروفایل، خودکار به فضای ابری منتقل می‌گردد.\n" +
                        "۳. برنامه فاقد هرگونه SDK تبلیغاتی است و حریم خصوصی شما کاملاً رعایت می‌گردد.",
                    color = Color.White,
                    style = MaterialTheme.typography.bodySmall
                )
            },
            confirmButton = {
                TextButton(onClick = { showRulesDialog = false }) { Text("متوجه شدم", color = GoldAccent) }
            }
        )
    }

    if (showPromoDialog) {
        AlertDialog(
            onDismissRequest = { showPromoDialog = false },
            containerColor = Color(0xFF0B2545),
            title = { Text(if (isEn) "Redeem Promo Code" else "دریافت جایزه با کد هدیه", color = GoldAccent, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "کدهای فعال نسخه ۱۰:\nnew  •  bashgah  •  gold100  •  coffee10  •  vipfit",
                        color = EmeraldSuccess,
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = promoInput,
                        onValueChange = { promoInput = it },
                        label = { Text("کد را وارد کنید", color = Color.White.copy(alpha = 0.8f)) },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.redeemPromoCode(promoInput)
                    promoInput = ""
                    showPromoDialog = false
                }) { Text("ثبت کد", color = GoldAccent, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showPromoDialog = false }) { Text("بستن", color = Color.White) }
            }
        )
    }

    if (showFaqDialog) {
        AlertDialog(
            onDismissRequest = { showFaqDialog = false },
            containerColor = Color(0xFF0B2545),
            title = { Text("سوالات متداول (FAQ)", color = GoldAccent, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "• چیدمان جدید نسخه ۱۰ چطور کار می‌کند؟ با الهام از طراحی ساده بدون تب، تمام نوارهای تب پایین و بالا حذف شده‌اند و همه بخش‌ها از صفحه اصلی مرتب قابل دسترسی هستند؛ بالای هر بخش نیز دکمه چرخ‌دنده (⚙) برای تنظیمات اختصاصی همان بخش قرار دارد.\n" +
                        "• خطای App Check در اسکن PDF چطور برطرف شده؟ سیستم App Check در محیط شبیه‌ساز از توکن دیباگ و روی گوشی‌های واقعی از تایید امنیتی reCAPTCHA Enterprise (با بازیابی خودکار پس از وصل VPN/اینترنت) استفاده می‌کند.\n" +
                        "• تفکیک خودکار PDF و عکس چطور کار می‌کند؟ هوش مصنوعی تاریخ برنامه، نام، سن، وزن و قد را استخراج کرده و هم‌زمان روزهای تمرین، وعده‌های غذایی و مکمل‌ها/داروها را هرکدام در بخش اختصاصی خود ذخیره می‌کند.\n" +
                        "• کالری حرکات و غذاها از کجا محاسبه می‌شود؟ کالری‌سوزی حرکات طبق جدول علمی Compendium of Physical Activities (ضریب MET × وزن × مدت) و کالری غذاها طبق جدول USDA FoodData Central برآورد می‌شود.\n" +
                        "• چرا شماره نسخه برنامه با اعداد طبیعی است؟ برای سادگی و خوانایی بیشتر، نسخه‌های برنامه با اعداد طبیعی (۸، ۹، ۱۰...) شماره‌گذاری می‌شوند.",
                    color = Color.White,
                    style = MaterialTheme.typography.bodySmall
                )
            },
            confirmButton = {
                TextButton(onClick = { showFaqDialog = false }) { Text("بستن", color = GoldAccent) }
            }
        )
    }

    val dpi = context.resources.displayMetrics.densityDpi
    val abi = Build.SUPPORTED_ABIS.firstOrNull() ?: "arm64-v8a"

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
                title = if (isEn) "About & Delta Updates" else "درباره ما و آپدیت تفاضلی",
                subtitle = if (isEn) "Version ${BuildConfig.VERSION_NAME} • No-tabs organized menu" else "نسخه ${BuildConfig.VERSION_NAME} • منوی یکپارچه بدون تب",
                onBack = { vm.navigateBack() },
                onOpenSettings = { vm.openSettingsCategory(SettingsCategory.BACKUP_UPDATES) },
                settingsContentDesc = "تنظیمات آپدیت و پشتیبان",
                settingsTestTag = "about_settings_button"
            )
        }
        // 1. Developer Identity, Links, Live GitHub Tag & Rate Button
        item {
            Beveled3DCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = GoldAccent)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "باشگاه چی (BashgahChi) v${BuildConfig.VERSION_NAME}",
                        color = GoldAccent,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (isEn) {
                        "Native Kotlin + Jetpack Compose Gym Companion • Version ${BuildConfig.VERSION_NAME} • Latest GitHub Tag: $latestGitHubTag"
                    } else {
                        "دستیار بومی بدنسازی و تغذیه • نسخه ${BuildConfig.VERSION_NAME.toIntOrNull()?.toLocalizedString(settings.language) ?: BuildConfig.VERSION_NAME} (عدد طبیعی) • آخرین تگ گیت‌هاب: $latestGitHubTag"
                    },
                    color = Color.White.copy(alpha = 0.9f),
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Beveled3DButton(
                        text = if (isEn) "Rate App ★" else "ثبت امتیاز و نظر ★",
                        icon = Icons.Default.StarRate,
                        containerColor = GoldAccent,
                        lipColor = Color(0xFF9E7B00),
                        contentColor = Color(0xFF1F1600),
                        modifier = Modifier.weight(1f),
                        testTag = "rate_app_button",
                        onClick = {
                            openExternalUrl("https://play.google.com/store/apps/details?id=${context.packageName}")
                        }
                    )
                    Beveled3DButton(
                        text = if (isEn) "Share App" else "ارسال نسخه برای دوستان",
                        icon = Icons.Default.Share,
                        containerColor = EmeraldSuccess,
                        contentColor = Color(0xFF032312),
                        modifier = Modifier.weight(1f),
                        testTag = "share_app_about_button",
                        onClick = {
                            vm.healthPdfManager.shareTextOrExport(
                                "باشگاه چی v${BuildConfig.VERSION_NAME}",
                                "اپلیکیشن هوشمند بدنسازی باشگاه چی (اسکن PDF و عکس برنامه، کالری‌شمار و مکمل، عکس و فیلم حرکات و مربی AI) - نسخه ${BuildConfig.VERSION_NAME}"
                            )
                        }
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Beveled3DButton(
                        text = "GitHub",
                        containerColor = Color(0xFF24292E),
                        lipColor = Color(0xFF121518),
                        modifier = Modifier.weight(1f),
                        onClick = {
                            vm.checkVpnAndGitHub()
                            openExternalUrl("https://github.com/google-gemini/cookbook")
                        }
                    )
                    Beveled3DButton(
                        text = "CafeBazaar",
                        containerColor = EmeraldSuccess,
                        contentColor = Color(0xFF042414),
                        modifier = Modifier.weight(1f),
                        onClick = { openExternalUrl("https://cafebazaar.ir/app/${context.packageName}") }
                    )
                    Beveled3DButton(
                        text = "Google Play",
                        containerColor = SkyBluePrimary,
                        modifier = Modifier.weight(1f),
                        onClick = { openExternalUrl("https://play.google.com/store/apps/details?id=${context.packageName}") }
                    )
                }
            }
        }

        // 2. 3D Quiz-Blue Action Buttons: Rules, Promo Codes, FAQ
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Beveled3DButton(
                    text = if (isEn) "Rules" else "قوانین",
                    icon = Icons.Default.Gavel,
                    containerColor = QuizBluePrimary,
                    lipColor = QuizBlueLip,
                    modifier = Modifier.weight(1f),
                    testTag = "about_rules_button",
                    onClick = { showRulesDialog = true }
                )
                Beveled3DButton(
                    text = if (isEn) "Promo Code" else "کد جایزه",
                    icon = Icons.Default.CardGiftcard,
                    containerColor = EnergyOrange,
                    lipColor = Color(0xFF995100),
                    contentColor = Color(0xFF1C0D00),
                    modifier = Modifier.weight(1f),
                    testTag = "about_promo_button",
                    onClick = { showPromoDialog = true }
                )
                Beveled3DButton(
                    text = if (isEn) "FAQ" else "سوالات متداول",
                    icon = Icons.Default.Help,
                    containerColor = QuizBluePrimary,
                    lipColor = QuizBlueLip,
                    modifier = Modifier.weight(1f),
                    testTag = "about_faq_button",
                    onClick = { showFaqDialog = true }
                )
            }
        }

        // 3. Play Store Delta Update & AAB Split Diagnostics Card
        item {
            Beveled3DCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.SystemUpdate, contentDescription = null, tint = EmeraldSuccess)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isEn) "Play Delta Update & R8 Shrink Studio" else "آپدیت کم‌حجم تفاضلی (Play Delta Patch) و AAB Split",
                        color = GoldAccent,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (isEn) {
                        "• Version: ${BuildConfig.VERSION_NAME} (Code ${BuildConfig.VERSION_CODE}) • Installed size: ${"%.1f".format(deltaUpdateState.installedApkSizeMb)} MB\n" +
                            "• ABI Split: $abi | DPI Split: ${dpi}dpi | Active Splits: ${deltaUpdateState.splitCount}\n" +
                            "• R8 Code + Resource Shrink: Enabled | Language Split: Disabled (Instant Switch)\n" +
                            "• Status: ${deltaUpdateState.statusDetailEn}"
                    } else {
                        "• نسخه فعلی: ${BuildConfig.VERSION_NAME} (کد ${BuildConfig.VERSION_CODE}) • حجم نصب فعلی: ${"%.1f".format(deltaUpdateState.installedApkSizeMb)} مگابایت\n" +
                            "• معماری (ABI Split): $abi  |  تراکم (DPI Split): ${dpi}dpi  |  تعداد Split: ${deltaUpdateState.splitCount}\n" +
                            "• فشرده‌سازی R8 + حذف منابع بلااستفاده: فعال  |  تقسیم‌بندی زبان: غیرفعال\n" +
                            "• وضعیت: ${deltaUpdateState.statusDetailFa}"
                    },
                    color = Color.White.copy(alpha = 0.92f),
                    style = MaterialTheme.typography.bodySmall
                )
                if (deltaUpdateState.phase == DeltaUpdatePhase.DOWNLOADING) {
                    Spacer(Modifier.height(8.dp))
                    val prog = if (deltaUpdateState.totalBytesToDownload > 0L) {
                        (deltaUpdateState.bytesDownloaded.toFloat() / deltaUpdateState.totalBytesToDownload).coerceIn(0f, 1f)
                    } else 0f
                    LinearProgressIndicator(
                        progress = { prog },
                        color = EmeraldSuccess,
                        trackColor = Color.White.copy(alpha = 0.16f),
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp))
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Beveled3DButton(
                        text = if (isEn) "Check Delta Update" else "بررسی پچ تفاضلی",
                        icon = Icons.Default.SystemUpdate,
                        containerColor = QuizBluePrimary,
                        lipColor = QuizBlueLip,
                        modifier = Modifier.weight(1f),
                        testTag = "check_delta_update_button",
                        onClick = { vm.checkForDeltaUpdates() }
                    )
                    Beveled3DButton(
                        text = if (isEn) "Quick Share APK" else "ارسال APK کم‌حجم",
                        icon = Icons.Default.Share,
                        containerColor = EmeraldSuccess,
                        contentColor = Color(0xFF032312),
                        modifier = Modifier.weight(1f),
                        testTag = "quick_share_apk_button",
                        onClick = { vm.shareCompactApk() }
                    )
                }
                if (deltaUpdateState.phase == DeltaUpdatePhase.AVAILABLE) {
                    Spacer(Modifier.height(8.dp))
                    Beveled3DButton(
                        text = if (isEn) "Download Play Delta Patch" else "دریافت آپدیت کم‌حجم از گوگل‌پلی",
                        icon = Icons.Default.CloudDownload,
                        containerColor = EnergyOrange,
                        contentColor = Color(0xFF1A0E00),
                        testTag = "launch_delta_update_button",
                        onClick = { vm.launchDeltaUpdate(updateLauncher) }
                    )
                } else if (deltaUpdateState.phase == DeltaUpdatePhase.DOWNLOADED) {
                    Spacer(Modifier.height(8.dp))
                    Beveled3DButton(
                        text = if (isEn) "Complete Update & Restart" else "تکمیل نصب پچ و راه‌اندازی مجدد",
                        icon = Icons.Default.RestartAlt,
                        containerColor = EmeraldSuccess,
                        contentColor = Color(0xFF032312),
                        testTag = "complete_delta_update_button",
                        onClick = { vm.completeDeltaUpdate() }
                    )
                } else if (deltaUpdateState.phase == DeltaUpdatePhase.UNAVAILABLE_SIDELOAD) {
                    Spacer(Modifier.height(8.dp))
                    Beveled3DButton(
                        text = if (isEn) "Open Play Store Updates" else "بررسی صفحه گوگل‌پلی برنامه",
                        icon = Icons.Default.SystemUpdate,
                        containerColor = SkyBluePrimary,
                        testTag = "open_play_updates_button",
                        onClick = { vm.openPlayStoreUpdates() }
                    )
                }
            }
        }

        // 4. Supporter Coffee Card
        item {
            Beveled3DCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Coffee, contentDescription = null, tint = Color(0xFFFFCA80))
                    Spacer(Modifier.width(8.dp))
                    Text(if (isEn) "Support BashgahChi" else "حمایت از باشگاه چی (یک فنجان قهوه)", color = GoldAccent, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "باشگاه چی بدون هیچ تبلیغ مزاحم ساخته شده تا روی تمرین و سلامت تمرکز کنید. هر امتیاز و بازخورد ۵ ستاره، انرژی توسعه نسخه‌های بعدی است!",
                    color = Color.White.copy(alpha = 0.88f),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        // 5. Permissions Transparency Accordion
        item {
            Beveled3DCard {
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { expandPermissions = !expandPermissions },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Security, contentDescription = null, tint = EmeraldSuccess)
                        Spacer(Modifier.width(8.dp))
                        Text("شفافیت دسترسی‌ها و حریم خصوصی گوگل‌پلی", color = GoldAccent, fontWeight = FontWeight.Bold)
                    }
                    Icon(if (expandPermissions) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = null, tint = GoldAccent)
                }
                AnimatedVisibility(visible = expandPermissions) {
                    Column(Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("• INTERNET: ارتباط با Firebase، جمینای و چت‌جی‌پی‌تی", color = Color.White, fontSize = 12.sp)
                        Text("• POST_NOTIFICATIONS: ارسال یادآور تمرین و تایمر استراحت", color = Color.White, fontSize = 12.sp)
                        Text("• ACTIVITY_RECOGNITION: خواندن گام‌شمار سخت‌افزاری دستگاه", color = Color.White, fontSize = 12.sp)
                        Text("• VIBRATE: بازخورد لمسی دکمه‌ها و پایان تایمر", color = Color.White, fontSize = 12.sp)
                        Text("• Photo Picker & SAF: انتخاب بدون مجوز عکس گالری و فایل PDF/فونت", color = EmeraldSuccess, fontSize = 12.sp)
                    }
                }
            }
        }

        // 6. 16 Key Features Accordion
        item {
            Beveled3DCard {
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { expandFeatures = !expandFeatures },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldSuccess)
                        Spacer(Modifier.width(8.dp))
                        Text("۱۶ قابلیت کلیدی باشگاه چی", color = GoldAccent, fontWeight = FontWeight.Bold)
                    }
                    Icon(if (expandFeatures) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = null, tint = GoldAccent)
                }
                AnimatedVisibility(visible = expandFeatures) {
                    Column(Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        ExerciseCatalog.sixteenKeyFeatures.forEach { (title, desc) ->
                            Column {
                                Text(title, color = GoldAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text(desc, color = Color.White.copy(alpha = 0.88f), fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }

        // 7. 10-Category Changelog & AI Summarizer / Next Version Predictor
        item {
            Beveled3DCard {
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { expandChangelog = !expandChangelog },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.History, contentDescription = null, tint = GoldAccent)
                        Spacer(Modifier.width(8.dp))
                        Text("تغییرات ۱۰گانه تا نسخه ۱۰ و پیش‌بینی نسخه بعد", color = GoldAccent, fontWeight = FontWeight.Bold)
                    }
                    Icon(if (expandChangelog) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = null, tint = GoldAccent)
                }
                AnimatedVisibility(visible = expandChangelog) {
                    Column(Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        ExerciseCatalog.changelogCategories.forEach { (title, desc) ->
                            Column {
                                Text(title, color = EmeraldSuccess, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text(desc, color = Color.White.copy(alpha = 0.88f), fontSize = 11.sp)
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Beveled3DButton(
                                text = "خلاصه تغییرات با AI",
                                icon = Icons.Default.AutoAwesome,
                                containerColor = QuizBluePrimary,
                                modifier = Modifier.weight(1f),
                                testTag = "ai_changelog_summary_button",
                                onClick = {
                                    vm.askAi("تغییرات نسخه ۱۰ اپلیکیشن باشگاه چی (حذف کامل نوار تب‌ها، منوی اصلی یکپارچه و مرتب، قرارگیری تنظیمات اختصاصی داخل هر بخش، حفظ تفکیک هوشمند PDF و عکس و پایداری App Check روی گوشی‌های واقعی) را در ۳ جمله انگیزشی خلاصه کن.")
                                }
                            )
                            Beveled3DButton(
                                text = "پیش‌بینی نسخه ۱۱",
                                icon = Icons.Default.NewReleases,
                                containerColor = SkyBluePrimary,
                                modifier = Modifier.weight(1f),
                                testTag = "ai_next_version_button",
                                onClick = {
                                    vm.askAi("بر اساس قابلیت‌های نسخه ۱۰ باشگاه چی، ۳ قابلیت هیجان‌انگیز برای نسخه ۱۱ آینده این اپ بدنسازی پیشنهاد بده.")
                                }
                            )
                        }
                        if (aiState is AiResponseState.Loading) {
                            CircularProgressIndicator(color = GoldAccent, modifier = Modifier.size(24.dp))
                        } else if (aiState is AiResponseState.Success) {
                            Text(aiState.text, color = Color.White.copy(alpha = 0.92f), style = MaterialTheme.typography.bodySmall)
                        } else if (aiState is AiResponseState.Error) {
                            Text(aiState.message, color = Color(0xFFFF8A80), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}
