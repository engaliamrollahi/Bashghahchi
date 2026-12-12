package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.catalog.ExerciseCatalog
import com.example.data.model.ExerciseItem
import com.example.data.model.ExerciseMotionType
import com.example.data.model.MuscleGroup
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.EnergyOrange
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.QuizBluePrimary
import com.example.ui.theme.SkyBluePrimary
import kotlin.math.cos
import kotlin.math.sin

fun exercisePhotoRes(ex: ExerciseItem): Int = when {
    ex.id == "ex_2" || ex.muscleGroup == MuscleGroup.CHEST -> R.drawable.img_ex_incline_dumbbell
    ex.id == "ex_9" || ex.muscleGroup == MuscleGroup.LEGS -> R.drawable.img_ex_squat_compound
    else -> R.drawable.img_section_workout
}

@Composable
fun ExerciseMediaDialog(
    exercise: ExerciseItem,
    isEn: Boolean,
    onSpeakTip: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var showVideoPlayer by remember { mutableStateOf(true) }
    var isPlaying by remember { mutableStateOf(true) }
    var slowMotion by remember { mutableStateOf(false) }

    val motionType = remember(exercise.id) { ExerciseCatalog.motionTypeForExercise(exercise) }

    val transition = rememberInfiniteTransition(label = "exerciseMotion")
    val animProgress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (slowMotion) 2400 else 1250, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "repProgress"
    )
    val phase = if (isPlaying) animProgress else 0.55f

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF0A1E3D),
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isEn) exercise.nameEn else exercise.nameFa,
                        color = GoldAccent,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${if (isEn) exercise.muscleGroup.labelEn else exercise.muscleGroup.labelFa} • ${exercise.setsReps}",
                        color = EmeraldSuccess,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "بستن", tint = Color.White)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = showVideoPlayer,
                        onClick = { showVideoPlayer = true },
                        label = { Text(if (isEn) "Form Video" else "فیلم آموزشی حرکت", fontSize = 11.sp) },
                        modifier = Modifier.testTag("exercise_tab_video")
                    )
                    FilterChip(
                        selected = !showVideoPlayer,
                        onClick = { showVideoPlayer = false },
                        label = { Text(if (isEn) "Real Photo" else "عکس واقعی حرکت", fontSize = 11.sp) },
                        modifier = Modifier.testTag("exercise_tab_photo")
                    )
                }

                if (showVideoPlayer) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFF071630), Color(0xFF0F2D5C))
                                )
                            )
                            .border(1.5.dp, GoldAccent.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                    ) {
                        AnimatedExerciseCanvas(
                            motionType = motionType,
                            progress = phase,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(210.dp)
                        )
                        val phaseLabel = when {
                            phase < 0.25f -> if (isEn) "Start / Eccentric" else "شروع / پایین آوردن کنترل‌شده"
                            phase > 0.75f -> if (isEn) "Peak Squeeze" else "اوج انقباض (مکث ۱ ثانیه)"
                            else -> if (isEn) "Concentric Drive" else "فشار و بالا بردن (بازدم)"
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(8.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.Black.copy(alpha = 0.55f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(phaseLabel, color = GoldAccent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .background(Color.Black.copy(alpha = 0.45f))
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { isPlaying = !isPlaying },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = if (isPlaying) "توقف" else "پخش",
                                    tint = EmeraldSuccess
                                )
                            }
                            Text(
                                text = if (slowMotion) "0.5x آهسته" else "1.0x عادی",
                                color = Color.White,
                                fontSize = 11.sp
                            )
                            IconButton(
                                onClick = { slowMotion = !slowMotion },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    Icons.Default.SlowMotionVideo,
                                    contentDescription = "تغییر سرعت",
                                    tint = if (slowMotion) EnergyOrange else Color.White
                                )
                            }
                        }
                    }
                } else {
                    Image(
                        painter = painterResource(id = exercisePhotoRes(exercise)),
                        contentDescription = exercise.nameFa,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .border(1.5.dp, GoldAccent.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                    )
                }

                Text(
                    text = if (isEn) exercise.formTipEn else "نکته کلیدی فرم صحیح:\n${exercise.formTipFa}",
                    color = Color.White,
                    style = MaterialTheme.typography.bodySmall
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Beveled3DButton(
                        text = if (isEn) "Voice Coach" else "پخش صوتی",
                        icon = Icons.Default.VolumeUp,
                        containerColor = QuizBluePrimary,
                        modifier = Modifier.weight(1f),
                        onClick = onSpeakTip
                    )
                    Beveled3DButton(
                        text = if (isEn) "YouTube Video" else "فیلم کامل یوتیوب",
                        icon = Icons.Default.PlayCircle,
                        containerColor = SkyBluePrimary,
                        modifier = Modifier.weight(1f),
                        testTag = "open_exercise_youtube_button",
                        onClick = {
                            runCatching {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(ExerciseCatalog.videoSearchUrl(exercise))).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                context.startActivity(intent)
                            }
                        }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isEn) "Close" else "بستن", color = GoldAccent, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun AnimatedExerciseCanvas(
    motionType: ExerciseMotionType,
    progress: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val floorY = h * 0.84f
        val bodyColor = Color(0xFF90CAF9)
        val jointColor = Color(0xFFFFD54F)
        val weightColor = Color(0xFF69F0AE)
        val benchColor = Color(0xFF455A64)

        // Floor guide line
        drawLine(
            color = Color.White.copy(alpha = 0.2f),
            start = Offset(w * 0.1f, floorY),
            end = Offset(w * 0.9f, floorY),
            strokeWidth = 3f
        )

        when (motionType) {
            ExerciseMotionType.INCLINE_PRESS, ExerciseMotionType.BENCH_PRESS -> {
                val isIncline = motionType == ExerciseMotionType.INCLINE_PRESS
                val seat = Offset(w * 0.42f, floorY - h * 0.18f)
                val shoulder = if (isIncline) Offset(w * 0.30f, floorY - h * 0.42f) else Offset(w * 0.28f, floorY - h * 0.22f)
                // Bench
                drawLine(benchColor, Offset(w * 0.20f, shoulder.y + 12f), Offset(w * 0.65f, seat.y + 12f), 14f, StrokeCap.Round)
                drawLine(benchColor, Offset(w * 0.26f, shoulder.y + 14f), Offset(w * 0.26f, floorY), 10f)
                drawLine(benchColor, Offset(w * 0.58f, seat.y + 14f), Offset(w * 0.58f, floorY), 10f)
                // Athlete
                drawLine(bodyColor, shoulder, seat, 12f, StrokeCap.Round)
                drawLine(bodyColor, seat, Offset(w * 0.64f, floorY - h * 0.04f), 11f, StrokeCap.Round)
                drawCircle(jointColor, radius = 13f, center = Offset(shoulder.x - 16f, shoulder.y - 18f))
                // Pressing arm & dumbbell/barbell
                val handY = shoulder.y - h * (0.12f + 0.28f * progress)
                val elbow = Offset(shoulder.x + w * 0.06f, (shoulder.y + handY) / 2f + 16f * (1f - progress))
                val hand = Offset(shoulder.x + w * 0.04f, handY)
                drawLine(bodyColor, shoulder, elbow, 10f, StrokeCap.Round)
                drawLine(bodyColor, elbow, hand, 10f, StrokeCap.Round)
                drawDumbbellOrBar(hand, weightColor, isBar = motionType == ExerciseMotionType.BENCH_PRESS)
            }

            ExerciseMotionType.SQUAT, ExerciseMotionType.LEG_PRESS, ExerciseMotionType.LUNGE -> {
                val hipDrop = h * 0.20f * (1f - progress)
                val ankle = Offset(w * 0.52f, floorY)
                val knee = Offset(w * 0.58f - 18f * progress, floorY - h * 0.24f + hipDrop * 0.25f)
                val hip = Offset(w * 0.42f + 8f * progress, floorY - h * 0.45f + hipDrop)
                val shoulder = Offset(w * 0.48f, hip.y - h * 0.24f)
                drawLine(bodyColor, ankle, knee, 12f, StrokeCap.Round)
                drawLine(bodyColor, knee, hip, 12f, StrokeCap.Round)
                drawLine(bodyColor, hip, shoulder, 13f, StrokeCap.Round)
                drawCircle(jointColor, radius = 13f, center = Offset(shoulder.x + 4f, shoulder.y - 20f))
                drawDumbbellOrBar(Offset(shoulder.x - 4f, shoulder.y), weightColor, isBar = true)
            }

            ExerciseMotionType.PULL_DOWN, ExerciseMotionType.ROW, ExerciseMotionType.DEADLIFT -> {
                val pullOffset = h * 0.24f * progress
                val hip = Offset(w * 0.48f, floorY - h * 0.24f)
                val shoulder = Offset(w * 0.48f, floorY - h * 0.52f)
                drawLine(bodyColor, Offset(w * 0.48f, floorY), hip, 12f, StrokeCap.Round)
                drawLine(bodyColor, hip, shoulder, 13f, StrokeCap.Round)
                drawCircle(jointColor, radius = 13f, center = Offset(shoulder.x, shoulder.y - 20f))
                val barY = h * 0.16f + pullOffset
                val handL = Offset(w * 0.36f, barY)
                val handR = Offset(w * 0.60f, barY)
                drawLine(bodyColor, shoulder, handL, 9f, StrokeCap.Round)
                drawLine(bodyColor, shoulder, handR, 9f, StrokeCap.Round)
                drawLine(weightColor, Offset(w * 0.30f, barY), Offset(w * 0.66f, barY), 8f, StrokeCap.Round)
            }

            ExerciseMotionType.SHOULDER_PRESS, ExerciseMotionType.LATERAL_RAISE, ExerciseMotionType.CURL, ExerciseMotionType.TRICEP_PUSHDOWN -> {
                val hip = Offset(w * 0.50f, floorY - h * 0.28f)
                val shoulder = Offset(w * 0.50f, floorY - h * 0.54f)
                drawLine(bodyColor, Offset(w * 0.44f, floorY), hip, 11f, StrokeCap.Round)
                drawLine(bodyColor, Offset(w * 0.56f, floorY), hip, 11f, StrokeCap.Round)
                drawLine(bodyColor, hip, shoulder, 13f, StrokeCap.Round)
                drawCircle(jointColor, radius = 13f, center = Offset(shoulder.x, shoulder.y - 20f))

                if (motionType == ExerciseMotionType.LATERAL_RAISE) {
                    val angle = 0.2f + 1.25f * progress
                    val armLen = w * 0.18f
                    val handL = Offset(shoulder.x - sin(angle) * armLen, shoulder.y + cos(angle) * armLen)
                    val handR = Offset(shoulder.x + sin(angle) * armLen, shoulder.y + cos(angle) * armLen)
                    drawLine(bodyColor, shoulder, handL, 9f, StrokeCap.Round)
                    drawLine(bodyColor, shoulder, handR, 9f, StrokeCap.Round)
                    drawCircle(weightColor, 10f, handL)
                    drawCircle(weightColor, 10f, handR)
                } else {
                    val handY = shoulder.y + (1f - progress) * h * 0.22f - progress * h * 0.16f
                    val handL = Offset(w * 0.39f, handY)
                    val handR = Offset(w * 0.61f, handY)
                    drawLine(bodyColor, shoulder, handL, 9f, StrokeCap.Round)
                    drawLine(bodyColor, shoulder, handR, 9f, StrokeCap.Round)
                    drawCircle(weightColor, 10f, handL)
                    drawCircle(weightColor, 10f, handR)
                }
            }

            else -> {
                // Push-ups, Fly, Plank, Crunch, Cardio dynamic pulse
                val lift = h * 0.16f * progress
                val feet = Offset(w * 0.25f, floorY - 8f)
                val hip = Offset(w * 0.48f, floorY - h * 0.18f - lift * 0.5f)
                val shoulder = Offset(w * 0.70f, floorY - h * 0.24f - lift)
                drawLine(bodyColor, feet, hip, 12f, StrokeCap.Round)
                drawLine(bodyColor, hip, shoulder, 13f, StrokeCap.Round)
                drawLine(bodyColor, shoulder, Offset(w * 0.72f, floorY), 10f, StrokeCap.Round)
                drawCircle(jointColor, 13f, Offset(shoulder.x + 16f, shoulder.y - 12f))
                drawCircle(weightColor, 8f, hip)
            }
        }
    }
}

private fun DrawScope.drawDumbbellOrBar(center: Offset, color: Color, isBar: Boolean) {
    if (isBar) {
        drawLine(color, Offset(center.x - 42f, center.y), Offset(center.x + 42f, center.y), 7f, StrokeCap.Round)
        drawLine(color, Offset(center.x - 36f, center.y - 16f), Offset(center.x - 36f, center.y + 16f), 11f, StrokeCap.Round)
        drawLine(color, Offset(center.x + 36f, center.y - 16f), Offset(center.x + 36f, center.y + 16f), 11f, StrokeCap.Round)
    } else {
        drawLine(color, Offset(center.x - 16f, center.y), Offset(center.x + 16f, center.y), 6f, StrokeCap.Round)
        drawCircle(color, 10f, Offset(center.x - 16f, center.y))
        drawCircle(color, 10f, Offset(center.x + 16f, center.y))
    }
}
