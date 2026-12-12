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
                                text = if (isEn) "Complete BashgahChi Version 6 Workflow" else "راهنمای کامل کار با باشگاه چی (نسخه ۶)",
                                color = GoldAccent,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        val steps = listOf(
                            "۱. ۴ بخش کاملاً مجزا با تصاویر واقعی: در تب باشگاه، بخش‌های «برنامه ورزشی»، «برنامه غذایی»، «برنامه مکمل» و «تقویم و ساعت» به صورت مستقل و با تصویر هدر واقعی اختصاصی تفکیک شده‌اند.",
                            "۲. اسکن PDF و اسکن عکس برنامه: علاوه بر رفع کامل خطای توکن در اسکن PDF، دکمه «اسکن عکس برنامه» (Photo Picker بدون نیاز به مجوز) اضافه شده تا عکس برنامه مربی را مستقیماً به برنامه تمرینی تبدیل کنید.",
                            "۳. فرم پیشرفته ثبت دستی تمرین: با زدن «فرم دستی تمرین»، می‌توانید عنوان برنامه، روز هفته و چندین ردیف حرکت شامل نام حرکت، تعداد ست (- / +)، تکرار، وزنه (کیلوگرم) و استراحت (ثانیه) را بسازید.",
                            "۴. عکس واقعی و فیلم آموزشی حرکات: در تب «حرکات و تغذیه»، برای حرکاتی مانند «بالاسینه دمبل» و «اسکوات» عکس واقعی و ویدیوی بیومکانیکی ۶۰ فریم با کنترل سرعت (۰.۵x و ۱x) و مربی صوتی قرار گرفته است.",
                            "۵. شروع فوری آفلاین و شماره‌گذاری طبیعی (نسخه ۶): نوار HUD ۴تایی و تایمر استراحت همیشه آماده است، ورود گوگل در تب «پروفایل» اختیاری است و نسخه‌های برنامه با اعداد طبیعی شماره‌گذاری می‌شوند."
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
                                text = if (isEn) "Nutrition, Macros & Supplement Planning" else "استراتژی برنامه غذایی، کالری‌شماری و مکمل‌ها",
                                color = GoldAccent,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        val tips = listOf(
                            "• بخش برنامه غذایی (با تصویر اختصاصی وعده‌ها): ثبت صبحانه، ناهار، شام و میان‌وعده، محاسبه پروتئین/کربوهیدرات/چربی و دریافت پیشنهاد وعده با AI.",
                            "• بخش مستقل برنامه مکمل (با تصویر اختصاصی مکمل‌ها): ثبت دوز و زمان مصرف وی، کراتین، امگا۳، مولتی‌ویتامین، کافئین و زینک با تیک مصرف روزانه و توصیه ایمنی هوش مصنوعی.",
                            "• برای عضله‌سازی (حجم): ۳۰۰ تا ۴۰۰ کالری مازاد بر TDEE و حدود ۱.۸ تا ۲.۲ گرم پروتئین به ازای هر کیلوگرم وزن بدن مصرف کنید.",
                            "• برای چربی‌سوزی (کات): ۳۰۰ تا ۵۰۰ کالری کسری همراه با پروتئین بالا جهت حفظ توده عضلانی پیشنهاد می‌شود.",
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
                                text = if (isEn) "PDF & Photo Scanner, Smartwatch & Delta Updates" else "اسکن PDF و عکس، ساعت هوشمند و آپدیت تفاضلی",
                                color = GoldAccent,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        val points = listOf(
                            "۱. اسکن بدون خطای PDF (نسخه ۶): فایل PDF با PdfRenderer در ابعاد بهینه (۸۹۶px) رندر می‌شود، سقف خروجی به ۸۱۹۲ توکن افزایش یافته و کلیدهای App Check در بیلد Release محافظت شده‌اند تا خطای توکن رخ ندهد.",
                            "۲. اسکن عکس برنامه تمرینی: با دکمه «اسکن عکس برنامه»، تا ۴ تصویر از گالری از طریق Photo Picker امن و بدون مجوز انتخاب شده و پس از نمایش پیش‌نمایش، توسط جمینای به برنامه ورزشی تبدیل می‌شوند.",
                            "۳. ویدیو و عکس واقعی حرکات: در بانک حرکات و پس از اسکن برنامه، هر حرکت دارای نمایشگر عکس واقعی + انیمیشن ویدیویی حرکت (با فازهای بالا بردن، اوج انقباض و برگشت) و جست‌وجوی ویدیوی آموزشی است.",
                            "۴. پایش سلامت و ساعت هوشمند: سنسور سخت‌افزاری گام‌شمار گوشی گام‌های زنده را ثبت می‌کند و اپلیکیشن‌های گوگل فیت، Health Connect، سامسونگ هلث، زپ لایف و گارمین مستقیماً قابل اتصال هستند.",
                            "۵. آپدیت کم‌حجم تفاضلی (Play Delta): برنامه با R8 Shrink، حذف منابع اضافی و تفکیک ABI/DPI بیلد شده تا فقط تغییرات کم‌حجم دانلود شوند و ورود گوگل در تب «پروفایل» اختیاری است."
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
