package com.ujereading.app.ui.screens
import androidx.compose.ui.res.stringResource
import com.ujereading.app.R

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.ujereading.app.ui.components.UJEBottomNavigation
import com.ujereading.app.ui.theme.*
import com.ujereading.app.ui.viewmodel.ProfileViewModel
import com.ujereading.app.ui.viewmodel.ProfileUiState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(navController: NavController) {
    val viewModel = androidx.hilt.navigation.compose.hiltViewModel<ProfileViewModel>()
    val uiState by viewModel.uiState.collectAsState()
    
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    
    val pullRefreshState = rememberPullToRefreshState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()

    val context = LocalContext.current
    val imagePickerLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri: android.net.Uri? ->
        uri?.let { viewModel.uploadAvatar(context, it) }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = BackgroundHomeLight,
        topBar = {
             Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                            colors = listOf(
                                GlassSurfaceLight,
                                BackgroundHomeLight
                            )
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 16.dp)
                    .statusBarsPadding(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                 // Back button with glassmorphism
                 Card(
                    modifier = Modifier
                        .size(44.dp)
                        .clickable { navController.popBackStack() },
                    shape = CircleShape,
                    colors = CardDefaults.cardColors(containerColor = GlassSurface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = PrimaryCoffee)
                    }
                }
                
                Text(
                    "Profil",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold, 
                        color = PrimaryCoffee
                    )
                )
                
                // Settings button with glassmorphism
                Card(
                    modifier = Modifier
                        .size(44.dp)
                        .clickable { navController.navigate("settings") },
                    shape = CircleShape,
                    colors = CardDefaults.cardColors(containerColor = GlassSurface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings", tint = PrimaryCoffee)
                    }
                }
            }
        }
    ) { paddingValues ->
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = { viewModel.loadProfile(isRefresh = true) },
            state = pullRefreshState,
            modifier = Modifier.padding(paddingValues)
        ) {
            when (val state = uiState) {
                is ProfileUiState.Loading -> {
                     if (!isRefreshing) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = PrimaryOrange)
                        }
                    }
                }
                is ProfileUiState.Error -> {
                      Box(
                        modifier = Modifier.fillMaxSize().padding(paddingValues),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(state.message, color = Color.Gray)
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(onClick = { viewModel.loadProfile() }) {
                                Text("Coba Lagi")
                            }
                        }
                    }
                }
                is ProfileUiState.Success -> {
                    ProfileContent(
                        navController = navController, 
                        paddingValues = PaddingValues(0.dp), 
                        state = state,
                        onEditAvatar = {
                            imagePickerLauncher.launch("image/*")
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ProfileContent(
    navController: NavController,
    paddingValues: PaddingValues,
    state: ProfileUiState.Success,
    onEditAvatar: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 100.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
            // Profile Header
            Box(contentAlignment = Alignment.BottomEnd) {
                 Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                        .border(4.dp, Color.White, CircleShape)
                        .shadow(4.dp, CircleShape)
                ) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data("https://ui-avatars.com/api/?name=${state.user.displayName}&background=random") // Use generic avatar gen
                            .crossfade(true)
                            .build(),
                        placeholder = painterResource(id = R.drawable.img_avatar_placeholder),
                        error = painterResource(id = R.drawable.img_avatar_placeholder),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                )

                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text("@${state.user.displayName.lowercase()}", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground))
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Rank Chip
            Surface(
                color = PrimaryOrange.copy(alpha = 0.1f),
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, PrimaryOrange.copy(alpha = 0.5f))
            ) {
                Row(
                   modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                   verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = "Rank",
                        tint = PrimaryOrange,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = state.user.rank,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = PrimaryOrange
                        )
                    )
                }
            }
            
            if (state.user.isCreator) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = PrimaryOrange.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, PrimaryOrange.copy(alpha = 0.2f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Verified, contentDescription = null, tint = PrimaryOrange, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Verified Creator",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryOrange,
                            modifier = Modifier.padding(end = 4.dp)
                        )
                        // Member since logic if available in User model, else hardcode/remove
                        Text("• Member", fontSize = 12.sp, color = TextMuted)
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))

            // Stats Cards Grid
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Row 1: Biji Kopi & Books Read
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    BijiKopiStatCard(
                        title = stringResource(R.string.coins_label),
                        value = "${state.readingStats.coinBalance}",
                        modifier = Modifier.weight(1f)
                    )
                    
                    ProfileStatCard(
                        title = stringResource(R.string.books_read_label),
                        value = "${state.readingStats.booksRead}",
                        icon = Icons.Default.Book,
                        color = Color(0xFF2196F3),
                        modifier = Modifier.weight(1f)
                    )
                }
                
                // Row 2: Streak & Hours Read (Formatted)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                     ProfileStatCard(
                        title = "Streak",
                        value = "${state.readingStats.streakDays} Hari",
                        icon = Icons.Default.LocalFireDepartment, 
                        color = Color(0xFFFF9800),
                        modifier = Modifier.weight(1f)
                    )

                    ProfileStatCard(
                        title = stringResource(R.string.hours_read_label),
                        value = String.format(java.util.Locale.US, "%.2f h", state.readingStats.hoursRead), 
                        icon = Icons.Default.Schedule,
                        color = Color(0xFF4CAF50),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
              
              Spacer(modifier = Modifier.height(24.dp))
              
              // Simplified Menu List
              Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                  MenuItem(
                      icon = Icons.Default.MenuBook, 
                      title = "Rak Buku", 
                      subtitle = "Koleksi bacaan dan riwayat",
                      onClick = { navController.navigate("library") }
                  )
                  MenuItem(
                      icon = Icons.Default.Person, 
                      title = "Edit Profil", 
                      subtitle = "Ubah nama, email, dan foto",
                      onClick = { navController.navigate("edit_profile") }
                  )
                  MenuItem(
                      icon = Icons.Default.Settings, 
                      title = "Pengaturan", 
                      subtitle = "Mode gelap, bahasa, dan lainnya",
                      onClick = { navController.navigate("settings") }
                  )
                  MenuItem(
                      icon = Icons.Default.Inventory2, 
                      title = "Inventaris Saya", 
                      subtitle = "Kuota pinjam, item aktif, dan hadiah",
                      onClick = { navController.navigate("inventory") }
                  )
                  MenuItem(
                      icon = Icons.Default.VolunteerActivism, 
                      title = "Kotak Amal", 
                      subtitle = "Wakaf literasi untuk pendidikan",
                      onClick = { navController.navigate("giving") }
                  )
                  MenuItem(
                      icon = Icons.Default.HelpOutline, 
                      title = "Bantuan", 
                      subtitle = "FAQ dan dukungan",
                      onClick = { /* TODO: Navigate to help */ }
                  )
                  MenuItem(
                      icon = Icons.Default.Info, 
                      title = "Tentang KGN", 
                      subtitle = "Informasi komunitas",
                      onClick = { navController.navigate("about_kgn") }
                  )
              }
              
              Spacer(modifier = Modifier.height(32.dp))
              
              Button(
                  onClick = { navController.navigate("login") {
                      popUpTo("home") { inclusive = true }
                  } },
                  modifier = Modifier
                      .fillMaxWidth()
                      .padding(horizontal = 16.dp)
                      .height(52.dp)
                      .shadow(
                          elevation = 4.dp,
                          shape = RoundedCornerShape(26.dp),
                          spotColor = Color.Red.copy(alpha = 0.2f)
                      ),
                  colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                  shape = RoundedCornerShape(26.dp),
                  contentPadding = PaddingValues(0.dp)
              ) {
                  Box(
                      modifier = Modifier
                          .fillMaxSize()
                          .background(
                              brush = androidx.compose.ui.graphics.Brush.horizontalGradient(
                                  colors = listOf(Color(0xFFFF6B6B), Color(0xFFEE5A5A))
                              ),
                              shape = RoundedCornerShape(26.dp)
                          ),
                      contentAlignment = Alignment.Center
                  ) {
                      Row(
                          verticalAlignment = Alignment.CenterVertically,
                          horizontalArrangement = Arrangement.Center
                      ) {
                          Icon(Icons.Default.Logout, contentDescription = null, tint = Color.White)
                          Spacer(modifier = Modifier.width(8.dp))
                          Text("Keluar", fontWeight = FontWeight.Bold, color = Color.White)
                      }
                  }
              }
    }
}

@Composable
fun WalletCard(icon: ImageVector, label: String, value: String, iconColor: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = SurfaceHomeLight), // White/Light bg
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.TopEnd) {
                 Icon(icon, contentDescription = null, tint = iconColor.copy(alpha = 0.2f), modifier = Modifier.size(48.dp))
            }
            Spacer(modifier = Modifier.height(4.dp)) // Adjust due to absolute positioning simulation
            Text(label, color = TextMuted, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Text(value, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextMain)
        }
    }
}

@Composable
fun StatItem(icon: ImageVector, value: String, label: String, color: Color) {
    Column(
        modifier = Modifier
            .width(110.dp)
            .background(SurfaceHomeLight, RoundedCornerShape(16.dp))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(40.dp).background(Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = color)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(value, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextMain)
        Text(label, fontSize = 12.sp, color = TextMuted)
    }
}

@Composable
fun MenuItem(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .background(SurfaceHomeLight, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(PrimaryOrange.copy(alpha = 0.1f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = PrimaryOrange)
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextMain)
            Text(subtitle, fontSize = 12.sp, color = TextMuted)
        }
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextMuted)
    }
}

@Composable
fun ProfileStatCard(
    title: String,
    value: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(16.dp),
                spotColor = color.copy(alpha = 0.2f)
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = GlassSurfaceLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(color.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(value, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextPrimary)
            Text(title, fontSize = 11.sp, color = TextSecondary)
        }
    }
}

@Composable
fun BijiKopiStatCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(16.dp),
                spotColor = BijiKopiBrown.copy(alpha = 0.2f)
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = GlassSurfaceLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(BijiKopiBrown.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_coffee_bean),
                    contentDescription = null,
                    tint = BijiKopiBrown,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(value, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextPrimary)
            Text(title, fontSize = 11.sp, color = TextSecondary)
        }
    }
}

