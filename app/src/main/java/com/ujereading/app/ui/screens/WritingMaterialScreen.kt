package com.ujereading.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ujereading.app.ui.theme.BackgroundPaper
import com.ujereading.app.ui.theme.TextMain
import com.ujereading.app.ui.theme.TextSecondary
import com.ujereading.app.ui.theme.PrimaryCoffee

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WritingMaterialScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Materi Dasar Penulisan", fontWeight = FontWeight.Bold) },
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
            Text(
                "Panduan Dasar Menulis Fiksi",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = PrimaryCoffee
                )
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                "1. Menemukan Ide Cerita",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Ide cerita bisa datang dari mana saja: pengalaman pribadi, observasi lingkungan sekitar, atau bahkan mimpi. Jangan ragu untuk mencatat setiap ide yang melintas di pikiranmu.",
                color = TextSecondary,
                lineHeight = 24.sp
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                "2. Menciptakan Karakter yang Kuat",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Karakter adalah pendorong utama plot. Berikan karaktermu latar belakang yang jelas, kelemahan, dan motivasi. Pembaca harus bisa bersimpati atau bahkan menyukai karaktermu.",
                color = TextSecondary,
                lineHeight = 24.sp
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                "3. Membangun Plot",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Plot adalah urutan peristiwa dalam ceritamu. Mulailah dengan perkenalan, berikan konflik, tingkatkan ketegangan hingga mencapai klimaks, dan akhiri dengan penyelesaian yang memuaskan.",
                color = TextSecondary,
                lineHeight = 24.sp
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                "4. Setting (Latar)",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Gunakan kelima indra untuk mendeskripsikan latar tempat dan waktu ceritamu. Hal ini akan membuat pembaca merasa seolah-olah mereka berada di dalam cerita tersebut bersama para karakter.",
                color = TextSecondary,
                lineHeight = 24.sp
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                "5. Show, Don't Tell",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Alih-alih memberi tahu pembaca bahwa karaktermu sedih, tunjukkan kesedihan mereka melalui tindakan, dialog, atau bahasa tubuh.",
                color = TextSecondary,
                lineHeight = 24.sp
            )
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
