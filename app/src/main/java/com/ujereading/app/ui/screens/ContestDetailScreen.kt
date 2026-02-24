package com.ujereading.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import kotlinx.coroutines.launch
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.ujereading.app.ui.theme.*
import com.ujereading.app.ui.viewmodel.ContestViewModel
// import com.ujereading.app.ui.viewmodel.ContestDetailUiState // Removed non-existent import

/**
 * ContestDetailScreen - Contest detail with countdown, info, participants, and leaderboard
 * Based on design mockup /tmp/designs/1/screen.png
 */
@OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun ContestDetailScreen(
    navController: NavController,
    contestId: Int
) {
    val viewModel: ContestViewModel = hiltViewModel()
    val detailState by viewModel.detailState.collectAsState()
    
    val tabs = listOf("Informasi", "Peserta", "Leaderboard")
    val pagerState = rememberPagerState(pageCount = { tabs.size })
    val scope = rememberCoroutineScope()
    
    LaunchedEffect(contestId) {
        viewModel.loadContestDetail(contestId)
    }
    
    Scaffold(
        containerColor = Color(0xFF2C1F17),
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { /* Share */ }) {
                        Icon(
                            Icons.Outlined.Share,
                            contentDescription = "Bagikan",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        },
        snackbarHost = { /* SnackbarHost if needed */ }
    ) { paddingValues ->
        if (detailState.isLoading) {
             Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = HighlightLatte)
            }
        } else if (detailState.error != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Outlined.Error,
                        contentDescription = null,
                        tint = Color.Red,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(detailState.error ?: "Unknown error", color = Color.White)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { viewModel.loadContestDetail(contestId) },
                        colors = ButtonDefaults.buttonColors(containerColor = HighlightLatte)
                    ) {
                        Text("Coba Lagi")
                    }
                }
            }
        } else {
            val contest = detailState.contest
            if (contest != null) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    // Calculate remaining time for banner
                    // This logic should ideally be in VM or a util, but providing simplified values here for now
                    // In a real app, parse contest.endDate
                    val daysRemaining = 0 // Placeholder
                    val hoursRemaining = 0
                    val minutesRemaining = 0
                    val secondsRemaining = 0

                    // Banner with countdown
                    ContestBanner(
                        bannerUrl = contest.bannerUrl,
                        daysRemaining = daysRemaining,
                        hoursRemaining = hoursRemaining,
                        minutesRemaining = minutesRemaining,
                        secondsRemaining = secondsRemaining
                    )
                    
                    // Tabs
                    TabRow(
                        selectedTabIndex = pagerState.currentPage,
                        containerColor = Color.Transparent,
                        contentColor = HighlightLatte,
                        indicator = { tabPositions ->
                            TabRowDefaults.SecondaryIndicator(
                                modifier = Modifier.tabIndicatorOffset(tabPositions[pagerState.currentPage]),
                                height = 3.dp,
                                color = HighlightLatte
                            )
                        },
                        divider = {}
                    ) {
                        tabs.forEachIndexed { index, title ->
                            Tab(
                                selected = pagerState.currentPage == index,
                                onClick = {
                                    scope.launch { pagerState.animateScrollToPage(index) }
                                },
                                text = {
                                    Text(
                                        title,
                                        fontWeight = if (pagerState.currentPage == index) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                selectedContentColor = Color.White,
                                unselectedContentColor = Color.White.copy(alpha = 0.5f)
                            )
                        }
                    }
                    
                    // Pager content
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.weight(1f)
                    ) { page ->
                        when (page) {
                            0 -> ContestInfoTab(
                                description = contest.description ?: "",
                                requirements = contest.rules, // Mapping requirements to rules
                                prizes = contest.prizes?.map { 
                                    // Mapping network Prize to UI Prize
                                    // Assuming Prize structure is compatible or adapting here
                                    Prize(it.rank, it.reward) 
                                } ?: emptyList()
                            )
                            1 -> ContestParticipantsTab(
                                participants = emptyList() // TODO: Add participants to VM/State
                            )
                            2 -> ContestLeaderboardTab(
                                leaderboard = emptyList() // TODO: Add leaderboard to VM/State
                            )
                        }
                    }
                    
                    // CTA Button
                    val hasSubmitted = detailState.mySubmission != null
                    if (contest.isOpen && !hasSubmitted) {
                        Button(
                            onClick = { /* Show Submit Sheet */ },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                                .height(56.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = HighlightLatte
                            )
                        ) {
                            Icon(
                                Icons.Outlined.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "IKUTI LOMBA",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color(0xFF2C1F17)
                            )
                        }
                    } else if (hasSubmitted) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            color = Color(0xFF4CAF50).copy(alpha = 0.2f),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = Color(0xFF4CAF50),
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "Kamu sudah submit",
                                    color = Color(0xFF4CAF50),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ContestBanner(
    bannerUrl: String?,
    daysRemaining: Int,
    hoursRemaining: Int,
    minutesRemaining: Int,
    secondsRemaining: Int
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
    ) {
        // Background
        if (bannerUrl != null) {
            AsyncImage(
                model = bannerUrl,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF5D4037),
                                Color(0xFF3E2723)
                            )
                        )
                    )
            ) {
                // Decorative elements (mosque silhouette-like pattern)
            }
        }
        
        // Countdown overlay
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(20.dp)
        ) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF2C1F17).copy(alpha = 0.85f)
                ),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    Color.White.copy(alpha = 0.2f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TimeUnit(value = daysRemaining, label = "Hari")
                    TimeColon()
                    TimeUnit(value = hoursRemaining, label = "Jam")
                    TimeColon()
                    TimeUnit(value = minutesRemaining, label = "Menit")
                    TimeColon()
                    TimeUnit(value = secondsRemaining, label = "Detik")
                }
            }
        }
    }
}

@Composable
private fun TimeUnit(value: Int, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            String.format("%02d", value),
            color = Color.White,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            label,
            color = Color.White.copy(alpha = 0.7f),
            fontSize = 11.sp
        )
    }
}

@Composable
private fun TimeColon() {
    Text(
        ":",
        color = Color.White,
        fontSize = 28.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(bottom = 14.dp)
    )
}

@Composable
private fun ContestInfoTab(
    description: String,
    requirements: String?,
    prizes: List<Prize>
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        // Description
        Text(
            "Deskripsi",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            description,
            color = Color.White.copy(alpha = 0.8f),
            fontSize = 14.sp,
            lineHeight = 22.sp
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Requirements
        if (!requirements.isNullOrEmpty()) {
            Text(
                "Syarat",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            
            requirements.split("\n").forEach { req ->
                if (req.isNotBlank()) {
                    Row(
                        modifier = Modifier.padding(vertical = 4.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text("•", color = HighlightLatte, fontSize = 14.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            req.trim(),
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 14.sp
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
        }
        
        // Prizes
        Text(
            "Hadiah",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )
        Spacer(modifier = Modifier.height(16.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            prizes.forEachIndexed { index, prize ->
                PrizeCard(
                    position = index + 1,
                    prize = prize.description,
                    modifier = Modifier.weight(1f)
                )
            }
            
            // Default prizes if empty
            if (prizes.isEmpty()) {
                PrizeCard(position = 1, prize = "Coming Soon", modifier = Modifier.weight(1f))
                PrizeCard(position = 2, prize = "Coming Soon", modifier = Modifier.weight(1f))
                PrizeCard(position = 3, prize = "Coming Soon", modifier = Modifier.weight(1f))
            }
        }
        
        Spacer(modifier = Modifier.height(100.dp))
    }
}

data class Prize(
    val position: Int,
    val description: String
)

@Composable
private fun PrizeCard(
    position: Int,
    prize: String,
    modifier: Modifier = Modifier
) {
    val (trophyColor, bgColor) = when (position) {
        1 -> Color(0xFFFFD700) to Color(0xFFFFD700).copy(alpha = 0.15f)
        2 -> Color(0xFFC0C0C0) to Color(0xFFC0C0C0).copy(alpha = 0.15f)
        3 -> Color(0xFFCD7F32) to Color(0xFFCD7F32).copy(alpha = 0.15f)
        else -> HighlightLatte to HighlightLatte.copy(alpha = 0.15f)
    }
    
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(60.dp)
                .background(bgColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Filled.EmojiEvents,
                contentDescription = null,
                tint = trophyColor,
                modifier = Modifier.size(32.dp)
            )
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            "Juara $position:",
            color = Color.White.copy(alpha = 0.6f),
            fontSize = 11.sp
        )
        Text(
            prize,
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            maxLines = 2
        )
    }
}

@Composable
private fun ContestParticipantsTab(
    participants: List<Participant>
) {
    if (participants.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    Icons.Outlined.People,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.3f),
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    "Belum ada peserta",
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 16.sp
                )
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            participants.forEach { participant ->
                ParticipantItem(
                    name = participant.name,
                    avatarUrl = participant.avatarUrl,
                    submittedAt = participant.submittedAt
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

data class Participant(
    val id: Int,
    val name: String,
    val avatarUrl: String?,
    val submittedAt: String
)

@Composable
private fun ParticipantItem(
    name: String,
    avatarUrl: String?,
    submittedAt: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF3D2E24), RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(HighlightLatte.copy(alpha = 0.2f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (avatarUrl != null) {
                AsyncImage(
                    model = avatarUrl,
                    contentDescription = name,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                Icon(
                    Icons.Default.Person,
                    contentDescription = null,
                    tint = HighlightLatte,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        
        Spacer(modifier = Modifier.width(12.dp))
        
        Column(modifier = Modifier.weight(1f)) {
            Text(
                name,
                color = Color.White,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp
            )
            Text(
                "Submit: $submittedAt",
                color = Color.White.copy(alpha = 0.5f),
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun ContestLeaderboardTab(
    leaderboard: List<LeaderboardEntry>
) {
    if (leaderboard.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    Icons.Outlined.Leaderboard,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.3f),
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    "Leaderboard belum tersedia",
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Tunggu pengumuman hasil",
                    color = Color.White.copy(alpha = 0.3f),
                    fontSize = 13.sp
                )
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            leaderboard.forEachIndexed { index, entry ->
                LeaderboardItem(
                    rank = index + 1,
                    name = entry.name,
                    score = entry.score,
                    avatarUrl = entry.avatarUrl
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

data class LeaderboardEntry(
    val id: Int,
    val name: String,
    val score: Double,
    val avatarUrl: String?
)

@Composable
private fun LeaderboardItem(
    rank: Int,
    name: String,
    score: Double,
    avatarUrl: String?
) {
    val (rankColor, rankBg) = when (rank) {
        1 -> Color(0xFFFFD700) to Color(0xFFFFD700).copy(alpha = 0.2f)
        2 -> Color(0xFFC0C0C0) to Color(0xFFC0C0C0).copy(alpha = 0.2f)
        3 -> Color(0xFFCD7F32) to Color(0xFFCD7F32).copy(alpha = 0.2f)
        else -> Color.White to Color.White.copy(alpha = 0.1f)
    }
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF3D2E24), RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Rank badge
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(rankBg, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "#$rank",
                color = rankColor,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }
        
        Spacer(modifier = Modifier.width(12.dp))
        
        // Avatar
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(HighlightLatte.copy(alpha = 0.2f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (avatarUrl != null) {
                AsyncImage(
                    model = avatarUrl,
                    contentDescription = name,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                Icon(
                    Icons.Default.Person,
                    contentDescription = null,
                    tint = HighlightLatte,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        
        Spacer(modifier = Modifier.width(12.dp))
        
        Text(
            name,
            color = Color.White,
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp,
            modifier = Modifier.weight(1f)
        )
        
        // Score
        Surface(
            color = HighlightLatte.copy(alpha = 0.15f),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(
                String.format("%.1f", score),
                color = HighlightLatte,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}
