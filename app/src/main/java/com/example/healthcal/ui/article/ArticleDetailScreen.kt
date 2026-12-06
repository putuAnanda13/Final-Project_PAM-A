package com.example.healthcal.ui.article

import androidx.compose.foundation.background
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.healthcal.data.model.Article
import java.text.SimpleDateFormat
import java.util.Locale

private val VioletPrimary = Color(0xFF5B16D1)
private val LilacLight = Color(0xFFF3E8FF)
private val TextDark = Color(0xFF1E1B2E)
private val TextMuted = Color(0xFF716B82)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArticleDetailScreen(
    article: Article,
    viewModel: ArticleRecipeViewModel? = null,
    onNavigateBack: () -> Unit,
    onProfileClick: () -> Unit = {}
) {
    val displayDate = remember(article.createdAt) {
        formatArticleDate(article.createdAt)
    }

    Scaffold(
        containerColor = Color(0xFFFAF9FD),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Article Detail",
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
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Gambar Sampul dengan Overlay Kategori di kiri-atas & Tanggal di kiri-bawah
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFFEDE9FE))
            ) {
                if (!article.imageUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = article.imageUrl,
                        contentDescription = article.judul,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }

                // Overlay Kategori (kiri atas)
                Box(
                    modifier = Modifier
                        .padding(14.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(LilacLight.copy(alpha = 0.95f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                        .align(Alignment.TopStart)
                ) {
                    Text(
                        text = "• ${article.kategori}",
                        color = VioletPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Overlay Tanggal (kiri bawah)
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(14.dp)
                ) {
                    Text(
                        text = displayDate,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Judul Artikel
            Text(
                text = article.judul,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = TextDark,
                lineHeight = 30.sp
            )

            // Isi Konten Artikel
            Text(
                text = article.konten,
                style = MaterialTheme.typography.bodyMedium,
                color = TextDark.copy(alpha = 0.85f),
                lineHeight = 22.sp
            )

            Spacer(Modifier.height(24.dp))
        }
    }
}

private fun formatArticleDate(rawDate: String?): String {
    if (rawDate.isNullOrBlank()) return "Oct 22, 2024"
    return try {
        val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val date = parser.parse(rawDate.take(10))
        val formatter = SimpleDateFormat("MMM dd, yyyy", Locale.US)
        date?.let { formatter.format(it) } ?: rawDate.take(10)
    } catch (_: Exception) {
        "Oct 22, 2024"
    }
}
