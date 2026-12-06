package com.example.healthcal.ui.profile

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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

private val VioletPrimary = Color(0xFF5B16D1)
private val LilacLight = Color(0xFFF3E8FF)
private val TextDark = Color(0xFF1E1B2E)
private val TextMuted = Color(0xFF716B82)
private val InputBg = Color(0xFFF7F6FA)
private val CardBorderColor = Color(0xFFEBE7F5)
private val SoftPurpleBg = Color(0xFFF7F5FE)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    viewModel: ProfileViewModel,
    userEmail: String? = null,
    onNavigateBack: () -> Unit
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
        mutableStateOf(initialProfile.tinggiBadan?.toInt()?.toString() ?: "175")
    }
    var beratBadanStr by remember(initialProfile.beratBadan) {
        mutableStateOf(initialProfile.beratBadan?.let { "%.1f".format(it) } ?: "68.5")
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
        ?: "alex.morgan@example.com"

    Scaffold(
        containerColor = Color(0xFFFAF9FD),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Edit Profile",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Text("←", fontSize = 24.sp, color = TextDark, fontWeight = FontWeight.Bold)
                    }
                },
                actions = {
                    Box(
                        modifier = Modifier
                            .padding(end = 16.dp)
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(VioletPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("👤", fontSize = 16.sp)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFFAF9FD))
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
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderColor),
                modifier = Modifier.fillMaxWidth()
            ) {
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
                                .border(3.dp, Color(0xFF8B5CF6), CircleShape)
                                .background(LilacLight),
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
                                Text("👩", fontSize = 40.sp)
                            }
                        }

                        // Camera badge
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(VioletPrimary)
                                .clickable { photoPickerLauncher.launch("image/*") },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("📷", fontSize = 12.sp)
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    Text(
                        text = nama.ifBlank { "Alex Morgan" },
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )

                    Spacer(Modifier.height(2.dp))

                    Text(
                        text = "JPG atau PNG, maks 5MB",
                        fontSize = 12.sp,
                        color = TextMuted
                    )

                    Spacer(Modifier.height(12.dp))

                    Surface(
                        onClick = { photoPickerLauncher.launch("image/*") },
                        shape = RoundedCornerShape(20.dp),
                        color = SoftPurpleBg,
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE9D5FF))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text("✎", color = VioletPrimary, fontSize = 13.sp)
                            Spacer(Modifier.width(6.dp))
                            Text("Ubah Foto", color = VioletPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            // Section 1: Data Pribadi
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text("Data Pribadi", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextDark)

                    // Nama Lengkap
                    Column {
                        Text("Nama Lengkap", fontSize = 12.sp, color = TextMuted, fontWeight = FontWeight.Medium)
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(
                            value = nama,
                            onValueChange = { nama = it },
                            placeholder = { Text("Nama Lengkap") },
                            leadingIcon = { Text("👤", fontSize = 16.sp, modifier = Modifier.padding(start = 4.dp)) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedContainerColor = InputBg,
                                focusedContainerColor = InputBg,
                                unfocusedBorderColor = Color.Transparent,
                                focusedBorderColor = VioletPrimary
                            )
                        )
                    }

                    // Email Akun (Terkunci)
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Email Akun", fontSize = 12.sp, color = TextMuted, fontWeight = FontWeight.Medium)
                            Text("🔒 Terkunci", fontSize = 11.sp, color = TextMuted)
                        }
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(
                            value = displayEmail,
                            onValueChange = {},
                            enabled = false,
                            leadingIcon = { Text("✉", fontSize = 16.sp, modifier = Modifier.padding(start = 4.dp)) },
                            trailingIcon = { Text("✓", fontSize = 16.sp, color = Color(0xFF10B981), modifier = Modifier.padding(end = 4.dp)) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                disabledContainerColor = InputBg,
                                disabledBorderColor = Color.Transparent,
                                disabledTextColor = TextDark.copy(alpha = 0.8f)
                            )
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "ⓘ Email terikat akun Supabase Auth dan tidak dapat diubah di sini.",
                            fontSize = 11.sp,
                            color = TextMuted,
                            lineHeight = 15.sp
                        )
                    }

                    // Jenis Kelamin
                    Column {
                        Text("Jenis Kelamin", fontSize = 12.sp, color = TextMuted, fontWeight = FontWeight.Medium)
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            val isMale = jenisKelamin.startsWith("Laki", ignoreCase = true)
                            Surface(
                                onClick = { jenisKelamin = "Laki-laki" },
                                shape = RoundedCornerShape(20.dp),
                                color = if (isMale) VioletPrimary else Color(0xFFF3F2F8),
                                modifier = Modifier.weight(1f).height(46.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Text("♂", fontSize = 16.sp, color = if (isMale) Color.White else TextDark, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Laki-laki", fontSize = 14.sp, color = if (isMale) Color.White else TextDark, fontWeight = FontWeight.SemiBold)
                                }
                            }

                            val isFemale = jenisKelamin.startsWith("Perem", ignoreCase = true)
                            Surface(
                                onClick = { jenisKelamin = "Perempuan" },
                                shape = RoundedCornerShape(20.dp),
                                color = if (isFemale) VioletPrimary else Color(0xFFF3F2F8),
                                modifier = Modifier.weight(1f).height(46.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Text("♀", fontSize = 16.sp, color = if (isFemale) Color.White else TextDark, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Perempuan", fontSize = 14.sp, color = if (isFemale) Color.White else TextDark, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }

                    // Tanggal Lahir
                    Column {
                        Text("Tanggal Lahir", fontSize = 12.sp, color = TextMuted, fontWeight = FontWeight.Medium)
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(
                            value = tanggalLahir,
                            onValueChange = { tanggalLahir = it },
                            placeholder = { Text("YYYY-MM-DD") },
                            leadingIcon = { Text("📅", fontSize = 16.sp, modifier = Modifier.padding(start = 4.dp)) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedContainerColor = InputBg,
                                focusedContainerColor = InputBg,
                                unfocusedBorderColor = Color.Transparent,
                                focusedBorderColor = VioletPrimary
                            )
                        )
                    }
                }
            }

            // Section 2: Metrik Fisik
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text("Metrik Fisik", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextDark)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Tinggi Badan
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Tinggi Badan", fontSize = 12.sp, color = TextMuted, fontWeight = FontWeight.Medium)
                            Spacer(Modifier.height(6.dp))
                            OutlinedTextField(
                                value = tinggiBadanStr,
                                onValueChange = { tinggiBadanStr = it },
                                trailingIcon = { Text("cm", fontSize = 12.sp, color = TextMuted, modifier = Modifier.padding(end = 8.dp)) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(16.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    unfocusedContainerColor = InputBg,
                                    focusedContainerColor = InputBg,
                                    unfocusedBorderColor = Color.Transparent,
                                    focusedBorderColor = VioletPrimary
                                )
                            )
                        }

                        // Berat Badan
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Berat Badan", fontSize = 12.sp, color = TextMuted, fontWeight = FontWeight.Medium)
                            Spacer(Modifier.height(6.dp))
                            OutlinedTextField(
                                value = beratBadanStr,
                                onValueChange = { beratBadanStr = it },
                                trailingIcon = { Text("kg", fontSize = 12.sp, color = TextMuted, modifier = Modifier.padding(end = 8.dp)) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                shape = RoundedCornerShape(16.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    unfocusedContainerColor = InputBg,
                                    focusedContainerColor = InputBg,
                                    unfocusedBorderColor = Color.Transparent,
                                    focusedBorderColor = VioletPrimary
                                )
                            )
                        }
                    }

                    // BMI Terhitung Box
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SoftPurpleBg,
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
                                        .background(LilacLight),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("✚", fontSize = 16.sp, color = VioletPrimary, fontWeight = FontWeight.Bold)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text("BMI Terhitung", fontSize = 11.sp, color = TextMuted)
                                    Text(
                                        text = calculatedBmi?.let { "%.1f kg/m²".format(it) } ?: "— kg/m²",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextDark
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFEDE9FE))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "• $bmiCategory",
                                    fontSize = 11.sp,
                                    color = VioletPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Section 3: Target & Aktivitas
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text("Target & Aktivitas", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextDark)

                    // Target Kalori Harian
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Target Kalori Harian", fontSize = 13.sp, color = TextMuted, fontWeight = FontWeight.Medium)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(LilacLight)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "${targetKalori.toInt()} kcal",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = VioletPrimary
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
                                thumbColor = VioletPrimary,
                                activeTrackColor = VioletPrimary,
                                inactiveTrackColor = LilacLight
                            )
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("1,200 kcal", fontSize = 11.sp, color = TextMuted)
                            Text("2,000 (Rekomendasi)", fontSize = 11.sp, color = VioletPrimary, fontWeight = FontWeight.Bold)
                            Text("3,800 kcal", fontSize = 11.sp, color = TextMuted)
                        }
                    }

                    Spacer(Modifier.height(4.dp))

                    Text("Tingkat Aktivitas Harian", fontSize = 13.sp, color = TextMuted, fontWeight = FontWeight.Medium)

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
                            color = if (isSelected) Color(0xFFF5F3FF) else Color.White,
                            border = androidx.compose.foundation.BorderStroke(
                                1.5.dp,
                                if (isSelected) VioletPrimary else CardBorderColor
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
                                        .background(if (isSelected) LilacLight else InputBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(icon, fontSize = 16.sp)
                                }

                                Spacer(Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextDark)
                                        if (title == "Aktivitas Sedang") {
                                            Spacer(Modifier.width(6.dp))
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(VioletPrimary)
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text("Aktif", fontSize = 9.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(2.dp))
                                    Text(desc, fontSize = 11.sp, color = TextMuted, lineHeight = 15.sp)
                                }

                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .border(2.dp, if (isSelected) VioletPrimary else TextMuted.copy(alpha = 0.5f), CircleShape)
                                        .background(if (isSelected) VioletPrimary else Color.Transparent),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isSelected) {
                                        Text("✓", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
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
                    shape = RoundedCornerShape(22.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = VioletPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    if (uiState.isSaving) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(if (uiState.isUploadingAvatar) "Mengunggah avatar..." else "Menyimpan...", color = Color.White)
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
                    shape = RoundedCornerShape(22.dp),
                    color = SoftPurpleBg,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Batal", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = VioletPrimary)
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}
