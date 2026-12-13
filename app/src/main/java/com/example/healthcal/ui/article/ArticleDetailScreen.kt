package com.example.healthcal.ui.article

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import com.example.healthcal.ui.components.HealthCalTopBar
import java.text.SimpleDateFormat
import java.util.Locale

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
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            HealthCalTopBar(
                title = "Detail Artikel",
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
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Gambar Sampul dengan Overlay Kategori di kiri-atas & Tanggal di kiri-bawah
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer)
            ) {
                if (!article.imageUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = article.imageUrl,
                        contentDescription = article.judul,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    // Subtle scrim for readable overlay text
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.25f))
                    )
                }

                // Overlay Kategori (kiri atas)
                Box(
                    modifier = Modifier
                        .padding(14.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.95f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                        .align(Alignment.TopStart)
                ) {
                    Text(
                        text = "• ${article.kategoriLabel}",
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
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
                        color = if (!article.imageUrl.isNullOrBlank()) Color.White else MaterialTheme.colorScheme.onSecondaryContainer,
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
                color = MaterialTheme.colorScheme.onBackground,
                lineHeight = 30.sp
            )

            if (!article.authorName.isNullOrBlank()) {
                Text(
                    text = "Ditulis oleh ${article.authorName}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Isi Konten Artikel
            Text(
                text = article.konten,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.88f),
                lineHeight = 22.sp
            )

            Spacer(Modifier.height(24.dp))
        }
    }
}

private fun formatArticleDate(rawDate: String?): String {
    if (rawDate.isNullOrBlank()) return "Hari ini"
    return try {
        val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val date = parser.parse(rawDate.take(10))
        val formatter = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))
        date?.let { formatter.format(it) } ?: rawDate.take(10)
    } catch (_: Exception) {
        rawDate.take(10)
    }
}
