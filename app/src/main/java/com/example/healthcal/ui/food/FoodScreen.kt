package com.example.healthcal.ui.food

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.healthcal.data.model.FoodLog
import com.example.healthcal.ui.components.AppTabHeader
import com.example.healthcal.ui.components.HealthCalCard
import com.example.healthcal.ui.components.SectionTitleRow
import com.example.healthcal.ui.components.healthCalTextFieldColors

@Composable
fun FoodScreen(
    viewModel: FoodViewModel,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showAdd by remember { mutableStateOf(false) }
    var foodToDelete by remember { mutableStateOf<FoodLog?>(null) }

    LaunchedEffect(state.saved) {
        if (state.saved) {
            showAdd = false
            viewModel.clearFeedback()
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            AppTabHeader(
                title = "Catatan makanan",
                subtitle = "Catat dan pantau asupanmu",
                onProfileClick = onProfileClick
            )
        }

        item {
            HealthCalCard(shape = RoundedCornerShape(22.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "TOTAL KALORI MAKANAN",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "${state.calories} kkal",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        "${state.foods.size} item",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            SectionTitleRow(
                title = "Asupan hari ini",
                actionLabel = "+ Tambah",
                onActionClick = {
                    viewModel.clearFeedback()
                    showAdd = true
                }
            )
        }

        when {
            state.loading -> item {
                Box(Modifier.fillMaxWidth().padding(28.dp), Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }
            state.error != null -> item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                    Column(Modifier.padding(16.dp)) {
                        Text(state.error ?: "", color = MaterialTheme.colorScheme.onErrorContainer)
                        TextButton(onClick = viewModel::refresh) { Text("Coba lagi") }
                    }
                }
            }
            state.foods.isEmpty() -> item {
                EmptyFoodCard(onAdd = {
                    viewModel.clearFeedback()
                    showAdd = true
                })
            }
            else -> items(state.foods, key = { "food_screen_${it.id}" }) { food ->
                FoodItemCard(
                    food = food,
                    isDeleting = state.deletingId == food.id,
                    onEdit = { viewModel.startEdit(food) },
                    onDelete = { foodToDelete = food }
                )
            }
        }
    }

    // Dialog Tambah Makanan
    if (showAdd) {
        FoodFormDialog(
            title = "Tambah makanan",
            saving = state.saving,
            error = state.error,
            onDismiss = {
                showAdd = false
                viewModel.clearFeedback()
            },
            onSave = { name, meal, calories, portion, carbs, protein, fat ->
                viewModel.addFood(name, meal, calories, portion, carbs, protein, fat)
            }
        )
    }

    // Dialog Edit Makanan
    state.editingFood?.let { editing ->
        FoodFormDialog(
            title = "Edit makanan",
            initialFood = editing,
            saving = state.saving,
            error = state.error,
            onDismiss = { viewModel.cancelEdit() },
            onSave = { name, meal, calories, portion, carbs, protein, fat ->
                viewModel.updateFood(editing.id, name, meal, calories, portion, carbs, protein, fat)
            }
        )
    }

    // Dialog Konfirmasi Hapus
    foodToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { foodToDelete = null },
            title = {
                Text(
                    "Hapus makanan?",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    "Yakin ingin menghapus \"${target.foodName}\" dari catatan hari ini?",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteFood(target.id)
                        foodToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { foodToDelete = null }) {
                    Text("Batal", color = MaterialTheme.colorScheme.primary)
                }
            },
            shape = RoundedCornerShape(24.dp),
            containerColor = MaterialTheme.colorScheme.surface
        )
    }
}

@Composable
private fun EmptyFoodCard(onAdd: () -> Unit) {
    HealthCalCard(shape = RoundedCornerShape(22.dp)) {
        Column(
            Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                Modifier
                    .size(52.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                Alignment.Center
            ) {
                Text("🍽", style = MaterialTheme.typography.titleLarge)
            }
            Spacer(Modifier.height(12.dp))
            Text("Belum ada makanan", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
            Text("Mulai catat asupanmu hari ini", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            TextButton(onClick = onAdd) { Text("Tambah makanan", color = MaterialTheme.colorScheme.primary) }
        }
    }
}

@Composable
private fun FoodItemCard(
    food: FoodLog,
    isDeleting: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    HealthCalCard(shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(food.foodName, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                    Text(
                        "${food.kategori}  ·${food.portion ?: 1.0} porsi",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                    val macros = listOfNotNull(
                        food.protein?.let { "P ${it.toInt()}g" },
                        food.karbohidrat?.let { "K ${it.toInt()}g" },
                        food.lemak?.let { "L ${it.toInt()}g" }
                    ).joinToString("   ")
                    if (macros.isNotBlank()) {
                        Text(macros, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelSmall)
                    }
                }
                Text(
                    "${food.kalori.toInt()} kkal",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(8.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onEdit,
                    enabled = !isDeleting,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text("Edit", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
                }
                TextButton(
                    onClick = onDelete,
                    enabled = !isDeleting,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    if (isDeleting) {
                        CircularProgressIndicator(Modifier.size(14.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.error)
                    } else {
                        Text("Hapus", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun FoodFormDialog(
    title: String,
    initialFood: FoodLog? = null,
    saving: Boolean,
    error: String?,
    onDismiss: () -> Unit,
    onSave: (String, String, Double, String, Double?, Double?, Double?) -> Unit
) {
    var name by remember(initialFood) { mutableStateOf(initialFood?.foodName ?: "") }
    var meal by remember(initialFood) { mutableStateOf(initialFood?.kategori ?: "Sarapan") }
    var calories by remember(initialFood) {
        mutableStateOf(initialFood?.kalori?.let { if (it % 1.0 == 0.0) it.toInt().toString() else it.toString() } ?: "")
    }
    var portion by remember(initialFood) {
        mutableStateOf(initialFood?.portion?.let { if (it % 1.0 == 0.0) it.toInt().toString() else it.toString() } ?: "1")
    }
    var carbs by remember(initialFood) {
        mutableStateOf(initialFood?.karbohidrat?.let { if (it % 1.0 == 0.0) it.toInt().toString() else it.toString() } ?: "")
    }
    var protein by remember(initialFood) {
        mutableStateOf(initialFood?.protein?.let { if (it % 1.0 == 0.0) it.toInt().toString() else it.toString() } ?: "")
    }
    var fat by remember(initialFood) {
        mutableStateOf(initialFood?.lemak?.let { if (it % 1.0 == 0.0) it.toInt().toString() else it.toString() } ?: "")
    }
    val caloriesValue = calories.replace(',', '.').toDoubleOrNull()

    AlertDialog(
        onDismissRequest = { if (!saving) onDismiss() },
        title = { Text(title, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold) },
        text = {
            Column(Modifier.fillMaxWidth().heightIn(max = 520.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val scrollState = rememberScrollState()
                Column(
                    Modifier.weight(1f, fill = false).padding(end = 2.dp).verticalScroll(scrollState),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FoodField("Nama makanan", name, onChange = { name = it })
                    Text("Waktu makan", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Sarapan", "Makan Siang", "Makan Malam", "Camilan").forEach { option ->
                            FilterChip(
                                selected = meal == option,
                                onClick = { meal = option },
                                label = { Text(option, maxLines = 1) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }
                    FoodField("Kalori (kkal)", calories, onChange = { calories = it }, numeric = true)
                    FoodField("Jumlah porsi", portion, onChange = { portion = it }, numeric = true)
                    Text(
                        "Makronutrisi (gram)",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelMedium
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FoodField("Karbo (g)", carbs, onChange = { carbs = it }, modifier = Modifier.weight(1f), numeric = true, compact = true)
                        FoodField("Protein(g)", protein, onChange = { protein = it }, modifier = Modifier.weight(1f), numeric = true, compact = true)
                        FoodField("Lemak (g)", fat, onChange = { fat = it }, modifier = Modifier.weight(1f), numeric = true, compact = true)
                    }
                    error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        name.trim(),
                        meal,
                        caloriesValue ?: 0.0,
                        portion,
                        carbs.replace(',', '.').toDoubleOrNull(),
                        protein.replace(',', '.').toDoubleOrNull(),
                        fat.replace(',', '.').toDoubleOrNull()
                    )
                },
                enabled = !saving && name.isNotBlank() && caloriesValue != null && caloriesValue >= 0,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                if (saving) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                else Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !saving) {
                Text("Batal", color = MaterialTheme.colorScheme.primary)
            }
        },
        shape = RoundedCornerShape(28.dp),
        containerColor = MaterialTheme.colorScheme.surface
    )
}

@Composable
private fun FoodField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    numeric: Boolean = false,
    compact: Boolean = false
) {
    TextField(
        value = value,
        onValueChange = onChange,
        modifier = if (modifier == Modifier) Modifier.fillMaxWidth() else modifier,
        label = {
            Text(
                text = label,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                fontSize = if (compact) 11.sp else 12.sp
            )
        },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent,
            focusedLabelColor = MaterialTheme.colorScheme.primary,
            unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        keyboardOptions = KeyboardOptions(keyboardType = if (numeric) KeyboardType.Decimal else KeyboardType.Text)
    )
}