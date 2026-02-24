package com.ujereading.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.ujereading.app.ui.theme.HighlightLatte
import com.ujereading.app.ui.viewmodel.DiscussionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateThreadScreen(navController: NavController, roomId: Int) {
    val viewModel: DiscussionViewModel = hiltViewModel()
    val state by viewModel.listState.collectAsState()
    
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var isSubmitting by remember { mutableStateOf(false) }

    // Observe error state
    LaunchedEffect(state.error) {
        if (state.error != null) {
            isSubmitting = false
        }
    }

    Scaffold(
        containerColor = Color(0xFF2C1F17),
        topBar = {
            TopAppBar(
                title = { Text("Buat Diskusi Baru", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = Color.White)
                    }
                },
                actions = {
                    TextButton(
                        onClick = {
                            if (title.isNotBlank() && content.isNotBlank()) {
                                isSubmitting = true
                                viewModel.createThread(roomId, title, content) { threadId ->
                                    isSubmitting = false
                                    // Navigate to the new thread, removing create screen from backstack
                                    navController.navigate("thread_detail/$threadId") {
                                        popUpTo("discussion_threads/$roomId")
                                    }
                                }
                            }
                        },
                        enabled = title.isNotBlank() && content.isNotBlank() && !isSubmitting
                    ) {
                        Text("Posting", color = if (title.isNotBlank() && content.isNotBlank() && !isSubmitting) HighlightLatte else Color.White.copy(alpha = 0.5f))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF2C1F17))
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            if (isSubmitting || state.isLoading) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = HighlightLatte,
                    trackColor = Color.White.copy(alpha = 0.2f)
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            if (state.error != null) {
                Text(
                    text = state.error ?: "Terjadi kesalahan",
                    color = Color.Red,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Judul Diskusi") },
                placeholder = { Text("Contoh: Hikum jual beli online") },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = HighlightLatte,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                    focusedLabelColor = HighlightLatte,
                    unfocusedLabelColor = Color.White.copy(alpha = 0.6f)
                ),
                singleLine = true
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                label = { Text("Isi Diskusi") },
                placeholder = { Text("Tulis pertanyaan atau topik diskusimu secara detail...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = HighlightLatte,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                    focusedLabelColor = HighlightLatte,
                    unfocusedLabelColor = Color.White.copy(alpha = 0.6f)
                ),
                textStyle = LocalTextStyle.current.copy(textAlign = androidx.compose.ui.text.style.TextAlign.Start)
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Gunakan bahasa yang sopan dan sesuai dengan panduan komunitas.",
                color = Color.White.copy(alpha = 0.5f),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
