package com.example.healthcal.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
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
import com.example.healthcal.ui.food.FoodScreen
import com.example.healthcal.ui.food.FoodViewModel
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
    foodViewModel: FoodViewModel = viewModel(),
    articleViewModel: ArticleRecipeViewModel = viewModel(),
    waterViewModel: WaterTrackerViewModel = viewModel(),
    workoutViewModel: WorkoutViewModel = viewModel(),
    profileViewModel: ProfileViewModel = viewModel(),
) {
    val foodState by foodViewModel.uiState.collectAsStateWithLifecycle()
    val waterState by waterViewModel.uiState.collectAsStateWithLifecycle()
    val workoutState by workoutViewModel.uiState.collectAsStateWithLifecycle()
    val profileState by profileViewModel.uiState.collectAsStateWithLifecycle()

    val totalCalories = foodState.calories + waterState.totalCalories
    val dailyCalorieTarget = (profileState.profile.targetKalori ?: 2000).coerceAtLeast(1)
    var tab by remember { mutableIntStateOf(0) }
    var isAddingArticle by remember { mutableStateOf(false) }
    var editingArticle by remember { mutableStateOf<Article?>(null) }
    var selectedArticle by remember { mutableStateOf<Article?>(null) }
    var showProfile by remember { mutableStateOf(false) }
    var showEditProfile by remember { mutableStateOf(false) }
    val tabs = listOf("Beranda", "Makanan", "Minum", "Aktivitas", "Artikel")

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
            tab == 1 -> {
                FoodScreen(
                    viewModel = foodViewModel,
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
                            title = "HealthCal",
                            subtitle = "Halo${email?.substringBefore('@')?.let { ", $it" } ?: ""} 👋",
                            onProfileClick = { showProfile = true }
                        )
                    }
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

                    // Ringkasan Makanan di Beranda
                    item {
                        SectionTitleRow(
                            title = "Makanan hari ini",
                            actionLabel = "Lihat semua",
                            onActionClick = { tab = 1 }
                        )
                    }
                    when {
                        foodState.loading -> item {
                            Box(Modifier.fillMaxWidth().padding(28.dp), Alignment.Center) {
                                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                            }
                        }
                        foodState.error != null -> item {
                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                                Column(Modifier.padding(16.dp)) {
                                    Text(foodState.error ?: "", color = MaterialTheme.colorScheme.onErrorContainer)
                                    TextButton(onClick = foodViewModel::refresh) { Text("Coba lagi") }
                                }
                            }
                        }
                        foodState.foods.isEmpty() -> item {
                            EmptyHomeFoodCard(onAdd = { tab = 1 })
                        }
                        else -> items(foodState.foods, key = { "food_${it.id}" }) { food ->
                            HomeFoodRow(food = food, onClick = { tab = 1 })
                        }
                    }

                    // Ringkasan Minuman di Beranda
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

                    // Ringkasan Aktivitas di Beranda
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
private fun EmptyHomeFoodCard(onAdd: () -> Unit) {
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
private fun HomeFoodRow(food: FoodLog, onClick: () -> Unit) {
    HealthCalCard(shape = RoundedCornerShape(18.dp), onClick = onClick) {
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