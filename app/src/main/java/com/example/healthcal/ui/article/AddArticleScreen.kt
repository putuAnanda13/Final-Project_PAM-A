package com.example.healthcal.ui.article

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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

private val VioletPrimary = Color(0xFF5B16D1)
private val LilacLight = Color(0xFFF3E8FF)
private val TextDark = Color(0xFF1E1B2E)
private val TextMuted = Color(0xFF716B82)
private val InputBg = Color(0xFFF7F6FA)
private val CardBorderColor = Color(0xFFEBE7F5)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddArticleScreen(
    viewModel: ArticleRecipeViewModel,
    userEmail: String? = null,
    onNavigateBack: () -> Unit,
    onProfileClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var title by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Nutrition") }
    var summary by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }

    // Membuka file explorer / dokumen perangkat (termasuk file dari laptop di emulator/device)
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            imageUri = uri
        }
    }

    LaunchedEffect(uiState.saveSuccess) {
        if (uiState.saveSuccess) {
            Toast.makeText(context, "Artikel berhasil dipublikasikan!", Toast.LENGTH_SHORT).show()
            viewModel.resetSaveSuccess()
            onNavigateBack()
        }
    }

    LaunchedEffect(uiState.error) {
        uiState.error?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
        }
    }

    val wordCount = remember(content) {
        if (content.isBlank()) 0 else content.trim().split(Regex("\\s+")).size
    }

    var authorName by remember(userEmail) {
        mutableStateOf(userEmail?.substringBefore('@')?.replaceFirstChar { it.uppercase() } ?: "Penulis")
    }

    LaunchedEffect(Unit) {
        val profileName = viewModel.getAuthorName(null)
        if (!profileName.isNullOrBlank()) {
            authorName = profileName
        }
    }

    Scaffold(
        containerColor = Color(0xFFFAF9FD),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Add Article",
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
                            .background(VioletPrimary)
                            .clickable(onClick = onProfileClick),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("👤", fontSize = 16.sp)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFFAF9FD))
            )
        },
        bottomBar = {
            Surface(
                color = Color(0xFFFAF9FD),
                tonalElevation = 8.dp,
                modifier = Modifier.padding(16.dp)
            ) {
                Button(
                    onClick = {
                        if (title.isBlank()) {
                            Toast.makeText(context, "Judul artikel wajib diisi", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        if (content.isBlank()) {
                            Toast.makeText(context, "Isi konten artikel wajib diisi", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        viewModel.publishArticle(
                            context = context,
                            imageUri = imageUri,
                            title = title,
                            category = selectedCategory,
                            summary = summary,
                            content = content,
                            authorName = authorName
                        )
                    },
                    enabled = !uiState.isSubmitting && title.isNotBlank() && content.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(27.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VioletPrimary,
                        disabledContainerColor = VioletPrimary.copy(alpha = 0.5f)
                    )
                ) {
                    if (uiState.isSubmitting) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = uiState.uploadProgressMessage ?: "Memproses...",
                                color = Color.White,
                                fontSize = 14.sp
                            )
                        }
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("⤒", fontSize = 18.sp, color = Color.White, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(8.dp))
                            Text("Publikasikan Artikel", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Section 1: Foto Sampul Artikel
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🖼", fontSize = 18.sp)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "Foto Sampul Artikel",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextDark
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(LilacLight)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                "☁ Storage Ready",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = VioletPrimary
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0xFFF6F4FD))
                            .border(1.dp, Color(0xFFDDD6FE), RoundedCornerShape(18.dp))
                            .clickable {
                                // Membuka file browser Android
                                filePickerLauncher.launch("image/*")
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (imageUri != null) {
                            AsyncImage(
                                model = imageUri,
                                contentDescription = "Sampul artikel",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(8.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.Black.copy(alpha = 0.6f))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text("Ganti Foto ✎", color = Color.White, fontSize = 12.sp)
                            }
                        } else {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(LilacLight),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("☁", fontSize = 20.sp, color = VioletPrimary)
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    "Pilih gambar dari file perangkat",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = TextDark
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "JPG, PNG maks 5MB • Akses file laptop/perangkat",
                                    fontSize = 11.sp,
                                    color = TextMuted
                                )
                            }
                        }
                    }
                }
            }

            // Section 2: Judul Artikel
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row {
                            Text("Judul Artikel", fontWeight = FontWeight.Bold, color = TextDark)
                            Text(" *", fontWeight = FontWeight.Bold, color = Color.Red)
                        }
                        Text("${title.length}/80", fontSize = 12.sp, color = TextMuted)
                    }

                    Spacer(Modifier.height(8.dp))

                    OutlinedTextField(
                        value = title,
                        onValueChange = { if (it.length <= 80) title = it },
                        placeholder = { Text("Contoh: Panduan Praktis Keseimbangan Makr", color = TextMuted) },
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

            // Section 3: Kategori Utama
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Kategori Utama", fontWeight = FontWeight.Bold, color = TextDark)
                        Text("Pilih salah satu", fontSize = 12.sp, color = VioletPrimary, fontWeight = FontWeight.Medium)
                    }

                    Spacer(Modifier.height(12.dp))

                    val categoryList = listOf(
                        "Nutrition" to "🍴",
                        "Exercise" to "🏃",
                        "Hydration" to "💧",
                        "Health" to "🤍"
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        categoryList.take(2).forEach { (cat, icon) ->
                            val isSelected = selectedCategory == cat
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedCategory = cat },
                                label = { Text("$icon $cat") },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(20.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = VioletPrimary,
                                    selectedLabelColor = Color.White,
                                    containerColor = Color(0xFFF3F2F8),
                                    labelColor = TextDark
                                )
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        categoryList.drop(2).forEach { (cat, icon) ->
                            val isSelected = selectedCategory == cat
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedCategory = cat },
                                label = { Text("$icon $cat") },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(20.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = VioletPrimary,
                                    selectedLabelColor = Color.White,
                                    containerColor = Color(0xFFF3F2F8),
                                    labelColor = TextDark
                                )
                            )
                        }
                    }
                }
            }

            // Section 4: Ringkasan Singkat
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Ringkasan Singkat", fontWeight = FontWeight.Bold, color = TextDark)
                        Text("${summary.length}/160", fontSize = 12.sp, color = TextMuted)
                    }

                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Teks pengantar singkat yang akan muncul pada kartu pratinjau feed.",
                        fontSize = 12.sp,
                        color = TextMuted
                    )

                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = summary,
                        onValueChange = { if (it.length <= 160) summary = it },
                        placeholder = {
                            Text(
                                "Jelaskan poin utama artikel dalam satu atau dua kalimat memikat...",
                                color = TextMuted,
                                fontSize = 13.sp
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        maxLines = 4,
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

            // Section 5: Isi Konten Artikel
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorderColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row {
                            Text("Isi Konten Artikel", fontWeight = FontWeight.Bold, color = TextDark)
                            Text(" *", fontWeight = FontWeight.Bold, color = Color.Red)
                        }
                        Text("$wordCount kata", fontSize = 12.sp, color = TextMuted)
                    }

                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = content,
                        onValueChange = { content = it },
                        placeholder = {
                            Text(
                                "Mulai tuliskan paragraf pembuka, argumen nutrisi berbasis bukti, atau panduan langkah demi langkah di sini...",
                                color = TextMuted,
                                fontSize = 13.sp
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 6,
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

            Spacer(Modifier.height(16.dp))
        }
    }
}
