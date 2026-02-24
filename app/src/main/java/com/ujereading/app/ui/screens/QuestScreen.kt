package com.ujereading.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.draw.alpha
import com.ujereading.app.ui.components.UJEBottomNavigation
import com.ujereading.app.ui.theme.*
import com.ujereading.app.ui.viewmodel.QuestViewModel
import com.ujereading.app.ui.viewmodel.QuestUiState
import com.ujereading.app.ui.viewmodel.Quest
import com.ujereading.app.ui.viewmodel.WeeklyChallenge
import com.ujereading.app.ui.viewmodel.Achievement
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuestScreen(navController: NavController) {
    val viewModel: QuestViewModel = androidx.hilt.navigation.compose.hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()
    
    var showAchievementDialog by remember { mutableStateOf<Achievement?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    
    val pullRefreshState = rememberPullToRefreshState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()

    // Auto-refresh on resume
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    androidx.compose.runtime.DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                viewModel.loadQuests(isRefresh = true)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = BackgroundPaper,
        bottomBar = {
             UJEBottomNavigation(onTabSelected = { route ->
               if (route != "profile") {
                   navController.navigate(route) {
                       popUpTo("home")
                       launchSingleTop = true
                   }
               } else {
                   navController.popBackStack()
               }
            }, currentRoute = "quest")
        },
        topBar = {
             Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .statusBarsPadding(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Quest",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextMain)
                )
            }
        }
    ) { paddingValues ->
         PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = { viewModel.loadQuests(isRefresh = true) },
            state = pullRefreshState,
            modifier = Modifier.padding(paddingValues)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
            ) {
                when (val state = uiState) {
                    is QuestUiState.Loading -> {
                         if (!isRefreshing) {
                            Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = PrimaryOrange)
                            }
                        }
                    }
                is QuestUiState.Error -> {
                    Text(state.message, color = Color.Red)
                }
                is QuestUiState.Success -> {
                    // Header Section with Streak Calendar
                    val isFrozen = state.streakStatus == "frozen"
                    val gradientColors = if (isFrozen) 
                        listOf(Color(0xFF42A5F5), Color(0xFF1E88E5)) 
                    else 
                        listOf(PrimaryOrange, Color(0xFFFF9800))
                    
                    val streakIcon = if (isFrozen) Icons.Default.AcUnit else Icons.Default.LocalFireDepartment

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.Transparent
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    brush = Brush.verticalGradient(
                                        colors = if (isFrozen) 
                                            listOf(Color(0xFF64B5F6), Color(0xFF1976D2))
                                        else 
                                            listOf(Color(0xFFFFB74D), Color(0xFFF57C00)) // Softer gradient for Soft Coffee
                                    ),
                                    RoundedCornerShape(20.dp)
                                )
                                .border(1.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                        ) {
                            // Decorative Circles
                            Box(modifier = Modifier.size(120.dp).align(Alignment.TopEnd).offset(x=40.dp, y=(-40).dp).background(Color.White.copy(alpha = 0.08f), CircleShape))
                            Box(modifier = Modifier.size(80.dp).align(Alignment.BottomStart).offset(x=(-20).dp, y=20.dp).background(Color.White.copy(alpha = 0.08f), CircleShape))
                            
                            // Heatmap Overlay
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .alpha(0.2f)
                                    .background(
                                        brush = Brush.radialGradient(
                                            colors = listOf(Color.White, Color.Transparent),
                                            radius = 600f
                                        )
                                    )
                            )
                            
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                // Streak Counter
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        streakIcon, 
                                        contentDescription = null, 
                                        tint = Color.White, 
                                        modifier = Modifier.size(40.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            "${state.streakDays}",
                                            color = Color.White,
                                            fontSize = 48.sp,
                                            fontWeight = FontWeight.Bold,
                                            lineHeight = 48.sp
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            "Hari",
                                            color = Color.White.copy(alpha = 0.9f),
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            "Streak",
                                            color = Color.White.copy(alpha = 0.9f),
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(16.dp))
                                
                                // 7-Day Calendar Mini
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val dayNames = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")
                                    val today = java.util.Calendar.getInstance()
                                    val currentDayOfWeek = today.get(java.util.Calendar.DAY_OF_WEEK)
                                    
                                    dayNames.forEachIndexed { index, day ->
                                        val dayIndex = (index + 2) % 7 // Convert to Calendar.DAY_OF_WEEK (Mon=0..Sun=6)
                                        // Calculate current day index (0=Mon..6=Sun)
                                        val currentDayIndex = (currentDayOfWeek + 5) % 7
                                        
                                        val isToday = index == currentDayIndex
                                        
                                        // Highlight indices: (currentDayIndex - streak + 1) to currentDayIndex
                                        // Only if within valid range of this week (0..6)
                                        val startStreakIndex = currentDayIndex - state.streakDays + 1
                                        val isActive = index in startStreakIndex..currentDayIndex
                                        
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(
                                                day,
                                                color = Color.White.copy(alpha = 0.7f),
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Box(
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .background(
                                                        when {
                                                            isToday -> Color.White
                                                            isActive -> Color.White.copy(alpha = 0.3f)
                                                            else -> Color.White.copy(alpha = 0.1f)
                                                        },
                                                        CircleShape
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (isActive || isToday) {
                                                    Icon(
                                                        if (isToday) Icons.Default.LocalFireDepartment else Icons.Default.Check,
                                                        contentDescription = null,
                                                        tint = if (isToday) PrimaryOrange else Color.White,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(12.dp))
                                
                                // Motivational message
                                val message = when {
                                    state.streakDays >= 30 -> "🏆 Luar biasa! Kamu pembaca sejati!"
                                    state.streakDays >= 14 -> "🔥 Mantap! 2 minggu berturut-turut!"
                                    state.streakDays >= 7 -> "⭐ Hebat! Seminggu penuh membaca!"
                                    state.streakDays >= 3 -> "📚 Bagus! Terus pertahankan!"
                                    state.streakDays > 0 -> "💪 Ayo lanjutkan streak-mu!"
                                    else -> "📖 Mulai membaca hari ini!"
                                }
                                Text(
                                    message,
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Weekly Challenge Section
                    Card(
                        colors = CardDefaults.cardColors(containerColor = GlassSurface),
                        shape = RoundedCornerShape(20.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(
                                elevation = 6.dp,
                                shape = RoundedCornerShape(20.dp),
                                spotColor = PrimaryCoffee.copy(alpha = 0.15f)
                            )
                    ) {
                        Box {
                            Box(modifier = Modifier.size(80.dp).align(Alignment.TopEnd).offset(x=20.dp, y=(-20).dp).background(PrimaryOrange.copy(alpha = 0.1f), CircleShape))
                            Column(modifier = Modifier.padding(20.dp)) {
                                val weekly = state.weeklyChallenge
                                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                "🏆 Tantangan Mingguan", 
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontWeight = FontWeight.Bold, 
                                                    color = PrimaryOrange
                                                )
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            weekly?.title ?: "Baca 3 buku minggu ini", 
                                            fontWeight = FontWeight.Black, 
                                            fontSize = 18.sp,
                                            color = TextMain
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(50.dp)
                                            .background(Color(0xFFFFF3E0), RoundedCornerShape(12.dp)), 
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("🎁", fontSize = 24.sp)
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(16.dp))
                                
                                // Time remaining and progress
                                Row(
                                    modifier = Modifier.fillMaxWidth(), 
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Outlined.Timer,
                                            contentDescription = null,
                                            tint = TextMuted,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            "${weekly?.daysRemaining ?: 7} hari tersisa",
                                            fontSize = 12.sp, 
                                            color = TextMuted
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            "${weekly?.progress ?: 1}/${weekly?.target ?: 3}",
                                            fontWeight = FontWeight.Bold, 
                                            color = PrimaryOrange
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            "buku",
                                            fontSize = 12.sp,
                                            color = TextMuted
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                LinearProgressIndicator(
                                    progress = { (weekly?.progress ?: 1).toFloat() / (weekly?.target ?: 3).toFloat() },
                                    modifier = Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(50)),
                                    color = PrimaryOrange,
                                    trackColor = PrimaryOrange.copy(alpha = 0.15f)
                                )
                                
                                // Reward badge or Claim Button
                                Spacer(modifier = Modifier.height(12.dp))
                                val canClaimWeekly = (weekly?.progress ?: 0) >= (weekly?.target ?: 3) && !(weekly?.isCompleted ?: false)
                                
                                if (weekly?.isCompleted == true) {
                                    Surface(
                                        color = Color(0xFF10B981), // Green for completed
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .clickable { 
                                                scope.launch { 
                                                    snackbarHostState.showSnackbar("Hadiah tantangan ini sudah kamu klaim sebelumnya.") 
                                                }
                                            }
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxSize(),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Default.Check, contentDescription = null, tint = Color.White)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("HADIAH DIKLAIM", color = Color.White, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                } else if (canClaimWeekly) {
                                     Button(
                                        onClick = { weekly?.let { viewModel.completeQuest(it.id) } },
                                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.CardGiftcard, 
                                            contentDescription = null, 
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("KLAIM HADIAH", fontWeight = FontWeight.Bold)
                                    }
                                } else {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Surface(
                                                color = Color(0xFFFFF3E0),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text(
                                                    "Hadiah: ${weekly?.reward ?: "Mystery Box"}",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    color = PrimaryOrange,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))

                    // Daily Quest Section
                    Text(
                        "Quest Harian", 
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        state.dailyQuests.forEach { quest ->
                            QuestItemWithProgress(
                                title = quest.title,
                                description = quest.description,
                                reward = "+${quest.reward} Biji Kopi",
                                completed = quest.isCompleted,
                                progress = quest.progress,
                                target = quest.target,
                                onClaim = { if (quest.progress >= quest.target && !quest.isCompleted) viewModel.completeQuest(quest.id) }
                            )
                        }
                    }
            
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Achievements Section
                     Row(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Pencapaian", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                        Text(
                            "Lihat Semua", 
                            color = PrimaryOrange, 
                            fontWeight = FontWeight.Bold, 
                            fontSize = 14.sp,
                            modifier = Modifier.clickable { 
                                navController.navigate("achievements")
                            }
                        )
                    }
                    
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp)
                    ) {
                        // Load achievements dynamically from API
                        val displayAchievements = state.achievements.take(5)
                        if (displayAchievements.isEmpty()) {
                             items(3) {
                                AchievementItem(
                                    icon = Icons.Default.EmojiEvents,
                                    label = "Locked",
                                    color = Color.Gray,
                                    unlocked = false
                                )
                             }
                        } else {
                            items(displayAchievements) { achievement ->
                                AchievementItem(
                                    icon = getAchievementIcon(achievement.iconName),
                                    label = achievement.title,
                                    color = if (achievement.isUnlocked) getAchievementColor(achievement.iconName) else Color.Gray,
                                    unlocked = achievement.isUnlocked,
                                    onClick = { showAchievementDialog = achievement }
                                )
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(100.dp))
                }
            }
        }
    }

    }


    // Quest Claim Animation Overlay
    val state = uiState
    if (state is QuestUiState.Success && state.claimedQuest != null) {
        val quest = state.claimedQuest
        LaunchedEffect(quest) {
            kotlinx.coroutines.delay(5000)
            viewModel.clearClaimedQuest()
        }
        
        Box(
            modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.7f)).clickable(enabled = false) {},
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // Placeholder for Lottie Animation or custom composition
                Surface(
                    shape = CircleShape, 
                    color = Color.White, 
                    modifier = Modifier.size(120.dp),
                    shadowElevation = 10.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                         Text("🎉", fontSize = 60.sp)
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
                Text("Quest Completed!", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text(quest.title, color = Color.White.copy(alpha = 0.8f), fontSize = 16.sp)
                Spacer(modifier = Modifier.height(16.dp))
                Surface(
                    color = PrimaryOrange,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.padding(horizontal = 32.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.MonetizationOn, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("+${quest.reward} Biji Kopi", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
    
    if (showAchievementDialog != null) {
        val achievement = showAchievementDialog!!
        val canClaim = achievement.progress >= achievement.target && !achievement.isUnlocked
        val reward = 20 + (achievement.target * 2) // Simple reward calculation based on difficulty
        
        AlertDialog(
            onDismissRequest = { showAchievementDialog = null },
            title = { 
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        getAchievementIcon(achievement.iconName), 
                        contentDescription = null, 
                        tint = if (achievement.isUnlocked) getAchievementColor(achievement.iconName) else if (canClaim) PrimaryOrange else Color.Gray
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(achievement.title, fontWeight = FontWeight.Bold)
                }
            },
            text = { 
                Column {
                    Text(achievement.description)
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Reward info
                    Surface(
                        color = if (achievement.isUnlocked) Color(0xFFDCFCE7) else Color(0xFFFFF7ED),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.LocalCafe,
                                contentDescription = null,
                                tint = if (achievement.isUnlocked) Color(0xFF16A34A) else PrimaryOrange,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                if (achievement.isUnlocked) "Hadiah: +$reward Biji Kopi (Diklaim)" else "Hadiah: +$reward Biji Kopi",
                                fontWeight = FontWeight.Bold,
                                color = if (achievement.isUnlocked) Color(0xFF16A34A) else PrimaryOrange,
                                fontSize = 13.sp
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(), 
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Progress", fontSize = 12.sp, color = TextMuted)
                        Text(
                            "${achievement.progress}/${achievement.target}", 
                            fontSize = 12.sp, 
                            fontWeight = FontWeight.Bold,
                            color = if (achievement.isUnlocked) getAchievementColor(achievement.iconName) else if (canClaim) PrimaryOrange else TextMain
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { (achievement.progress.toFloat() / achievement.target.toFloat()).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                        color = if (achievement.isUnlocked) getAchievementColor(achievement.iconName) else if (canClaim) PrimaryOrange else Color.Gray,
                        trackColor = Color.LightGray.copy(alpha = 0.2f)
                    )
                    if (achievement.isUnlocked) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "✓ Tercapai!", 
                            color = getAchievementColor(achievement.iconName), 
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.align(Alignment.End)
                        )
                    } else if (canClaim) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "🎉 Selesai! Klaim hadiahmu!", 
                            color = PrimaryOrange, 
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.align(Alignment.End)
                        )
                    }
                }
            },
            confirmButton = {
                if (canClaim) {
                    Button(
                        onClick = { 
                            viewModel.claimAchievement(achievement.id)
                            showAchievementDialog = null
                            scope.launch { snackbarHostState.showSnackbar("🎉 Selamat! Kamu mendapat +$reward Biji Kopi!") }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange)
                    ) {
                        Icon(Icons.Default.LocalCafe, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Klaim +$reward Biji Kopi")
                    }
                } else {
                    TextButton(onClick = { showAchievementDialog = null }) {
                        Text("Tutup", color = PrimaryOrange)
                    }
                }
            },
            dismissButton = if (canClaim) {
                { TextButton(onClick = { showAchievementDialog = null }) { Text("Nanti", color = TextMuted) } }
            } else null,
            containerColor = BackgroundPaper
        )
    }
}

@Composable
fun QuestItem(title: String, reward: String, completed: Boolean, onClaim: () -> Unit = {}) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(16.dp),
                spotColor = PrimaryCoffee.copy(alpha = 0.1f)
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = GlassSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(if (completed) Color(0xFF10B981) else Color.Transparent)
                    .border(2.dp, if (completed) Color(0xFF10B981) else Color.LightGray.copy(alpha=0.5f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (completed) Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(title, fontWeight = FontWeight.Bold, color = if (completed) TextMuted else TextMain, style = if (completed) androidx.compose.ui.text.TextStyle(textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough) else androidx.compose.ui.text.TextStyle())
        }
        Surface(
            color = if (completed) Color.Gray.copy(alpha = 0.1f) else PrimaryOrange.copy(alpha = 0.1f), 
            shape = RoundedCornerShape(50),
            modifier = Modifier.clickable(enabled = !completed) { onClaim() }
        ) {
            Text(reward, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (completed) Color.White else PrimaryOrange, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
        }
    }

    }
}


@Composable
fun QuestItemWithProgress(
    title: String, 
    description: String = "",
    reward: String, 
    completed: Boolean, 
    progress: Int,
    target: Int,
    onClaim: () -> Unit = {}
) {
    val canClaim = progress >= target && !completed
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(16.dp),
                spotColor = PrimaryCoffee.copy(alpha = 0.1f)
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = GlassSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(if (completed) Color(0xFF10B981) else if (canClaim) PrimaryOrange else Color.Transparent)
                        .border(2.dp, if (completed) Color(0xFF10B981) else if (canClaim) PrimaryOrange else Color.LightGray.copy(alpha=0.5f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (completed) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    } else if (canClaim) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        title, 
                        fontWeight = FontWeight.Bold, 
                        color = if (completed) TextMuted else TextMain, 
                        style = if (completed) androidx.compose.ui.text.TextStyle(textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough) else androidx.compose.ui.text.TextStyle(),
                        fontSize = 14.sp
                    )
                    if (description.isNotEmpty() && !completed) {
                        Text(
                            description,
                            fontSize = 11.sp,
                            color = TextMuted,
                            maxLines = 2
                        )
                    }
                    if (!completed) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "$progress/$target",
                            fontSize = 11.sp,
                            color = PrimaryOrange,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            
            Surface(
                color = when {
                    completed -> Color(0xFF10B981) // Green for completed
                    canClaim -> PrimaryOrange
                    else -> HighlightLatte.copy(alpha = 0.15f)
                }, 
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .clickable(enabled = canClaim) { onClaim() }
                    .shadow(if(canClaim) 4.dp else 0.dp, CircleShape, spotColor = PrimaryOrange.copy(alpha=0.4f))
            ) {
                Text(
                    when {
                        completed -> "DIKLAIM"
                        canClaim -> "KLAIM"
                        else -> reward
                    }, 
                    fontSize = 11.sp, 
                    fontWeight = FontWeight.Bold, 
                    color = when {
                        completed -> Color.White
                        canClaim -> Color.White
                        else -> PrimaryCoffee
                    },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    letterSpacing = 0.5.sp
                )
            }
        }
        
        if (!completed) {
            Spacer(modifier = Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { (progress.toFloat() / target.toFloat()).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
                color = if (canClaim) Color(0xFF10B981) else PrimaryOrange,
                trackColor = Color.LightGray.copy(alpha = 0.2f)
            )
        }
    }
}
}

@Composable
fun AchievementItem(icon: ImageVector, label: String, color: Color, unlocked: Boolean, onClick: () -> Unit = {}) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally, 
        modifier = Modifier
            .alpha(if (unlocked) 1f else 0.5f)
            .clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .background(if (unlocked) color.copy(alpha = 0.1f) else Color.Gray.copy(alpha = 0.1f), CircleShape)
                .border(2.dp, if (unlocked) Color.Transparent else Color.Transparent, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = if (unlocked) color else Color.Gray, modifier = Modifier.size(32.dp))
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

/**
 * Maps icon name from API to Material Icon
 */
@Composable
fun getAchievementIcon(iconName: String): androidx.compose.ui.graphics.vector.ImageVector {
    return when (iconName) {
        "AutoStories" -> Icons.Default.AutoStories
        "MenuBook" -> Icons.Default.MenuBook
        "LocalLibrary" -> Icons.Default.LocalLibrary
        "EmojiEvents" -> Icons.Default.EmojiEvents
        "EditNote" -> Icons.Default.EditNote
        "Create" -> Icons.Default.Create
        "LocalFireDepartment" -> Icons.Default.LocalFireDepartment
        "Whatshot" -> Icons.Default.Whatshot
        "Stars" -> Icons.Default.Stars
        "RateReview" -> Icons.Default.RateReview
        "Reviews" -> Icons.Default.Reviews
        "Share" -> Icons.Default.Share
        "AssignmentTurnedIn" -> Icons.Default.AssignmentTurnedIn
        "DoneAll" -> Icons.Default.DoneAll
        "MonetizationOn" -> Icons.Default.MonetizationOn
        else -> Icons.Default.EmojiEvents
    }
}

/**
 * Maps icon name to achievement color
 */
fun getAchievementColor(iconName: String): Color {
    return when (iconName) {
        "AutoStories" -> Color(0xFF06B6D4) // Cyan
        "MenuBook" -> Color(0xFF3B82F6) // Blue
        "LocalLibrary" -> Color(0xFF8B5CF6) // Purple
        "EmojiEvents" -> Color(0xFFF59E0B) // Amber
        "EditNote" -> Color(0xFF10B981) // Emerald
        "Create" -> Color(0xFF10B981) // Emerald
        "LocalFireDepartment" -> Color(0xFFEF4444) // Red
        "Whatshot" -> Color(0xFFEF4444) // Red
        "Stars" -> Color(0xFFF59E0B) // Amber
        "RateReview" -> Color(0xFF6366F1) // Indigo
        "Reviews" -> Color(0xFF6366F1) // Indigo
        "Share" -> Color(0xFF06B6D4) // Cyan
        "AssignmentTurnedIn" -> Color(0xFF22C55E) // Green
        "DoneAll" -> Color(0xFF22C55E) // Green
        "MonetizationOn" -> Color(0xFF06B6D4) // Cyan
        else -> Color(0xFF6B7280) // Gray
    }
}
