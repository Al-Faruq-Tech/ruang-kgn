package com.ujereading.app.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.outlined.Article
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ujereading.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainingScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Klinik KGN (Training)", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BackgroundPaper,
                    titleContentColor = TextMain,
                    navigationIconContentColor = TextMain
                )
            )
        },
        containerColor = BackgroundPaper
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Header
            Card(
                modifier = Modifier.fillMaxWidth().shadow(4.dp, RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = PrimaryOrange),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        "Selamat Datang di Klinik Menulis",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Tingkatkan kemampuan menulismu bersama mentor-mentor terbaik KGN.",
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            
            Text("Tips Menulis", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
            Spacer(modifier = Modifier.height(12.dp))
            
            TrainingItem(
                title = "Materi Dasar Penulisan",
                subtitle = "Panduan cara menemukan ide, karakter, plot, setting, dan show don't tell.",
                type = "Artikel",
                readTime = "10 menit baca",
                onClick = { navController.navigate("writing_material") }
            )
            Spacer(modifier = Modifier.height(12.dp))
            TrainingItem(
                title = "Cara Membangun Konflik Cerita",
                subtitle = "Pelajari teknik dasar membuat cerita semakin menarik.",
                type = "Artikel",
                readTime = "5 menit baca",
                onClick = { navController.navigate("conflict_material") }
            )
            Spacer(modifier = Modifier.height(12.dp))
            TrainingItem(
                title = "Mengenal Show, Don't Tell",
                subtitle = "Hindari kesalahan pemula dengan teknik deskripsi yang kuat.",
                type = "Artikel",
                readTime = "7 menit baca",
                onClick = { navController.navigate("show_dont_tell_material") }
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text("Video Materi", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
            Spacer(modifier = Modifier.height(12.dp))
            
            TrainingItem(
                title = "Webinar Bedah Buku Antologi",
                subtitle = "Rekaman sesi diskusi buku terbaru KGN.",
                type = "Video",
                readTime = "45 menit",
                onClick = { navController.navigate("webinar_video") }
            )
        }
    }
}

@Composable
fun TrainingItem(
    title: String,
    subtitle: String,
    type: String,
    readTime: String,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        if (type == "Video") Color(0xFFFFEBEE) else Color(0xFFE3F2FD),
                        RoundedCornerShape(8.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (type == "Video") Icons.Default.PlayCircleFilled else Icons.Outlined.Article,
                    contentDescription = null,
                    tint = if (type == "Video") Color(0xFFD32F2F) else Color(0xFF1976D2)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(subtitle, fontSize = 12.sp, color = Color.Gray, maxLines = 1)
                Spacer(modifier = Modifier.height(4.dp))
                Text(readTime, fontSize = 11.sp, color = PrimaryOrange)
            }
        }
    }
}
