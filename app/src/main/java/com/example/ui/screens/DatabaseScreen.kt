package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.catalog.ExerciseCatalog
import com.example.data.model.AppLanguage
import com.example.data.model.ExerciseItem
import com.example.data.model.MuscleGroup
import com.example.data.model.SettingsCategory
import com.example.data.model.TtsAccent
import com.example.data.preferences.AppSettingsState
import com.example.ui.components.Beveled3DButton
import com.example.ui.components.Beveled3DCard
import com.example.ui.components.ExerciseMediaDialog
import com.example.ui.components.SectionTopHeader
import com.example.ui.components.exercisePhotoRes
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.QuizBluePrimary
import com.example.viewmodel.AiResponseState
import com.example.viewmodel.GymViewModel

@Composable
fun DatabaseScreen(
    vm: GymViewModel,
    settings: AppSettingsState,
    aiState: AiResponseState,
    contentPaddingBottom: PaddingValues = PaddingValues(0.dp)
) {
    val isEn = settings.language == AppLanguage.EN
    var query by remember { mutableStateOf("") }
    var selectedMuscle by remember { mutableStateOf<MuscleGroup?>(null) }
    var mediaDialogExercise by remember { mutableStateOf<ExerciseItem?>(null) }
    var showVoiceSettings by remember { mutableStateOf(false) }

    val filtered = remember(query, selectedMuscle) {
        ExerciseCatalog.exercises.filter { ex ->
            val matchesMuscle = selectedMuscle == null || ex.muscleGroup == selectedMuscle
            val q = query.trim().lowercase()
            val matchesQuery = q.isBlank() ||
                ex.nameFa.lowercase().contains(q) ||
                ex.nameEn.lowercase().contains(q) ||
                ex.finglish.lowercase().contains(q)
            matchesMuscle && matchesQuery
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 12.dp,
            end = 12.dp,
            top = 10.dp,
            bottom = contentPaddingBottom.calculateBottomPadding() + 20.dp
        ),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            SectionTopHeader(
                title = if (isEn) "Exercise Bank" else "بانک حرکات بدنسازی",
                subtitle = if (isEn) "31+ moves with real photos, video & voice coach" else "۳۱+ حرکت با عکس واقعی، فیلم آموزشی و گوینده",
                onBack = { vm.navigateBack() },
                onOpenSettings = { vm.playTap(); showVoiceSettings = true },
                settingsContentDesc = "تنظیمات صوتی بانک حرکات",
                settingsTestTag = "database_settings_button"
            )
        }
        item {
            Beveled3DCard {
                Text(
                    if (isEn) "Bodybuilding Exercises — Photos & Form Videos" else "بانک حرکات بدنسازی — عکس واقعی و فیلم آموزشی",
                    color = GoldAccent,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = GoldAccent) },
                    label = { Text(if (isEn) "Search Persian, English, or Finglish..." else "جستجو (مثلاً بالاسینه دمبل، squat یا pors)...") },
                    modifier = Modifier.fillMaxWidth().testTag("exercise_search_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = GoldAccent,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.4f)
                    )
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        FilterChip(
                            selected = selectedMuscle == null,
                            onClick = { vm.playTap(); selectedMuscle = null },
                            label = { Text(if (isEn) "All" else "همه عضلات") }
                        )
                    }
                    items(MuscleGroup.entries) { mg ->
                        FilterChip(
                            selected = selectedMuscle == mg,
                            onClick = { vm.playTap(); selectedMuscle = mg },
                            label = { Text(if (isEn) mg.labelEn else mg.labelFa) }
                        )
                    }
                }
            }
        }

        if (aiState is AiResponseState.Success || aiState is AiResponseState.Error || aiState is AiResponseState.Loading) {
            item {
                Beveled3DCard {
                    Text("مربی فرم حرکت هوش مصنوعی:", color = GoldAccent, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    when (aiState) {
                        AiResponseState.Loading -> Text("در حال آماده‌سازی راهنمای تخصصی حرکت...", color = Color.White)
                        is AiResponseState.Success -> Text(aiState.text, color = Color.White, style = MaterialTheme.typography.bodySmall)
                        is AiResponseState.Error -> Text(aiState.message, color = Color(0xFFFF8A80))
                        AiResponseState.Idle -> Unit
                    }
                }
            }
        }

        items(filtered, key = { it.id }) { ex ->
            Beveled3DCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Realistic Exercise Photo Thumbnail with Video Play Overlay
                    Box(
                        modifier = Modifier
                            .size(82.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.5.dp, GoldAccent.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .clickable { vm.playTap(); mediaDialogExercise = ex }
                    ) {
                        Image(
                            painter = painterResource(id = exercisePhotoRes(ex)),
                            contentDescription = ex.nameFa,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.65f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = "پخش فیلم حرکت", tint = GoldAccent, modifier = Modifier.size(20.dp))
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(if (isEn) ex.nameEn else "${ex.nameFa} (${ex.nameEn})", color = Color.White, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(2.dp))
                        Text(
                            "${if (isEn) ex.muscleGroup.labelEn else ex.muscleGroup.labelFa} • ${ex.setsReps} • ~${ex.caloriesPer10Min} kcal/10m • ${if (isEn) ex.difficultyEn else ex.difficultyFa}",
                            color = EmeraldSuccess,
                            style = MaterialTheme.typography.labelSmall
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            if (isEn) ex.formTipEn else "نکته اجرا: ${ex.formTipFa}",
                            color = Color.White.copy(alpha = 0.9f),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    IconButton(onClick = {
                        val line = if (isEn) "${ex.nameEn}. ${ex.formTipEn}" else "${ex.nameFa}. ${ex.formTipFa}"
                        vm.soundEngine.speak(line, settings.ttsAccent, settings.ttsFemaleVoice, settings.ttsSpeed, settings.ttsPauseBetweenLines)
                    }) {
                        Icon(Icons.Default.VolumeUp, contentDescription = "پخش صوتی نحوه اجرا", tint = GoldAccent)
                    }
                }

                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Beveled3DButton(
                        text = if (isEn) "Photo & Video" else "عکس و فیلم حرکت",
                        icon = Icons.Default.PlayCircle,
                        containerColor = QuizBluePrimary,
                        modifier = Modifier.weight(1f),
                        testTag = "exercise_media_${ex.id}",
                        onClick = { vm.playTap(); mediaDialogExercise = ex }
                    )
                    Beveled3DButton(
                        text = if (isEn) "AI Alternatives" else "جایگزین و نکات AI",
                        icon = Icons.Default.AutoAwesome,
                        containerColor = Color(0xFF00838F),
                        lipColor = Color(0xFF004D56),
                        modifier = Modifier.weight(1f),
                        onClick = {
                            vm.askAi("برای حرکت بدنسازی ${ex.nameFa} (${ex.nameEn}) دو جایگزین عالی و ۳ اشتباه رایج هنگام اجرا را توضیح بده.")
                        }
                    )
                }
            }
        }
    }

    mediaDialogExercise?.let { ex ->
        ExerciseMediaDialog(
            exercise = ex,
            isEn = isEn,
            onSpeakTip = {
                val line = if (isEn) "${ex.nameEn}. ${ex.formTipEn}" else "${ex.nameFa}. ${ex.formTipFa}"
                vm.soundEngine.speak(line, settings.ttsAccent, settings.ttsFemaleVoice, settings.ttsSpeed, settings.ttsPauseBetweenLines)
            },
            onDismiss = { mediaDialogExercise = null }
        )
    }

    if (showVoiceSettings) {
        AlertDialog(
            onDismissRequest = { showVoiceSettings = false },
            containerColor = Color(0xFF0B2545),
            title = { Text(if (isEn) "Voice Coach Settings" else "تنظیمات اختصاصی گوینده حرکات", color = GoldAccent, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(if (isEn) "Enable voice tips (TTS)" else "فعال‌بودن گوینده صوتی", color = Color.White)
                        Switch(checked = settings.ttsEnabled, onCheckedChange = { vm.setTtsConfig(enabled = it) })
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(if (settings.ttsFemaleVoice) (if (isEn) "Female voice" else "نوع صدا: خانم") else (if (isEn) "Male voice" else "نوع صدا: آقا"), color = Color.White)
                        Switch(checked = settings.ttsFemaleVoice, onCheckedChange = { vm.setTtsConfig(female = it) })
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(TtsAccent.entries) { acc ->
                            FilterChip(
                                selected = settings.ttsAccent == acc,
                                onClick = { vm.setTtsConfig(accent = acc) },
                                label = { Text(if (isEn) acc.labelEn else acc.labelFa) }
                            )
                        }
                    }
                    Text(if (isEn) "Speed: ${"%.2f".format(settings.ttsSpeed)}x" else "سرعت گوینده: ${"%.2f".format(settings.ttsSpeed)}x", color = GoldAccent)
                    Slider(
                        value = settings.ttsSpeed,
                        onValueChange = { vm.setTtsConfig(speed = it) },
                        valueRange = 0.6f..1.75f,
                        colors = SliderDefaults.colors(thumbColor = EmeraldSuccess, activeTrackColor = EmeraldSuccess)
                    )
                    Beveled3DButton(
                        text = if (isEn) "Test Voice" else "تست صدا",
                        containerColor = QuizBluePrimary,
                        onClick = { vm.testTtsSample() }
                    )
                    Beveled3DButton(
                        text = if (isEn) "More AI & Audio Settings" else "تنظیمات کامل هوش مصنوعی",
                        containerColor = EmeraldSuccess,
                        contentColor = Color(0xFF042212),
                        onClick = {
                            showVoiceSettings = false
                            vm.openSettingsCategory(SettingsCategory.AI_TTS)
                        }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showVoiceSettings = false }) { Text(if (isEn) "Done" else "بستن", color = GoldAccent, fontWeight = FontWeight.Bold) }
            }
        )
    }
}
