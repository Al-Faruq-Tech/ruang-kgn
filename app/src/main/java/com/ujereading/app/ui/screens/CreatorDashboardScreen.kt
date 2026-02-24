package com.ujereading.app.ui.screens

import android.text.format.DateUtils
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ujereading.app.R
import com.ujereading.app.ui.theme.*
import com.ujereading.app.ui.viewmodel.CreatorViewModel
import com.ujereading.app.ui.viewmodel.CreatorUiState
import com.ujereading.app.ui.viewmodel.PublishedWork
import com.ujereading.app.ui.viewmodel.DashboardActivity
import com.ujereading.app.data.local.DraftEntity
import coil.compose.rememberAsyncImagePainter
import kotlinx.coroutines.launch

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun CreatorDashboardScreen(navController: NavController) {
    val viewModel: CreatorViewModel = androidx.hilt.navigation.compose.hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()
    val drafts by viewModel.drafts.collectAsState()
    val publishedWorks by viewModel.publishedWorks.collectAsState()
    val activities by viewModel.activities.collectAsState()
    
    // Verification status
    val isVerified by viewModel.isVerified.collectAsState()
    val verificationStatus by viewModel.verificationStatus.collectAsState()
    val creatorType by viewModel.creatorType.collectAsState()
    
    var currentScreen by remember { mutableStateOf("overview") } // overview, content, settings

    Scaffold(
        containerColor = BackgroundPaper,
        bottomBar = {
            CreatorBottomNavigation(
                currentScreen = currentScreen,
                onScreenSelected = { currentScreen = it }
            )
        },
        floatingActionButton = {}
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            when (currentScreen) {
                "overview" -> DashboardOverviewTab(
                    uiState = uiState,
                    publishedWorks = publishedWorks,
                    activities = activities,
                    isVerified = isVerified,
                    verificationStatus = verificationStatus,
                    creatorType = creatorType,
                    onCreateClick = { navController.navigate("create_story") },
                    onVerifyClick = { navController.navigate("verification_request") },
                    onNavigateToContent = { currentScreen = "content" },
                    navController = navController
                )
                "content" -> MyContentTab(
                    navController = navController,
                    drafts = drafts,
                    publishedWorks = publishedWorks,
                    onDeleteDraft = { viewModel.deleteDraft(it) },
                    onDeleteWork = { viewModel.deleteContent(it) },
                    onCreateClick = { navController.navigate("create_story") }
                )
                "settings" -> CreatorSettingsTab(
                    navController = navController,
                    viewModel = viewModel,
                    isVerified = isVerified,
                    creatorType = creatorType
                )
            }
        }
    }


}

@Composable
fun CreatorBottomNavigation(
    currentScreen: String,
    onScreenSelected: (String) -> Unit
) {
    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 8.dp,
        windowInsets = NavigationBarDefaults.windowInsets
    ) {
        NavigationBarItem(
            selected = currentScreen == "overview",
            onClick = { onScreenSelected("overview") },
            icon = { Icon(Icons.Outlined.Dashboard, contentDescription = null) },
            label = { Text("Beranda") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = PrimaryCoffee,
                selectedTextColor = PrimaryCoffee,
                indicatorColor = PrimaryCoffee.copy(alpha = 0.1f)
            )
        )
        NavigationBarItem(
            selected = currentScreen == "content",
            onClick = { onScreenSelected("content") },
            icon = { Icon(Icons.Outlined.Article, contentDescription = null) },
            label = { Text("Konten Saya") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = PrimaryCoffee,
                selectedTextColor = PrimaryCoffee,
                indicatorColor = PrimaryCoffee.copy(alpha = 0.1f)
            )
        )
        NavigationBarItem(
            selected = currentScreen == "settings",
            onClick = { onScreenSelected("settings") },
            icon = { Icon(Icons.Outlined.Settings, contentDescription = null) },
            label = { Text("Pengaturan") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = PrimaryCoffee,
                selectedTextColor = PrimaryCoffee,
                indicatorColor = PrimaryCoffee.copy(alpha = 0.1f)
            )
        )
    }
}

// 1. Dashboard Overview Tab
@Composable
private fun DashboardOverviewTab(
    uiState: CreatorUiState,
    publishedWorks: List<PublishedWork>,
    activities: List<DashboardActivity>,
    isVerified: Boolean,
    verificationStatus: String?,
    creatorType: String?,
    onCreateClick: () -> Unit,
    onVerifyClick: () -> Unit,
    onNavigateToContent: () -> Unit,
    navController: NavController
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // Top Header Section with Gradient
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
            ) {
                // Background
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(PrimaryCoffee, PrimaryCoffee.copy(alpha = 0.8f))
                            )
                        )
                        .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                )
                
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .padding(24.dp)
                ) {
                    // Header Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Card(
                            onClick = { navController.popBackStack() },
                            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.2f)),
                            shape = CircleShape
                        ) {
                            Icon(
                                Icons.Default.ArrowBack, 
                                contentDescription = "Back", 
                                tint = Color.White,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                        
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "Mari Berkreasi",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
                            Text(
                                "Writing and Training KGN",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                            )
                        }
                        
                        if (isVerified) {
                             Icon(
                                Icons.Default.Verified, 
                                contentDescription = "Verified", 
                                tint = GoldGradientEnd,
                                modifier = Modifier.size(28.dp)
                            )
                        } else {
                            Box(modifier = Modifier.size(28.dp))
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(32.dp))
                    
                    // Stats Cards Row
                    when (val state = uiState) {
                        is CreatorUiState.Loading -> {
                             CircularProgressIndicator(color = Color.White, modifier = Modifier.align(Alignment.CenterHorizontally))
                        }
                        is CreatorUiState.Error -> {
                            Text("Gagal memuat data", color = Color.White.copy(alpha = 0.7f))
                        }
                        is CreatorUiState.Success -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                OverviewStatCard(
                                    label = "Total Views",
                                    value = "${state.stats.totalViews}",
                                    icon = Icons.Outlined.Visibility
                                )
                                OverviewStatCard(
                                    label = "Total Buku",
                                    value = "${state.stats.totalBooks}",
                                    icon = Icons.Outlined.Book
                                )
                                OverviewStatCard(
                                    label = "Rating",
                                    value = String.format("%.1f", state.stats.averageRating),
                                    icon = Icons.Outlined.Star
                                )
                            }
                        }
                    }
                }
            }
        }
        
        // Main Content - Overlapping the header slightly
        item {
            Column(
                modifier = Modifier
                    .offset(y = (-40).dp)
                    .padding(horizontal = 16.dp)
            ) {
                // Tulis Karya Baru Button
                Button(
                    onClick = { 
                        if (isVerified) onCreateClick() else onVerifyClick()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .shadow(8.dp, RoundedCornerShape(28.dp), spotColor = PrimaryCoffee.copy(alpha = 0.3f)),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryCoffee),
                    shape = RoundedCornerShape(28.dp)
                ) {
                    Text(
                        if (isVerified) "Tulis Karya Baru" else "Verifikasi Akun",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Klinik KGN (Training) Entry Point
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { navController.navigate("training") },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1)) // Warm yellow
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(PrimaryOrange.copy(alpha = 0.15f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.School, contentDescription = null, tint = PrimaryOrange, modifier = Modifier.size(28.dp))
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Klinik KGN", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = PrimaryCoffee)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("Tips menulis & materi video", fontSize = 12.sp, color = TextSecondary)
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = PrimaryOrange.copy(alpha = 0.7f))
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Konten Terbaru Section
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Konten Terbaru", 
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        "Lihat Semua", 
                        style = MaterialTheme.typography.labelLarge.copy(color = PrimaryCoffee, fontWeight = FontWeight.Bold),
                        modifier = Modifier.clickable { onNavigateToContent() }
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                if (publishedWorks.isNotEmpty()) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        publishedWorks.take(3).forEach { work ->
                            RecentContentCard(work = work)
                        }
                    }
                } else {
                    EmptyStateCard(
                        icon = Icons.Outlined.EditNote,
                        message = "Belum ada konten",
                        subMessage = "Mulai menulis karya pertamamu"
                    )
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Aktivitas Terbaru
                Text(
                    "Aktivitas Terbaru", 
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(16.dp))
                
                // Recent Activity List
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    if (activities.isEmpty()) {
                        Text(
                            "Belum ada aktivitas terbaru",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    } else {
                        activities.take(5).forEach { activity ->
                            val icon = when(activity.iconType) {
                                "publish" -> Icons.Outlined.Publish
                                "edit" -> Icons.Outlined.Edit
                                "add" -> Icons.Outlined.NoteAdd
                                else -> Icons.Outlined.Info
                            }
                            
                            val color = when(activity.iconType) {
                                "publish" -> Color(0xFF4CAF50)
                                "edit" -> PrimaryOrange
                                "add" -> Color(0xFF2196F3)
                                else -> Color.Gray
                            }
                            
                            val timeAgo = DateUtils.getRelativeTimeSpanString(
                                activity.timestamp,
                                System.currentTimeMillis(),
                                DateUtils.MINUTE_IN_MILLIS
                            ).toString()
                            
                            ActivityItem(
                                icon = icon,
                                title = activity.title, // "Draft Disimpan" etc
                                time = "$timeAgo • ${activity.description}", // Combine desc
                                color = color
                            )
                        }
                    }
                    
                    if (!isVerified) {
                         ActivityItem(
                            icon = Icons.Outlined.Info,
                            title = "Lengkapi profil untuk verifikasi",
                            time = "Sekarang",
                            color = PrimaryOrange
                        )
                    }
                }
            }
        }
    }
}

// 2. My Content Tab
@Composable
private fun MyContentTab(
    navController: NavController,
    drafts: List<DraftEntity>,
    publishedWorks: List<PublishedWork>,
    onDeleteDraft: (String) -> Unit,
    onDeleteWork: (String) -> Unit,
    onCreateClick: () -> Unit
) {
    var selectedFilter by remember { mutableStateOf("Semua") }
    var searchQuery by remember { mutableStateOf("") }
    var sortOrder by remember { mutableStateOf("newest") } // newest, oldest, title_asc, title_desc
    var showSortMenu by remember { mutableStateOf(false) }
    
    val filters = listOf("Semua", "Draft", "Review", "Terbit", "Ditolak")
    
    // Combine and Filter Data
    val filteredContent = remember(drafts, publishedWorks, selectedFilter, searchQuery, sortOrder) {
        val allContent = mutableListOf<Any>()
        
        // Add drafts
        if (selectedFilter == "Semua" || selectedFilter == "Draft") {
            allContent.addAll(drafts)
        }
        
        // Add published works
        if (selectedFilter != "Draft") {
            val works = when(selectedFilter) {
                "Semua" -> publishedWorks
                "Review" -> publishedWorks.filter { it.moderationStatus == "pending" }
                "Terbit" -> publishedWorks.filter { it.moderationStatus == "published" }
                "Ditolak" -> publishedWorks.filter { it.moderationStatus == "rejected" }
                else -> publishedWorks
            }
            allContent.addAll(works)
        }
        
        // Apply search
        val searchedContent = if (searchQuery.isNotEmpty()) {
            allContent.filter { item ->
                when(item) {
                    is DraftEntity -> item.title.contains(searchQuery, ignoreCase = true)
                    is PublishedWork -> item.title.contains(searchQuery, ignoreCase = true)
                    else -> false
                }
            }.toMutableList()
        } else {
            allContent
        }
        
        // Apply sorting
        searchedContent.sortedWith { a, b ->
            when (sortOrder) {
                "newest" -> {
                    val aTime = when(a) { is DraftEntity -> a.updatedAt; is PublishedWork -> try { java.time.ZonedDateTime.parse(a.createdAt).toInstant().toEpochMilli() } catch (e: Exception) { 0L }; else -> 0L }
                    val bTime = when(b) { is DraftEntity -> b.updatedAt; is PublishedWork -> try { java.time.ZonedDateTime.parse(b.createdAt).toInstant().toEpochMilli() } catch (e: Exception) { 0L }; else -> 0L }
                    bTime.compareTo(aTime)
                }
                "oldest" -> {
                    val aTime = when(a) { is DraftEntity -> a.updatedAt; is PublishedWork -> try { java.time.ZonedDateTime.parse(a.createdAt).toInstant().toEpochMilli() } catch (e: Exception) { 0L }; else -> 0L }
                    val bTime = when(b) { is DraftEntity -> b.updatedAt; is PublishedWork -> try { java.time.ZonedDateTime.parse(b.createdAt).toInstant().toEpochMilli() } catch (e: Exception) { 0L }; else -> 0L }
                    aTime.compareTo(bTime)
                }
                "title_asc" -> {
                    val aTitle = when(a) { is DraftEntity -> a.title; is PublishedWork -> a.title; else -> "" }
                    val bTitle = when(b) { is DraftEntity -> b.title; is PublishedWork -> b.title; else -> "" }
                    aTitle.compareTo(bTitle, ignoreCase = true)
                }
                "title_desc" -> {
                    val aTitle = when(a) { is DraftEntity -> a.title; is PublishedWork -> a.title; else -> "" }
                    val bTitle = when(b) { is DraftEntity -> b.title; is PublishedWork -> b.title; else -> "" }
                    bTitle.compareTo(aTitle, ignoreCase = true)
                }
                else -> 0
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundPaper)
            .statusBarsPadding()
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Konten Saya",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = PrimaryCoffee)
            )
            Spacer(modifier = Modifier.weight(1f))
            // Sort Button with Dropdown
            Box {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(Color.White, CircleShape)
                        .border(1.dp, Color.Gray.copy(0.1f), CircleShape)
                        .clickable { showSortMenu = true },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Sort, contentDescription = "Sort", tint = TextSecondary, modifier = Modifier.size(20.dp))
                }
                
                DropdownMenu(
                    expanded = showSortMenu,
                    onDismissRequest = { showSortMenu = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Terbaru", fontWeight = if (sortOrder == "newest") FontWeight.Bold else FontWeight.Normal) },
                        onClick = { sortOrder = "newest"; showSortMenu = false },
                        leadingIcon = { Icon(Icons.Default.ArrowDownward, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    )
                    DropdownMenuItem(
                        text = { Text("Terlama", fontWeight = if (sortOrder == "oldest") FontWeight.Bold else FontWeight.Normal) },
                        onClick = { sortOrder = "oldest"; showSortMenu = false },
                        leadingIcon = { Icon(Icons.Default.ArrowUpward, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    )
                    HorizontalDivider()
                    DropdownMenuItem(
                        text = { Text("Judul A-Z", fontWeight = if (sortOrder == "title_asc") FontWeight.Bold else FontWeight.Normal) },
                        onClick = { sortOrder = "title_asc"; showSortMenu = false },
                        leadingIcon = { Icon(Icons.Default.SortByAlpha, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    )
                    DropdownMenuItem(
                        text = { Text("Judul Z-A", fontWeight = if (sortOrder == "title_desc") FontWeight.Bold else FontWeight.Normal) },
                        onClick = { sortOrder = "title_desc"; showSortMenu = false },
                        leadingIcon = { Icon(Icons.Default.SortByAlpha, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    )
                }
            }
        }
        
        // Search Bar
        Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(12.dp)),
                placeholder = { Text("Cari konten...", color = TextMuted) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextMuted) },
                trailingIcon = { 
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(PrimaryCoffee, CircleShape)
                            .clickable { /* Filter dialg if needed */ },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Tune, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent
                ),
                singleLine = true
            )
        }
        
        // Filter Tabs
        ScrollableTabRow(
            selectedTabIndex = filters.indexOf(selectedFilter),
            containerColor = Color.Transparent,
            contentColor = PrimaryCoffee,
            edgePadding = 16.dp,
            divider = {},
            indicator = {}
        ) {
            filters.forEach { filter ->
                val selected = filter == selectedFilter
                Box(
                    modifier = Modifier.padding(end = 8.dp, bottom = 8.dp)
                ) {
                    FilterChip(
                        selected = selected,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter, fontWeight = FontWeight.SemiBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PrimaryCoffee,
                            selectedLabelColor = Color.White,
                            containerColor = Color.White,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = false,
                            borderColor = Color.Transparent
                        ),
                        shape = RoundedCornerShape(20.dp)
                    )
                }
            }
        }
        
        // Content List
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (filteredContent.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 60.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Outlined.SentimentDissatisfied,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            "Tidak ada konten ditemukan",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextSecondary
                        )
                    }
                }
            } else {
                items(filteredContent) { item ->
                    when (item) {
                        is DraftEntity -> DraftItem(
                            draft = item,
                            onEdit = { navController.navigate("editor?draftId=${item.id}") },
                            onDelete = { onDeleteDraft(item.id) }
                        )
                        is PublishedWork -> PublishedWorkItem(
                            work = item,
                            onClick = { navController.navigate("editor?workId=${item.id}") },
                            onDelete = { onDeleteWork(item.id) }
                        )
                    }
                }
            }
            
            // Padding for FAB
            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }
}

// 3. Creator Settings Tab
@Composable
private fun CreatorSettingsTab(
    navController: NavController,
    viewModel: CreatorViewModel,
    isVerified: Boolean,
    creatorType: String?
) {
    val userName by viewModel.userName.collectAsState()
    val userBio by viewModel.userBio.collectAsState()
    val userAvatarUrl by viewModel.userAvatarUrl.collectAsState()
    val isSaving by viewModel.isSaving.collectAsState()
    
    // Notification settings
    val notifyNewComment by viewModel.notifyNewComment.collectAsState()
    val notifyModerationStatus by viewModel.notifyModerationStatus.collectAsState()
    val notifyNewReader by viewModel.notifyNewReader.collectAsState()
    val autoSaveDraft by viewModel.autoSaveDraft.collectAsState()
    
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    
    LaunchedEffect(Unit) {
        viewModel.snackbarMessage.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }
    
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = BackgroundPaper
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Pengaturan Kreator",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = PrimaryCoffee)
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp)
            ) {
                // Profile Section
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 24.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = GlassSurface)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(80.dp)
                                    .clip(CircleShape)
                                    .background(Color.Gray)
                            ) {
                                if (!userAvatarUrl.isNullOrEmpty()) {
                                    Image(
                                        painter = rememberAsyncImagePainter(userAvatarUrl),
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Icon(
                                        Icons.Default.Person, 
                                        contentDescription = null, 
                                        tint = Color.White,
                                        modifier = Modifier.align(Alignment.Center).size(40.dp)
                                    )
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    userName.ifBlank { "Pengguna" },
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                                )
                                if (isVerified) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(Icons.Default.Verified, contentDescription = null, tint = GoldGradientEnd, modifier = Modifier.size(20.dp))
                                }
                            }
                            
                            Text(
                                if (isVerified) "Kreator Terverifikasi" else "Belum Terverifikasi",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMuted
                            )
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            Button(
                                onClick = { navController.navigate("profile") },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                                border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryCoffee),
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier.height(40.dp)
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = null, tint = PrimaryCoffee, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Edit Profil", color = PrimaryCoffee, fontSize = 13.sp)
                            }
                        }
                    }
                }
                
                // Settings Form
                item {
                    Text("Pengaturan Umum", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), modifier = Modifier.padding(bottom = 12.dp))
                    
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Nama Pena", fontSize = 13.sp, color = TextMuted, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = userName,
                                onValueChange = { viewModel.updateUserName(it) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true,
                                placeholder = { Text("Masukkan nama pena Anda") }
                            )
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            Text("Bio Singkat", fontSize = 13.sp, color = TextMuted, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = userBio,
                                onValueChange = { viewModel.updateUserBio(it) },
                                modifier = Modifier.fillMaxWidth().height(100.dp),
                                shape = RoundedCornerShape(12.dp),
                                placeholder = { Text("Ceritakan tentang diri Anda...") }
                            )
                        }
                    }
                    
                    Text("Notifikasi", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), modifier = Modifier.padding(bottom = 12.dp))
                    
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            SettingToggle("Komentar baru", notifyNewComment) { viewModel.updateNotifyNewComment(it) }
                            HorizontalDivider(color = Color.Gray.copy(0.1f))
                            SettingToggle("Status moderasi", notifyModerationStatus) { viewModel.updateNotifyModerationStatus(it) }
                            HorizontalDivider(color = Color.Gray.copy(0.1f))
                            SettingToggle("Pembaca baru", notifyNewReader) { viewModel.updateNotifyNewReader(it) }
                        }
                    }
                    
                    Text("Preferensi", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), modifier = Modifier.padding(bottom = 12.dp))
                     Card(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            SettingToggle("Auto-save Draft", autoSaveDraft) { viewModel.updateAutoSaveDraft(it) }
                        }
                    }
                    
                    Button(
                        onClick = { viewModel.saveProfile() },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryCoffee),
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(25.dp),
                        enabled = !isSaving
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text("Simpan Perubahan", fontWeight = FontWeight.Bold)
                    }
                    
                     Spacer(modifier = Modifier.height(30.dp))
                }
            }
            
            Spacer(modifier = Modifier.height(50.dp))
        }
    }
}

@Composable
fun SettingToggle(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 15.sp, color = TextMain)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = PrimaryCoffee,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = Color.LightGray
            )
        )
    }
}


@Composable
fun OverviewStatCard(label: String, value: String, icon: ImageVector) {
    Card(
        modifier = Modifier
            .width(105.dp)
            .height(100.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(label, fontSize = 11.sp, color = TextMuted, fontWeight = FontWeight.Medium)
                Spacer(modifier = Modifier.width(4.dp))
                Icon(icon, contentDescription = null, tint = TextMuted, modifier = Modifier.size(12.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextMain)
        }
    }
}

@Composable
fun RecentContentCard(work: PublishedWork) {
    Card(
        modifier = Modifier
            .width(140.dp)
            .shadow(4.dp, RoundedCornerShape(16.dp), spotColor = Color.Black.copy(0.1f)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column {
            // Cover
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .background(Color.Gray.copy(0.1f))
            ) {
                 if (!work.coverUrl.isNullOrEmpty()) {
                    Image(
                        painter = rememberAsyncImagePainter(work.coverUrl),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                     Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                         Icon(Icons.Default.Book, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(32.dp))
                     }
                }
            }
            
            // Info
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    work.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                
                // Status Badge
                Surface(
                    color = when(work.moderationStatus) {
                        "published" -> Color(0xFFDCFCE7)
                        "rejected" -> Color(0xFFFEE2E2)
                        else -> Color(0xFFDBEAFE)
                    },
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = when(work.moderationStatus) {
                            "published" -> "Published"
                            "rejected" -> "Ditolak"
                            else -> "Review"
                        },
                        color = when(work.moderationStatus) {
                            "published" -> Color(0xFF166534)
                            "rejected" -> Color(0xFF991B1B)
                            else -> Color(0xFF1E40AF)
                        },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ActivityItem(icon: ImageVector, title: String, time: String, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(color.copy(alpha = 0.1f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
        }
        
        Spacer(modifier = Modifier.width(16.dp))
        
        Column {
            Text(title, fontWeight = FontWeight.Medium, fontSize = 14.sp, color = TextMain)
            Text(time, fontSize = 12.sp, color = TextMuted)
        }
    }
}

@Composable
fun EmptyStateCard(icon: ImageVector, message: String, subMessage: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceHomeLight),
        shape = RoundedCornerShape(12.dp)
    ) {
         Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = TextMuted)
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(message, fontWeight = FontWeight.Bold, color = TextMain)
                Text(subMessage, fontSize = 12.sp, color = TextMuted)
            }
        }
    }
}

@Composable
private fun DraftItem(
    draft: DraftEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var showDeleteConfirm by remember { mutableStateOf(false) }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Hapus Draft?") },
            text = { Text("Draft \"${draft.title.ifBlank { "Tanpa Judul" }}\" akan dihapus permanen.") },
            confirmButton = {
                Button(
                    onClick = { onDelete(); showDeleteConfirm = false },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) { Text("Hapus") }
            },
            dismissButton = { TextButton(onClick = { showDeleteConfirm = false }) { Text("Batal") } }
        )
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(16.dp),
                spotColor = PrimaryCoffee.copy(alpha = 0.1f)
            ),
        colors = CardDefaults.cardColors(containerColor = GlassSurface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            // 1. Cover Image Placeholder
            Card(
                modifier = Modifier
                    .width(70.dp)
                    .aspectRatio(2f/3f),
                shape = RoundedCornerShape(10.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceHomeLight)
            ) {
                 Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.EditNote, contentDescription = null, tint = HighlightLatte)
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            // 2. Content Details
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = draft.title.ifBlank { "Untitled Story" },
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "1 Bagian", // Drafts usually 1 active part
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMain
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Draft",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = TextMuted
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Updated ${
                                DateUtils.getRelativeTimeSpanString(
                                    draft.updatedAt,
                                    System.currentTimeMillis(),
                                    DateUtils.MINUTE_IN_MILLIS
                                )
                            }",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                    
                    // Delete Icon
                     IconButton(onClick = { showDeleteConfirm = true }, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Outlined.Delete, contentDescription = "Delete", tint = Color.Gray)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Action Button
                 Row(verticalAlignment = Alignment.CenterVertically) {
                    Button(
                        onClick = onEdit,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                        shape = RoundedCornerShape(4.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        modifier = Modifier.height(36.dp),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                    ) {
                        Text("Continue writing", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                    
                }
            }
        }
    }
}

@Composable
private fun PublishedWorkItem(work: PublishedWork, onClick: () -> Unit = {}, onDelete: () -> Unit = {}) {
    var showDeleteConfirm by remember { mutableStateOf(false) }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Hapus Karya?") },
            text = { Text("Karya \"${work.title}\" akan dihapus permanen beserta seluruh bab dan komentarnya.") },
            confirmButton = {
                Button(
                    onClick = { onDelete(); showDeleteConfirm = false },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) { Text("Hapus") }
            },
            dismissButton = { TextButton(onClick = { showDeleteConfirm = false }) { Text("Batal") } }
        )
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(16.dp),
                spotColor = PrimaryCoffee.copy(alpha = 0.1f)
            ),
        colors = CardDefaults.cardColors(containerColor = GlassSurface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            // 1. Cover Image
            Card(
                modifier = Modifier
                    .width(70.dp)
                    .aspectRatio(2f/3f)
                    .shadow(4.dp, RoundedCornerShape(10.dp), spotColor = Color.Black.copy(alpha = 0.2f)),
                shape = RoundedCornerShape(10.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                if (!work.coverUrl.isNullOrEmpty()) {
                    Image(
                        painter = rememberAsyncImagePainter(work.coverUrl),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Gray.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Book, contentDescription = null, tint = Color.Gray)
                    }
                }
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            // 2. Info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    work.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                 Row(verticalAlignment = Alignment.CenterVertically) {
                     // Status Badge
                    Surface(
                        color = when(work.moderationStatus) {
                            "published" -> Color(0xFFDCFCE7)
                            "rejected" -> Color(0xFFFEE2E2)
                            else -> Color(0xFFDBEAFE)
                        },
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = when(work.moderationStatus) {
                                "published" -> "Published"
                                "rejected" -> "Ditolak"
                                else -> "Review"
                            },
                            color = when(work.moderationStatus) {
                                "published" -> Color(0xFF166534)
                                "rejected" -> Color(0xFF991B1B)
                                else -> Color(0xFF1E40AF)
                            },
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "${work.totalChapters} Bab",
                        fontSize = 12.sp,
                        color = TextMuted
                    )
                 }

                Spacer(modifier = Modifier.height(8.dp))
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Visibility, contentDescription = null, modifier = Modifier.size(14.dp), tint = TextMuted)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("${work.totalReaders}", fontSize = 12.sp, color = TextMuted)
                    
                    Spacer(modifier = Modifier.width(16.dp))
                    
                    Icon(Icons.Outlined.Star, contentDescription = null, modifier = Modifier.size(14.dp), tint = TextMuted)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(String.format("%.1f", work.rating), fontSize = 12.sp, color = TextMuted)
                     
                     Spacer(modifier = Modifier.weight(1f))
                     
                    IconButton(onClick = { showDeleteConfirm = true }, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Outlined.Delete, contentDescription = "Delete", tint = Color.Gray)
                    }
                }
            }
        }
    }
}
