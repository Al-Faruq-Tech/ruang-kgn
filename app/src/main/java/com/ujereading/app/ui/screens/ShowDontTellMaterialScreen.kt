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
fun ShowDontTellMaterialScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Show, Don't Tell", fontWeight = FontWeight.Bold) },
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
                "Mengenal Show, Don't Tell",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = PrimaryCoffee
                )
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                "Apa itu Show, Don't Tell?",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Teknik menulis paling fundamental untuk membuat cerita hidup. Artinya, berikan pembaca pengalaman langsung tentang apa yang terjadi melalui tindakan, kata-kata, pikiran, indra, dan perasaan alih-alih merangkum atau menyatakannya.",
                color = TextSecondary,
                lineHeight = 24.sp
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                "Contoh 'Tell' (Beri Tahu):",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "\"Budi sangat marah ketika mendengar kabar itu.\"",
                color = TextMain,
                lineHeight = 24.sp,
                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
            )
            
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                "Contoh 'Show' (Tunjukkan):",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "\"Budi mengepalkan tangannya hingga buku-buku jarinya memutih. Rahangnya mengeras, lalu tanpa sepatah kata pun, ia meninju pintu kayu di depannya hingga engselnya bergetar.\"",
                color = TextMain,
                lineHeight = 24.sp,
                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                "Tips Menggunakan Show",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "• Gunakan detail spesifik yang merangsang panca indra.\n" +
                "• Gunakan tindakan fisik dan reaksi untuk emosi.\n" +
                "• Biarkan porsi 'Tell' untuk hal-hal yang tidak terlalu penting agar alur bergerak cepat.",
                color = TextSecondary,
                lineHeight = 24.sp
            )

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
