package com.ujereading.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.widget.Toast
import androidx.compose.foundation.lazy.items
import androidx.navigation.NavController
import com.ujereading.app.ui.theme.*

data class DonationProgram(
    val title: String,
    val detail: String,
    val collected: String,
    val target: String,
    val progress: Float
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GivingScreen(navController: NavController) {
    val context = LocalContext.current
    var showDialog by remember { mutableStateOf(false) }
    var selectedProgram by remember { mutableStateOf("") }

    val programs = listOf(
        DonationProgram(
            title = "Pembangunan Taman Baca #1",
            detail = "Bantu kami mendirikan taman bacaan gratis untuk anak-anak jalanan di daerah perkotaan. Dana meliputi renovasi tempat dan buku bacaan.",
            collected = "Rp 1 Juta",
            target = "Rp 5 Juta",
            progress = 0.2f
        ),
        DonationProgram(
            title = "Pembangunan Taman Baca #2",
            detail = "Program perpustakaan desa untuk meningkatkan literasi masyarakat pelosok. Dana untuk buku edukasi dan fasilitas ruang baca.",
            collected = "Rp 2 Juta",
            target = "Rp 5 Juta",
            progress = 0.4f
        )
    )

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = {
                Text(text = "Nominal Sedekah", fontWeight = FontWeight.Bold, color = PrimaryCoffee)
            },
            text = {
                Column {
                    Text("Pilih nominal sedekah untuk: $selectedProgram", fontSize = 14.sp, color = TextSecondary)
                    Spacer(modifier = Modifier.height(16.dp))
                    val amounts = listOf("Rp 10.000", "Rp 25.000", "Rp 50.000", "Rp 100.000")
                    amounts.forEach { amount ->
                        Button(
                            onClick = {
                                showDialog = false
                                Toast.makeText(context, "Terima kasih atas sedekah $amount Anda untuk $selectedProgram", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = GlassSurfaceLight),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(text = amount, color = PrimaryCoffee, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Batal", color = Color(0xFFE53935))
                }
            },
            containerColor = SurfaceHomeLight
        )
    }

    Scaffold(
        containerColor = BackgroundHomeLight,
        topBar = {
            TopAppBar(
                title = { 
                    Text("Kotak Amal KGN", color = PrimaryCoffee, fontWeight = FontWeight.Bold) 
                },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali", tint = PrimaryCoffee)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = GlassSurfaceLight,
                    titleContentColor = PrimaryCoffee,
                    navigationIconContentColor = PrimaryCoffee
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF065F46)) // Dark Emerald Green
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .background(Color.White.copy(alpha = 0.2f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.VolunteerActivism,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            "Wakaf Literasi Bismillah",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Mari bersama-sama membangun peradaban melalui literasi. Sedekah Anda akan disalurkan untuk membantu pendirian taman bacaan dan penyediaan buku bagi mereka yang membutuhkan.",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 14.sp,
                            lineHeight = 22.sp,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                onClick = { 
                                    selectedProgram = "Wakaf Literasi Bismillah"
                                    showDialog = true 
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = HighlightLatte),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Donasi Sekarang", color = Color(0xFF2C1F17), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    "Program Donasi Aktif",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                )
            }

            items(programs) { program ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { 
                            selectedProgram = program.title
                            showDialog = true 
                        },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceHomeLight),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Favorite,
                                contentDescription = null,
                                tint = Color(0xFFE53935), // Red
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                program.title,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = program.detail,
                            color = TextSecondary,
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        LinearProgressIndicator(
                            progress = { program.progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = Color(0xFF10B981),
                            trackColor = Color(0xFFE0E0E0)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Terkumpul: ${program.collected}", fontSize = 12.sp, color = TextSecondary)
                            Text("Target: ${program.target}", fontSize = 12.sp, color = TextSecondary)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { 
                                selectedProgram = program.title
                                showDialog = true 
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryCoffee),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Donasi untuk Program Ini", color = Color.White, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}
