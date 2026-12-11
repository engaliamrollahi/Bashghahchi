package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Default Quiz-Blue & Athletic Gold 3D Tokens
val QuizBluePrimary = Color(0xFF1565C0)
val QuizBlueLight = Color(0xFF42A5F5)
val QuizBlueDeep = Color(0xFF0B2F5C)
val QuizBlueLip = Color(0xFF071E3D)

val SkyBluePrimary = Color(0xFF0288D1)
val SkyBlueLight = Color(0xFF4FC3F7)
val SkyBlueDeep = Color(0xFF01579B)

val NavyGoldPrimary = Color(0xFF102A43)
val NavyGoldAccent = Color(0xFFFFD54F)
val NavyGoldLip = Color(0xFF071626)

val GoldAccent = Color(0xFFFFD54F)
val GoldBright = Color(0xFFFFEA00)
val EnergyOrange = Color(0xFFFF9100)
val HeartCrimson = Color(0xFFFF3D5A)
val EmeraldSuccess = Color(0xFF00E676)

data class AppColorPalette(
    val id: String,
    val nameFa: String,
    val nameEn: String,
    val primary: Color,
    val secondary: Color,
    val accent: Color,
    val darkBg: Color,
    val lightBg: Color
)

val AppPalettes: List<AppColorPalette> = listOf(
    AppColorPalette("quiz_blue", "آبی کوییز طلایی", "Quiz Blue Gold", Color(0xFF1565C0), Color(0xFF1E88E5), Color(0xFFFFD54F), Color(0xFF07162B), Color(0xFFF0F6FF)),
    AppColorPalette("emerald_gym", "زمردی طبیعت", "Emerald Nature", Color(0xFF00897B), Color(0xFF26A69A), Color(0xFFAEEA00), Color(0xFF06211E), Color(0xFFEFFBF8)),
    AppColorPalette("crimson_power", "یاقوت قدرت", "Crimson Power", Color(0xFFD32F2F), Color(0xFFFF5252), Color(0xFFFFD740), Color(0xFF24090B), Color(0xFFFFF2F2)),
    AppColorPalette("royal_purple", "بنفش سلطنتی", "Royal Violet", Color(0xFF6A1B9A), Color(0xFFAB47BC), Color(0xFF00E5FF), Color(0xFF170826), Color(0xFFF8F2FF)),
    AppColorPalette("sunset_orange", "نارنجی انرژی", "Sunset Energy", Color(0xFFE65100), Color(0xFFFF8F00), Color(0xFFFFEA00), Color(0xFF241104), Color(0xFFFFF6EE)),
    AppColorPalette("cyber_cyan", "سایبر فیروزه‌ای", "Cyber Cyan", Color(0xFF00838F), Color(0xFF00BCD4), Color(0xFFFF4081), Color(0xFF051E24), Color(0xFFECFCFF)),
    AppColorPalette("midnight_indigo", "نیلی نیمه‌شب", "Midnight Indigo", Color(0xFF283593), Color(0xFF5C6BC0), Color(0xFF69F0AE), Color(0xFF0A0E29), Color(0xFFF1F3FF)),
    AppColorPalette("rose_fitness", "رز ورزشی", "Rose Athletic", Color(0xFFC2185B), Color(0xFFEC407A), Color(0xFFFFD54F), Color(0xFF240715), Color(0xFFFFF0F6)),
    AppColorPalette("gold_olympic", "طلایی المپیک", "Olympic Gold", Color(0xFFB28900), Color(0xFFFFCA28), Color(0xFF40C4FF), Color(0xFF1F1804), Color(0xFFFFFBF0)),
    AppColorPalette("slate_titanium", "تیتانیوم فولادی", "Titanium Slate", Color(0xFF37474F), Color(0xFF607D8B), Color(0xFF00E676), Color(0xFF0D1418), Color(0xFFF2F6F8)),
    AppColorPalette("lime_volt", "ولت لیمویی", "Volt Lime", Color(0xFF558B2F), Color(0xFF8BC34A), Color(0xFF00E5FF), Color(0xFF111D08), Color(0xFFF5FCEE))
)
