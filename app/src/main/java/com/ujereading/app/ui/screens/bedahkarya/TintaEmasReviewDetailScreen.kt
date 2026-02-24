package com.ujereading.app.ui.screens.bedahkarya

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.ujereading.app.ui.theme.HighlightLatte
import com.ujereading.app.ui.viewmodel.TintaEmasViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TintaEmasReviewDetailScreen(
    navController: NavController,
    submissionId: Int,
    viewModel: TintaEmasViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val submission = uiState.submissions.find { it.id == submissionId }

    var feedbackText by remember { mutableStateOf("") }
    var showSnackbar by remember { mutableStateOf(false) }

    LaunchedEffect(submission) {
        if (submission != null && feedbackText.isEmpty() && submission.feedback != null) {
            feedbackText = submission.feedback
        }
    }

    LaunchedEffect(uiState.reviewSuccessMessage) {
        if (uiState.reviewSuccessMessage != null) {
            showSnackbar = true
            navController.navigateUp()
            viewModel.clearMessages()
        }
    }

    Scaffold(
        containerColor = Color(0xFF2C1F17),
        topBar = {
            TopAppBar(
                title = { Text("Review Naskah", color = Color.White, fontWeight = FontWeight.Bold) },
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
        if (submission == null) {
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                Text("Naskah tidak ditemukan", color = Color.White)
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                // Header Naskah
                Text(
                    submission.title,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
                Text(
                    "Oleh: ${submission.user?.name ?: "Pena Muda Anonim"}",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 14.sp,
                    modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
                )

                // Isi Naskah
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF3D2E24), RoundedCornerShape(12.dp))
                        .padding(16.dp)
                ) {
                    Text(
                        submission.content,
                        color = Color.White,
                        fontSize = 15.sp,
                        lineHeight = 22.sp
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Feedback Field
                Text(
                    "Saran & Catatan dari Anda",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                OutlinedTextField(
                    value = feedbackText,
                    onValueChange = { feedbackText = it },
                    placeholder = { Text("Berikan masukan yang membangun...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = HighlightLatte,
                        unfocusedBorderColor = Color(0xFF5D4037),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            // Bottom Action Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF3D2E24))
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { viewModel.submitReview(submission.id, "reviewed", feedbackText) },
                    modifier = Modifier.weight(1f).height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2196F3)),
                    shape = RoundedCornerShape(12.dp),
                    enabled = !uiState.isSubmittingReview && feedbackText.length >= 10
                ) {
                    Text("Minta Revisi", color = Color.White, fontWeight = FontWeight.Bold)
                }
                
                Button(
                    onClick = { viewModel.submitReview(submission.id, "approved", feedbackText) },
                    modifier = Modifier.weight(1f).height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                    shape = RoundedCornerShape(12.dp),
                    enabled = !uiState.isSubmittingReview && feedbackText.length >= 10
                ) {
                    Text("Setujui", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
