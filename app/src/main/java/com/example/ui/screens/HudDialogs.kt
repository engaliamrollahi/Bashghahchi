package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.preferences.AppSettingsState
import com.example.ui.components.Beveled3DButton
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.EnergyOrange
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.HeartCrimson
import com.example.ui.theme.QuizBlueLip
import com.example.ui.theme.QuizBluePrimary
import kotlinx.coroutines.delay
import java.util.Calendar

@Composable
fun DailyCoinPacksDialog(
    settings: AppSettingsState,
    onClaimPack: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var remainingSec by remember { mutableLongStateOf(secondsUntilMidnight()) }
    LaunchedEffect(Unit) {
        while (true) {
            remainingSec = secondsUntilMidnight()
            delay(1000L)
        }
    }
    val h = remainingSec / 3600
    val m = (remainingSec % 3600) / 60
    val s = remainingSec % 60
    val timerText = "${h.toString().padStart(2, '0')}:${m.toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}"

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF0B2545),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.MonetizationOn, contentDescription = null, tint = GoldAccent)
                Spacer(Modifier.width(8.dp))
                Text("بسته‌های روزانه سکه", color = GoldAccent, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "ریست خودکار در نیمه‌شب: $timerText",
                    color = Color.White.copy(alpha = 0.85f),
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    "بسته‌های حمایتی روزانه (بدون SDK تبلیغاتی، ویژه کاربران باشگاه چی):",
                    color = Color(0xFF90CAF9),
                    style = MaterialTheme.typography.bodySmall
                )
                Beveled3DButton(
                    text = if (settings.bronzeClaimed) "بسته برنز (+۱۵ سکه) ✓ دریافت شد" else "دریافت بسته برنز (+۱۵ سکه)",
                    enabled = !settings.bronzeClaimed,
                    containerColor = Color(0xFF8D5524),
                    lipColor = Color(0xFF522E10),
                    onClick = { onClaimPack(0) }
                )
                Beveled3DButton(
                    text = if (settings.silverClaimed) "بسته نقره (+۵۰ سکه) ✓ دریافت شد" else "دریافت بسته نقره (+۵۰ سکه)",
                    enabled = !settings.silverClaimed,
                    containerColor = Color(0xFF546E7A),
                    lipColor = Color(0xFF263238),
                    onClick = { onClaimPack(1) }
                )
                Beveled3DButton(
                    text = if (settings.goldClaimed) "بسته طلا (+۱۰۰ سکه) ✓ دریافت شد" else "دریافت بسته طلا (+۱۰۰ سکه)",
                    enabled = !settings.goldClaimed,
                    containerColor = Color(0xFFC79100),
                    lipColor = Color(0xFF7A5600),
                    onClick = { onClaimPack(2) }
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("بستن", color = GoldAccent) }
        }
    )
}

@Composable
fun HeartShopDialog(
    coins: Int,
    onBuyHearts: (Int, Int) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF0B2545),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Favorite, contentDescription = null, tint = HeartCrimson)
                Spacer(Modifier.width(8.dp))
                Text("فروشگاه قلب ورزشکار", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("موجودی سکه فعلی: $coins", color = GoldAccent, fontWeight = FontWeight.Bold)
                Beveled3DButton(
                    text = "+۵ قلب با ۵۰ سکه",
                    containerColor = HeartCrimson,
                    lipColor = Color(0xFF8E0022),
                    onClick = { onBuyHearts(5, 50) }
                )
                Beveled3DButton(
                    text = "+۱۵ قلب با ۱۲۰ سکه",
                    containerColor = Color(0xFFC2185B),
                    lipColor = Color(0xFF78002E),
                    onClick = { onBuyHearts(15, 120) }
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("بستن", color = GoldAccent) }
        }
    )
}

@Composable
fun CoffeeEnergyDialog(
    settings: AppSettingsState,
    onBuyCoffee: () -> Unit,
    onBuyEnergyDrink: () -> Unit,
    onDismiss: () -> Unit
) {
    val intervalMin = 1 + (settings.energyRecoveryIntervalStep.coerceIn(0, 9) * 2)
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF0B2545),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Coffee, contentDescription = null, tint = Color(0xFFFFCA80))
                Spacer(Modifier.width(8.dp))
                Text("شارژ انرژی قهوه و پامپ", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val conditionMsg = when {
                    settings.coffeeEnergy >= 10 -> "وضعیت ۱ (عالی): نوار انرژی شما پر است (${settings.coffeeEnergy}). با نوشابه انرژی‌زا می‌توانید تا ۱۵+ شارژ کنید!"
                    settings.coins >= 100 -> "وضعیت ۲ (پیشنهاد توربو): انرژی فعلی ${settings.coffeeEnergy}/10 است. بازیابی بعدی هر $intervalMin دقیقه یکبار."
                    else -> "وضعیت ۳ (ریکاوری اقتصادی): با ۱۰ سکه +۱ قهوه بگیرید یا با تکمیل تمرین و لول‌آپ رایگان تا ۱۰ پر می‌شود."
                }
                Text(conditionMsg, color = Color(0xFFD0E1FF), style = MaterialTheme.typography.bodySmall)
                Beveled3DButton(
                    text = "خرید قهوه اسپرسو (+۱ انرژی | ۱۰ سکه)",
                    icon = Icons.Default.Coffee,
                    containerColor = QuizBluePrimary,
                    lipColor = QuizBlueLip,
                    onClick = onBuyCoffee
                )
                Beveled3DButton(
                    text = "نوشابه انرژی‌زا نوار نارنجی (+۱۵ | ۱۰۰ سکه)",
                    icon = Icons.Default.Bolt,
                    containerColor = EnergyOrange,
                    lipColor = Color(0xFF995100),
                    contentColor = Color(0xFF1A0E00),
                    onClick = onBuyEnergyDrink
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    "نکته: هنگام لول‌آپ، نوار قهوه به صورت خودکار تا ۱۰ پر می‌شود.",
                    color = EmeraldSuccess,
                    style = MaterialTheme.typography.labelSmall
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("بستن", color = GoldAccent) }
        }
    )
}

private fun secondsUntilMidnight(): Long {
    val now = Calendar.getInstance()
    val midnight = Calendar.getInstance().apply {
        add(Calendar.DAY_OF_YEAR, 1)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    return ((midnight.timeInMillis - now.timeInMillis) / 1000L).coerceAtLeast(0L)
}
