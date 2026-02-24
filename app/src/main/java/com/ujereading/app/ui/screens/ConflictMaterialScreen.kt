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
fun ConflictMaterialScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Membangun Konflik", fontWeight = FontWeight.Bold) },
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
                "Cara Membangun Konflik Cerita",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = PrimaryCoffee
                )
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                "Tanpa Konflik, Tidak Ada Cerita",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Konflik adalah mesin yang menggerakkan plot dan membuat karakter berkembang. Ada dua jenis utama konflik: internal dan eksternal.",
                color = TextSecondary,
                lineHeight = 24.sp
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                "1. Konflik Internal",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Konflik yang terjadi di dalam diri karakter. Misalnya, keraguan, dilema moral, penyesalan masa lalu, atau rasa takut. Hal ini membuat karakter terasa lebih manusiawi dan dapat dihubungkan dengan pembaca.",
                color = TextSecondary,
                lineHeight = 24.sp
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                "2. Konflik Eksternal",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Konflik yang berasal dari luar diri karakter. Ini bisa berupa manusia vs manusia (antagonis), manusia vs alam, atau manusia vs masyarakat. Konflik ini mendorong aksi dan reaksi pembaca dalam cerita.",
                color = TextSecondary,
                lineHeight = 24.sp
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                "3. Eskalasi Konflik",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Pastikan masalah yang dihadapi karakter semakin sulit seiring berjalannya cerita. Jangan buat karakter menang terlalu mudah di awal, hingga mencapai puncaknya di babak klimaks.",
                color = TextSecondary,
                lineHeight = 24.sp
            )

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
