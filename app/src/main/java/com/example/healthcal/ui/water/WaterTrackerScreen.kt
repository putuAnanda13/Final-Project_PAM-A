package com.example.healthcal.ui.water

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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.healthcal.data.model.DrinkLog
import com.example.healthcal.ui.components.AppTabHeader
import com.example.healthcal.ui.components.HealthCalCard
import com.example.healthcal.ui.components.SectionTitleRow
import com.example.healthcal.ui.components.healthCalTextFieldColors

@Composable
fun WaterTrackerScreen(
    viewModel: WaterTrackerViewModel,
    onProfileClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showAddDialog by remember { mutableStateOf(false) }
    var editingDrink by remember { mutableStateOf<DrinkLog?>(null) }

    LaunchedEffect(state.saved) {
        if (state.saved) {
            showAddDialog = false
            editingDrink = null
            viewModel.clearFeedback()
        }
    }

    Box(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                AppTabHeader(
                    title = "Catatan minuman",
                    subtitle = "Catat dan pantau hidrasimu",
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
                                "TOTAL KALORI MINUMAN",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "${state.totalCalories} kkal",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(
                            "${state.drinks.size} item",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                SectionTitleRow(
                    title = "Minuman hari ini",
                    actionLabel = "Tambah",
                    onActionClick = { viewModel.clearFeedback(); showAddDialog = true }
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
                state.drinks.isEmpty() -> item {
                    EmptyDrinkCard(onAdd = { viewModel.clearFeedback(); showAddDialog = true })
                }
                else -> items(state.drinks, key = { it.id }) { drink ->
                    DrinkRow(
                        drink = drink,
                        onEdit = {
                            viewModel.clearFeedback()
                            editingDrink = drink
                        },
                        onDelete = { viewModel.deleteDrink(drink.id) }
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        DrinkFormDialog(
            initialDrink = null,
            saving = state.saving,
            error = state.error,
            onDismiss = { showAddDialog = false; viewModel.clearFeedback() },
            onSave = { name, category, volume, calories ->
                viewModel.addDrink(name, category, volume, calories)
            }
        )
    }

    editingDrink?.let { drink ->
        DrinkFormDialog(
            initialDrink = drink,
            saving = state.saving,
            error = state.error,
            onDismiss = { editingDrink = null; viewModel.clearFeedback() },
            onSave = { name, category, volume, calories ->
                viewModel.updateDrink(drink.id, name, category, volume, calories)
            }
        )
    }
}

@Composable
private fun EmptyDrinkCard(onAdd: () -> Unit) {
    HealthCalCard(shape = RoundedCornerShape(22.dp)) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                Modifier
                    .size(52.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                Alignment.Center
            ) {
                Text("💧", style = MaterialTheme.typography.titleLarge)
            }
            Spacer(Modifier.height(12.dp))
            Text("Belum ada minuman", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
            Text("Mulai catat hidrasimu hari ini", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            TextButton(onClick = onAdd) { Text("Tambah minuman", color = MaterialTheme.colorScheme.primary) }
        }
    }
}

@Composable
private fun DrinkRow(
    drink: DrinkLog,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    HealthCalCard(shape = RoundedCornerShape(18.dp), onClick = onEdit) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(drink.namaMinuman, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                    val jam = drink.waktuKonsumsi?.substringAfter("T")?.take(5) ?: ""
                    val subtitle = listOfNotNull(
                        drink.kategori,
                        jam.takeIf { it.isNotBlank() }
                    ).joinToString("  ·  ")
                    Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                    if (drink.kalori > 0) {
                        Text("${drink.kalori.toInt()} kkal", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelSmall)
                    }
                }
                Text("${drink.volume.toInt()} ml", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onEdit,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                    modifier = Modifier.height(32.dp)
                ) {
                    Text("Edit", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
                }
                TextButton(
                    onClick = onDelete,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                    modifier = Modifier.height(32.dp)
                ) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
private fun DrinkFormDialog(
    initialDrink: DrinkLog?,
    saving: Boolean,
    error: String?,
    onDismiss: () -> Unit,
    onSave: (String, String, Double, Double) -> Unit
) {
    val isEdit = initialDrink != null
    var name by remember(initialDrink) { mutableStateOf(initialDrink?.namaMinuman ?: "") }
    var category by remember(initialDrink) { mutableStateOf(initialDrink?.kategori ?: "Air putih") }
    var volume by remember(initialDrink) {
        mutableStateOf(
            initialDrink?.volume?.let { if (it % 1.0 == 0.0) it.toInt().toString() else it.toString() } ?: ""
        )
    }
    var calories by remember(initialDrink) {
        mutableStateOf(
            initialDrink?.kalori?.let { if (it % 1.0 == 0.0) it.toInt().toString() else it.toString() } ?: "0"
        )
    }

    val volumeValue = volume.replace(',', '.').toDoubleOrNull()
    val caloriesValue = calories.replace(',', '.').toDoubleOrNull() ?: 0.0

    AlertDialog(
        onDismissRequest = { if (!saving) onDismiss() },
        title = {
            Text(
                if (isEdit) "Edit minuman" else "Tambah minuman",
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DrinkField("Nama minuman", name, onChange = { name = it })
                Text("Kategori", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Air putih", "Jus", "Susu", "Kopi", "Lainnya").forEach { option ->
                        FilterChip(
                            selected = category == option,
                            onClick = {
                                category = option
                                if (option == "Air putih" && name.isBlank()) name = "Air Putih"
                            },
                            label = { Text(option, maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }
                DrinkField("Volume (ml)", volume, onChange = { volume = it }, numeric = true)
                DrinkField("Kalori (kkal)", calories, onChange = { calories = it }, numeric = true)
                if (error != null) {
                    Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name.trim(), category, volumeValue ?: 0.0, caloriesValue) },
                enabled = !saving && name.isNotBlank() && volumeValue != null && volumeValue > 0,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                if (saving) {
                    CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Text(if (isEdit) "Perbarui" else "Simpan")
                }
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
private fun DrinkField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    numeric: Boolean = false,
    modifier: Modifier = Modifier.fillMaxWidth()
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        modifier = modifier,
        label = { Text(label) },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        colors = healthCalTextFieldColors(),
        keyboardOptions = KeyboardOptions(keyboardType = if (numeric) KeyboardType.Decimal else KeyboardType.Text)
    )
}
