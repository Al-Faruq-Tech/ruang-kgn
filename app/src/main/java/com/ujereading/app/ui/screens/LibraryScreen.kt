package com.ujereading.app.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.graphics.vector.ImageVector
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.ujereading.app.R
import com.ujereading.app.ui.components.UJEBottomNavigation
import com.ujereading.app.ui.theme.*
import com.ujereading.app.ui.viewmodel.LibraryViewModel
import com.ujereading.app.ui.viewmodel.LibraryUiState
import com.ujereading.app.data.model.UserLibraryItem
import kotlinx.coroutines.launch
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.res.stringResource
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.ui.res.painterResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(navController: NavController) {
    val context = LocalContext.current
    val viewModel: LibraryViewModel = androidx.hilt.navigation.compose.hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()
    
    var selectedTab by remember { mutableStateOf("Koleksi") }
    val tabs = listOf("Koleksi", "Dipinjam", "Antrean", "Riwayat")
    
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilterIndex by remember { mutableStateOf(0) }
    var showJumpQueueDialog by remember { mutableStateOf<UserLibraryItem?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        containerColor = BackgroundPaper,
        topBar = {
             Column(
                 modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                            colors = listOf(
                                GlassSurfaceLight,
                                BackgroundPaper
                            )
                        )
                    )
                    .statusBarsPadding()
             ) {
                 Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                     // Back button with Card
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
                    
                    Spacer(modifier = Modifier.width(12.dp))
                    
                    // Title section
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            when(selectedTab) {
                                "Antrean" -> "Antrean Buku"
                                else -> "Koleksi Saya"
                            },
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold, 
                                color = PrimaryCoffee
                            )
                        )
                        Text(
                            "Perpustakaanmu",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = TextSecondary
                            )
                        )
                    }

                    // Sort button with Card
                    Card(
                        modifier = Modifier
                            .size(44.dp)
                            .clickable { viewModel.loadLibrary() },
                        shape = CircleShape,
                        colors = CardDefaults.cardColors(containerColor = GlassSurface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Sort, contentDescription = "Sort", tint = PrimaryCoffee)
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = { viewModel.loadLibrary() },
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            val state = uiState
            AnimatedVisibility(
                visible = state is LibraryUiState.Loading,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = PrimaryOrange)
                }
            }

            AnimatedVisibility(
                visible = state is LibraryUiState.Error,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Error: ${(state as? LibraryUiState.Error)?.message ?: "Unknown error"}", color = Color.Red)
                }
            }

            AnimatedVisibility(
                visible = state is LibraryUiState.Success,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                val successState = state as LibraryUiState.Success
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(top = 16.dp)
                ) {
                    item {
                        // Tabs with enhanced styling
                        LazyRow(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(tabs) { tab ->
                                val isSelected = tab == selectedTab
                                
                                Card(
                                    modifier = Modifier
                                        .shadow(
                                            elevation = if (isSelected) 4.dp else 0.dp,
                                            shape = RoundedCornerShape(50),
                                            spotColor = if (isSelected) HighlightLatte.copy(alpha = 0.3f) else Color.Transparent
                                        )
                                        .clickable { selectedTab = tab },
                                    shape = RoundedCornerShape(50),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isSelected) Color.Transparent else GlassSurface
                                    ),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                brush = if (isSelected) 
                                                    androidx.compose.ui.graphics.Brush.horizontalGradient(
                                                        colors = listOf(ProgressGradientStart, ProgressGradientEnd)
                                                    )
                                                else 
                                                    androidx.compose.ui.graphics.Brush.horizontalGradient(
                                                        colors = listOf(GlassSurface, GlassSurface)
                                                    ),
                                                shape = RoundedCornerShape(50)
                                            )
                                            .padding(horizontal = 22.dp, vertical = 12.dp)
                                    ) {
                                        Text(
                                            tab, 
                                            color = if (isSelected) Color.White else TextSecondary, 
                                            fontSize = 14.sp, 
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }
                    }
                    
                    item {
                        when (selectedTab) {
                            stringResource(R.string.tab_collection) -> CollectionSection(navController, successState.collection)
                            stringResource(R.string.tab_borrowed) -> BorrowedSection(navController, successState.borrowed)
                            stringResource(R.string.tab_queue) -> QueueSectionRefined(navController, successState.queue) { item -> showJumpQueueDialog = item }
                            stringResource(R.string.tab_history) -> HistorySection(navController, successState.history)
                        }
                    }
                }
            }
        }
        
        if (showJumpQueueDialog != null) {
            AlertDialog(
                onDismissRequest = { showJumpQueueDialog = null },
                title = { Text(stringResource(R.string.jump_queue_title), fontWeight = FontWeight.Bold) },
                text = { Text(stringResource(R.string.jump_queue_message, showJumpQueueDialog?.title ?: "")) },
                confirmButton = {
                    Button(
                        onClick = {
                            // Call ViewModel logic
                            showJumpQueueDialog?.let { item ->
                                viewModel.jumpQueue(item.bookId)
                            }
                            showJumpQueueDialog = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange)
                    ) {
                        Text(stringResource(R.string.jump_queue_action))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showJumpQueueDialog = null }) { Text(stringResource(R.string.action_cancel), color = TextMuted) }
                },
                containerColor = BackgroundPaper
            )
        }
    }
}

@Composable
fun CollectionSection(navController: NavController, collection: List<UserLibraryItem>) {
    var selectedFilter by remember { mutableStateOf("Semua") }
    var selectedSort by remember { mutableStateOf("Terbaru") }
    var showSortMenu by remember { mutableStateOf(false) }
    
    val filters = listOf("Semua", "Sedang Dibaca", "Selesai")
    val sortOptions = listOf("Terbaru", "Judul A-Z", "Penulis A-Z", "Progress")
    
    // Apply filters
    val filteredCollection = when (selectedFilter) {
        "Sedang Dibaca" -> collection.filter { it.progress > 0f && it.progress < 1f }
        "Selesai" -> collection.filter { it.progress >= 1f }
        else -> collection
    }
    
    // Apply sorting
    val sortedCollection = when (selectedSort) {
        "Judul A-Z" -> filteredCollection.sortedBy { it.title.lowercase() }
        "Penulis A-Z" -> filteredCollection.sortedBy { it.authorName?.lowercase() ?: "" }
        "Progress" -> filteredCollection.sortedByDescending { it.progress }
        else -> filteredCollection.sortedByDescending { it.addedAt }
    }
    
    val currentlyReading = collection.filter { it.progress > 0f && it.progress < 1f }
    val completedBooks = collection.filter { it.progress >= 1f }
    val totalBooks = collection.size
    
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Collection Statistics Card with glassmorphism
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 6.dp,
                    shape = RoundedCornerShape(20.dp),
                    spotColor = PrimaryCoffee.copy(alpha = 0.15f)
                ),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = GlassSurface),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = androidx.compose.ui.graphics.Brush.horizontalGradient(
                            colors = listOf(
                                GlassSurfaceLight,
                                GlassSurface
                            )
                        )
                    )
                    .padding(20.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                CollectionStatItem(
                    icon = Icons.Outlined.LibraryBooks,
                    value = "$totalBooks",
                    label = "Total Buku",
                    color = ChipTafsir
                )
                CollectionStatItem(
                    icon = Icons.Outlined.AutoStories,
                    value = "${currentlyReading.size}",
                    label = "Dibaca",
                    color = HighlightLatte
                )
                CollectionStatItem(
                    icon = Icons.Outlined.CheckCircle,
                    value = "${completedBooks.size}",
                    label = "Selesai",
                    color = ChipFiqih
                )
            }
        }
        
        // Filter Chips Row
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(filters) { filter ->
                FilterChip(
                    selected = selectedFilter == filter,
                    onClick = { selectedFilter = filter },
                    label = { Text(filter, fontSize = 13.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PrimaryOrange,
                        selectedLabelColor = Color.White
                    )
                )
            }
            
            item {
                Spacer(modifier = Modifier.width(8.dp))
            }
            
            // Sort dropdown
            item {
                Box {
                    AssistChip(
                        onClick = { showSortMenu = true },
                        label = { Text(selectedSort, fontSize = 13.sp) },
                        leadingIcon = {
                            Icon(
                                Icons.Outlined.Sort,
                                contentDescription = "Sort",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    )
                    DropdownMenu(
                        expanded = showSortMenu,
                        onDismissRequest = { showSortMenu = false }
                    ) {
                        sortOptions.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    selectedSort = option
                                    showSortMenu = false
                                },
                                leadingIcon = {
                                    if (selectedSort == option) {
                                        Icon(Icons.Default.Check, contentDescription = null, tint = PrimaryOrange)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
        
        // Currently Reading Section
        if (currentlyReading.isNotEmpty()) {
            Text(
                stringResource(R.string.section_continue_reading), 
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
            
            val mainBook = currentlyReading.firstOrNull()
            if (mainBook != null) {
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { 
                        navController.navigate("reader/${mainBook.bookId}?type=book") 
                    },
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceHomeLight),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Box {
                        Box(modifier = Modifier.size(150.dp).align(Alignment.TopEnd).offset(x=40.dp, y=(-40).dp).background(PrimaryOrange.copy(alpha=0.05f), CircleShape))

                        Column(modifier = Modifier.padding(20.dp)) {
                            Row {
                                Box(modifier = Modifier.width(90.dp).aspectRatio(2f/3f).clip(RoundedCornerShape(8.dp)).background(Color.Gray)) {
                                    AsyncImage(
                                        model = ImageRequest.Builder(LocalContext.current)
                                            .data(mainBook.coverImageUrl ?: "https://placehold.co/300x450")
                                            .crossfade(true)
                                            .build(),
                                        placeholder = painterResource(id = R.drawable.img_book_cover_coffee),
                                        error = painterResource(id = R.drawable.img_book_cover_coffee),
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                        Column {
                                            Text(mainBook.title, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurface)
                                            Text(mainBook.authorName, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Icon(Icons.Default.Bookmark, contentDescription = null, tint = PrimaryOrange)
                                    }
                                    
                                    Spacer(modifier = Modifier.weight(1f))
                                    
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        val progressPercent = (mainBook.progress * 100).toInt()
                                        Text("Progress: $progressPercent%", color = PrimaryOrange, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        Text("Bab ${mainBook.currentChapter}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    LinearProgressIndicator(
                                        progress = { mainBook.progress },
                                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                                        color = PrimaryOrange,
                                        trackColor = Color.LightGray.copy(alpha = 0.2f)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = { navController.navigate("reader/${mainBook.bookId}?type=book") },
                                modifier = Modifier.fillMaxWidth().height(44.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                                shape = RoundedCornerShape(50)
                            ) {
                                Text("Lanjut Baca", fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(Icons.Default.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Other Collection Items
        val otherItems = collection.filter { 
            val inCurrentlyReading = currentlyReading.firstOrNull()
            it.id != inCurrentlyReading?.id 
        }
        
        if (otherItems.isNotEmpty()) {
            Text("Koleksi Lainnya", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
            
            otherItems.forEach { item ->
                CollectionItemFromApi(item, navController)
            }
        } else if (currentlyReading.isEmpty()) {
            EmptyStateBox(
                icon = Icons.Outlined.LibraryBooks,
                title = "Koleksi Kosong",
                subtitle = "Buku yang kamu simpan akan muncul di sini. Mulai jelajahi dan temukan buku favoritmu!"
            )
        }
    }
}

@Composable
private fun CollectionStatItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    label: String,
    color: Color = HighlightLatte
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .shadow(3.dp, CircleShape, spotColor = color.copy(alpha = 0.3f))
                .background(
                    color = color.copy(alpha = 0.15f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            value,
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                fontSize = 20.sp
            )
        )
        Text(
            label,
            style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary),
            fontSize = 10.sp
        )
    }
}

@Composable
fun CollectionItemFromApi(item: UserLibraryItem, navController: NavController) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(SurfaceHomeLight, RoundedCornerShape(16.dp))
            .clickable { navController.navigate("reader/${item.bookId}?type=book") }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.width(50.dp).aspectRatio(2f/3f).clip(RoundedCornerShape(6.dp)).background(Color.Gray)) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(item.coverImageUrl ?: "https://placehold.co/200x300")
                    .crossfade(true)
                    .build(),
                placeholder = painterResource(id = R.drawable.img_book_cover_coffee),
                error = painterResource(id = R.drawable.img_book_cover_coffee),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(item.title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextMain)
            Text(item.authorName, fontSize = 12.sp, color = TextMuted)
            Spacer(modifier = Modifier.height(8.dp))
            when {
                item.progress >= 1f -> {
                    Surface(color = Color(0xFFDCFCE7), shape = RoundedCornerShape(50)) {
                        Text("Selesai", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF16A34A), modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                    }
                }
                item.progress > 0f -> {
                    Surface(color = PrimaryOrange.copy(alpha = 0.1f), shape = RoundedCornerShape(50)) {
                        Text("Sedang Dibaca", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PrimaryOrange, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                    }
                }
                // progress == 0: no badge shown
            }
        }
        IconButton(onClick = { navController.navigate("reader/${item.bookId}?type=book") }) {
            if (item.progress >= 1f) Icon(Icons.Default.Check, contentDescription = null, tint = Color.Gray) 
            else Icon(Icons.Default.PlayArrow, contentDescription = null, tint = PrimaryOrange)
        }
    }
}

@Composable
fun CollectionItem(title: String, author: String, progress: Float, imageRes: Int) {
     Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(SurfaceHomeLight, RoundedCornerShape(16.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.width(50.dp).aspectRatio(2f/3f).clip(RoundedCornerShape(6.dp)).background(Color.Gray)) {
             Image(
                painter = painterResource(id = imageRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextMain)
            Text(author, fontSize = 12.sp, color = TextMuted)
            Spacer(modifier = Modifier.height(8.dp))
            if (progress >= 1f) {
                Surface(color = Color(0xFFDCFCE7), shape = RoundedCornerShape(50)) {
                    Text("Selesai", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF16A34A), modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                }
            } else {
                 Row(verticalAlignment = Alignment.CenterVertically) {
                     LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.weight(1f).height(6.dp).clip(RoundedCornerShape(50)),
                        color = PrimaryOrange,
                        trackColor = Color.LightGray.copy(alpha = 0.2f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("${(progress * 100).toInt()}%", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextMuted)
                 }
            }
        }
        IconButton(onClick = {}) {
            if (progress >= 1f) Icon(Icons.Default.Check, contentDescription = null, tint = Color.Gray) else Icon(Icons.Default.PlayArrow, contentDescription = null, tint = PrimaryOrange)
        }
    }
}

@Composable
fun BorrowedSection(navController: NavController, borrowed: List<UserLibraryItem>) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        if (borrowed.isEmpty()) {
            EmptyStateBox(
                icon = Icons.Outlined.BookmarkBorder,
                title = "Belum ada buku dipinjam",
                subtitle = "Buku yang Anda pinjam akan muncul di sini"
            )
        } else {
            borrowed.forEach { item ->
                CollectionItemFromApi(item, navController)
            }
        }
    }
}

@Composable
fun HistorySection(navController: NavController, history: List<UserLibraryItem>) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        if (history.isEmpty()) {
            EmptyStateBox(
                icon = Icons.Outlined.History,
                title = "Belum ada riwayat",
                subtitle = "Buku yang sudah selesai dibaca akan muncul di sini"
            )
        } else {
            history.forEach { item ->
                CollectionItemFromApi(item, navController)
            }
        }
    }
}

@Composable
fun QueueSectionRefined(navController: NavController, queueItems: List<UserLibraryItem> = emptyList(), onJumpQueue: (UserLibraryItem) -> Unit = {}) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Buku yang sedang ditunggu", fontSize = 14.sp, color = TextMuted)
             Text("Riwayat", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = PrimaryOrange)
        }

        // First queue item - Available (ready to borrow)
        val activeItem = queueItems.firstOrNull { it.queuePosition == 1 }
        if (activeItem != null) {
            Card(
                 modifier = Modifier.fillMaxWidth(),
                 shape = RoundedCornerShape(16.dp),
                 colors = CardDefaults.cardColors(containerColor = SurfaceHomeLight),
                  elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                     Row(verticalAlignment = Alignment.Top) {
                        Box(modifier = Modifier.width(70.dp).aspectRatio(2f/3f).clip(RoundedCornerShape(8.dp)).background(Color.Gray)) {
                             Image(
                                painter = painterResource(id = R.drawable.img_book_cover_coffee),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Column {
                                     Text(activeItem.title, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextMain)
                                     Text(activeItem.authorName, fontSize = 12.sp, color = TextMuted)
                                }
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF16A34A))
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Surface(color = Color(0xFFDCFCE7), shape = RoundedCornerShape(50)) {
                                 Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                      Text("✅ Giliran Anda!", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF15803D))
                                 }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            LinearProgressIndicator(progress = { 1f }, modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)), color = Color(0xFF22C55E))
                        }
                     }
                     Spacer(modifier = Modifier.height(16.dp))
                     Button(
                        onClick = { navController.navigate("reader/${activeItem.bookId}?type=book") },
                        modifier = Modifier.fillMaxWidth().height(44.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text("📚 Pinjam Sekarang", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        
        // Other queued items
        val otherQueueItems = queueItems.filter { (it.queuePosition ?: 0) > 1 }
        otherQueueItems.forEach { item ->
            QueueItemFromApi(item, onJumpQueue)
        }
        
        // Fallback if empty
        if (queueItems.isEmpty()) {
            EmptyStateBox(
                icon = Icons.Outlined.Queue,
                title = "Tidak ada antrean",
                subtitle = "Buku yang sedang Anda tunggu akan muncul di sini"
            )
        }
    }
}

@Composable
fun QueueItemFromApi(item: UserLibraryItem, onJumpQueue: (UserLibraryItem) -> Unit = {}) {
    Card(
         modifier = Modifier.fillMaxWidth(),
         shape = RoundedCornerShape(16.dp),
         colors = CardDefaults.cardColors(containerColor = SurfaceHomeLight),
          elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
         Column(modifier = Modifier.padding(16.dp)) {
             Row {
                 Box(modifier = Modifier.width(70.dp).aspectRatio(2f/3f).clip(RoundedCornerShape(8.dp)).background(Color.Gray)) {
                     AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(item.coverImageUrl ?: "https://placehold.co/200x300")
                                .crossfade(true)
                                .build(),
                            placeholder = painterResource(id = R.drawable.img_book_cover_coffee),
                            error = painterResource(id = R.drawable.img_book_cover_coffee),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                 }
                  Spacer(modifier = Modifier.width(16.dp))
                  Column(modifier = Modifier.weight(1f)) {
                      Text(item.title, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextMain)
                      Text(item.authorName, fontSize = 12.sp, color = TextMuted)
                      
                      Spacer(modifier = Modifier.height(12.dp))
                      
                      Row(verticalAlignment = Alignment.CenterVertically) {
                          Surface(color = PrimaryOrange.copy(alpha=0.1f), shape = RoundedCornerShape(50)) {
                               Text("📍 Posisi: #${item.queuePosition ?: 0}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PrimaryOrange, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                          }
                          Spacer(modifier = Modifier.width(8.dp))
                          Text("• Estimasi: ${item.estimatedWait ?: "N/A"}", fontSize = 12.sp, color = TextMuted)
                      }
                      
                       Spacer(modifier = Modifier.height(12.dp))
                       LinearProgressIndicator(progress = { 0.5f }, modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)), color = PrimaryOrange, trackColor = Color.LightGray.copy(alpha=0.2f))
                  }
             }
             Spacer(modifier = Modifier.height(12.dp))
             HorizontalDivider(color = Color.LightGray.copy(alpha = 0.2f))
             Spacer(modifier = Modifier.height(12.dp))
             Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                      Icon(
                          painter = painterResource(id = R.drawable.ic_coffee_bean),
                          contentDescription=null,
                          tint=BijiKopiBrown,
                          modifier = Modifier.size(16.dp)
                      )
                      Spacer(modifier = Modifier.width(4.dp))
                      Text("100 Beans", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = TextMuted)
                  }
                  Button(
                    onClick = { onJumpQueue(item) },
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.height(36.dp)
                ) {
                    Text("🎟️ Lompat Antre", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
             }
         }
    }
}

@Composable
fun QueueItem(title: String, author: String, position: Int, estimate: String, progress: Float, cost: Int) {
    Card(
         modifier = Modifier.fillMaxWidth(),
         shape = RoundedCornerShape(16.dp),
         colors = CardDefaults.cardColors(containerColor = SurfaceHomeLight),
          elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
         Column(modifier = Modifier.padding(16.dp)) {
             Row {
                 Box(modifier = Modifier.width(70.dp).aspectRatio(2f/3f).clip(RoundedCornerShape(8.dp)).background(Color.Gray)) {
                     Image(
                            painter = painterResource(id = R.drawable.img_book_cover_sea), 
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                 }
                  Spacer(modifier = Modifier.width(16.dp))
                  Column(modifier = Modifier.weight(1f)) {
                      Text(title, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextMain)
                      Text(author, fontSize = 12.sp, color = TextMuted)
                      
                      Spacer(modifier = Modifier.height(12.dp))
                      
                      Row(verticalAlignment = Alignment.CenterVertically) {
                          Surface(color = PrimaryOrange.copy(alpha=0.1f), shape = RoundedCornerShape(50)) {
                               Text("📍 Posisi: #$position", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PrimaryOrange, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                          }
                          Spacer(modifier = Modifier.width(8.dp))
                          Text("• Estimasi: $estimate", fontSize = 12.sp, color = TextMuted)
                      }
                      
                       Spacer(modifier = Modifier.height(12.dp))
                       LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)), color = PrimaryOrange, trackColor = Color.LightGray.copy(alpha=0.2f))
                  }
             }
             Spacer(modifier = Modifier.height(12.dp))
             Divider(color = Color.LightGray.copy(alpha = 0.2f))
             Spacer(modifier = Modifier.height(12.dp))
             Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                      Icon(
                          painter = painterResource(id = R.drawable.ic_coffee_bean),
                          contentDescription=null,
                          tint=BijiKopiBrown,
                          modifier = Modifier.size(16.dp)
                      )
                      Spacer(modifier = Modifier.width(4.dp))
                      Text("$cost Beans", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = TextMuted)
                  }
                  Button(
                    onClick = { },
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.height(36.dp)
                ) {
                    Text("🎟️ Lompat Antre", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
             }
         }
    }
}

@Composable
fun EmptyStateBox(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            icon,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = Color.Gray.copy(alpha = 0.5f)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            title,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = TextMain
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            subtitle,
            fontSize = 14.sp,
            color = TextMuted,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

// Helper for blur
fun Modifier.blur() = this // Placeholder
