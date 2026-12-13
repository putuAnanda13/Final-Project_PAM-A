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
import com.example.healthcal.data.model.Article
import com.example.healthcal.ui.components.HealthCalCard
import com.example.healthcal.ui.components.HealthCalTopBar
import com.example.healthcal.ui.components.healthCalTextFieldColors

@Composable
fun AddArticleScreen(
    viewModel: ArticleRecipeViewModel,
    editingArticle: Article? = null,
    userEmail: String? = null,
    onNavigateBack: () -> Unit,
    onProfileClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val isEditMode = editingArticle != null

    var imageUri by remember(editingArticle?.id) { mutableStateOf<Uri?>(null) }
    var title by remember(editingArticle?.id) { mutableStateOf(editingArticle?.judul.orEmpty()) }
    var selectedCategory by remember(editingArticle?.id) { mutableStateOf(editingArticle?.kategori ?: "Nutrition") }
    var summary by remember(editingArticle?.id) { mutableStateOf(editingArticle?.ringkasan.orEmpty()) }
    var content by remember(editingArticle?.id) { mutableStateOf(editingArticle?.konten.orEmpty()) }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            imageUri = uri
        }
    }

    LaunchedEffect(uiState.saveSuccess) {
        if (uiState.saveSuccess) {
            val message = if (isEditMode) "Artikel berhasil diperbarui!" else "Artikel berhasil dipublikasikan!"
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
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
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            HealthCalTopBar(
                title = if (isEditMode) "Edit Artikel" else "Tambah Artikel",
                onNavigateBack = onNavigateBack,
                onProfileClick = onProfileClick
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.background,
                tonalElevation = 8.dp
            ) {
                Box(modifier = Modifier.padding(16.dp)) {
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
                            if (editingArticle != null) {
                                viewModel.updateArticle(
                                    context = context,
                                    articleId = editingArticle.id,
                                    existingImageUrl = editingArticle.imageUrl,
                                    newImageUri = imageUri,
                                    title = title,
                                    category = selectedCategory,
                                    summary = summary,
                                    content = content
                                )
                            } else {
                                viewModel.publishArticle(
                                    context = context,
                                    imageUri = imageUri,
                                    title = title,
                                    category = selectedCategory,
                                    summary = summary,
                                    content = content,
                                    authorName = authorName
                                )
                            }
                        },
                        enabled = !uiState.isSubmitting && title.isNotBlank() && content.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            disabledContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                        )
                    ) {
                        if (uiState.isSubmitting) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.dp
                                )
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = uiState.uploadProgressMessage ?: "Memproses...",
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    fontSize = 14.sp
                                )
                            }
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("⤒", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    if (isEditMode) "Simpan Perubahan" else "Publikasikan Artikel",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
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
            HealthCalCard(shape = RoundedCornerShape(20.dp)) {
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
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                "☁ Siap Unggah",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerLow)
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp))
                            .clickable {
                                filePickerLauncher.launch("image/*")
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        val previewImage: Any? = imageUri ?: editingArticle?.imageUrl?.takeIf { it.isNotBlank() }
                        if (previewImage != null) {
                            AsyncImage(
                                model = previewImage,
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
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("☁", fontSize = 20.sp, color = MaterialTheme.colorScheme.primary)
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    "Pilih gambar dari file perangkat",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "JPG, PNG maks 5MB • Akses file perangkat",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Section 2: Judul Artikel
            HealthCalCard(shape = RoundedCornerShape(20.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row {
                            Text("Judul Artikel", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            Text(" *", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                        }
                        Text("${title.length}/80", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    Spacer(Modifier.height(8.dp))

                    OutlinedTextField(
                        value = title,
                        onValueChange = { if (it.length <= 80) title = it },
                        placeholder = { Text("Contoh: Panduan Praktis Keseimbangan Makro") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = healthCalTextFieldColors()
                    )
                }
            }

            // Section 3: Kategori Utama
            HealthCalCard(shape = RoundedCornerShape(20.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Kategori Utama", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Text(
                            "Pilih salah satu",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    val categoryList = listOf(
                        Triple("Nutrition", "Nutrisi", "🍴"),
                        Triple("Exercise", "Olahraga", "🏃"),
                        Triple("Hydration", "Hidrasi", "💧"),
                        Triple("Health", "Kesehatan", "🤍")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        categoryList.take(2).forEach { (catKey, catLabel, icon) ->
                            val isSelected = selectedCategory == catKey
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedCategory = catKey },
                                label = { Text("$icon $catLabel") },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(20.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                    labelColor = MaterialTheme.colorScheme.onSurface
                                )
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        categoryList.drop(2).forEach { (catKey, catLabel, icon) ->
                            val isSelected = selectedCategory == catKey
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedCategory = catKey },
                                label = { Text("$icon $catLabel") },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(20.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                    labelColor = MaterialTheme.colorScheme.onSurface
                                )
                            )
                        }
                    }
                }
            }

            // Section 4: Ringkasan Singkat
            HealthCalCard(shape = RoundedCornerShape(20.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Ringkasan Singkat", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Text("${summary.length}/160", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Teks pengantar singkat yang akan muncul pada kartu pratinjau feed.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = summary,
                        onValueChange = { if (it.length <= 160) summary = it },
                        placeholder = {
                            Text(
                                "Jelaskan poin utama artikel dalam satu atau dua kalimat memikat...",
                                fontSize = 13.sp
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        maxLines = 4,
                        shape = RoundedCornerShape(16.dp),
                        colors = healthCalTextFieldColors()
                    )
                }
            }

            // Section 5: Isi Konten Artikel
            HealthCalCard(shape = RoundedCornerShape(20.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row {
                            Text("Isi Konten Artikel", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            Text(" *", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                        }
                        Text("$wordCount kata", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = content,
                        onValueChange = { content = it },
                        placeholder = {
                            Text(
                                "Mulai tuliskan paragraf pembuka, argumen nutrisi berbasis bukti, atau panduan langkah demi langkah di sini...",
                                fontSize = 13.sp
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 6,
                        shape = RoundedCornerShape(16.dp),
                        colors = healthCalTextFieldColors()
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}
