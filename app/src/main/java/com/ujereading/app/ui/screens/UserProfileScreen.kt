package com.ujereading.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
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
import com.ujereading.app.ui.theme.HighlightLatte

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserProfileScreen(navController: NavController, userId: String) {
    Scaffold(
        containerColor = Color(0xFF2C1F17),
        topBar = {
            TopAppBar(
                title = { Text("Profil Pengguna", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF2C1F17))
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Spacer(modifier = Modifier.height(20.dp))
                // Avatar
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .background(HighlightLatte, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = null,
                        tint = Color(0xFF2C1F17),
                        modifier = Modifier.size(60.dp)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                
                // Name & Role
                Text(
                    "User $userId",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp
                )
                Text(
                    "Pencinta Buku",
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 14.sp
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Stats
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    StartItem("12", "Buku")
                    StartItem("5", "Diskusi")
                    StartItem("100", "Pengikut")
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Actions
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Button(
                        onClick = { /* Follow */ },
                        colors = ButtonDefaults.buttonColors(containerColor = HighlightLatte)
                    ) {
                        Text("Ikuti", color = Color(0xFF2C1F17))
                    }
                    OutlinedButton(
                        onClick = { navController.navigate("dm_chat/$userId") },
                        border = androidx.compose.foundation.BorderStroke(1.dp, HighlightLatte)
                    ) {
                        Text("Pesan", color = HighlightLatte)
                    }
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                
                // Tabs / Content
                Text(
                    "Aktivitas Terkini",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                
            }
            
            items(3) {
                // Mock Activity Items
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF3D2E24))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Mulai membaca 'Fiqih Muamalah'", color = Color.White)
                        Text("2 jam yang lalu", color = Color.White.copy(alpha = 0.4f), fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun StartItem(count: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(count, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text(label, color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
    }
}
