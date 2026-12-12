package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.ExerciseCatalog
import com.example.data.model.ManualExerciseDraft
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.HeartCrimson
import com.example.ui.theme.QuizBluePrimary

@Composable
fun ManualWorkoutBuilderDialog(
    isEn: Boolean,
    onConfirm: (title: String, dayLabel: String, exercisesSummary: String, totalSets: Int, mins: Int, calories: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val weekDays = remember(isEn) {
        if (isEn) listOf("Saturday", "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday")
        else listOf("شنبه", "یک‌شنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنج‌شنبه", "جمعه")
    }
    var title by remember { mutableStateOf(if (isEn) "Chest & Arms Hypertrophy" else "برنامه سینه و جلو بازو") }
    var selectedDay by remember { mutableStateOf(weekDays.first()) }
    var nextId by remember { mutableLongStateOf(2L) }

    val exerciseRows = remember {
        mutableStateListOf(
            ManualExerciseDraft(
                id = 1L,
                name = if (isEn) "Incline Dumbbell Press" else "پرس بالاسینه دمبل",
                sets = 4,
                reps = "10",
                weightKg = "20",
                restSec = 90
            )
        )
    }

    val totalSets = exerciseRows.sumOf { it.sets.coerceAtLeast(1) }
    val estimatedMins = (totalSets * 3 + 8).coerceIn(15, 240)
    val estimatedCalories = (totalSets * 22).coerceIn(80, 2000)

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedBorderColor = GoldAccent,
        unfocusedBorderColor = Color.White.copy(alpha = 0.35f),
        focusedLabelColor = GoldAccent,
        unfocusedLabelColor = Color.White.copy(alpha = 0.72f)
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF0A1F3F),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.FitnessCenter, contentDescription = null, tint = GoldAccent)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isEn) "Structured Workout Builder" else "فرم پیشرفته ثبت برنامه تمرینی",
                    color = GoldAccent,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(if (isEn) "Workout Title" else "عنوان برنامه (مثلاً سینه و سرشانه)") },
                    colors = fieldColors,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("manual_workout_title_input")
                )

                Text(
                    text = if (isEn) "Training Day" else "روز تمرین",
                    color = GoldAccent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(weekDays) { day ->
                        FilterChip(
                            selected = selectedDay == day,
                            onClick = { selectedDay = day },
                            label = { Text(day, fontSize = 11.sp) }
                        )
                    }
                }

                Text(
                    text = if (isEn) "Quick-pick exercise to add:" else "افزودن سریع از حرکات استاندارد:",
                    color = EmeraldSuccess,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ExerciseCatalog.exercises.take(12), key = { it.id }) { ex ->
                        FilterChip(
                            selected = false,
                            onClick = {
                                exerciseRows.add(
                                    ManualExerciseDraft(
                                        id = nextId++,
                                        name = if (isEn) ex.nameEn else ex.nameFa,
                                        sets = 4,
                                        reps = "10",
                                        weightKg = "",
                                        restSec = 90
                                    )
                                )
                            },
                            label = { Text("+ ${if (isEn) ex.nameEn else ex.nameFa}", fontSize = 10.sp) }
                        )
                    }
                }

                exerciseRows.forEachIndexed { index, row ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                            .border(1.dp, GoldAccent.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isEn) "Exercise #${index + 1}" else "حرکت شماره ${index + 1}",
                                color = GoldAccent,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            if (exerciseRows.size > 1) {
                                IconButton(
                                    onClick = { exerciseRows.removeAt(index) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "حذف حرکت", tint = HeartCrimson)
                                }
                            }
                        }

                        OutlinedTextField(
                            value = row.name,
                            onValueChange = { updated -> exerciseRows[index] = row.copy(name = updated) },
                            label = { Text(if (isEn) "Exercise Name" else "نام حرکت (مثلاً پرس بالاسینه دمبل)") },
                            colors = fieldColors,
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("manual_ex_name_$index")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Sets stepper
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.White.copy(alpha = 0.06f))
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                IconButton(
                                    onClick = { if (row.sets > 1) exerciseRows[index] = row.copy(sets = row.sets - 1) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.Default.Remove, contentDescription = "کاهش ست", tint = GoldAccent)
                                }
                                Text(
                                    text = "${row.sets} ست",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                                IconButton(
                                    onClick = { if (row.sets < 15) exerciseRows[index] = row.copy(sets = row.sets + 1) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "افزایش ست", tint = EmeraldSuccess)
                                }
                            }

                            OutlinedTextField(
                                value = row.reps,
                                onValueChange = { updated -> exerciseRows[index] = row.copy(reps = updated) },
                                label = { Text(if (isEn) "Reps" else "تکرار") },
                                colors = fieldColors,
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = row.weightKg,
                                onValueChange = { updated -> exerciseRows[index] = row.copy(weightKg = updated.filter { ch -> ch.isDigit() || ch == '.' }) },
                                label = { Text(if (isEn) "Weight (kg)" else "وزنه (کیلو)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = fieldColors,
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = row.restSec.toString(),
                                onValueChange = { updated ->
                                    val sec = updated.filter { it.isDigit() }.toIntOrNull() ?: 60
                                    exerciseRows[index] = row.copy(restSec = sec.coerceIn(10, 300))
                                },
                                label = { Text(if (isEn) "Rest (s)" else "استراحت (ث)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = fieldColors,
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                Beveled3DButton(
                    text = if (isEn) "+ Add Another Exercise" else "+ افزودن حرکت جدید به برنامه",
                    icon = Icons.Default.Add,
                    containerColor = QuizBluePrimary,
                    testTag = "manual_add_exercise_row_button",
                    onClick = {
                        exerciseRows.add(ManualExerciseDraft(id = nextId++, name = "", sets = 4, reps = "10", weightKg = "", restSec = 90))
                    }
                )

                Text(
                    text = if (isEn) "Summary: ${exerciseRows.size} exercises • $totalSets total sets • ~$estimatedMins min • ~$estimatedCalories kcal"
                    else "خلاصه خودکار: ${exerciseRows.size} حرکت • $totalSets ست کل • ~$estimatedMins دقیقه • ~$estimatedCalories kcal",
                    color = EmeraldSuccess,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val formattedSummary = exerciseRows.mapIndexedNotNull { idx, r ->
                        val cleanName = r.name.trim().ifBlank { return@mapIndexedNotNull null }
                        val weightPart = if (r.weightKg.isNotBlank()) " • وزنه ${r.weightKg}kg" else ""
                        "${idx + 1}. $cleanName — ${r.sets} ست × ${r.reps.ifBlank { "10" }} تکرار$weightPart (استراحت ${r.restSec}ث)"
                    }.joinToString("\n").ifBlank { "۱. پرس بالاسینه دمبل — ۴ ست × ۱۰ تکرار" }
                    onConfirm(
                        title.trim().ifBlank { "برنامه تمرینی جدید" },
                        selectedDay,
                        formattedSummary,
                        totalSets,
                        estimatedMins,
                        estimatedCalories
                    )
                },
                modifier = Modifier.testTag("manual_workout_save_button")
            ) {
                Text(if (isEn) "Save Workout" else "ذخیره برنامه", color = EmeraldSuccess, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isEn) "Cancel" else "لغو", color = Color.White)
            }
        }
    )
}
