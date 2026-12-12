package com.example.healthcal.ui.profile

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.healthcal.ui.components.HealthCalCard
import com.example.healthcal.ui.components.HealthCalTopBar
import com.example.healthcal.ui.components.healthCalTextFieldColors

@Composable
fun EditProfileScreen(
    viewModel: ProfileViewModel,
    userEmail: String? = null,
    onNavigateBack: () -> Unit,
    onProfileClick: () -> Unit = onNavigateBack
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val initialProfile = uiState.profile

    var nama by remember(initialProfile.nama) {
        mutableStateOf(initialProfile.nama ?: userEmail?.substringBefore('@')?.replaceFirstChar { it.uppercase() } ?: "")
    }
    var jenisKelamin by remember(initialProfile.jenisKelamin) {
        mutableStateOf(initialProfile.jenisKelamin ?: "Laki-laki")
    }
    var tanggalLahir by remember(initialProfile.tanggalLahir) {
        mutableStateOf(initialProfile.tanggalLahir ?: "1996-05-14")
    }
    var tinggiBadanStr by remember(initialProfile.tinggiBadan) {
        mutableStateOf(initialProfile.tinggiBadan?.toInt()?.toString() ?: "")
    }
    var beratBadanStr by remember(initialProfile.beratBadan) {
        mutableStateOf(initialProfile.beratBadan?.let { "%.1f".format(it) } ?: "")
    }
    var targetKalori by remember(initialProfile.targetKalori) {
        mutableFloatStateOf((initialProfile.targetKalori ?: 2000).toFloat())
    }
    var selectedActivity by remember(initialProfile.aktivitasHarian) {
        mutableStateOf(initialProfile.aktivitasHarian ?: "Aktivitas Sedang")
    }
    var newAvatarUri by remember { mutableStateOf<Uri?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            newAvatarUri = uri
        }
    }

    LaunchedEffect(uiState.saveSuccess) {
        if (uiState.saveSuccess) {
            Toast.makeText(context, "Profil berhasil diperbarui!", Toast.LENGTH_SHORT).show()
            viewModel.resetSaveSuccess()
            onNavigateBack()
        }
    }

    LaunchedEffect(uiState.error) {
        uiState.error?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            viewModel.clearError()
        }
    }

    // Live BMI calculation
    val heightVal = tinggiBadanStr.toDoubleOrNull() ?: 0.0
    val weightVal = beratBadanStr.replace(',', '.').toDoubleOrNull() ?: 0.0
    val calculatedBmi = remember(heightVal, weightVal) {
        if (heightVal > 0.0 && weightVal > 0.0) {
            val hInM = heightVal / 100.0
            weightVal / (hInM * hInM)
        } else null
    }

    val bmiCategory = remember(calculatedBmi) {
        val b = calculatedBmi ?: return@remember "—"
        when {
            b < 18.5 -> "Kurus"
            b < 25.0 -> "Normal / Sehat"
            b < 30.0 -> "Kelebihan Berat"
            else -> "Obesitas"
        }
    }

    val displayEmail = initialProfile.email?.takeIf { it.isNotBlank() }
        ?: userEmail
        ?: "email@example.com"

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            HealthCalTopBar(
                title = "Edit Profil",
                onNavigateBack = onNavigateBack,
                onProfileClick = onProfileClick
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Avatar Card
            HealthCalCard(shape = RoundedCornerShape(24.dp)) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp, horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier.size(88.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(88.dp)
                                .clip(CircleShape)
                                .border(3.dp, MaterialTheme.colorScheme.primary, CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            if (newAvatarUri != null) {
                                AsyncImage(
                                    model = newAvatarUri,
                                    contentDescription = "Avatar",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else if (!initialProfile.avatarUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = initialProfile.avatarUrl,
                                    contentDescription = "Avatar",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Text("👨", fontSize = 40.sp)
                            }
                        }

                        // Camera badge
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                                .clickable { photoPickerLauncher.launch("image/*") },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("📷", fontSize = 12.sp)
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    Text(
                        text = nama.ifBlank { "Pengguna" },
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(Modifier.height(2.dp))

                    Text(
                        text = "JPG atau PNG, maks 5MB",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(Modifier.height(12.dp))

                    Surface(
                        onClick = { photoPickerLauncher.launch("image/*") },
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text("✎", color = MaterialTheme.colorScheme.primary, fontSize = 13.sp)
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "Ubah Foto",
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // Section 1: Data Pribadi
            HealthCalCard(shape = RoundedCornerShape(22.dp)) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        "Data Pribadi",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    // Nama Lengkap
                    Column {
                        Text(
                            "Nama Lengkap",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(
                            value = nama,
                            onValueChange = { nama = it },
                            placeholder = { Text("Nama Lengkap") },
                            leadingIcon = { Text("👤", fontSize = 16.sp, modifier = Modifier.padding(start = 4.dp)) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = healthCalTextFieldColors()
                        )
                    }

                    // Email Akun (Terkunci)
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Email Akun",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Medium
                            )
                            Text("🔒 Terkunci", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(
                            value = displayEmail,
                            onValueChange = {},
                            enabled = false,
                            leadingIcon = { Text("✉", fontSize = 16.sp, modifier = Modifier.padding(start = 4.dp)) },
                            trailingIcon = {
                                Text(
                                    "✓",
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.padding(end = 4.dp)
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                disabledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                                disabledBorderColor = MaterialTheme.colorScheme.outline,
                                disabledTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                            )
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "ⓘ Email terikat akun Supabase Auth dan tidak dapat diubah di sini.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 15.sp
                        )
                    }

                    // Jenis Kelamin
                    Column {
                        Text(
                            "Jenis Kelamin",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            val isMale = jenisKelamin.startsWith("Laki", ignoreCase = true)
                            Surface(
                                onClick = { jenisKelamin = "Laki-laki" },
                                shape = RoundedCornerShape(20.dp),
                                color = if (isMale) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier.weight(1f).height(46.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        "♂",
                                        fontSize = 16.sp,
                                        color = if (isMale) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        "Laki-laki",
                                        fontSize = 14.sp,
                                        color = if (isMale) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            val isFemale = jenisKelamin.startsWith("Perem", ignoreCase = true)
                            Surface(
                                onClick = { jenisKelamin = "Perempuan" },
                                shape = RoundedCornerShape(20.dp),
                                color = if (isFemale) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier.weight(1f).height(46.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        "♀",
                                        fontSize = 16.sp,
                                        color = if (isFemale) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        "Perempuan",
                                        fontSize = 14.sp,
                                        color = if (isFemale) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }

                    // Tanggal Lahir
                    Column {
                        Text(
                            "Tanggal Lahir",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(
                            value = tanggalLahir,
                            onValueChange = { tanggalLahir = it },
                            placeholder = { Text("YYYY-MM-DD") },
                            leadingIcon = { Text("📅", fontSize = 16.sp, modifier = Modifier.padding(start = 4.dp)) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = healthCalTextFieldColors()
                        )
                    }
                }
            }

            // Section 2: Metrik Fisik
            HealthCalCard(shape = RoundedCornerShape(22.dp)) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        "Metrik Fisik",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Tinggi Badan
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Tinggi Badan",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(Modifier.height(6.dp))
                            OutlinedTextField(
                                value = tinggiBadanStr,
                                onValueChange = { tinggiBadanStr = it },
                                placeholder = { Text("170") },
                                trailingIcon = {
                                    Text(
                                        "cm",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(end = 8.dp)
                                    )
                                },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(16.dp),
                                colors = healthCalTextFieldColors()
                            )
                        }

                        // Berat Badan
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Berat Badan",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(Modifier.height(6.dp))
                            OutlinedTextField(
                                value = beratBadanStr,
                                onValueChange = { beratBadanStr = it },
                                placeholder = { Text("65.0") },
                                trailingIcon = {
                                    Text(
                                        "kg",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(end = 8.dp)
                                    )
                                },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                shape = RoundedCornerShape(16.dp),
                                colors = healthCalTextFieldColors()
                            )
                        }
                    }

                    // BMI Terhitung Box
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "✚",
                                        fontSize = 16.sp,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text("BMI Terhitung", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(
                                        text = calculatedBmi?.let { "%.1f kg/m²".format(it) } ?: "— kg/m²",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.secondaryContainer)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "• $bmiCategory",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Section 3: Target & Aktivitas
            HealthCalCard(shape = RoundedCornerShape(22.dp)) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        "Target & Aktivitas",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    // Target Kalori Harian
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Target Kalori Harian",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "${targetKalori.toInt()} kkal",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    // Slider
                    Column {
                        Slider(
                            value = targetKalori,
                            onValueChange = { targetKalori = it },
                            valueRange = 1200f..3800f,
                            steps = 25,
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary,
                                inactiveTrackColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("1.200 kkal", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                "2.000 (Rekomendasi)",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Text("3.800 kkal", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    Spacer(Modifier.height(4.dp))

                    Text(
                        "Tingkat Aktivitas Harian",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )

                    // 4 Aktivitas Cards
                    val activityOptions = listOf(
                        Triple("Aktivitas Minim", "Banyak duduk, jarang atau hampir tidak berolahraga", "🛋"),
                        Triple("Aktivitas Ringan", "Olahraga santai atau jalan kaki 1–2 hari per minggu", "🚶"),
                        Triple("Aktivitas Sedang", "Olahraga intensitas menengah 3–5 hari per minggu", "🏃"),
                        Triple("Aktivitas Berat", "Latihan intensif & fisik berat 6–7 hari per minggu", "⚡")
                    )

                    activityOptions.forEach { (title, desc, icon) ->
                        val isSelected = selectedActivity.contains(title, ignoreCase = true)
                        Surface(
                            onClick = { selectedActivity = title },
                            shape = RoundedCornerShape(18.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.surfaceContainerLow else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.5.dp,
                                if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                            else MaterialTheme.colorScheme.surfaceContainer
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(icon, fontSize = 16.sp)
                                }

                                Spacer(Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            title,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        if (title == "Aktivitas Sedang") {
                                            Spacer(Modifier.width(6.dp))
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(MaterialTheme.colorScheme.primary)
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    "Aktif",
                                                    fontSize = 9.sp,
                                                    color = MaterialTheme.colorScheme.onPrimary,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        desc,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        lineHeight = 15.sp
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .border(
                                            2.dp,
                                            if (isSelected) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                            CircleShape
                                        )
                                        .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isSelected) {
                                        Text(
                                            "✓",
                                            color = MaterialTheme.colorScheme.onPrimary,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Buttons
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        val hVal = tinggiBadanStr.toDoubleOrNull()
                        val wVal = beratBadanStr.replace(',', '.').toDoubleOrNull()
                        viewModel.saveProfile(
                            context = context,
                            nama = nama,
                            jenisKelamin = jenisKelamin,
                            tanggalLahir = tanggalLahir,
                            tinggiBadan = hVal,
                            beratBadan = wVal,
                            targetKalori = targetKalori.toInt(),
                            aktivitasHarian = selectedActivity,
                            avatarUri = newAvatarUri
                        )
                    },
                    enabled = !uiState.isSaving,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    if (uiState.isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (uiState.isUploadingAvatar) "Mengunggah avatar..." else "Menyimpan...",
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("💾", fontSize = 16.sp)
                            Spacer(Modifier.width(8.dp))
                            Text("Simpan Perubahan", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                Surface(
                    onClick = onNavigateBack,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            "Batal",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}
