package com.ujereading.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ujereading.app.ui.theme.*

@Composable
fun NotificationsScreen(navController: NavController) {
    val viewModel: com.ujereading.app.ui.viewmodel.NotificationsViewModel = androidx.hilt.navigation.compose.hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()
    
    // Mark all read when entered if desired, or manual
    DisposableEffect(Unit) {
        onDispose {
            viewModel.markAllAsRead()
        }
    }
    
    Scaffold(
        containerColor = BackgroundPaper,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .statusBarsPadding(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier
                        .size(40.dp)
                        .background(Color.Black.copy(alpha = 0.05f), CircleShape)
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextMain)
                }
                
                Text(
                    "Notifikasi",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextMain)
                )
                
                IconButton(
                    onClick = { viewModel.markAllAsRead() },
                    modifier = Modifier
                        .size(40.dp)
                        .background(Color.Transparent, CircleShape)
                ) {
                    Icon(Icons.Default.DoneAll, contentDescription = "Mark all read", tint = PrimaryOrange)
                }
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            when (val state = uiState) {
                is com.ujereading.app.ui.viewmodel.NotificationsUiState.Loading -> {
                     CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = PrimaryOrange)
                }
                is com.ujereading.app.ui.viewmodel.NotificationsUiState.Empty -> {
                     Column(modifier = Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                         Icon(Icons.Default.NotificationsOff, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(64.dp))
                         Spacer(modifier = Modifier.height(16.dp))
                         Text("Tidak ada notifikasi", color = Color.Gray)
                     }
                }
                is com.ujereading.app.ui.viewmodel.NotificationsUiState.Success -> {
                    val notifications = state.notifications
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(notifications) { notification ->
                            NotificationItem(
                                icon = when(notification.type) {
                                    "streak" -> Icons.Default.LocalFireDepartment
                                    "quest" -> Icons.Default.MonetizationOn
                                    "queue" -> Icons.Default.Book
                                    else -> Icons.Default.Notifications
                                },
                                iconColor = when(notification.type) {
                                    "streak" -> PrimaryOrange
                                    "quest" -> Color(0xFF06B6D4)
                                    "queue" -> Color(0xFF3B82F6)
                                    else -> TextMuted
                                },
                                title = notification.title,
                                message = notification.message,
                                time = notification.createdAt, // Would need formatter
                                isUnread = !notification.isRead
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color,
    title: String,
    message: String,
    time: String,
    isUnread: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                if (isUnread) PrimaryOrange.copy(alpha = 0.05f) else SurfaceHomeLight,
                RoundedCornerShape(16.dp)
            )
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(iconColor.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(24.dp))
        }
        
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(time, fontSize = 12.sp, color = TextMuted)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(message, fontSize = 13.sp, color = TextMuted, lineHeight = 18.sp)
        }
        
        if (isUnread) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(PrimaryOrange)
            )
        }
    }
}
