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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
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
import com.example.data.preferences.AppSettingsState
import com.example.ui.components.Beveled3DButton
import com.example.ui.components.Beveled3DCard
import com.example.ui.components.ExerciseMediaDialog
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
    aiState: AiResponseState
) {
    val isEn = settings.language == AppLanguage.EN
    var query by remember { mutableStateOf("") }
    var selectedMuscle by remember { mutableStateOf<MuscleGroup?>(null) }
    var mediaDialogExercise by remember { mutableStateOf<ExerciseItem?>(null) }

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
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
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
}
