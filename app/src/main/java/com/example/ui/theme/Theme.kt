package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.CardStyle
import com.example.data.model.ThemeModeOption

data class GymVisualConfig(
    val cardStyle: CardStyle = CardStyle.QUIZ_BLUE,
    val is3DEnabled: Boolean = true,
    val cornerRadiusDp: Dp = 18.dp,
    val isDark: Boolean = true,
    val primaryAccent: Color = QuizBluePrimary,
    val goldAccent: Color = GoldAccent
)

val LocalGymVisualConfig = staticCompositionLocalOf { GymVisualConfig() }

@Composable
fun BashgahChiTheme(
    paletteId: String = "quiz_blue",
    customPrimaryColorHex: Long? = null,
    themeMode: ThemeModeOption = ThemeModeOption.DARK,
    cardStyle: CardStyle = CardStyle.QUIZ_BLUE,
    is3DEnabled: Boolean = true,
    cornerRadiusDp: Int = 18,
    fontOption: AppFontOption = AppFontOption.VAZIRMATN,
    customFontPath: String? = null,
    textScale: Float = 1.0f,
    language: AppLanguage = AppLanguage.FA_FORMAL,
    content: @Composable () -> Unit
) {
    val palette = AppPalettes.firstOrNull { it.id == paletteId } ?: AppPalettes.first()
    val primaryColor = customPrimaryColorHex?.let { Color(it) } ?: palette.primary
    val darkTheme = when (themeMode) {
        ThemeModeOption.DARK -> true
        ThemeModeOption.LIGHT -> false
        ThemeModeOption.SYSTEM -> isSystemInDarkTheme()
    }

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = primaryColor,
            onPrimary = Color.White,
            secondary = palette.secondary,
            onSecondary = Color.White,
            tertiary = palette.accent,
            onTertiary = Color(0xFF111111),
            background = palette.darkBg,
            onBackground = Color(0xFFF6F9FF),
            surface = Color(0xFF0E2544),
            onSurface = Color(0xFFF6F9FF),
            surfaceVariant = Color(0xFF15345C),
            onSurfaceVariant = Color(0xFFD0E1FF),
            error = Color(0xFFFF5252),
            onError = Color.White
        )
    } else {
        lightColorScheme(
            primary = primaryColor,
            onPrimary = Color.White,
            secondary = palette.secondary,
            onSecondary = Color.White,
            tertiary = palette.accent,
            onTertiary = Color(0xFF111111),
            background = palette.lightBg,
            onBackground = Color(0xFF0A192F),
            surface = Color.White,
            onSurface = Color(0xFF0A192F),
            surfaceVariant = Color(0xFFE3EEF9),
            onSurfaceVariant = Color(0xFF284261),
            error = Color(0xFFD32F2F),
            onError = Color.White
        )
    }

    val fontFamily = resolveFontFamily(fontOption, customFontPath)
    val typography = buildAppTypography(fontFamily, textScale)
    val r = cornerRadiusDp.coerceIn(6, 28).dp
    val shapes = Shapes(
        small = RoundedCornerShape((r.value * 0.65f).dp),
        medium = RoundedCornerShape(r),
        large = RoundedCornerShape((r.value * 1.25f).dp)
    )

    val layoutDir = if (language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    val visualConfig = GymVisualConfig(
        cardStyle = cardStyle,
        is3DEnabled = is3DEnabled,
        cornerRadiusDp = r,
        isDark = darkTheme,
        primaryAccent = primaryColor,
        goldAccent = palette.accent
    )

    CompositionLocalProvider(
        LocalLayoutDirection provides layoutDir,
        LocalGymVisualConfig provides visualConfig
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = shapes,
            content = content
        )
    }
}
