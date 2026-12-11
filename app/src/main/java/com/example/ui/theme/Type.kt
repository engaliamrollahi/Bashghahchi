package com.example.ui.theme

import android.graphics.Typeface
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R
import java.io.File

enum class AppFontOption(val id: String, val labelFa: String, val labelEn: String) {
    VAZIRMATN("vazirmatn", "وزیرمتن (پیش‌فرض فارسی)", "Vazirmatn"),
    PLUS_JAKARTA("plus_jakarta", "پلاس جاکارتا", "Plus Jakarta Sans"),
    SPACE_GROTESK("space_grotesk", "اسپیس گروتسک", "Space Grotesk"),
    OUTFIT("outfit", "آوت‌فیت مدرن", "Outfit"),
    PLAYFAIR("playfair", "پلی‌فر کلاسیک", "Playfair Display"),
    JETBRAINS("jetbrains", "جت‌برینز مونو", "JetBrains Mono"),
    CUSTOM("custom", "فونت دلخواه (.ttf/.otf)", "Custom Imported Font")
}

fun resolveFontFamily(option: AppFontOption, customFontPath: String?): FontFamily {
    if (option == AppFontOption.CUSTOM && !customFontPath.isNullOrBlank()) {
        val file = File(customFontPath)
        if (file.exists() && file.canRead()) {
            runCatching {
                val tf = Typeface.createFromFile(file)
                return FontFamily(tf)
            }
        }
    }
    return when (option) {
        AppFontOption.VAZIRMATN -> FontFamily(Font(R.font.vazirmatn, FontWeight.Normal))
        AppFontOption.PLUS_JAKARTA -> FontFamily(Font(R.font.plus_jakarta_sans, FontWeight.Normal))
        AppFontOption.SPACE_GROTESK -> FontFamily(Font(R.font.space_grotesk, FontWeight.Normal))
        AppFontOption.OUTFIT -> FontFamily(Font(R.font.outfit, FontWeight.Normal))
        AppFontOption.PLAYFAIR -> FontFamily(Font(R.font.playfair_display, FontWeight.Normal))
        AppFontOption.JETBRAINS -> FontFamily(Font(R.font.jetbrains_mono, FontWeight.Normal))
        AppFontOption.CUSTOM -> FontFamily(Font(R.font.vazirmatn, FontWeight.Normal))
    }
}

fun buildAppTypography(fontFamily: FontFamily, scale: Float = 1.0f): Typography {
    val s = scale.coerceIn(0.85f, 1.35f)
    return Typography(
        displaySmall = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = (30f * s).sp, lineHeight = (38f * s).sp),
        headlineMedium = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = (24f * s).sp, lineHeight = (32f * s).sp),
        headlineSmall = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = (20f * s).sp, lineHeight = (28f * s).sp),
        titleLarge = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = (18f * s).sp, lineHeight = (26f * s).sp),
        titleMedium = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.SemiBold, fontSize = (16f * s).sp, lineHeight = (24f * s).sp),
        titleSmall = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.SemiBold, fontSize = (14f * s).sp, lineHeight = (20f * s).sp),
        bodyLarge = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Normal, fontSize = (15f * s).sp, lineHeight = (22f * s).sp),
        bodyMedium = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Normal, fontSize = (14f * s).sp, lineHeight = (20f * s).sp),
        bodySmall = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Normal, fontSize = (12f * s).sp, lineHeight = (18f * s).sp),
        labelLarge = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Bold, fontSize = (14f * s).sp, lineHeight = (20f * s).sp),
        labelMedium = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.SemiBold, fontSize = (12f * s).sp, lineHeight = (16f * s).sp),
        labelSmall = TextStyle(fontFamily = fontFamily, fontWeight = FontWeight.Medium, fontSize = (10.5f * s).sp, lineHeight = (14f * s).sp)
    )
}
