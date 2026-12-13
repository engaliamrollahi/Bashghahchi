package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.ExerciseCatalog
import com.example.data.catalog.ProgramCatalogMatcher
import com.example.data.model.AppLanguage
import com.example.data.model.ExerciseItem
import com.example.data.model.MealLogDoc
import com.example.data.model.ScannedProgramMetadata
import com.example.data.model.SupplementLogDoc
import com.example.data.model.WorkoutExerciseEntry
import com.example.data.model.WorkoutPlanDoc
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.EnergyOrange
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.SkyBluePrimary
import com.example.util.toLocalizedString

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProgramMetadataBannerCard(
    meta: ScannedProgramMetadata?,
    language: AppLanguage,
    compact: Boolean = false
) {
    if (meta == null) return
    val hasAnyMeta = meta.programDate.isNotBlank() ||
        meta.athleteName.isNotBlank() ||
        meta.age != null ||
        meta.weightKg != null ||
        meta.heightCm != null
    if (!hasAnyMeta && meta.programTitle.isBlank()) return

    val isEn = language == AppLanguage.EN
    Beveled3DCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Badge, contentDescription = null, tint = GoldAccent)
            Spacer(Modifier.width(8.dp))
            Text(
                text = meta.programTitle.ifBlank {
                    if (isEn) "Extracted Program Details" else "مشخصات استخراج‌شده از برنامه"
                },
                color = GoldAccent,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            if (meta.programDate.isNotBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White.copy(alpha = 0.12f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(Icons.Default.CalendarToday, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(13.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(meta.programDate, color = EmeraldSuccess, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (meta.athleteName.isNotBlank()) {
                MetaPill(if (isEn) "Athlete: ${meta.athleteName}" else "ورزشکار: ${meta.athleteName}", GoldAccent)
            }
            meta.age?.let { age ->
                MetaPill(if (isEn) "Age: $age" else "سن: ${age.toLocalizedString(language)} سال", Color(0xFF90CAF9))
            }
            meta.weightKg?.let { w ->
                MetaPill(if (isEn) "Weight: ${w.toInt()} kg" else "وزن: ${w.toInt().toLocalizedString(language)} کیلوگرم", EmeraldSuccess)
            }
            meta.heightCm?.let { h ->
                MetaPill(if (isEn) "Height: $h cm" else "قد: ${h.toLocalizedString(language)} سانتی‌متر", Color(0xFFFFCC80))
            }
        }
        if (!compact && meta.sourceLabel.isNotBlank()) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (isEn) "Source: ${meta.sourceLabel} (profile auto-synced)" else "منبع اسکن: ${meta.sourceLabel} (پروفایل به‌صورت خودکار به‌روزرسانی شد)",
                color = Color.White.copy(alpha = 0.72f),
                fontSize = 10.sp
            )
        }
    }
}

@Composable
private fun MetaPill(text: String, accentColor: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(accentColor.copy(alpha = 0.16f))
            .border(1.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
            .padding(horizontal = 9.dp, vertical = 4.dp)
    ) {
        Text(text, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun InteractiveWorkoutDayCard(
    workout: WorkoutPlanDoc,
    exercises: List<WorkoutExerciseEntry>,
    checkedExerciseIds: Set<String>,
    language: AppLanguage,
    onToggleDayDone: () -> Unit,
    onDeleteDay: () -> Unit,
    onToggleExerciseDone: (String) -> Unit,
    onOpenExerciseMedia: (ExerciseItem) -> Unit
) {
    val isEn = language == AppLanguage.EN
    var expanded by remember(workout.id) { mutableStateOf(!workout.completed) }
    val doneCount = exercises.count { it.id in checkedExerciseIds }
    val totalCount = exercises.size.coerceAtLeast(1)
    val totalBurned = exercises.sumOf { it.estimatedCaloriesBurned }.takeIf { it > 0 } ?: workout.caloriesBurned

    Beveled3DCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onToggleDayDone,
                modifier = Modifier.testTag("workout_day_toggle_${workout.id}")
            ) {
                Icon(
                    imageVector = if (workout.completed) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                    contentDescription = if (isEn) "Toggle workout day completion" else "تغییر وضعیت انجام کل روز",
                    tint = if (workout.completed) EmeraldSuccess else GoldAccent
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { expanded = !expanded }
                    .padding(vertical = 2.dp)
            ) {
                Text(
                    text = workout.title,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleSmall
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (isEn) {
                        "${workout.dayLabel} • ${workout.totalSets} sets • 🔥 ~$totalBurned kcal • $doneCount/${exercises.size} done"
                    } else {
                        "${workout.dayLabel} • ${workout.totalSets.toLocalizedString(language)} ست • 🔥 ~$totalBurned kcal • ${doneCount.toLocalizedString(language)} از ${exercises.size.toLocalizedString(language)} انجام شد"
                    },
                    color = GoldAccent,
                    style = MaterialTheme.typography.labelSmall
                )
            }
            IconButton(onClick = { expanded = !expanded }) {
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "بستن لیست حرکات" else "باز کردن لیست حرکات",
                    tint = GoldAccent
                )
            }
            IconButton(onClick = onDeleteDay) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = if (isEn) "Delete day" else "حذف روز تمرینی",
                    tint = Color.White.copy(alpha = 0.72f)
                )
            }
        }

        Spacer(Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = {
                if (workout.completed) 1f else (doneCount.toFloat() / totalCount.toFloat()).coerceIn(0f, 1f)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = EmeraldSuccess,
            trackColor = Color.White.copy(alpha = 0.16f)
        )

        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (exercises.isEmpty()) {
                    Text(workout.exercisesSummary, color = Color.White.copy(alpha = 0.9f), style = MaterialTheme.typography.bodySmall)
                } else {
                    exercises.forEach { ex ->
                        val isChecked = workout.completed || (ex.id in checkedExerciseIds)
                        val catalogMatch = remember(ex.matchedCatalogId, ex.name) {
                            ExerciseCatalog.exercises.firstOrNull { it.id == ex.matchedCatalogId }
                                ?: ProgramCatalogMatcher.findCatalogExercise(ex.name)
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isChecked) EmeraldSuccess.copy(alpha = 0.14f)
                                    else Color.White.copy(alpha = 0.08f)
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isChecked) EmeraldSuccess.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { onToggleExerciseDone(ex.id) }
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = isChecked,
                                    onCheckedChange = { onToggleExerciseDone(ex.id) },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = EmeraldSuccess,
                                        uncheckedColor = GoldAccent,
                                        checkmarkColor = Color(0xFF042212)
                                    ),
                                    modifier = Modifier.testTag("workout_exercise_checkbox_${ex.id}")
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = ex.name,
                                        color = if (isChecked) Color.White.copy(alpha = 0.65f) else Color.White,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.bodyMedium,
                                        textDecoration = if (isChecked) TextDecoration.LineThrough else TextDecoration.None
                                    )
                                    Spacer(Modifier.height(3.dp))
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(SkyBluePrimary.copy(alpha = 0.35f))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = if (isEn) "${ex.sets} sets • ${ex.repsAndNotes}"
                                                else "${ex.sets.toLocalizedString(language)} ست • ${ex.repsAndNotes}",
                                                color = Color.White,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(EnergyOrange.copy(alpha = 0.24f))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Icon(
                                                Icons.Default.LocalFireDepartment,
                                                contentDescription = null,
                                                tint = EnergyOrange,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Spacer(Modifier.width(2.dp))
                                            Text(
                                                text = "${ex.estimatedCaloriesBurned} kcal",
                                                color = Color(0xFFFFCC80),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = buildString {
                                            if (catalogMatch != null) {
                                                append(if (isEn) "Bank: ${catalogMatch.nameEn} • " else "بانک حرکت: ${catalogMatch.nameFa} • ")
                                            }
                                            append(ex.calorieSourceNote)
                                        },
                                        color = if (catalogMatch != null) EmeraldSuccess.copy(alpha = 0.9f) else Color.White.copy(alpha = 0.65f),
                                        fontSize = 10.sp
                                    )
                                }
                                if (catalogMatch != null) {
                                    TextButton(
                                        onClick = { onOpenExerciseMedia(catalogMatch) },
                                        modifier = Modifier.testTag("exercise_media_btn_${ex.id}")
                                    ) {
                                        Icon(
                                            Icons.Default.PlayCircle,
                                            contentDescription = if (isEn) "View form video and photo" else "نمایش عکس و فیلم حرکت",
                                            tint = GoldAccent,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(Modifier.width(3.dp))
                                        Text(if (isEn) "Media" else "فیلم", color = GoldAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DietGuidelinesCard(
    guidelines: List<String>,
    isEn: Boolean
) {
    if (guidelines.isEmpty()) return
    var expanded by remember { mutableStateOf(false) }

    Beveled3DCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(Icons.Default.Restaurant, contentDescription = null, tint = EmeraldSuccess)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isEn) "Extracted Coach Diet Guidelines (${guidelines.size})"
                    else "توصیه‌ها و نکات تغذیه‌ای برنامه (${guidelines.size})",
                    color = GoldAccent,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            Icon(
                imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = null,
                tint = GoldAccent
            )
        }
        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier.padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                guidelines.forEach { rule ->
                    Text("• $rule", color = Color.White.copy(alpha = 0.92f), fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun InteractiveMealCard(
    meal: MealLogDoc,
    consumed: Boolean,
    language: AppLanguage,
    onToggleConsumed: () -> Unit,
    onDelete: () -> Unit
) {
    val isEn = language == AppLanguage.EN
    val slotLabel = meal.timingLabel.ifBlank {
        when (meal.mealType) {
            "BREAKFAST" -> if (isEn) "Breakfast" else "صبحانه"
            "LUNCH" -> if (isEn) "Lunch" else "ناهار"
            "DINNER" -> if (isEn) "Dinner" else "شام"
            else -> if (isEn) "Snack" else "میان‌وعده"
        }
    }

    Beveled3DCard(onClick = onToggleConsumed) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = consumed,
                onCheckedChange = { onToggleConsumed() },
                colors = CheckboxDefaults.colors(
                    checkedColor = EmeraldSuccess,
                    uncheckedColor = GoldAccent,
                    checkmarkColor = Color(0xFF042212)
                ),
                modifier = Modifier.testTag("meal_checkbox_${meal.id}")
            )
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(SkyBluePrimary.copy(alpha = 0.35f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(slotLabel, color = GoldAccent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(EmeraldSuccess.copy(alpha = 0.22f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("+${meal.calories} kcal", color = EmeraldSuccess, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = meal.title,
                    color = if (consumed) Color.White.copy(alpha = 0.65f) else Color.White,
                    fontWeight = FontWeight.Bold,
                    textDecoration = if (consumed) TextDecoration.LineThrough else TextDecoration.None
                )
                Text(
                    text = "پروتئین: ${meal.proteinGrams}g • کربو: ${meal.carbsGrams}g • چربی: ${meal.fatGrams}g",
                    color = Color(0xFF90CAF9),
                    style = MaterialTheme.typography.labelSmall
                )
                if (meal.calorieSource.isNotBlank()) {
                    Text(
                        text = meal.calorieSource,
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 10.sp
                    )
                }
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "حذف وعده", tint = Color.White.copy(alpha = 0.72f))
            }
        }
    }
}

@Composable
fun InteractiveSupplementCard(
    sup: SupplementLogDoc,
    takenToday: Boolean,
    isEn: Boolean,
    onToggleTaken: () -> Unit,
    onDelete: () -> Unit
) {
    val isPharmacyDrug = sup.category.contains("دارو") || sup.category.contains("ویتامین") || sup.category.contains("Drug", ignoreCase = true)
    val badgeColor = if (isPharmacyDrug) EnergyOrange else SkyBluePrimary

    Beveled3DCard(onClick = onToggleTaken) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = takenToday,
                onCheckedChange = { onToggleTaken() },
                colors = CheckboxDefaults.colors(
                    checkedColor = EmeraldSuccess,
                    uncheckedColor = GoldAccent,
                    checkmarkColor = Color(0xFF042212)
                ),
                modifier = Modifier.testTag("supplement_checkbox_${sup.id}")
            )
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(badgeColor.copy(alpha = 0.25f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Icon(
                            imageVector = if (isPharmacyDrug) Icons.Default.Medication else Icons.Default.FitnessCenter,
                            contentDescription = null,
                            tint = if (isPharmacyDrug) Color(0xFFFFCC80) else Color(0xFF81D4FA),
                            modifier = Modifier.size(11.dp)
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = sup.category.ifBlank { if (isEn) "Supplement" else "مکمل ورزشی" },
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (sup.calories > 0) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(EmeraldSuccess.copy(alpha = 0.2f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("+${sup.calories} kcal", color = EmeraldSuccess, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = sup.name,
                    color = if (takenToday) Color.White.copy(alpha = 0.65f) else Color.White,
                    fontWeight = FontWeight.Bold,
                    textDecoration = if (takenToday) TextDecoration.LineThrough else TextDecoration.None
                )
                Text(
                    text = "${sup.dosage} • ${if (isEn) sup.timingEn else sup.timingFa}",
                    color = GoldAccent,
                    style = MaterialTheme.typography.labelSmall
                )
                if (sup.notes.isNotBlank()) {
                    Text(sup.notes, color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp)
                }
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "حذف مکمل", tint = Color.White.copy(alpha = 0.72f))
            }
        }
    }
}
