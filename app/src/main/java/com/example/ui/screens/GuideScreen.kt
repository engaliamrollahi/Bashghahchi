package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.preferences.AppSettingsState
import com.example.ui.components.Beveled3DButton
import com.example.ui.components.Beveled3DCard
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.QuizBlueLip
import com.example.ui.theme.QuizBluePrimary
import com.example.util.SmartConverters
import com.example.viewmodel.AiResponseState
import com.example.viewmodel.GymViewModel

private enum class GuideSubTab(val titleFa: String, val labelEn: String) {
    WORKFLOW("روش کار باشگاه", "Gym Workflow"),
    NUTRITION("تغذیه و کالری", "Nutrition & Macros"),
    PDF_HEALTH("PDF، ساعت و آپدیت تفاضلی", "PDF, Health & Delta"),
    CONVERTERS_AI("مبدل و مربی AI", "Tools & AI Q&A")
}

@Composable
fun GuideScreen(
    vm: GymViewModel,
    settings: AppSettingsState,
    aiState: AiResponseState
) {
    val isEn = settings.language == AppLanguage.EN
    var activeSubTab by remember { mutableStateOf(GuideSubTab.WORKFLOW) }

    var converterInput by remember { mutableStateOf("") }
    var converterMode by remember { mutableIntStateOf(0) } // 0: Finglish->Fa, 1: Fa->Finglish, 2: Reverse
    var rmWeight by remember { mutableStateOf("80") }
    var rmReps by remember { mutableStateOf("8") }
    var aiQuestion by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(GuideSubTab.entries) { tab ->
                    FilterChip(
                        selected = activeSubTab == tab,
                        onClick = { activeSubTab = tab; vm.playTap() },
                        label = { Text(if (isEn) tab.labelEn else tab.titleFa, fontSize = 12.sp) },
                        modifier = Modifier.testTag("guide_subtab_${tab.name.lowercase()}")
                    )
                }
            }
        }

        when (activeSubTab) {
            GuideSubTab.WORKFLOW -> {
                item {
                    Beveled3DCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.FitnessCenter, contentDescription = null, tint = GoldAccent)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (isEn) "Complete BashgahChi v2.2.0 Workflow" else "راهنمای کامل کار با باشگاه چی (نسخه ۲.۲.۰)",
                                color = GoldAccent,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        val steps = listOf(
                            "۱. شروع فوری و بدون نیاز به ورود: از نسخه ۲.۲.۰ دیگر نیازی به ورود اجباری گوگل در ابتدای برنامه نیست؛ تمام بخش‌های باشگاه، کالری‌شمار و تقویم به صورت آفلاین آماده استفاده هستند.",
                            "۲. نوار بالای ۴تایی (HUD): سکه، قلب، انرژی ۱۰تایی قهوه و سطح XP همیشه در دسترس است. هر تمرین کامل، ۱۵۰ XP، ۲۵ سکه و ثبت خودکار حضور در تقویم شمسی را فعال می‌کند.",
                            "۳. بازیابی افزایشی قهوه: پس از مصرف انرژی، سیستم به صورت پلکانی (۱، ۳، ۵، ... تا ۱۹ دقیقه) انرژی را برمی‌گرداند و هنگام لول‌آپ نوار قهوه فوراً پر از ۱۰ می‌شود.",
                            "۴. تایمر استراحت هوشمند: بین ست‌ها تایمر ۶۰، ۹۰ یا ۱۲۰ ثانیه را روشن کنید؛ ۳ ثانیه آخر با بوق صوتی و پایان تایمر با ناتیفیکشن اعلام می‌شود.",
                            "۵. بانک ۳۱+ حرکت و همگام‌سازی پروفایل: از تب «حرکات و تغذیه» حرکات را جست‌وجو کنید و هر زمان خواستید در تب «پروفایل» با گوگل وارد شوید تا سوابق آفلاین شما خودکار به فضای ابری منتقل شوند."
                        )
                        steps.forEach { s ->
                            Text(s, color = Color.White.copy(alpha = 0.92f), style = MaterialTheme.typography.bodySmall)
                            Spacer(Modifier.height(6.dp))
                        }
                    }
                }
            }

            GuideSubTab.NUTRITION -> {
                item {
                    Beveled3DCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Restaurant, contentDescription = null, tint = GoldAccent)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (isEn) "Calorie & Macro Strategy" else "استراتژی کالری‌شماری و ماکروهای غذایی",
                                color = GoldAccent,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        val tips = listOf(
                            "• برای عضله‌سازی (حجم): ۳۰۰ تا ۴۰۰ کالری مازاد بر TDEE و حدود ۱.۸ تا ۲.۲ گرم پروتئین به ازای هر کیلوگرم وزن بدن مصرف کنید.",
                            "• برای چربی‌سوزی (کات): ۳۰۰ تا ۵۰۰ کالری کسری همراه با پروتئین بالا جهت حفظ توده عضلانی پیشنهاد می‌شود.",
                            "• با دکمه «پیشنهاد وعده با AI» در تب خانه، می‌توانید بر اساس کالری باقی‌مانده روزانه دستور پخت ایرانی و ورزشی دریافت کنید.",
                            "• کدهای جایزه هدیه در بخش درباره: new , bashgah , gold100 , coffee10 , vipfit"
                        )
                        tips.forEach { t ->
                            Text(t, color = Color.White.copy(alpha = 0.92f), style = MaterialTheme.typography.bodySmall)
                            Spacer(Modifier.height(6.dp))
                        }
                    }
                }
            }

            GuideSubTab.PDF_HEALTH -> {
                item {
                    Beveled3DCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = GoldAccent)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (isEn) "PDF Scanner, Smartwatch & Lightweight Delta Updates" else "اسکن PDF، ساعت هوشمند و آپدیت کم‌حجم تفاضلی",
                                color = GoldAccent,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        val points = listOf(
                            "۱. وارد کردن برنامه PDF: کافی است فایل PDF مربی خود را انتخاب کنید (یا دکمه «ساخت و تحلیل PDF نمونه» را بزنید). صفحات با PdfRenderer رندر شده و هوش مصنوعی جمینای تمام روزها و حرکات را در دیتابیس ذخیره می‌کند.",
                            "۲. یادآور تمرین و تغذیه: در تنظیمات می‌توانید ساعت یادآور روزانه را تنظیم کنید و مجوز اعلان (POST_NOTIFICATIONS) را فعال نمایید.",
                            "۳. پایش سلامت و ساعت هوشمند: سنسور سخت‌افزاری گام‌شمار گوشی گام‌های زنده را ثبت می‌کند و اپلیکیشن‌های نصب‌شده مانند گوگل فیت، Health Connect، سامسونگ هلث، زپ لایف و گارمین به صورت مستقیم قابل اجرا و اشتراک‌گذاری گزارش هستند.",
                            "۴. آپدیت کم‌حجم تفاضلی (v2.2.0 Play Delta): برنامه با R8 Code Shrinking، حذف منابع اضافی و تفکیک ABI/DPI در AAB بیلد شده تا گوگل‌پلی فقط پچ تغییرات (Delta Patch) را دانلود کند. در تب درباره یا تنظیمات می‌توانید وضعیت پچ تفاضلی را بررسی یا APK پایه کم‌حجم را به صورت مستقیم Quick Share کنید.",
                            "۵. ورود اختیاری گوگل و پشتیبان ابری: ورود با حساب گوگل به تب «پروفایل» منتقل شده است؛ تمام تمرین‌ها و وعده‌های ثبت‌شده در حالت آفلاین پس از اتصال گوگل به صورت خودکار با Firestore همگام‌سازی می‌شوند."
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
            }

            GuideSubTab.CONVERTERS_AI -> {
                item {
                    Beveled3DCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Translate, contentDescription = null, tint = GoldAccent)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (isEn) "Smart Text Converter" else "مبدل هوشمند (فینگلیش ⇄ فارسی ⇄ معکوس)",
                                color = GoldAccent,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(8.dp))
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
                                    label = { Text(label, fontSize = 11.sp) }
                                )
                            }
                        }
                        val converted = when (converterMode) {
                            0 -> SmartConverters.finglishToPersian(converterInput)
                            1 -> SmartConverters.persianToFinglish(converterInput)
                            else -> SmartConverters.toReverse(converterInput)
                        }
                        if (converted.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text("خروجی: $converted", color = EmeraldSuccess, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                item {
                    Beveled3DCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Calculate, contentDescription = null, tint = GoldAccent)
                            Spacer(Modifier.width(8.dp))
                            Text("محاسبه‌گر رکورد یک‌تکرار بیشینه (1RM)", color = GoldAccent, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(8.dp))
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
                        Spacer(Modifier.height(6.dp))
                        Text("رکورد تخمینی ۱RM شما: $oneRm کیلوگرم", color = EmeraldSuccess, fontWeight = FontWeight.Bold)
                    }
                }

                item {
                    Beveled3DCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = GoldAccent)
                            Spacer(Modifier.width(8.dp))
                            Text("پرسش از مربی هوشمند باشگاه چی", color = GoldAccent, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(8.dp))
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
        }
    }
}
