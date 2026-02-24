package com.ujereading.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.outlined.RateReview
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.ujereading.app.ui.theme.HighlightLatte
import com.ujereading.app.ui.viewmodel.BedahKaryaViewModel
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BedahKaryaScreen(
    navController: NavController,
    viewModel: BedahKaryaViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    Scaffold(
        containerColor = Color(0xFF2C1F17), // Match Social Screen Dark Coffee
        topBar = {
            TopAppBar(
                title = { 
                    Text("Program Bedah Karya", color = Color.White, fontWeight = FontWeight.Bold) 
                },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF2C1F17),
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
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
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF5D4037))
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .background(Color(0xFF8D6E63).copy(alpha = 0.3f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Outlined.RateReview,
                                contentDescription = null,
                                tint = HighlightLatte,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            "Selamat Datang di Bedah Karya",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Kirim naskah tulisanmu untuk mendapatkan masukan dan review dari mentor KGN serta sesama penulis lainnya. Bersama kita tingkatkan kualitas literasi.",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = { navController.navigate("upload_karya") },
                            colors = ButtonDefaults.buttonColors(containerColor = HighlightLatte),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Outlined.UploadFile, contentDescription = null, tint = Color(0xFF2C1F17))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Kirim Karya Sekarang", color = Color(0xFF2C1F17), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            item {
                // Tinta Emas Mentor Card (only visible if user is Tinta Emas)
                if (uiState.isTintaEmas) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { navController.navigate("tinta_emas_dashboard") },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF8D6E63))
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(Color(0xFFFFD54F).copy(alpha = 0.3f), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Outlined.Star,
                                    contentDescription = null,
                                    tint = Color(0xFFFFD54F),
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "Ruang Tinta Emas",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                                Text(
                                    "Review naskah dari Pena Muda",
                                    color = Color.White.copy(alpha = 0.7f),
                                    fontSize = 12.sp
                                )
                            }
                            Icon(
                                Icons.Outlined.RateReview,
                                contentDescription = "Masuk",
                                tint = Color(0xFFFFD54F),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    "Karya Menunggu Review",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(top = 8.dp, bottom = 8.dp)
                )
            }

            if (uiState.isLoading) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = HighlightLatte)
                    }
                }
            } else if (uiState.error != null) {
                item {
                    Text(
                        uiState.error ?: "Error loading data",
                        color = Color.Red,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else if (uiState.submissions.isEmpty()) {
                item {
                    Text(
                        "Belum ada karya yang disubmit.",
                        color = Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                items(uiState.submissions.size) { index ->
                    val submission = uiState.submissions[index]
                    
                    val formattedDate = try {
                        val parsedDate = LocalDateTime.parse(submission.created_at.replace(" ", "T").substringBefore("."))
                        val formatter = DateTimeFormatter.ofPattern("dd MMM yyyy")
                        parsedDate.format(formatter)
                    } catch (e: Exception) {
                        "Beberapa waktu yang lalu"
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { navController.navigate("review_detail/${submission.id}") },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF3D2E24))
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(HighlightLatte.copy(alpha = 0.2f), RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("📝", fontSize = 24.sp)
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    submission.title,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    "Oleh: ${submission.user?.name ?: "Penulis Anonim"} • $formattedDate",
                                    color = Color.White.copy(alpha = 0.6f),
                                    fontSize = 12.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                val statusText = when(submission.status) {
                                    "pending" -> "Menunggu Review"
                                    "reviewed" -> "Direview"
                                    "approved" -> "Disetujui"
                                    "rejected" -> "Ditolak"
                                    else -> submission.status
                                }
                                val statusColor = when(submission.status) {
                                    "pending" -> Color(0xFFFF9800)
                                    "reviewed" -> Color(0xFF2196F3)
                                    "approved" -> Color(0xFF4CAF50)
                                    "rejected" -> Color(0xFFF44336)
                                    else -> Color.White
                                }
                                Text(
                                    statusText,
                                    color = statusColor,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            Icon(
                                Icons.Outlined.RateReview,
                                contentDescription = "Review",
                                tint = HighlightLatte,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
