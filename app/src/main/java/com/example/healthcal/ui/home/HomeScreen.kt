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
import com.example.healthcal.data.model.FoodLog
import com.example.healthcal.data.model.WorkoutLog
import com.example.healthcal.ui.article.AddArticleScreen
import com.example.healthcal.ui.article.ArticleDetailScreen
import com.example.healthcal.ui.article.ArticleListScreen
import com.example.healthcal.ui.article.ArticleRecipeViewModel
import com.example.healthcal.ui.water.WaterTrackerScreen
import com.example.healthcal.ui.water.WaterTrackerViewModel
import com.example.healthcal.ui.workout.WorkoutTrackerScreen
import com.example.healthcal.ui.workout.WorkoutViewModel
import com.example.healthcal.ui.profile.EditProfileScreen
import com.example.healthcal.ui.profile.ProfileScreen
import com.example.healthcal.ui.profile.ProfileViewModel

private val Page = androidx.compose.ui.graphics.Color(0xFFFAF9FC)
private val Violet = androidx.compose.ui.graphics.Color(0xFF7C3AED)
private val Lilac = androidx.compose.ui.graphics.Color(0xFFF3E8FF)
private val Ink = androidx.compose.ui.graphics.Color(0xFF1F1B2D)
private val Muted = androidx.compose.ui.graphics.Color(0xFF8A8496)

@Composable
fun HomeScreen(
    email: String?,
    onSignOut: () -> Unit,
    viewModel: DashboardViewModel,
    articleViewModel: ArticleRecipeViewModel = viewModel(),
    waterViewModel: WaterTrackerViewModel = viewModel(),
    workoutViewModel: WorkoutViewModel = viewModel()
    profileViewModel: ProfileViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var tab by remember { mutableIntStateOf(0) }
    var showAdd by remember { mutableStateOf(false) }
    var isAddingArticle by remember { mutableStateOf(false) }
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
        containerColor = Page,
        bottomBar = {
            if (!showProfile && !showEditProfile && !isAddingArticle && selectedArticle == null) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 4.dp) {
                    tabs.forEachIndexed { index, label ->
                        NavigationBarItem(
                            selected = tab == index,
                            onClick = {
                                tab = index
                                isAddingArticle = false
                                selectedArticle = null
                                showProfile = false
                                showEditProfile = false
                            },
                            icon = { Text(listOf("⌂", "◉", "◒", "↗", "▤")[index], style = MaterialTheme.typography.titleLarge) },
                            label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                            colors = NavigationBarItemDefaults.colors(selectedIconColor = Violet, selectedTextColor = Violet, indicatorColor = Lilac, unselectedIconColor = Muted, unselectedTextColor = Muted)
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            if (!showProfile && !showEditProfile && (tab == 0 || tab == 1)) {
                FloatingActionButton(onClick = { viewModel.clearFeedback(); showAdd = true }, containerColor = Violet, contentColor = MaterialTheme.colorScheme.onPrimary, shape = RoundedCornerShape(20.dp)) { Text("+", style = MaterialTheme.typography.headlineMedium) }
            }
        }
    ) { padding ->
        when {
            showEditProfile -> {
                EditProfileScreen(
                    viewModel = profileViewModel,
                    userEmail = email,
                    onNavigateBack = { showEditProfile = false }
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
                if (isAddingArticle) {
                    AddArticleScreen(
                        viewModel = articleViewModel,
                        userEmail = email,
                        onNavigateBack = { isAddingArticle = false },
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
                        onNavigateToAddArticle = { isAddingArticle = true },
                        onArticleClick = { selectedArticle = it },
                        onProfileClick = { showProfile = true },
                        modifier = Modifier.padding(padding)
                    )
                }
            }
        } else if (tab == 3) {
            Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                WorkoutTrackerScreen(viewModel = workoutViewModel)
            }
        } else if (tab == 2) {
            WaterTrackerScreen(
                viewModel = waterViewModel,
                onSignOut = onSignOut,
                modifier = Modifier.padding(padding)
            )
        } else {
            LazyColumn(
                Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text(if (tab == 1) "Catatan makanan" else if (tab == 0) "NutriTrack" else tabs[tab], style = MaterialTheme.typography.headlineSmall, color = Ink, fontWeight = FontWeight.Bold)
                            Text(if (tab == 1) "Catat dan pantau asupanmu" else "Halo${email?.substringBefore('@')?.let { ", $it" } ?: ""} 👋", color = Muted, style = MaterialTheme.typography.bodyMedium)
                        }
                        TextButton(onClick = onSignOut) { Text("Keluar", color = Violet) }
                    }
                }
                if (tab == 0 || tab == 1) {
                    if (tab == 0) {
                        item {
                            Card(shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = Violet), modifier = Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(22.dp)) {
                                    Text("KALORI HARI INI", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = .78f))
                                    Spacer(Modifier.height(8.dp))
                                    Row(verticalAlignment = Alignment.Bottom) {
                                        Text("$totalCalories", style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.ExtraBold)
                                        Text("  /  2.000 kkal", modifier = Modifier.padding(bottom = 6.dp), color = MaterialTheme.colorScheme.onPrimary.copy(alpha = .8f))
                                    }
                                    Spacer(Modifier.height(12.dp))
                                    LinearProgressIndicator(
                                        progress = { (totalCalories / 2000f).coerceIn(0f, 1f) },
                                        modifier = Modifier.fillMaxWidth().height(8.dp),
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        trackColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = .25f)
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        "${(2000 - totalCalories).coerceAtLeast(0)} kkal tersisa dari target harian",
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
                                    modifier = Modifier.weight(1f).clickable { tab = 2 },
                                    icon = "💧"
                                )
                                MetricCard(
                                    title = "Aktivitas",
                                    value = "${workoutState.totalCaloriesBurned} kkal",
                                    note = "${workoutState.totalDurationMinutes} mnt · ${workoutState.workouts.size} sesi",
                                    modifier = Modifier.weight(1f).clickable { tab = 3 },
                                    icon = "🏃"
                                )
                            }
                        }
                        item {
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier.fillMaxWidth().clickable { tab = 4 }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier.size(42.dp).clip(CircleShape).background(Lilac),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("📖", fontSize = 18.sp)
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column {
                                            Text("Artikel & Resep Sehat", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Ink)
                                            Text("Baca tips diet, hidrasi & olahraga", style = MaterialTheme.typography.bodySmall, color = Muted)
                                        }
                                    }
                                    Text("→", color = Violet, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        item { SectionTitle("Makanan hari ini", onClick = { tab = 1 }) }
                    } else {
                        item { SectionTitle("Asupan hari ini", onClick = { showAdd = true }) }
                    }

                    when {
                        state.loading -> item { Box(Modifier.fillMaxWidth().padding(28.dp), Alignment.Center) { CircularProgressIndicator(color = Violet) } }
                        state.error != null -> item {
                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                                Column(Modifier.padding(16.dp)) { Text(state.error ?: "", color = MaterialTheme.colorScheme.onErrorContainer); TextButton(onClick = viewModel::refresh) { Text("Coba lagi") } }
                            }
                        }
                        state.foods.isEmpty() -> item { EmptyFoodCard(onAdd = { showAdd = true }) }
                        else -> items(state.foods, key = { "food_${it.id}" }) { food -> FoodRow(food) }
                    }

                    if (tab == 0) {
                        item { SectionTitle("Minuman hari ini", onClick = { tab = 2 }) }
                        when {
                            waterState.loading -> item {
                                Box(Modifier.fillMaxWidth().padding(28.dp), Alignment.Center) {
                                    CircularProgressIndicator(color = Violet)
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
            else -> {
                LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    item {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text(if (tab == 1) "Catatan makanan" else if (tab == 0) "NutriTrack" else tabs[tab], style = MaterialTheme.typography.headlineSmall, color = Ink, fontWeight = FontWeight.Bold)
                                Text(if (tab == 1) "Catat dan pantau asupanmu" else "Halo${email?.substringBefore('@')?.let { ", $it" } ?: ""} 👋", color = Muted, style = MaterialTheme.typography.bodyMedium)
                            }
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Violet)
                                    .clickable { showProfile = true },
                                contentAlignment = Alignment.Center
                            ) {
                                Text("👤", fontSize = 18.sp)
                            }
                        }
                    }
                    if (tab == 0 || tab == 1) {
                        if (tab == 0) {
                            item {
                                Card(shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = Violet), modifier = Modifier.fillMaxWidth()) {
                                    Column(Modifier.padding(22.dp)) {
                                        Text("KALORI HARI INI", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = .78f))
                                        Spacer(Modifier.height(8.dp))
                                        Row(verticalAlignment = Alignment.Bottom) {
                                            Text(state.calories.toString(), style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.ExtraBold)
                                            Text("  /  2.000 kkal", modifier = Modifier.padding(bottom = 6.dp), color = MaterialTheme.colorScheme.onPrimary.copy(alpha = .8f))
                                        }
                                        Spacer(Modifier.height(12.dp))
                                        LinearProgressIndicator(progress = { (state.calories / 2000f).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().height(8.dp), color = MaterialTheme.colorScheme.onPrimary, trackColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = .25f))
                                        Spacer(Modifier.height(8.dp))
                                        Text("${(2000 - state.calories).coerceAtLeast(0)} kkal tersisa dari target harian", color = MaterialTheme.colorScheme.onPrimary.copy(alpha = .88f), style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                            item {
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    MetricCard("Air minum", "—", "Tracker belum terhubung", Modifier.weight(1f), "💧")
                                    MetricCard("Aktivitas", "—", "Tracker belum terhubung", Modifier.weight(1f), "🏃")
                                }
                            }
                            item {
                                Card(
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    modifier = Modifier.fillMaxWidth().clickable { tab = 4 }
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier.size(42.dp).clip(CircleShape).background(Lilac),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text("📖", fontSize = 18.sp)
                                            }
                                            Spacer(Modifier.width(12.dp))
                                            Column {
                                                Text("Artikel & Resep Sehat", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Ink)
                                                Text("Baca tips diet, hidrasi & olahraga", style = MaterialTheme.typography.bodySmall, color = Muted)
                                            }
                                        }
                                        Text("→", color = Violet, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            item { SectionTitle("Makanan hari ini", onClick = { tab = 1 }) }
                        } else {
                            item { SectionTitle("Asupan hari ini", onClick = { showAdd = true }) }
                        }
                        when {
                            state.loading -> item { Box(Modifier.fillMaxWidth().padding(28.dp), Alignment.Center) { CircularProgressIndicator(color = Violet) } }
                            state.error != null -> item {
                                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                                    Column(Modifier.padding(16.dp)) { Text(state.error ?: "", color = MaterialTheme.colorScheme.onErrorContainer); TextButton(onClick = viewModel::refresh) { Text("Coba lagi") } }
                                }
                            }
                            state.foods.isEmpty() -> item { EmptyFoodCard(onAdd = { showAdd = true }) }
                            else -> items(state.foods, key = { it.id }) { food -> FoodRow(food) }
                        }
                    } else {
                        item { EmptyFeatureCard(tabs[tab]) }
                    }
                    item { SectionTitle("Aktivitas hari ini", onClick = { tab = 3 }) }
                    when {
                        workoutState.loading -> item {
                            Box(Modifier.fillMaxWidth().padding(28.dp), Alignment.Center) {
                                CircularProgressIndicator(color = Violet)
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
    icon: String
) {
    Card(modifier, shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(16.dp)) {
            Text(icon, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            Text(title, color = Muted, style = MaterialTheme.typography.labelMedium)
            Text(value, color = Ink, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(note, color = Muted, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun SectionTitle(title: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Text(title, style = MaterialTheme.typography.titleLarge, color = Ink, fontWeight = FontWeight.SemiBold)
        TextButton(onClick = onClick) { Text("Lihat semua", color = Violet) }
    }
}

@Composable
private fun EmptyFoodCard(onAdd: () -> Unit) {
    Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(52.dp).background(Lilac, CircleShape), Alignment.Center) { Text("🍽", style = MaterialTheme.typography.titleLarge) }
            Spacer(Modifier.height(12.dp)); Text("Belum ada makanan", color = Ink, fontWeight = FontWeight.SemiBold)
            Text("Mulai catat asupanmu hari ini", color = Muted, style = MaterialTheme.typography.bodySmall)
            TextButton(onClick = onAdd) { Text("Tambah makanan", color = Violet) }
        }
    }
}

@Composable
private fun FoodRow(food: FoodLog) {
    Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(food.foodName, color = Ink, fontWeight = FontWeight.SemiBold)
                Text("${food.kategori}  ·  ${food.portion ?: 1.0} porsi", color = Muted, style = MaterialTheme.typography.bodySmall)
                val macros = listOfNotNull(food.protein?.let { "P ${it.toInt()}g" }, food.karbohidrat?.let { "K ${it.toInt()}g" }, food.lemak?.let { "L ${it.toInt()}g" }).joinToString("   ")
                if (macros.isNotBlank()) Text(macros, color = Violet, style = MaterialTheme.typography.labelSmall)
            }
            Text("${food.kalori.toInt()} kkal", color = Violet, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun EmptyHomeWorkoutCard(onAdd: () -> Unit) {
    Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(52.dp).background(Lilac, CircleShape), Alignment.Center) { Text("🏃", style = MaterialTheme.typography.titleLarge) }
            Spacer(Modifier.height(12.dp))
            Text("Belum ada aktivitas", color = Ink, fontWeight = FontWeight.SemiBold)
            Text("Mulai catat olahragamu hari ini", color = Muted, style = MaterialTheme.typography.bodySmall)
            TextButton(onClick = onAdd) { Text("Tambah aktivitas", color = Violet) }
        }
    }
}
@Composable
private fun HomeWorkoutRow(workout: WorkoutLog, onClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth().clickable { onClick() }
    ) {
        Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(workout.activityName, color = Ink, fontWeight = FontWeight.SemiBold)
                val subtitle = listOfNotNull(
                    workout.intensitas,
                    "${workout.durationMinutes} mnt"
                ).joinToString("  ·  ")
                Text(subtitle, color = Muted, style = MaterialTheme.typography.bodySmall)
            }
            Text("${workout.caloriesBurned.toInt()} kkal", color = Violet, fontWeight = FontWeight.Bold)
        }
    }
}
@Composable
private fun AddFoodDialog(saving: Boolean, error: String?, onDismiss: () -> Unit, onSave: (String, String, Double, String, Double?, Double?, Double?) -> Unit) {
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
        title = { Text("Tambah makanan", color = Ink, fontWeight = FontWeight.Bold) },
        text = {
            Column(Modifier.fillMaxWidth().heightIn(max = 520.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val scrollState = rememberScrollState()
                Column(Modifier.weight(1f, fill = false).padding(end = 2.dp).verticalScroll(scrollState), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Field("Nama makanan", name, onChange = { name = it })
                    Text("Waktu makan", color = Muted, style = MaterialTheme.typography.labelMedium)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Sarapan", "Makan Siang", "Makan Malam", "Camilan").forEach { option ->
                            FilterChip(selected = meal == option, onClick = { meal = option }, label = { Text(option, maxLines = 1) })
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
            Button(onClick = { onSave(name.trim(), meal, caloriesValue ?: 0.0, portion, carbs.toDoubleOrNull(), protein.toDoubleOrNull(), fat.toDoubleOrNull()) }, enabled = !saving && name.isNotBlank() && caloriesValue != null && caloriesValue >= 0) {
                if (saving) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp) else Text("Simpan")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !saving) { Text("Batal") } },
        shape = RoundedCornerShape(28.dp), containerColor = MaterialTheme.colorScheme.surface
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
        keyboardOptions = KeyboardOptions(keyboardType = if (numeric) KeyboardType.Decimal else KeyboardType.Text)
    )
}
