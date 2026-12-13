package com.example.healthcal.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.healthcal.data.model.Article
import com.example.healthcal.data.model.DrinkLog
import com.example.healthcal.data.model.FoodLog
import com.example.healthcal.data.model.WorkoutLog
import com.example.healthcal.ui.article.AddArticleScreen
import com.example.healthcal.ui.article.ArticleDetailScreen
import com.example.healthcal.ui.article.ArticleListScreen
import com.example.healthcal.ui.article.ArticleRecipeViewModel
import com.example.healthcal.ui.components.AppTabHeader
import com.example.healthcal.ui.components.HealthCalCard
import com.example.healthcal.ui.components.SectionTitleRow
import com.example.healthcal.ui.components.healthCalTextFieldColors
import com.example.healthcal.ui.profile.EditProfileScreen
import com.example.healthcal.ui.profile.ProfileScreen
import com.example.healthcal.ui.profile.ProfileViewModel
import com.example.healthcal.ui.water.WaterTrackerScreen
import com.example.healthcal.ui.water.WaterTrackerViewModel
import com.example.healthcal.ui.workout.WorkoutTrackerScreen
import com.example.healthcal.ui.workout.WorkoutViewModel

@Composable
fun HomeScreen(
    email: String?,
    onSignOut: () -> Unit,
    viewModel: DashboardViewModel,
    articleViewModel: ArticleRecipeViewModel = viewModel(),
    waterViewModel: WaterTrackerViewModel = viewModel(),
    workoutViewModel: WorkoutViewModel = viewModel(),
    profileViewModel: ProfileViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val waterState by waterViewModel.uiState.collectAsStateWithLifecycle()
    val workoutState by workoutViewModel.uiState.collectAsStateWithLifecycle()
    val profileState by profileViewModel.uiState.collectAsStateWithLifecycle()

    val totalCalories = state.calories + waterState.totalCalories
    val dailyCalorieTarget = (profileState.profile.targetKalori ?: 2000).coerceAtLeast(1)
    var tab by remember { mutableIntStateOf(0) }
    var showAdd by remember { mutableStateOf(false) }
    var isAddingArticle by remember { mutableStateOf(false) }
    var editingArticle by remember { mutableStateOf<Article?>(null) }
    var selectedArticle by remember { mutableStateOf<Article?>(null) }
    var showProfile by remember { mutableStateOf(false) }
    var showEditProfile by remember { mutableStateOf(false) }
    val tabs = listOf("Beranda", "Makanan", "Minum", "Aktivitas", "Artikel")

    LaunchedEffect(state.saved) {
        if (state.saved) {
            showAdd = false
            viewModel.clearFeedback()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (!showProfile && !showEditProfile && !isAddingArticle && editingArticle == null && selectedArticle == null) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 4.dp
                ) {
                    tabs.forEachIndexed { index, label ->
                        NavigationBarItem(
                            selected = tab == index,
                            onClick = {
                                tab = index
                                isAddingArticle = false
                                editingArticle = null
                                selectedArticle = null
                                showProfile = false
                                showEditProfile = false
                            },
                            icon = {
                                Text(
                                    listOf("⌂", "◉", "◒", "↗", "▤")[index],
                                    style = MaterialTheme.typography.titleLarge
                                )
                            },
                            label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            if (!showProfile && !showEditProfile && (tab == 0 || tab == 1)) {
                FloatingActionButton(
                    onClick = { viewModel.clearFeedback(); showAdd = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text("+", style = MaterialTheme.typography.headlineMedium)
                }
            }
        }
    ) { padding ->
        when {
            showEditProfile -> {
                EditProfileScreen(
                    viewModel = profileViewModel,
                    userEmail = email,
                    onNavigateBack = { showEditProfile = false },
                    onProfileClick = { showEditProfile = false }
                )
            }
            showProfile -> {
                ProfileScreen(
                    viewModel = profileViewModel,
                    userEmail = email,
                    onNavigateBack = { showProfile = false },
                    onNavigateToEditProfile = { showEditProfile = true },
                    onSignOut = onSignOut
                )
            }
            tab == 4 -> {
                if (isAddingArticle || editingArticle != null) {
                    AddArticleScreen(
                        viewModel = articleViewModel,
                        editingArticle = editingArticle,
                        userEmail = email,
                        onNavigateBack = {
                            isAddingArticle = false
                            editingArticle = null
                        },
                        onProfileClick = { showProfile = true }
                    )
                } else if (selectedArticle != null) {
                    ArticleDetailScreen(
                        article = selectedArticle!!,
                        viewModel = articleViewModel,
                        onNavigateBack = { selectedArticle = null },
                        onProfileClick = { showProfile = true }
                    )
                } else {
                    ArticleListScreen(
                        viewModel = articleViewModel,
                        onNavigateToAddArticle = {
                            editingArticle = null
                            isAddingArticle = true
                        },
                        onEditArticle = { editingArticle = it },
                        onArticleClick = { selectedArticle = it },
                        onProfileClick = { showProfile = true },
                        modifier = Modifier.padding(padding)
                    )
                }
            }
            tab == 3 -> {
                Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                    WorkoutTrackerScreen(
                        viewModel = workoutViewModel,
                        onProfileClick = { showProfile = true }
                    )
                }
            }
            tab == 2 -> {
                WaterTrackerScreen(
                    viewModel = waterViewModel,
                    onProfileClick = { showProfile = true },
                    modifier = Modifier.padding(padding)
                )
            }
            else -> {
                LazyColumn(
                    Modifier.fillMaxSize().padding(padding),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        AppTabHeader(
                            title = if (tab == 1) "Catatan makanan" else "NutriTrack",
                            subtitle = if (tab == 1) "Catat dan pantau asupanmu" else "Halo${email?.substringBefore('@')?.let { ", $it" } ?: ""} 👋",
                            onProfileClick = { showProfile = true }
                        )
                    }
                    if (tab == 0) {
                        item {
                            Card(
                                shape = RoundedCornerShape(28.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(Modifier.padding(22.dp)) {
                                    Text(
                                        "KALORI HARI INI",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = .78f)
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Row(verticalAlignment = Alignment.Bottom) {
                                        Text(
                                            "$totalCalories",
                                            style = MaterialTheme.typography.displaySmall,
                                            color = MaterialTheme.colorScheme.onPrimary,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                        Text(
                                            "  /  %,d kkal".format(dailyCalorieTarget),
                                            modifier = Modifier.padding(bottom = 6.dp),
                                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = .8f)
                                        )
                                    }
                                    Spacer(Modifier.height(12.dp))
                                    LinearProgressIndicator(
                                        progress = { (totalCalories / dailyCalorieTarget.toFloat()).coerceIn(0f, 1f) },
                                        modifier = Modifier.fillMaxWidth().height(8.dp),
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        trackColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = .25f)
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        "${(dailyCalorieTarget - totalCalories).coerceAtLeast(0)} kkal tersisa dari target harian",
                                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = .88f),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                MetricCard(
                                    title = "Air minum",
                                    value = "${waterState.totalVolumeMl} ml",
                                    note = "Target ${waterState.targetMl} ml",
                                    modifier = Modifier.weight(1f),
                                    onClick = { tab = 2 },
                                    icon = "💧"
                                )
                                MetricCard(
                                    title = "Aktivitas",
                                    value = "${workoutState.totalCaloriesBurned} kkal",
                                    note = "${workoutState.totalDurationMinutes} mnt · ${workoutState.workouts.size} sesi",
                                    modifier = Modifier.weight(1f),
                                    onClick = { tab = 3 },
                                    icon = "🏃"
                                )
                            }
                        }
                        item {
                            HealthCalCard(
                                shape = RoundedCornerShape(20.dp),
                                onClick = { tab = 4 }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(42.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primaryContainer),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("📖", fontSize = 18.sp)
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column {
                                            Text(
                                                "Artikel & Resep Sehat",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                "Baca tips diet, hidrasi & olahraga",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Text(
                                        "→",
                                        color = MaterialTheme.colorScheme.primary,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        item {
                            SectionTitleRow(
                                title = "Makanan hari ini",
                                actionLabel = "Lihat semua",
                                onActionClick = { tab = 1 }
                            )
                        }
                    } else {
                        item {
                            SectionTitleRow(
                                title = "Asupan hari ini",
                                actionLabel = "Tambah",
                                onActionClick = { showAdd = true }
                            )
                        }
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
                        state.foods.isEmpty() -> item { EmptyFoodCard(onAdd = { showAdd = true }) }
                        else -> items(state.foods, key = { "food_${it.id}" }) { food -> FoodRow(food) }
                    }

                    if (tab == 0) {
                        item {
                            SectionTitleRow(
                                title = "Minuman hari ini",
                                actionLabel = "Lihat semua",
                                onActionClick = { tab = 2 }
                            )
                        }
                        when {
                            waterState.loading -> item {
                                Box(Modifier.fillMaxWidth().padding(28.dp), Alignment.Center) {
                                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                                }
                            }
                            waterState.error != null -> item {
                                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                                    Column(Modifier.padding(16.dp)) {
                                        Text(waterState.error ?: "", color = MaterialTheme.colorScheme.onErrorContainer)
                                        TextButton(onClick = waterViewModel::refresh) { Text("Coba lagi") }
                                    }
                                }
                            }
                            waterState.drinks.isEmpty() -> item {
                                EmptyHomeDrinkCard(onAdd = { tab = 2 })
                            }
                            else -> items(waterState.drinks, key = { "drink_${it.id}" }) { drink ->
                                HomeDrinkRow(drink = drink, onClick = { tab = 2 })
                            }
                        }

                        item {
                            SectionTitleRow(
                                title = "Aktivitas hari ini",
                                actionLabel = "Lihat semua",
                                onActionClick = { tab = 3 }
                            )
                        }
                        when {
                            workoutState.loading -> item {
                                Box(Modifier.fillMaxWidth().padding(28.dp), Alignment.Center) {
                                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                                }
                            }
                            workoutState.error != null -> item {
                                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                                    Column(Modifier.padding(16.dp)) {
                                        Text(workoutState.error ?: "", color = MaterialTheme.colorScheme.onErrorContainer)
                                        TextButton(onClick = workoutViewModel::refresh) { Text("Coba lagi") }
                                    }
                                }
                            }
                            workoutState.workouts.isEmpty() -> item {
                                EmptyHomeWorkoutCard(onAdd = { tab = 3 })
                            }
                            else -> items(workoutState.workouts, key = { "workout_${it.id}" }) { workout ->
                                HomeWorkoutRow(workout = workout, onClick = { tab = 3 })
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAdd) {
        AddFoodDialog(
            saving = state.saving,
            error = state.error,
            onDismiss = { showAdd = false; viewModel.clearFeedback() },
            onSave = viewModel::addFood
        )
    }
}

@Composable
private fun MetricCard(
    title: String,
    value: String = "—",
    note: String = "Tracker belum terhubung",
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    icon: String
) {
    HealthCalCard(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        onClick = onClick
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(icon, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            Text(title, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
            Text(value, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(note, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun EmptyFoodCard(onAdd: () -> Unit) {
    HealthCalCard(shape = RoundedCornerShape(22.dp)) {
        Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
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
private fun FoodRow(food: FoodLog) {
    HealthCalCard(shape = RoundedCornerShape(18.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(food.foodName, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                Text(
                    "${food.kategori}  ·  ${food.portion ?: 1.0} porsi",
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
            Text("${food.kalori.toInt()} kkal", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun EmptyHomeDrinkCard(onAdd: () -> Unit) {
    HealthCalCard(shape = RoundedCornerShape(22.dp)) {
        Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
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
private fun HomeDrinkRow(drink: DrinkLog, onClick: () -> Unit) {
    HealthCalCard(shape = RoundedCornerShape(18.dp), onClick = onClick) {
        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(drink.namaMinuman, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                val jam = drink.waktuKonsumsi?.substringAfter("T")?.take(5) ?: ""
                val subtitle = listOfNotNull(drink.kategori, jam.takeIf { it.isNotBlank() }).joinToString("  ·  ")
                Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                if (drink.kalori > 0) {
                    Text("${drink.kalori.toInt()} kkal", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelSmall)
                }
            }
            Text("${drink.volume.toInt()} ml", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun EmptyHomeWorkoutCard(onAdd: () -> Unit) {
    HealthCalCard(shape = RoundedCornerShape(22.dp)) {
        Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier
                    .size(52.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                Alignment.Center
            ) {
                Text("🏃", style = MaterialTheme.typography.titleLarge)
            }
            Spacer(Modifier.height(12.dp))
            Text("Belum ada aktivitas", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
            Text("Mulai catat olahragamu hari ini", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            TextButton(onClick = onAdd) { Text("Tambah aktivitas", color = MaterialTheme.colorScheme.primary) }
        }
    }
}

@Composable
private fun HomeWorkoutRow(workout: WorkoutLog, onClick: () -> Unit) {
    HealthCalCard(shape = RoundedCornerShape(18.dp), onClick = onClick) {
        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(workout.activityName, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                val subtitle = listOfNotNull(
                    workout.intensitas,
                    "${workout.durationMinutes} mnt"
                ).joinToString("  ·  ")
                Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            }
            Text("${workout.caloriesBurned.toInt()} kkal", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun AddFoodDialog(
    saving: Boolean,
    error: String?,
    onDismiss: () -> Unit,
    onSave: (String, String, Double, String, Double?, Double?, Double?) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var meal by remember { mutableStateOf("Sarapan") }
    var calories by remember { mutableStateOf("") }
    var portion by remember { mutableStateOf("1") }
    var carbs by remember { mutableStateOf("") }
    var protein by remember { mutableStateOf("") }
    var fat by remember { mutableStateOf("") }
    val caloriesValue = calories.toDoubleOrNull()

    AlertDialog(
        onDismissRequest = { if (!saving) onDismiss() },
        title = { Text("Tambah makanan", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold) },
        text = {
            Column(Modifier.fillMaxWidth().heightIn(max = 520.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val scrollState = rememberScrollState()
                Column(
                    Modifier.weight(1f, fill = false).padding(end = 2.dp).verticalScroll(scrollState),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Field("Nama makanan", name, onChange = { name = it })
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
                    Field("Kalori (kkal)", calories, onChange = { calories = it }, numeric = true)
                    Field("Jumlah porsi", portion, onChange = { portion = it }, numeric = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Field("Karbo (g)", carbs, onChange = { carbs = it }, modifier = Modifier.weight(1f), numeric = true)
                        Field("Protein (g)", protein, onChange = { protein = it }, modifier = Modifier.weight(1f), numeric = true)
                        Field("Lemak (g)", fat, onChange = { fat = it }, modifier = Modifier.weight(1f), numeric = true)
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
                        carbs.toDoubleOrNull(),
                        protein.toDoubleOrNull(),
                        fat.toDoubleOrNull()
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
private fun Field(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    numeric: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        modifier = if (modifier == Modifier) Modifier.fillMaxWidth() else modifier,
        label = { Text(label) },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        colors = healthCalTextFieldColors(),
        keyboardOptions = KeyboardOptions(keyboardType = if (numeric) KeyboardType.Decimal else KeyboardType.Text)
    )
}
