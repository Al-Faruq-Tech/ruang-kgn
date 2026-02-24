package com.ujereading.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ujereading.app.ui.theme.*
import com.ujereading.app.ui.viewmodel.AuthViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import androidx.compose.ui.platform.LocalContext
import com.ujereading.app.data.local.UserPreferences

@Composable
fun SettingsScreen(navController: NavController) {
    val context = LocalContext.current
    val userPreferences = remember { UserPreferences(context) }
    val scope = rememberCoroutineScope()
    
    // Observe settings from DataStore
    val notificationsEnabled by userPreferences.notificationsEnabled.collectAsState(initial = true)
    val darkModeEnabled by userPreferences.darkModeEnabled.collectAsState(initial = false)
    
    var showLogoutDialog by remember { mutableStateOf(false) }
    var isLoggingOut by remember { mutableStateOf(false) }
    
    val authViewModel: AuthViewModel = androidx.hilt.navigation.compose.hiltViewModel()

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
                    "Pengaturan",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextMain)
                )
                
                Box(modifier = Modifier.size(40.dp)) // Spacer
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Account Section
            item {
                SettingsSection(title = "Akun") {
                    SettingsItem(
                        icon = Icons.Default.Person,
                        iconColor = Color(0xFFE91E63),
                        title = "Edit Profil",
                        subtitle = "Ubah nama, email, dan foto",
                        onClick = { navController.navigate("edit_profile") }
                    )
                }
            }
            
            // Preferences Section
            item {
                SettingsSection(title = "Preferensi") {
                    SettingsToggleItem(
                        icon = Icons.Default.DarkMode,
                        iconColor = Color(0xFF673AB7),
                        title = "Mode Gelap",
                        subtitle = "Gunakan tema gelap",
                        checked = darkModeEnabled,
                        onCheckedChange = { enabled ->
                            scope.launch {
                                userPreferences.setDarkModeEnabled(enabled)
                            }
                        }
                    )
                    HorizontalDivider(color = Color.LightGray.copy(alpha = 0.15f), modifier = Modifier.padding(start = 56.dp))
                    SettingsItem(
                        icon = Icons.Default.Language,
                        iconColor = Color(0xFF2196F3),
                        title = "Bahasa",
                        subtitle = "Indonesia",
                        onClick = { }
                    )
                }
            }
            
            // About Section
            item {
                SettingsSection(title = "Dukungan") {
                    SettingsItem(
                        icon = Icons.Default.Info,
                        iconColor = Color(0xFF009688),
                        title = "Tentang Ruang KGN",
                        subtitle = "Versi 1.0.0",
                        onClick = { }
                    )
                    HorizontalDivider(color = Color.LightGray.copy(alpha = 0.15f), modifier = Modifier.padding(start = 56.dp))
                    SettingsItem(
                        icon = Icons.Default.Policy,
                        iconColor = Color(0xFFFF9800),
                        title = "Kebijakan Privasi",
                        subtitle = "Baca kebijakan privasi kami",
                        onClick = { }
                    )
                    HorizontalDivider(color = Color.LightGray.copy(alpha = 0.15f), modifier = Modifier.padding(start = 56.dp))
                    SettingsItem(
                        icon = Icons.Default.Help,
                        iconColor = Color(0xFF795548),
                        title = "Bantuan",
                        subtitle = "FAQ dan dukungan",
                        onClick = { }
                    )
                }
            }
            
            // Logout
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = { showLogoutDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .shadow(4.dp, RoundedCornerShape(16.dp), spotColor = Color.Red.copy(alpha = 0.2f)),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GlassSurface,
                        contentColor = Color(0xFFEF4444)
                    ),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.3f)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.Logout, contentDescription = null)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Keluar dari Akun", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
    
    // Logout Confirmation Dialog
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { if (!isLoggingOut) showLogoutDialog = false },
            title = { Text("Keluar?", fontWeight = FontWeight.Bold) },
            text = { 
                if (isLoggingOut) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), color = PrimaryOrange)
                        Spacer(modifier = Modifier.width(16.dp))
                        Text("Sedang keluar...")
                    }
                } else {
                    Text("Apakah Anda yakin ingin keluar dari akun?")
                }
            },
            confirmButton = {
                Button(
                    onClick = { 
                        isLoggingOut = true
                        authViewModel.logout {
                            isLoggingOut = false
                            showLogoutDialog = false
                            navController.navigate("login") {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                    enabled = !isLoggingOut
                ) {
                    Text("Keluar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showLogoutDialog = false },
                    enabled = !isLoggingOut
                ) {
                    Text("Batal", color = TextMuted)
                }
            },
            containerColor = BackgroundPaper
        )
    }
}

@Composable
fun SettingsSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column {
        Text(
            title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = PrimaryCoffee,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
        )
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(4.dp, RoundedCornerShape(24.dp), spotColor = Color.Black.copy(alpha = 0.05f)),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = GlassSurface),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(
                modifier = Modifier.padding(vertical = 8.dp)
            ) {
                content()
            }
        }
    }
}

@Composable
fun SettingsItem(
    icon: ImageVector,
    iconColor: Color = PrimaryOrange,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(iconColor.copy(alpha = 0.1f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(20.dp))
        }
        
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = TextMain)
            Text(subtitle, fontSize = 12.sp, color = TextSecondary)
        }
        
        Icon(
            Icons.Default.ChevronRight, 
            contentDescription = null, 
            tint = TextMuted.copy(alpha = 0.6f),
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
fun SettingsToggleItem(
    icon: ImageVector,
    iconColor: Color = PrimaryOrange,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(iconColor.copy(alpha = 0.1f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(20.dp))
        }
        
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = TextMain)
            Text(subtitle, fontSize = 12.sp, color = TextSecondary)
        }
        
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = PrimaryOrange,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = Color.LightGray.copy(alpha=0.4f),
                uncheckedBorderColor = Color.Transparent
            ),
            modifier = Modifier.scale(0.8f)
        )
    }
}
