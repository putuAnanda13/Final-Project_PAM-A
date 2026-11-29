package com.example.healthcal.ui.article

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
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

private val VioletPrimary = Color(0xFF5B16D1)
private val LilacLight = Color(0xFFF3E8FF)
private val TextDark = Color(0xFF1E1B2E)
private val TextMuted = Color(0xFF716B82)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArticleDetailScreen(
    article: Article,
    onNavigateBack: () -> Unit
) {
    Scaffold(
        containerColor = Color(0xFFFAF9FD),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Detail Artikel",
                        style = MaterialTheme.typography.titleMedium,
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
                            .clip(RoundedCornerShape(12.dp))
                            .background(LilacLight)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("♡ ${article.likesCount}", fontSize = 12.sp, color = VioletPrimary, fontWeight = FontWeight.Bold)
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
            // Sampul Foto
            if (!article.imageUrl.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(20.dp))
                ) {
                    AsyncImage(
                        model = article.imageUrl,
                        contentDescription = article.judul,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            // Kategori Badge & Meta
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(LilacLight)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "• ${article.kategori}",
                        color = VioletPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = "By ${article.authorName ?: "HealthCal Expert"}",
                    color = TextMuted,
                    fontSize = 12.sp
                )
            }

            // Judul
            Text(
                text = article.judul,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = TextDark,
                lineHeight = 32.sp
            )

            // Ringkasan
            if (!article.ringkasan.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFFF6F3FE),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE9D5FF))
                ) {
                    Row(modifier = Modifier.padding(14.dp)) {
                        Text("❝", fontSize = 24.sp, color = VioletPrimary, modifier = Modifier.padding(end = 8.dp))
                        Text(
                            text = article.ringkasan,
                            fontSize = 13.sp,
                            color = TextDark,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Divider(color = Color(0xFFE5E7EB), thickness = 1.dp)

            // Isi Konten
            Text(
                text = article.konten,
                style = MaterialTheme.typography.bodyLarge,
                color = TextDark.copy(alpha = 0.88f),
                lineHeight = 24.sp
            )

            Spacer(Modifier.height(32.dp))
        }
    }
}
