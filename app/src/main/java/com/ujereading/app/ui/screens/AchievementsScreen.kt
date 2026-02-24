package com.ujereading.app.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ujereading.app.ui.theme.*
import com.ujereading.app.ui.viewmodel.Achievement
import com.ujereading.app.ui.viewmodel.QuestUiState
import com.ujereading.app.ui.viewmodel.QuestViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AchievementsScreen(navController: NavController) {
    val viewModel: QuestViewModel = androidx.hilt.navigation.compose.hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    
    // Ensure data is loaded
    LaunchedEffect(Unit) {
        viewModel.loadQuests()
    }
    
    // Snackbar events
    LaunchedEffect(Unit) {
        viewModel.snackbarEvent.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(
        containerColor = BackgroundPaper,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Pencapaian", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BackgroundPaper)
            )
        }
    ) { paddingValues ->
        when (uiState) {
            is QuestUiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = PrimaryOrange)
                }
            }
            is QuestUiState.Error -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Gagal memuat data pencapaian", color = Color.Gray)
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = { viewModel.loadQuests() }) {
                            Text("Coba Lagi")
                        }
                    }
                }
            }
            is QuestUiState.Success -> {
                val achievements = (uiState as QuestUiState.Success).achievements
                
                if (achievements.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.EmojiEvents,
                                contentDescription = null,
                                modifier = Modifier.size(64.dp),
                                tint = Color.Gray
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Belum ada pencapaian", color = Color.Gray)
                            Text(
                                "Terus membaca untuk membuka pencapaian!",
                                color = Color.Gray,
                                fontSize = 12.sp
                            )
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues)
                    ) {
                        items(achievements) { achievement ->
                            AchievementCard(
                                achievement = achievement,
                                onClaim = { viewModel.claimAchievement(achievement.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AchievementCard(
    achievement: Achievement,
    onClaim: () -> Unit = {}
) {
    val isUnlocked = achievement.isUnlocked
    val progress = achievement.progress
    val target = achievement.target
    val progressPercent = if (target > 0) (progress.toFloat() / target) else 0f
    val isCompleted = progress >= target && !isUnlocked
    
    val icon = getIconByName(achievement.iconName)
    
    // Colors
    val backgroundColor by animateColorAsState(
        when {
            isUnlocked -> Color(0xFFFFF8E1) // Warm gold tint for unlocked
            isCompleted -> Color(0xFFE8F5E9) // Green tint for ready to claim
            else -> Color(0xFFF5F5F5)
        },
        label = "bgColor"
    )
    
    val borderColor by animateColorAsState(
        when {
            isUnlocked -> Color(0xFFFFB300) // Gold
            isCompleted -> Color(0xFF4CAF50) // Green
            else -> Color.Transparent
        },
        label = "borderColor"
    )
    
    Card(
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isUnlocked || isCompleted) 4.dp else 0.dp),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (borderColor != Color.Transparent)
                    Modifier.border(2.dp, borderColor, RoundedCornerShape(16.dp))
                else Modifier
            )
    ) {
        Column(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Icon with badge
            Box {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isUnlocked -> Color(0xFFFFB300).copy(alpha = 0.2f)
                                isCompleted -> Color(0xFF4CAF50).copy(alpha = 0.2f)
                                else -> Color.Gray.copy(alpha = 0.1f)
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when {
                            isUnlocked -> icon
                            isCompleted -> Icons.Default.CheckCircle
                            else -> Icons.Default.Lock
                        },
                        contentDescription = null,
                        tint = when {
                            isUnlocked -> Color(0xFFFFB300)
                            isCompleted -> Color(0xFF4CAF50)
                            else -> Color.Gray
                        },
                        modifier = Modifier.size(28.dp)
                    )
                }
                
                // Unlocked badge
                if (isUnlocked) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFFB300)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Title
            Text(
                text = achievement.title,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                maxLines = 2,
                color = if (isUnlocked) Color.Black else Color.DarkGray
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            // Description
            Text(
                text = achievement.description,
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                lineHeight = 14.sp,
                maxLines = 2,
                color = Color.Gray
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Progress section (only show if not unlocked)
            if (!isUnlocked) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Progress bar
                    LinearProgressIndicator(
                        progress = { progressPercent.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = if (isCompleted) Color(0xFF4CAF50) else PrimaryOrange,
                        trackColor = Color.Gray.copy(alpha = 0.2f)
                    )
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    // Progress text
                    Text(
                        text = "$progress / $target",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (isCompleted) Color(0xFF4CAF50) else Color.Gray
                    )
                    
                    // Claim button
                    if (isCompleted) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = onClaim,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(32.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF4CAF50)
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                        ) {
                            Text(
                                "Klaim",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            } else {
                // Unlocked status
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = Color(0xFFFFB300),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        "Tercapai",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFFB300)
                    )
                }
            }
        }
    }
}

fun getIconByName(name: String): ImageVector {
    return when (name.lowercase()) {
        "trophy", "emoji_events" -> Icons.Default.EmojiEvents
        "star" -> Icons.Default.Star
        "medal", "workspace_premium" -> Icons.Default.WorkspacePremium
        "book", "menu_book" -> Icons.Outlined.MenuBook
        "auto_stories" -> Icons.Outlined.AutoStories
        "fire", "local_fire_department" -> Icons.Outlined.LocalFireDepartment
        else -> Icons.Default.EmojiEvents
    }
}
