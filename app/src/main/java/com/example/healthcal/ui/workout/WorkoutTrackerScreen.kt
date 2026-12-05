package com.example.healthcal.ui.workout

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.healthcal.data.model.WorkoutLog

private data class PopularWorkoutPreset(
    val title: String,
    val defaultIntensity: String,
    val emoji: String
)

private val popularWorkouts = listOf(
    PopularWorkoutPreset("Lari / Jogging", "Sedang", "🏃"),
    PopularWorkoutPreset("Bersepeda", "Sedang", "🚴"),
    PopularWorkoutPreset("Gym & Beban", "Berat", "🏋️"),
    PopularWorkoutPreset("Yoga / Stretching", "Ringan", "🧘"),
    PopularWorkoutPreset("Jalan Cepat", "Ringan", "🚶")
)

@Composable
fun WorkoutTrackerScreen(
    viewModel: WorkoutViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showFormSheet by remember { mutableStateOf(false) }
    var showTargetDialog by remember { mutableStateOf(false) }
    var editingWorkout by remember { mutableStateOf<WorkoutLog?>(null) }
    var presetWorkout by remember { mutableStateOf<PopularWorkoutPreset?>(null) }
    var workoutToDelete by remember { mutableStateOf<WorkoutLog?>(null) }

    LaunchedEffect(uiState.saved) {
        if (uiState.saved) {
            showFormSheet = false
            editingWorkout = null
            presetWorkout = null
            viewModel.clearFeedback()
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 1. Header Judul Halaman
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("💪", fontSize = 18.sp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Pelacak Olahraga",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            )
                            Text(
                                text = "Aktivitas & Pembakaran Kalori",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    TextButton(onClick = { viewModel.refresh() }) {
                        Text(
                            text = "Segarkan",
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Pesan Error jika ada
            if (uiState.error != null) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.1f)
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("⚠️", fontSize = 16.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = uiState.error.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // 2. Kartu Ringkasan "Target Harian Kamu" (Default 0)
            item {
                DailyWorkoutSummaryCard(
                    totalCaloriesBurned = uiState.totalCaloriesBurned,
                    targetCalories = uiState.targetCaloriesBurned,
                    totalDurationMinutes = uiState.totalDurationMinutes,
                    targetDuration = uiState.targetDurationMinutes,
                    totalSessions = uiState.workouts.size,
                    dominantIntensity = uiState.workouts.firstOrNull()?.intensitas ?: "-",
                    onEditTargetClick = { showTargetDialog = true }
                )
            }

            // 3. Tombol Utama "+ Catat Olahraga Baru"
            item {
                Button(
                    onClick = {
                        editingWorkout = null
                        presetWorkout = null
                        showFormSheet = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text(
                        text = "+ Catat Olahraga Baru",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            // 4. Bagian Kategori Populer
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Kategori Populer",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        )
                        Text(
                            text = "Pilih Cepat",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        )
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(popularWorkouts) { preset ->
                            PopularCategoryCard(
                                preset = preset,
                                onClick = {
                                    editingWorkout = null
                                    presetWorkout = preset
                                    showFormSheet = true
                                }
                            )
                        }
                    }
                }
            }

            // 5. Header Daftar Aktivitas Tercatat Hari Ini
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Aktivitas Tercatat Hari Ini",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    )
                    Text(
                        text = "${uiState.workouts.size} Sesi",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 6. Daftar Riwayat Workout
            if (uiState.loading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }
            } else if (uiState.workouts.isEmpty()) {
                item {
                    EmptyWorkoutCard(
                        onAddClick = {
                            editingWorkout = null
                            presetWorkout = null
                            showFormSheet = true
                        }
                    )
                }
            } else {
                items(
                    items = uiState.workouts,
                    key = { it.id }
                ) { workout ->
                    WorkoutHistoryItemCard(
                        workout = workout,
                        onEditClick = {
                            presetWorkout = null
                            editingWorkout = workout
                            showFormSheet = true
                        },
                        onDeleteClick = {
                            workoutToDelete = workout
                        }
                    )
                }
            }

            // 7. Kartu Tips Sehat Hari Ini
            item {
                HealthyTipCard()
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    // Dialog Atur Preferensi Target Harian
    if (showTargetDialog) {
        SetWorkoutTargetDialog(
            currentCalorieTarget = uiState.targetCaloriesBurned,
            currentDurationTarget = uiState.targetDurationMinutes,
            onDismiss = { showTargetDialog = false },
            onSave = { calTarget, durTarget ->
                viewModel.updateTargets(calTarget, durTarget)
                showTargetDialog = false
            }
        )
    }

    // BottomSheet Form Tambah & Edit Olahraga
    if (showFormSheet) {
        AddEditWorkoutBottomSheet(
            editingWorkout = editingWorkout,
            preset = presetWorkout,
            isSaving = uiState.saving,
            onDismiss = {
                showFormSheet = false
                editingWorkout = null
                presetWorkout = null
            },
            onSave = { name, intensity, duration, calories, notes ->
                val targetEdit = editingWorkout
                if (targetEdit != null) {
                    viewModel.updateWorkout(
                        id = targetEdit.id,
                        activityName = name,
                        intensity = intensity,
                        durationMinutes = duration,
                        caloriesBurned = calories,
                        notes = notes
                    )
                } else {
                    viewModel.addWorkout(
                        activityName = name,
                        intensity = intensity,
                        durationMinutes = duration,
                        caloriesBurned = calories,
                        notes = notes
                    )
                }
            }
        )
    }

    // Dialog Konfirmasi Hapus
    workoutToDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { workoutToDelete = null },
            title = { Text("Hapus Aktivitas?") },
            text = { Text("Catatan \"${item.activityName}\" akan dihapus dari riwayat hari ini.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteWorkout(item.id)
                        workoutToDelete = null
                    }
                ) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { workoutToDelete = null }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun DailyWorkoutSummaryCard(
    totalCaloriesBurned: Int,
    targetCalories: Int,
    totalDurationMinutes: Int,
    targetDuration: Int,
    totalSessions: Int,
    dominantIntensity: String,
    onEditTargetClick: () -> Unit
) {
    val progress = if (targetCalories > 0) {
        (totalCaloriesBurned.toFloat() / targetCalories.toFloat()).coerceIn(0f, 1f)
    } else 0f
    val percentage = (progress * 100).toInt()
    val remainingCalories = (targetCalories - totalCaloriesBurned).coerceAtLeast(0)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "AKTIVITAS & PEMBAKARAN",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 0.8.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    Text(
                        text = "Target Harian Kamu",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.clickable(onClick = onEditTargetClick)
                ) {
                    Text(
                        text = "Atur Target",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.background,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Kalori Terbakar",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "$totalCaloriesBurned",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "/ $targetCalories kkal",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                        }
                        val statusText = when {
                            targetCalories == 0 -> "🔥 Ketuk 'Atur Target' sesuai preferensi"
                            remainingCalories > 0 -> "🔥 Tersisa $remainingCalories kkal lagi"
                            else -> "🎉 Target kalori tercapai!"
                        }
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Medium
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Box(
                        modifier = Modifier.size(72.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxSize(),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            strokeWidth = 7.dp,
                            strokeCap = StrokeCap.Round
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$percentage%",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            )
                            Text(
                                text = "tercapai",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MiniStatBox(
                    modifier = Modifier.weight(1f),
                    label = "⏱️ Durasi",
                    mainValue = "$totalDurationMinutes/$targetDuration",
                    subValue = "Menit"
                )
                MiniStatBox(
                    modifier = Modifier.weight(1f),
                    label = "📋 Total Sesi",
                    mainValue = "$totalSessions",
                    subValue = "Aktivitas"
                )
                MiniStatBox(
                    modifier = Modifier.weight(1f),
                    label = "⚡ Intensitas",
                    mainValue = dominantIntensity,
                    subValue = "Terakhir"
                )
            }
        }
    }
}

@Composable
private fun SetWorkoutTargetDialog(
    currentCalorieTarget: Int,
    currentDurationTarget: Int,
    onDismiss: () -> Unit,
    onSave: (calorieTarget: Int, durationTarget: Int) -> Unit
) {
    var calorieInput by remember {
        mutableStateOf(if (currentCalorieTarget == 0) "" else currentCalorieTarget.toString())
    }
    var durationInput by remember {
        mutableStateOf(if (currentDurationTarget == 0) "" else currentDurationTarget.toString())
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Preferensi Target Olahraga",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Sesuaikan target pembakaran kalori dan durasi olahraga harianmu.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = calorieInput,
                    onValueChange = { calorieInput = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Target Kalori Terbakar (kkal)") },
                    placeholder = { Text("0") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )
                OutlinedTextField(
                    value = durationInput,
                    onValueChange = { durationInput = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Target Durasi Harian (Menit)") },
                    placeholder = { Text("0") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cal = calorieInput.toIntOrNull() ?: 0
                    val dur = durationInput.toIntOrNull() ?: 0
                    onSave(cal, dur)
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("Simpan Target")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}

@Composable
private fun MiniStatBox(
    modifier: Modifier = Modifier,
    label: String,
    mainValue: String,
    subValue: String
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = mainValue,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subValue,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun PopularCategoryCard(
    preset: PopularWorkoutPreset,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(136.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Text(preset.emoji, fontSize = 18.sp)
            }
            Text(
                text = preset.title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Column {
                Text(
                    text = "Intensitas ${preset.defaultIntensity}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Isi durasi & kalori",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun WorkoutHistoryItemCard(
    workout: WorkoutLog,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Text(getWorkoutEmoji(workout.activityName), fontSize = 18.sp)
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = workout.activityName,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (!workout.catatan.isNullOrBlank()) workout.catatan
                        else "Sesi olahraga harian",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = workout.intensitas,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "⏱️ ${workout.durationMinutes} mnt",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    Text(
                        text = "🔥 ${workout.caloriesBurned.toInt()} kkal",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(
                        onClick = onEditClick,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Text(
                            text = "Edit",
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                    TextButton(
                        onClick = onDeleteClick,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Text(
                            text = "Hapus",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyWorkoutCard(onAddClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("🏃", style = MaterialTheme.typography.titleLarge)
            }
            Text(
                text = "Belum ada aktivitas olahraga hari ini",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Mulai catat sesi latihanmu atau pilih dari kategori populer di atas.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedButton(
                onClick = onAddClick,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
            ) {
                Text("Tambah Sekarang", color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun HealthyTipCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Text("💡", fontSize = 18.sp)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Tips Sehat Hari Ini",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )
                Text(
                    text = "Minum 250 ml air mineral setelah kardio untuk menjaga hidrasi dan metabolisme optimal.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddEditWorkoutBottomSheet(
    editingWorkout: WorkoutLog?,
    preset: PopularWorkoutPreset?,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (name: String, intensity: String, duration: Int, calories: Double, notes: String?) -> Unit
) {
    var activityName by remember {
        mutableStateOf(editingWorkout?.activityName ?: preset?.title ?: "")
    }
    var selectedIntensity by remember {
        mutableStateOf(editingWorkout?.intensitas ?: preset?.defaultIntensity ?: "Sedang")
    }
    var durationText by remember {
        mutableStateOf(editingWorkout?.durationMinutes?.toString() ?: "")
    }
    var caloriesText by remember {
        mutableStateOf(editingWorkout?.caloriesBurned?.toInt()?.toString() ?: "")
    }
    var notes by remember {
        mutableStateOf(editingWorkout?.catatan ?: "")
    }
    var validationError by remember { mutableStateOf<String?>(null) }

    val intensities = listOf("Ringan", "Sedang", "Berat")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = if (editingWorkout != null) "Edit Aktivitas Olahraga" else "Catat Olahraga Baru",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            )

            OutlinedTextField(
                value = activityName,
                onValueChange = { activityName = it },
                label = { Text("Nama / Jenis Olahraga") },
                placeholder = { Text("Misal: Lari Pagi, Gym, Bersepeda") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Intensitas",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    intensities.forEach { level ->
                        val isSelected = selectedIntensity == level
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedIntensity = level },
                            label = { Text(level) },
                            modifier = Modifier.weight(1f),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = durationText,
                    onValueChange = { durationText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Durasi (Menit)") },
                    placeholder = { Text("0") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                )

                OutlinedTextField(
                    value = caloriesText,
                    onValueChange = { caloriesText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("Kalori (kkal)") },
                    placeholder = { Text("0") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                )
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Catatan (Opsional)") },
                placeholder = { Text("Misal: 3.8 km, 4 set dumbbell") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                maxLines = 2
            )

            if (validationError != null) {
                Text(
                    text = validationError.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Button(
                onClick = {
                    val duration = durationText.toIntOrNull() ?: 0
                    val calories = caloriesText.toDoubleOrNull() ?: 0.0
                    when {
                        activityName.isBlank() -> validationError = "Nama olahraga wajib diisi"
                        duration <= 0 -> validationError = "Durasi harus lebih dari 0 menit"
                        calories < 0 -> validationError = "Estimasi kalori tidak valid"
                        else -> {
                            validationError = null
                            onSave(activityName.trim(), selectedIntensity, duration, calories, notes)
                        }
                    }
                },
                enabled = !isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = if (editingWorkout != null) "Simpan Perubahan" else "Simpan Aktivitas",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

private fun getWorkoutEmoji(activityName: String): String {
    val lower = activityName.lowercase()
    return when {
        "lari" in lower || "jogging" in lower -> "🏃"
        "sepeda" in lower || "cycling" in lower -> "🚴"
        "yoga" in lower || "stretch" in lower -> "🧘"
        "jalan" in lower || "walk" in lower -> "🚶"
        "renang" in lower || "swim" in lower -> "🏊"
        else -> "🏋️"
    }
}