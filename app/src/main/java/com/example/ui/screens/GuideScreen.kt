package com.example.ui.screens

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.SettingsCategory
import com.example.data.preferences.AppSettingsState
import com.example.ui.components.Beveled3DButton
import com.example.ui.components.Beveled3DCard
import com.example.ui.components.SectionTopHeader
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.QuizBlueLip
import com.example.ui.theme.QuizBluePrimary
import com.example.util.SmartConverters
import com.example.viewmodel.AiResponseState
import com.example.viewmodel.GymViewModel

@Composable
fun GuideScreen(
    vm: GymViewModel,
    settings: AppSettingsState,
    aiState: AiResponseState,
    contentPaddingBottom: PaddingValues = PaddingValues(0.dp)
) {
    val isEn = settings.language == AppLanguage.EN

    var expandWorkflow by remember { mutableStateOf(true) }
    var expandNutrition by remember { mutableStateOf(false) }
    var expandPdfHealth by remember { mutableStateOf(false) }
    var expandTools by remember { mutableStateOf(true) }
    var showGuideSettings by remember { mutableStateOf(false) }

    var converterInput by remember { mutableStateOf("") }
    var converterMode by remember { mutableIntStateOf(0) } // 0: Finglish->Fa, 1: Fa->Finglish, 2: Reverse
    var rmWeight by remember { mutableStateOf("80") }
    var rmReps by remember { mutableStateOf("8") }
    var aiQuestion by remember { mutableStateOf("") }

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
                title = if (isEn) "Guide, 1RM & Tools" else "راهنما، مبدل و ابزارها",
                subtitle = if (isEn) "Version 11 • All guides on one organized page" else "نسخه ۱۱ • همه راهنماها و ابزارها بدون تب",
                onBack = { vm.navigateBack() },
                onOpenSettings = { vm.playTap(); showGuideSettings = true },
                settingsContentDesc = "تنظیمات گوینده و مربی هوشمند",
                settingsTestTag = "guide_settings_button"
            )
        }

        // 1. Workflow Accordion (No horizontal tabs!)
        item {
            GuideAccordionCard(
                title = if (isEn) "Complete BashgahChi Version 11 Workflow" else "راهنمای کامل کار با باشگاه چی (نسخه ۱۱)",
                icon = Icons.Default.FitnessCenter,
                expanded = expandWorkflow,
                onToggle = { expandWorkflow = !expandWorkflow; vm.playTap() }
            ) {
                val steps = listOf(
                    "۱. منوی اصلی یکپارچه بدون تب (نسخه ۱۱): همه بخش‌ها (برنامه ورزشی، غذایی، مکمل، تقویم و ساعت، بانک حرکات، پروفایل، راهنما، تنظیمات و درباره) در صفحه اصلی به‌صورت مرتب و کارت‌بندی‌شده قرار دارند و مستندات مصور README.md با اسکرین‌شات این بخش‌ها به‌روزرسانی شده است.",
                    "۲. تنظیمات اختصاصی داخل هر بخش: بالای هر صفحه یک دکمه چرخ‌دنده (⚙) وجود دارد که فقط تنظیمات مربوط به همان بخش (مثلاً هدف کالری در تغذیه، ساعت یادآور در مکمل، گوینده در بانک حرکات و زبان در پروفایل) را باز می‌کند.",
                    "۳. تفکیک خودکار برنامه مربی از PDF و عکس: از دکمه‌های اسکن در صفحه اصلی یا بخش ورزشی، PDF تا ۶ صفحه یا عکس گالری را انتخاب کنید تا تاریخ، سن، وزن، قد، حرکات، تغذیه و مکمل/دارو مجزا پر شوند.",
                    "۴. چک‌لیست تعاملی حرکات و اتصال به بانک حرکات: هر حرکت با ست و تکرار و باکس تیک (Checkbox) ساخته می‌شود؛ با زدن «فیلم»، عکس واقعی و انیمیشن همان حرکت باز می‌شود.",
                    "۵. شروع فوری آفلاین و پایداری App Check: بدون ورود اجباری همه‌چیز در حافظه محلی ذخیره می‌شود و توکن reCAPTCHA Enterprise در گوشی‌های واقعی به‌صورت خودکار دریافت و بازیابی می‌گردد."
                )
                steps.forEach { s ->
                    Text(s, color = Color.White.copy(alpha = 0.92f), style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(6.dp))
                }
            }
        }

        // 2. Nutrition & Supplements
        item {
            GuideAccordionCard(
                title = if (isEn) "Nutrition, USDA Calories & Supplements" else "استراتژی برنامه غذایی، کالری USDA و مکمل/داروها",
                icon = Icons.Default.Restaurant,
                expanded = expandNutrition,
                onToggle = { expandNutrition = !expandNutrition; vm.playTap() }
            ) {
                val tips = listOf(
                    "• بخش برنامه غذایی (با چک‌لیست و منبع USDA): هر وعده دارای باکس تیک مصرف، ماکروها و برچسب منبع کالری است (مثلاً ۱ لیوان شیر ~۱۲۵kcal، سینه مرغ ۲۰۰g ~۳۳۰kcal، برنج ~۲۴۲kcal).",
                    "• تراز خالص کالری روزانه: در بالای بخش تغذیه، مجموع کالری میل‌شده، هدف روزانه و کالری خالص پس از کسر سوزاندن تمرین نمایش داده می‌شود.",
                    "• هدف کالری داخل تنظیمات همان بخش: از آیکون چرخ‌دنده بالای «برنامه غذایی» می‌توانید هدف بدنی (حجم/کات/قدرت/تناسب) و سقف کالری روزانه را مستقیماً تغییر دهید.",
                    "• تفکیک مکمل ورزشی و دارو/ویتامین: وی، گینر و کراتین از قرص‌ها/ویتامین‌ها (امگا۳، زینک، ویتامین D50000 و...) جدا شده و هرکدام چک‌لیست مصرف روزانه دارند.",
                    "• کدهای جایزه هدیه در بخش درباره: new , bashgah , gold100 , coffee10 , vipfit"
                )
                tips.forEach { t ->
                    Text(t, color = Color.White.copy(alpha = 0.92f), style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(6.dp))
                }
            }
        }

        // 3. PDF, Smartwatch & Delta Updates
        item {
            GuideAccordionCard(
                title = if (isEn) "PDF & Photo Splitter, Smartwatch & Delta Updates" else "تفکیک PDF و عکس، ساعت هوشمند و آپدیت تفاضلی",
                icon = Icons.Default.PictureAsPdf,
                expanded = expandPdfHealth,
                onToggle = { expandPdfHealth = !expandPdfHealth; vm.playTap() }
            ) {
                val points = listOf(
                    "۱. اسکن کامل تا ۶ صفحه PDF یا عکس (نسخه ۱۱): فایل PDF یا عکس‌ها با رندر ۸۹۶px، خروجی JSON ساختاریافته ۸۱۹۲ توکنی و تایید امنیتی خودکار reCAPTCHA Enterprise / App Check تحلیل می‌شوند.",
                    "۲. همگام‌سازی خودکار پروفایل از روی فایل: اگر تاریخ برنامه، نام، سن، وزن یا قد در برنامه مربی نوشته شده باشد، پروفایل به‌صورت خودکار آپدیت می‌شود.",
                    "۳. ویدیو و عکس واقعی حرکات: هر حرکت استخراج‌شده به‌صورت خودکار با بانک ۳۱+ حرکت تطبیق داده شده و دکمه پخش فیلم آموزشی آن فعال می‌شود.",
                    "۴. پایش سلامت و ساعت هوشمند: سنسور سخت‌افزاری گام‌شمار گوشی گام‌های زنده را ثبت می‌کند و اپلیکیشن‌های گوگل فیت، Health Connect، سامسونگ هلث، زپ لایف و گارمین قابل اتصال هستند.",
                    "۵. آپدیت کم‌حجم تفاضلی (Play Delta): برنامه با R8 Shrink، حذف منابع اضافی و تفکیک ABI/DPI بیلد شده تا فقط تغییرات کم‌حجم دانلود شوند."
                )
                points.forEach { p ->
                    Text(p, color = Color.White.copy(alpha = 0.92f), style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(6.dp))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Watch, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "کاملاً منطبق با سیاست‌های حریم خصوصی گوگل‌پلی (بدون دسترسی‌های پرخطر و بدون دانلود کد خارجی).",
                        color = EmeraldSuccess,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }

        // 4. Converters, 1RM & AI Coach
        item {
            GuideAccordionCard(
                title = if (isEn) "Smart Converters, 1RM & AI Coach" else "مبدل متن، محاسبه‌گر ۱RM و مربی هوش مصنوعی",
                icon = Icons.Default.AutoAwesome,
                expanded = expandTools,
                onToggle = { expandTools = !expandTools; vm.playTap() }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Translate, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (isEn) "Smart Text Converter" else "مبدل هوشمند (فینگلیش ⇄ فارسی ⇄ معکوس)",
                        color = GoldAccent,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = converterInput,
                    onValueChange = { converterInput = it },
                    label = { Text("متن حرکت یا کلمه را وارد کنید (مثلاً pors sine)", color = Color.White.copy(alpha = 0.8f)) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = GoldAccent,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.3f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("فینگلیش → فارسی", "فارسی → فینگلیش", "معکوس").forEachIndexed { idx, label ->
                        FilterChip(
                            selected = converterMode == idx,
                            onClick = { converterMode = idx },
                            label = { Text(label, fontSize = 10.5.sp) }
                        )
                    }
                }
                val converted = when (converterMode) {
                    0 -> SmartConverters.finglishToPersian(converterInput)
                    1 -> SmartConverters.persianToFinglish(converterInput)
                    else -> SmartConverters.toReverse(converterInput)
                }
                if (converted.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text("خروجی: $converted", color = EmeraldSuccess, fontWeight = FontWeight.Bold)
                }

                Spacer(Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Calculate, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("محاسبه‌گر رکورد یک‌تکرار بیشینه (1RM)", color = GoldAccent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = rmWeight,
                        onValueChange = { rmWeight = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text("وزنه (kg)", color = Color.White.copy(alpha = 0.8f)) },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = rmReps,
                        onValueChange = { rmReps = it.filter { ch -> ch.isDigit() } },
                        label = { Text("تکرار", color = Color.White.copy(alpha = 0.8f)) },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                        modifier = Modifier.weight(1f)
                    )
                }
                val oneRm = SmartConverters.calculateOneRepMax(rmWeight.toFloatOrNull() ?: 80f, rmReps.toIntOrNull() ?: 8)
                Spacer(Modifier.height(4.dp))
                Text("رکورد تخمینی ۱RM شما: $oneRm کیلوگرم", color = EmeraldSuccess, fontWeight = FontWeight.Bold)

                Spacer(Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("پرسش از مربی هوشمند باشگاه چی", color = GoldAccent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = aiQuestion,
                    onValueChange = { aiQuestion = it },
                    label = { Text("سوال تمرینی یا تغذیه‌ای خود را بپرسید...", color = Color.White.copy(alpha = 0.8f)) },
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Beveled3DButton(
                    text = if (isEn) "Ask AI Coach" else "دریافت پاسخ از هوش مصنوعی",
                    icon = Icons.Default.AutoAwesome,
                    containerColor = QuizBluePrimary,
                    lipColor = QuizBlueLip,
                    testTag = "guide_ask_ai_button",
                    onClick = {
                        val q = aiQuestion.ifBlank { "یک برنامه تمرینی ۳ روزه برای رشد عضلات بالاتنه و پایین‌تنه معرفی کن." }
                        vm.askAi(q, speakResult = true)
                    }
                )
                if (aiState is AiResponseState.Loading) {
                    Spacer(Modifier.height(8.dp))
                    CircularProgressIndicator(color = GoldAccent)
                } else if (aiState is AiResponseState.Success) {
                    Spacer(Modifier.height(8.dp))
                    Text(aiState.text, color = Color.White.copy(alpha = 0.94f), style = MaterialTheme.typography.bodySmall)
                } else if (aiState is AiResponseState.Error) {
                    Spacer(Modifier.height(8.dp))
                    Text(aiState.message, color = Color(0xFFFF8A80), style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }

    if (showGuideSettings) {
        AlertDialog(
            onDismissRequest = { showGuideSettings = false },
            containerColor = Color(0xFF0B2545),
            title = { Text(if (isEn) "Guide & AI Voice Settings" else "تنظیمات گوینده و مربی هوشمند", color = GoldAccent, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(if (isEn) "Speak AI answers (TTS)" else "خواندن صوتی پاسخ مربی AI", color = Color.White)
                        Switch(checked = settings.ttsEnabled, onCheckedChange = { vm.setTtsConfig(enabled = it) })
                    }
                    Text(if (isEn) "Voice Speed: ${"%.2f".format(settings.ttsSpeed)}x" else "سرعت گوینده: ${"%.2f".format(settings.ttsSpeed)}x", color = GoldAccent)
                    Slider(
                        value = settings.ttsSpeed,
                        onValueChange = { vm.setTtsConfig(speed = it) },
                        valueRange = 0.6f..1.75f,
                        colors = SliderDefaults.colors(thumbColor = EmeraldSuccess, activeTrackColor = EmeraldSuccess)
                    )
                    Beveled3DButton(
                        text = if (isEn) "Open Full AI & TTS Studio" else "باز کردن تنظیمات کامل هوش مصنوعی",
                        containerColor = QuizBluePrimary,
                        onClick = {
                            showGuideSettings = false
                            vm.openSettingsCategory(SettingsCategory.AI_TTS)
                        }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showGuideSettings = false }) {
                    Text(if (isEn) "Done" else "بستن", color = GoldAccent, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun GuideAccordionCard(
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
                Text(title, color = GoldAccent, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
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
