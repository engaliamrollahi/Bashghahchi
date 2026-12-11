package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AnimationLevel
import com.example.data.model.AppLanguage
import com.example.data.model.CardStyle
import com.example.data.model.MainTab
import com.example.data.model.WeatherTheme
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.EnergyOrange
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.HeartCrimson
import com.example.ui.theme.LocalGymVisualConfig
import com.example.ui.theme.NavyGoldLip
import com.example.ui.theme.NavyGoldPrimary
import com.example.ui.theme.QuizBlueDeep
import com.example.ui.theme.QuizBlueLight
import com.example.ui.theme.QuizBlueLip
import com.example.ui.theme.QuizBluePrimary
import com.example.ui.theme.SkyBlueDeep
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.SkyBluePrimary
import com.example.util.toLocalizedString
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun LiveWeatherBackdrop(
    weatherTheme: WeatherTheme,
    animationLevel: AnimationLevel,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val animate = animationLevel != AnimationLevel.OFF && weatherTheme != WeatherTheme.OFF
    val transition = rememberInfiniteTransition(label = "weather")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (animationLevel == AnimationLevel.FULL) 9000 else 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "weatherPhase"
    )

    Box(modifier = modifier.fillMaxSize()) {
        when (weatherTheme) {
            WeatherTheme.LEAVES, WeatherTheme.SUNSHINE -> {
                Image(
                    painter = painterResource(id = R.drawable.img_landscape_spring),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().alpha(if (isDark) 0.28f else 0.42f)
                )
            }
            WeatherTheme.RAIN -> {
                Box(
                    Modifier.fillMaxSize().background(
                        Brush.verticalGradient(listOf(Color(0xFF0A1929), Color(0xFF1A365D), Color(0xFF0D1B2A)))
                    )
                )
            }
            WeatherTheme.SNOW -> {
                Box(
                    Modifier.fillMaxSize().background(
                        Brush.verticalGradient(listOf(Color(0xFF0F2027), Color(0xFF203A43), Color(0xFF2C5364)))
                    )
                )
            }
            WeatherTheme.MOONLIGHT -> {
                Box(
                    Modifier.fillMaxSize().background(
                        Brush.verticalGradient(listOf(Color(0xFF040B1A), Color(0xFF0B1F3A), Color(0xFF071326)))
                    )
                )
            }
            WeatherTheme.OFF -> Unit
        }

        // Scrim for crisp text contrast
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (isDark) {
                        Brush.verticalGradient(
                            listOf(
                                MaterialTheme.colorScheme.background.copy(alpha = 0.78f),
                                MaterialTheme.colorScheme.background.copy(alpha = 0.88f)
                            )
                        )
                    } else {
                        Brush.verticalGradient(
                            listOf(
                                MaterialTheme.colorScheme.background.copy(alpha = 0.72f),
                                MaterialTheme.colorScheme.background.copy(alpha = 0.84f)
                            )
                        )
                    }
                )
        )

        if (animate) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val count = if (animationLevel == AnimationLevel.FULL) 18 else 9
                when (weatherTheme) {
                    WeatherTheme.LEAVES -> {
                        for (i in 0 until count) {
                            val prog = (phase + i * 0.085f) % 1f
                            val startFromLeft = i % 2 == 0
                            val x = if (startFromLeft) (w * 0.04f + prog * w * 0.45f) else (w * 0.96f - prog * w * 0.45f)
                            val y = prog * h
                            val wobble = sin(prog * 2f * PI.toFloat() + i) * 18f
                            rotate(degrees = prog * 360f + i * 25f, pivot = Offset(x + wobble, y)) {
                                drawOval(
                                    color = if (i % 3 == 0) Color(0xFFFFB74D).copy(alpha = 0.55f) else Color(0xFF66BB6A).copy(alpha = 0.6f),
                                    topLeft = Offset(x + wobble - 10f, y - 6f),
                                    size = androidx.compose.ui.geometry.Size(20f, 11f)
                                )
                            }
                        }
                    }
                    WeatherTheme.SUNSHINE -> {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(GoldAccent.copy(alpha = 0.35f), Color.Transparent),
                                center = Offset(w * 0.85f, h * 0.08f),
                                radius = w * 0.55f
                            ),
                            center = Offset(w * 0.85f, h * 0.08f),
                            radius = w * 0.55f
                        )
                    }
                    WeatherTheme.RAIN -> {
                        for (i in 0 until count * 2) {
                            val prog = (phase * 2.5f + i * 0.06f) % 1f
                            val x = ((i * 73) % w.toInt().coerceAtLeast(1)).toFloat()
                            val y = prog * h
                            drawLine(
                                color = Color(0xFF90CAF9).copy(alpha = 0.45f),
                                start = Offset(x, y),
                                end = Offset(x - 8f, y + 26f),
                                strokeWidth = 2.2f
                            )
                        }
                    }
                    WeatherTheme.SNOW -> {
                        for (i in 0 until count) {
                            val prog = (phase + i * 0.07f) % 1f
                            val x = ((i * 97) % w.toInt().coerceAtLeast(1)).toFloat() + sin(prog * 6f + i) * 16f
                            val y = prog * h
                            drawCircle(
                                color = Color.White.copy(alpha = 0.6f),
                                radius = if (i % 2 == 0) 5f else 3.5f,
                                center = Offset(x, y)
                            )
                        }
                    }
                    WeatherTheme.MOONLIGHT -> {
                        drawCircle(
                            color = Color(0xFFFFF9C4).copy(alpha = 0.7f),
                            radius = 34f,
                            center = Offset(w * 0.82f, h * 0.12f)
                        )
                        for (i in 0 until count) {
                            val alpha = 0.25f + 0.55f * ((sin(phase * 2f * PI.toFloat() + i) + 1f) / 2f)
                            val x = ((i * 113 + 30) % w.toInt().coerceAtLeast(1)).toFloat()
                            val y = ((i * 61 + 20) % (h * 0.55f).toInt().coerceAtLeast(1)).toFloat()
                            drawCircle(color = Color.White.copy(alpha = alpha), radius = 2.5f, center = Offset(x, y))
                        }
                    }
                    WeatherTheme.OFF -> Unit
                }
            }
        }
    }
}

@Composable
fun Beveled3DCard(
    modifier: Modifier = Modifier,
    overrideStyle: CardStyle? = null,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(14.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val cfg = LocalGymVisualConfig.current
    val style = overrideStyle ?: cfg.cardStyle
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val lipHeight = if (cfg.is3DEnabled) 5.dp else 0.dp
    val pressOffset by animateDpAsState(if (pressed && onClick != null && cfg.is3DEnabled) 3.dp else 0.dp, label = "press")

    val (topColor, bottomColor, lipColor, borderTop) = when (style) {
        CardStyle.QUIZ_BLUE -> listOf(QuizBluePrimary, QuizBlueDeep, QuizBlueLip, QuizBlueLight.copy(alpha = 0.75f))
        CardStyle.SKY_BLUE -> listOf(SkyBluePrimary, SkyBlueDeep, Color(0xFF003B6F), SkyBlueLight.copy(alpha = 0.85f))
        CardStyle.NAVY_GOLD -> listOf(NavyGoldPrimary, Color(0xFF081B30), NavyGoldLip, GoldAccent.copy(alpha = 0.85f))
        CardStyle.LIGHT_GLASS -> listOf(
            Color.White.copy(alpha = 0.22f),
            Color.White.copy(alpha = 0.10f),
            Color.Black.copy(alpha = 0.28f),
            Color.White.copy(alpha = 0.65f)
        )
        CardStyle.THEME_MATCHED -> listOf(
            MaterialTheme.colorScheme.primary.copy(alpha = 0.92f),
            MaterialTheme.colorScheme.surface,
            Color.Black.copy(alpha = 0.45f),
            MaterialTheme.colorScheme.tertiary.copy(alpha = 0.7f)
        )
    }

    val shape = RoundedCornerShape(cfg.cornerRadiusDp)

    Box(modifier = modifier) {
        if (cfg.is3DEnabled) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(y = lipHeight)
                    .clip(shape)
                    .background(lipColor)
            )
        }
        val clickableMod = if (onClick != null) {
            Modifier.clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
        } else Modifier

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = pressOffset)
                .clip(shape)
                .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
                .border(BorderStroke(1.2.dp, borderTop), shape)
                .then(clickableMod)
                .padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun Beveled3DButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    containerColor: Color = QuizBluePrimary,
    lipColor: Color = QuizBlueLip,
    contentColor: Color = Color.White,
    enabled: Boolean = true,
    testTag: String? = null
) {
    val cfg = LocalGymVisualConfig.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val lip = if (cfg.is3DEnabled) 4.dp else 0.dp
    val pressOffset by animateDpAsState(if (pressed && enabled && cfg.is3DEnabled) 3.dp else 0.dp, label = "btnPress")
    val shape = RoundedCornerShape(14.dp)

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .alpha(if (enabled) 1f else 0.5f)
    ) {
        if (cfg.is3DEnabled) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(y = lip)
                    .clip(shape)
                    .background(lipColor)
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .offset(y = pressOffset)
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        listOf(containerColor, containerColor.copy(alpha = 0.82f))
                    )
                )
                .border(1.dp, Color.White.copy(alpha = 0.42f), shape)
                .clickable(
                    enabled = enabled,
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick
                )
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
            }
            Text(
                text = text,
                color = contentColor,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun TopHudBar(
    coins: Int,
    hearts: Int,
    coffeeEnergy: Int,
    xp: Int,
    level: Int,
    nextXp: Int,
    language: AppLanguage,
    onCoinsClick: () -> Unit,
    onHeartsClick: () -> Unit,
    onCoffeeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 10.dp, vertical = 6.dp),
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF091E3A).copy(alpha = 0.92f),
        border = BorderStroke(1.dp, QuizBlueLight.copy(alpha = 0.45f)),
        shadowElevation = 6.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // 1. Gold Coins + Plus
            HudChipWithPlus(
                icon = Icons.Default.MonetizationOn,
                iconTint = GoldAccent,
                valueText = coins.toLocalizedString(language),
                contentDesc = "سکه طلا",
                onClick = onCoinsClick,
                testTag = "hud_coins_button"
            )

            // 2. Red Hearts + Plus
            HudChipWithPlus(
                icon = Icons.Default.Favorite,
                iconTint = HeartCrimson,
                valueText = hearts.toLocalizedString(language),
                contentDesc = "قلب",
                onClick = onHeartsClick,
                testTag = "hud_hearts_button"
            )

            // 3. 10-slot Coffee / Energy Bar
            Row(
                modifier = Modifier
                    .weight(1.25f)
                    .height(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF102C52))
                    .border(1.dp, if (coffeeEnergy > 10) EnergyOrange else Color.White.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                    .clickable(onClick = onCoffeeClick)
                    .testTag("hud_coffee_button")
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (coffeeEnergy > 10) Icons.Default.Bolt else Icons.Default.Coffee,
                    contentDescription = "انرژی قهوه",
                    tint = if (coffeeEnergy > 10) EnergyOrange else Color(0xFFFFCA80),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(4.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        for (slot in 1..10) {
                            val filled = coffeeEnergy >= slot
                            val overcharged = coffeeEnergy > 10
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(
                                        when {
                                            overcharged -> EnergyOrange
                                            filled -> Color(0xFF4CAF50)
                                            else -> Color.White.copy(alpha = 0.16f)
                                        }
                                    )
                            )
                        }
                    }
                    Text(
                        text = "${coffeeEnergy.toLocalizedString(language)}/${(if (coffeeEnergy > 10) 15 else 10).toLocalizedString(language)}",
                        color = Color.White,
                        fontSize = 9.sp,
                        maxLines = 1
                    )
                }
            }

            // 4. Level XP Bar
            val progress = (xp.toFloat() / nextXp.coerceAtLeast(1)).coerceIn(0f, 1f)
            Column(
                modifier = Modifier
                    .weight(1.1f)
                    .height(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF102C52))
                    .border(1.dp, GoldAccent.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Lv.${level.toLocalizedString(language)}",
                        color = GoldAccent,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${xp.toLocalizedString(language)}/${nextXp.toLocalizedString(language)}",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 9.sp,
                        maxLines = 1
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.White.copy(alpha = 0.16f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progress)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Brush.horizontalGradient(listOf(GoldAccent, EmeraldSuccess)))
                    )
                }
            }
        }
    }
}

@Composable
private fun HudChipWithPlus(
    icon: ImageVector,
    iconTint: Color,
    valueText: String,
    contentDesc: String,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .height(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF102C52))
            .border(1.dp, iconTint.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = contentDesc, tint = iconTint, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(3.dp))
        Text(valueText, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        Spacer(Modifier.width(3.dp))
        Box(
            modifier = Modifier
                .size(16.dp)
                .clip(CircleShape)
                .background(EmeraldSuccess),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Add, contentDescription = "افزایش $contentDesc", tint = Color(0xFF042614), modifier = Modifier.size(12.dp))
        }
    }
}

@Composable
fun Bottom3DNavBar(
    selectedTab: MainTab,
    language: AppLanguage,
    onSelect: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        shape = RoundedCornerShape(22.dp),
        color = Color(0xFF081A33).copy(alpha = 0.96f),
        border = BorderStroke(1.2.dp, QuizBlueLight.copy(alpha = 0.45f)),
        shadowElevation = 10.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MainTab.entries.forEach { tab ->
                val selected = tab == selectedTab
                val (icon, tint) = tabIconAndColor(tab)
                val label = when (language) {
                    AppLanguage.FA_FORMAL -> tab.titleFa
                    AppLanguage.FA_CASUAL -> tab.titleCasual
                    AppLanguage.EN -> tab.titleEn
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (selected) Brush.verticalGradient(listOf(tint.copy(alpha = 0.35f), tint.copy(alpha = 0.14f)))
                            else Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                        )
                        .border(
                            width = if (selected) 1.dp else 0.dp,
                            color = if (selected) tint.copy(alpha = 0.7f) else Color.Transparent,
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable { onSelect(tab) }
                        .testTag("nav_${tab.name.lowercase()}")
                        .padding(vertical = 5.dp, horizontal = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = if (selected) tint else Color.White.copy(alpha = 0.72f),
                        modifier = Modifier.size(if (selected) 23.dp else 20.dp)
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = label,
                        color = if (selected) Color.White else Color.White.copy(alpha = 0.72f),
                        fontSize = 9.5.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun Side3DNavRail(
    selectedTab: MainTab,
    language: AppLanguage,
    onSelect: (MainTab) -> Unit
) {
    NavigationRail(
        containerColor = Color(0xFF081A33).copy(alpha = 0.96f),
        contentColor = Color.White
    ) {
        Spacer(Modifier.height(12.dp))
        MainTab.entries.forEach { tab ->
            val selected = tab == selectedTab
            val (icon, tint) = tabIconAndColor(tab)
            val label = when (language) {
                AppLanguage.FA_FORMAL -> tab.titleFa
                AppLanguage.FA_CASUAL -> tab.titleCasual
                AppLanguage.EN -> tab.titleEn
            }
            NavigationRailItem(
                selected = selected,
                onClick = { onSelect(tab) },
                icon = { Icon(icon, contentDescription = label, tint = if (selected) tint else Color.White.copy(alpha = 0.7f)) },
                label = { Text(label, fontSize = 10.sp, maxLines = 1) },
                modifier = Modifier.testTag("rail_${tab.name.lowercase()}")
            )
        }
    }
}

private fun tabIconAndColor(tab: MainTab): Pair<ImageVector, Color> = when (tab) {
    MainTab.HOME -> Icons.Default.FitnessCenter to GoldAccent
    MainTab.DATABASE -> Icons.Default.Restaurant to Color(0xFF4FC3F7)
    MainTab.PROFILE -> Icons.Default.Person to Color(0xFF69F0AE)
    MainTab.GUIDE -> Icons.Default.MenuBook to Color(0xFFFFB74D)
    MainTab.SETTINGS -> Icons.Default.Settings to Color(0xFFCE93D8)
    MainTab.ABOUT -> Icons.Default.Info to Color(0xFFFF8A65)
}

@Composable
fun VictoryConfettiOverlay(
    visible: Boolean,
    onDismiss: () -> Unit
) {
    if (!visible) return
    val transition = rememberInfiniteTransition(label = "victory")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(4000, easing = LinearEasing)),
        label = "rays"
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF0D284C),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Star, contentDescription = null, tint = GoldAccent)
                Spacer(Modifier.width(8.dp))
                Text("تبریک قهرمان!", color = GoldAccent, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Box(modifier = Modifier.fillMaxWidth().height(120.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    rotate(angle, pivot = Offset(cx, cy)) {
                        for (i in 0 until 12) {
                            val a = (i * 30f) * (PI / 180f).toFloat()
                            drawLine(
                                color = GoldAccent.copy(alpha = 0.35f),
                                start = Offset(cx, cy),
                                end = Offset(cx + cos(a) * 140f, cy + sin(a) * 140f),
                                strokeWidth = 5f
                            )
                        }
                    }
                    listOf(GoldAccent, EmeraldSuccess, SkyBlueLight, HeartCrimson).forEachIndexed { idx, c ->
                        val x = cx + cos(angle * 0.05f + idx * 1.5f) * (50f + idx * 12f)
                        val y = cy + sin(angle * 0.07f + idx * 1.1f) * 40f
                        drawCircle(color = c, radius = 6f, center = Offset(x, y))
                    }
                }
                Text("تمرین با موفقیت کامل شد و پاداش گرفتی!", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("عالیه!", color = GoldAccent, fontWeight = FontWeight.Bold)
            }
        }
    )
}
