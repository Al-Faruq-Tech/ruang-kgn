package com.ujereading.app.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ujereading.app.ui.theme.BackgroundPaper
import com.ujereading.app.ui.theme.TextMain
import com.ujereading.app.ui.theme.TextSecondary
import com.ujereading.app.ui.theme.PrimaryOrange

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WebinarVideoScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Video Materi", fontWeight = FontWeight.Bold) },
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
        ) {
            // Video Player Mockup
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                // Placeholder for actual video player
                IconButton(onClick = { /* TODO: Play Video */ }, modifier = Modifier.size(64.dp)) {
                    Icon(
                        Icons.Default.PlayCircleFilled,
                        contentDescription = "Play",
                        tint = Color.White.copy(alpha = 0.8f),
                        modifier = Modifier.fillMaxSize()
                    )
                }
                
                Text(
                    "Video Player tidak terhubung",
                    color = Color.White.copy(alpha = 0.5f),
                    modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp),
                    fontSize = 12.sp
                )
            }
            
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "Webinar Bedah Buku Antologi",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Badge(containerColor = PrimaryOrange) {
                        Text("45 Menit", color = Color.White, modifier = Modifier.padding(horizontal = 4.dp))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Mentor KGN", color = TextSecondary, fontSize = 14.sp)
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Divider()
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    "Deskripsi",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Dalam sesi webinar ini, kita akan membedah buku antologi cerpen terbaru karya anggota KGN terpilih. Membahas kekuatan diksi, gaya penceritaan, serta poin kritis dalam setiap cerita untuk dipelajari bersama.",
                    color = TextSecondary,
                    lineHeight = 24.sp
                )
            }
        }
    }
}
