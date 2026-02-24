package com.ujereading.app.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.ujereading.app.R
import com.ujereading.app.data.model.Book
import com.ujereading.app.data.model.Chapter
import com.ujereading.app.data.model.QueueStatusResponse
import com.ujereading.app.ui.components.CommentSection
import com.ujereading.app.ui.components.ContentReportDialog
import com.ujereading.app.ui.theme.*
import com.ujereading.app.ui.viewmodel.BookDetailUiState
import kotlinx.coroutines.launch
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.ui.graphics.vector.ImageVector

@Composable
fun BookDetailScreen(navController: NavController, bookId: String = "book_1") {
    val viewModel: com.ujereading.app.ui.viewmodel.BookDetailViewModel = androidx.hilt.navigation.compose.hiltViewModel()
    val context = LocalContext.current
    
    // UI State variables
    var showSkipDialog by remember { mutableStateOf(false) }
    var showInsufficientPointsDialog by remember { mutableStateOf(false) }
    var showJoinQueueDialog by remember { mutableStateOf(false) }
    var showWaitQueueDialog by remember { mutableStateOf(false) }
    var showMoreMenu by remember { mutableStateOf(false) }
    var showReportDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    
    // Bookmark state
    val isBookmarked by viewModel.isBookmarked.collectAsState()
    
    // Data
    val userCoinBalance by viewModel.userCoins.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    
    // Pager State for Tabs
    // Single tab only - Deskripsi
    val tabs = listOf("Deskripsi")

    LaunchedEffect(bookId) {
        viewModel.loadBook(bookId)
    }

    LaunchedEffect(Unit) {
        viewModel.navigationEvent.collect { route ->
            navController.navigate(route)
        }
    }
    
    // Share function
    fun shareBook(title: String, author: String) {
        val shareText = "Baca \"$title\" oleh $author di Ruang KGN App!\n\nhttps://ruangkgn.id/book/$bookId"
        val shareIntent = android.content.Intent().apply {
            action = android.content.Intent.ACTION_SEND
            putExtra(android.content.Intent.EXTRA_TEXT, shareText)
            type = "text/plain"
        }
        context.startActivity(android.content.Intent.createChooser(shareIntent, "Bagikan Buku"))
    }

    Scaffold(
        containerColor = BackgroundHomeLight,
        topBar = {
            val bookTitle = (uiState as? BookDetailUiState.Success)?.book?.title ?: ""
            val bookAuthor = (uiState as? BookDetailUiState.Success)?.book?.authorName ?: ""
            BookDetailTopBar(
                navController = navController,
                showMoreMenu = showMoreMenu,
                onMoreMenuChange = { showMoreMenu = it },
                isBookmarked = isBookmarked,
                onBookmark = { 
                    viewModel.toggleBookmark(bookId)
                    scope.launch { snackbarHostState.showSnackbar(if (!isBookmarked) "Ditambahkan ke bookmark" else "Dihapus dari bookmark") }
                },
                onShare = { shareBook(bookTitle, bookAuthor) },
                onReport = { showReportDialog = true }
            )
        },
        bottomBar = {
            if (uiState is BookDetailUiState.Success) {
                val state = uiState as BookDetailUiState.Success
                val readingProgress by viewModel.readingProgress.collectAsState()
                BookDetailBottomBar(
                    state = state,
                    hasProgress = readingProgress != null,
                    onRead = { navController.navigate("reader/${state.book.id}?type=book") }
                    // Queue callbacks removed
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            when (val state = uiState) {
                is BookDetailUiState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = PrimaryOrange)
                }
                is BookDetailUiState.Error -> {
                    Column(modifier = Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Gagal memuat buku", color = Color.Red)
                        Button(onClick = { viewModel.loadBook(bookId) }) { Text("Coba Lagi") }
                    }
                }
                is BookDetailUiState.Success -> {
                    val book = state.book
                    val chapters = state.chapters
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        // 1. Header Section (Cover + Basic Info)
                        item {
                            val downloadStatus by viewModel.downloadStatus.collectAsState()
                            BookHeaderSection(
                                book = book, 
                                downloadStatus = downloadStatus,
                                onDownload = { viewModel.downloadBook(book.id) }
                            )
                        }

                        // 2. Stats Cards
                        item {
                            BookStatsSection(book = book)
                        }

                        // 3. Activity Section - REMOVED

                        

                        

                        // Tabs Section
                        item {
                            var selectedTab by remember { mutableStateOf(0) }
                            val tabs = listOf("Deskripsi", "Detail & Bab", "Ulasan")
                            
                            Column {
                                TabRow(
                                    selectedTabIndex = selectedTab,
                                    containerColor = Color.Transparent,
                                    contentColor = PrimaryOrange,
                                    indicator = { tabPositions ->
                                        TabRowDefaults.Indicator(
                                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                                            color = PrimaryOrange
                                        )
                                    }
                                ) {
                                    tabs.forEachIndexed { index, title ->
                                        Tab(
                                            selected = selectedTab == index,
                                            onClick = { selectedTab = index },
                                            text = { Text(title, fontWeight = if(selectedTab == index) FontWeight.Bold else FontWeight.Normal) },
                                            unselectedContentColor = TextMuted
                                        )
                                    }
                                }
                                
                                when (selectedTab) {
                                    0 -> { // Deskripsi
                                        DescriptionTab(book.synopsis)
                                    }
                                    1 -> { // Detail & Bab
                                        DetailTab(
                                            book = book,
                                            chapters = chapters,
                                            queueStatus = state.queueStatus,
                                            navController = navController,
                                            showWaitDialog = { showWaitQueueDialog = true },
                                            showJoinDialog = { showJoinQueueDialog = true },
                                            onShowLockedMessage = { /* handled in item click */ }
                                        )
                                    }
                                    2 -> { // Ulasan
                                        ReviewsTab(viewModel, bookId)
                                    }
                                }
                            }
                        }
                        
                        // NEW: Similar Books Section
                        item {
                            Spacer(modifier = Modifier.height(24.dp))
                            val similarBooks by viewModel.similarBooks.collectAsState()
                            SimilarBooksSection(
                                books = similarBooks,
                                onBookClick = { clickedBookId -> navController.navigate("book_detail/$clickedBookId") }
                            )
                        }
                        
                        item {
                             Spacer(modifier = Modifier.height(100.dp)) // Padding for bottom bar
                        }
                    }
                }
            }
        }
    }

    // Dialogs
    // Dialogs
    DialogsSection(
        userCoinBalance = userCoinBalance,
        showSkipDialog = showSkipDialog,
        onDismissSkip = { showSkipDialog = false },
        onConfirmSkip = { showSkipDialog = false },
        showInsufficientPoints = showInsufficientPointsDialog,
        onDismissInsufficient = { showInsufficientPointsDialog = false },
        navController = navController,
        showJoinQueue = showJoinQueueDialog,
        onDismissJoin = { showJoinQueueDialog = false },
        onConfirmJoin = { showJoinQueueDialog = false },
        showWaitQueue = showWaitQueueDialog,
        onDismissWait = { showWaitQueueDialog = false },
        queuePosition = (uiState as? BookDetailUiState.Success)?.queueStatus?.queueEntry?.currentPosition ?: 0
    )

    if (showReportDialog) {
        val book = (uiState as? BookDetailUiState.Success)?.book
        if (book != null) {
            ContentReportDialog(
                contentType = "book",
                contentId = book.id,
                contentTitle = book.title,
                onDismiss = { showReportDialog = false },
                onSubmit = { reason, description ->
                    showReportDialog = false
                    viewModel.submitReport(book.id, reason, description)
                }
            )
        }
    }
}

// --- Components ---

@Composable
fun BookDetailTopBar(
    navController: NavController,
    showMoreMenu: Boolean,
    onMoreMenuChange: (Boolean) -> Unit,
    isBookmarked: Boolean = false,
    onBookmark: () -> Unit = {},
    onShare: () -> Unit,
    onReport: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                    colors = listOf(
                        GlassSurfaceLight,
                        Color.White
                    )
                )
            )
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .statusBarsPadding(),
        horizontalArrangement = Arrangement.SpaceBetween,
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
        
        // Title section
        Column(
            modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Detail Buku", 
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold, 
                    color = PrimaryCoffee
                )
            )
        }
        
        // More menu button with Card
        Box {
            Card(
                modifier = Modifier
                    .size(44.dp)
                    .clickable { onMoreMenuChange(true) },
                shape = CircleShape,
                colors = CardDefaults.cardColors(containerColor = GlassSurface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.MoreVert, contentDescription = "More", tint = PrimaryCoffee)
                }
            }
            DropdownMenu(expanded = showMoreMenu, onDismissRequest = { onMoreMenuChange(false) }) {
                DropdownMenuItem(
                     text = { Text("Laporkan Masalah") },
                     onClick = { 
                         onMoreMenuChange(false)
                         onReport() 
                     },
                     leadingIcon = { Icon(Icons.Default.Report, contentDescription = null, tint = Color.Red) }
                )
            }
        }
    }
}

// ReportDialog removed - using shared component

@Composable
fun BookHeaderSection(
    book: Book,
    downloadStatus: com.ujereading.app.data.repository.DownloadStatus? = null,
    onDownload: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalAlignment = Alignment.Top
    ) {
        // Cover with enhanced shadow
        Card(
            modifier = Modifier
                .width(130.dp)
                .aspectRatio(2f/3f)
                .shadow(
                    elevation = 12.dp,
                    shape = RoundedCornerShape(12.dp),
                    spotColor = PrimaryCoffee.copy(alpha = 0.4f)
                ),
            shape = RoundedCornerShape(12.dp),
            elevation = CardDefaults.cardElevation(0.dp)
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(com.ujereading.app.utils.ImageHelper.fixImageUrl(book.coverUrl))
                    .crossfade(true)
                    .build(),
                placeholder = painterResource(id = R.drawable.img_book_cover_coffee),
                error = painterResource(id = R.drawable.img_book_cover_coffee),
                contentDescription = book.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        
        Spacer(modifier = Modifier.width(20.dp))
        
        // Info with enhanced styling
        Column(modifier = Modifier.weight(1f)) {
            Text(
                book.title, 
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    lineHeight = 28.sp
                ),
                color = TextPrimary,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(10.dp))
            
            // Author with badge style
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .background(
                        HighlightLatte.copy(alpha = 0.1f),
                        RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Icon(
                    Icons.Outlined.Person,
                    contentDescription = null,
                    tint = HighlightLatte,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    book.authorName, 
                    color = HighlightLatte, 
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun BookStatsSection(book: Book) {
    // Helper to format file size
    fun formatFileSize(bytes: Long): String {
        return when {
            bytes >= 1_048_576 -> String.format("%.1f MB", bytes / 1_048_576.0)
            bytes >= 1024 -> String.format("%.0f KB", bytes / 1024.0)
            bytes > 0 -> "$bytes B"
            else -> "-"
        }
    }
    
    // Helper to format number
    fun formatNumber(num: Int): String {
        return when {
            num >= 1_000_000 -> String.format("%.1fM", num / 1_000_000.0)
            num >= 1_000 -> String.format("%.1fK", num / 1_000.0)
            else -> num.toString()
        }
    }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 12.dp)
            .shadow(
                elevation = 6.dp,
                shape = RoundedCornerShape(20.dp),
                spotColor = PrimaryCoffee.copy(alpha = 0.15f)
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = GlassSurface),
        elevation = CardDefaults.cardElevation(0.dp)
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
            BookStatItem(
                icon = Icons.Outlined.Storage,
                label = "Ukuran",
                value = formatFileSize(book.fileSize),
                color = ChipTafsir
            )
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(50.dp)
                    .background(Color.LightGray.copy(alpha = 0.3f))
            )
            BookStatItem(
                icon = Icons.Outlined.Visibility, // Changed from CheckCircle/Availability
                label = "Pembaca", // Changed from Tersedia
                value = formatNumber(book.reviewCount), // Dynamic reader count
                color = ChipFiqih
            )
        }
    }
}


@Composable
fun BookStatItem(icon: ImageVector, label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(color.copy(alpha = 0.1f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
        Text(label, style = MaterialTheme.typography.bodySmall, color = TextMuted)
    }
}

@Composable
fun ActivityItem(icon: ImageVector, value: String, label: String, modifier: Modifier = Modifier, color: Color = HighlightLatte) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(
                    color.copy(alpha = 0.1f),
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(value, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = TextPrimary)
        Spacer(modifier = Modifier.height(4.dp))
        Text(label, fontSize = 12.sp, color = TextSecondary)
    }
}

@Composable
fun DescriptionTab(synopsis: String) {
    var expanded by remember { mutableStateOf(false) }
    Column(modifier = Modifier.padding(24.dp)) {
        Text(
            synopsis,
            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 24.sp, color = TextMain.copy(alpha = 0.8f)),
            maxLines = if (expanded) Int.MAX_VALUE else 5,
            overflow = TextOverflow.Ellipsis
        )
        TextButton(onClick = { expanded = !expanded }) {
            Text(if (expanded) "Lebih Sedikit" else "Selengkapnya", color = PrimaryOrange, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun DetailTab(
    book: Book, 
    chapters: List<Chapter>, 
    queueStatus: QueueStatusResponse?,
    navController: NavController,
    showWaitDialog: () -> Unit,
    showJoinDialog: () -> Unit,
    onShowLockedMessage: () -> Unit
) {
    Column(modifier = Modifier.padding(24.dp)) {
        // Metadata - using real data from API
        val languageDisplay = when (book.language.lowercase()) {
            "id" -> "Indonesia"
            "en" -> "English"
            "ar" -> "Arabic"
            else -> book.language.uppercase()
        }
        
        MetaRow("Penerbit", book.publisher)
        MetaRow("ISBN", book.isbn)
        MetaRow("Bahasa", languageDisplay)
        MetaRow("Kategori", book.tags.firstOrNull() ?: "-")
        if (book.pageCount > 0) {
            MetaRow("Halaman", "${book.pageCount} halaman")
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // TOC
        Text("Daftar Isi", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
        Spacer(modifier = Modifier.height(16.dp))
        
        chapters.forEach { chapter ->
            val userCanAccessChapters = queueStatus?.queueEntry?.isActive == true
            val statusText = if (!userCanAccessChapters) "Menunggu Giliran" else "Tersedia"
            
            Row(
                 modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        if (userCanAccessChapters) {
                            navController.navigate("reader/${book.id}?chapter=${chapter.sequenceNumber}&type=book")
                        } else {
                            val isInQueue = queueStatus?.isInQueue == true
                            val isActive = queueStatus?.queueEntry?.isActive == true
                             if (isInQueue && !isActive) {
                                 showWaitDialog()
                             } else if (!isInQueue) {
                                 showJoinDialog()
                             }
                        }
                    }
                    .padding(vertical = 12.dp),
                 verticalAlignment = Alignment.CenterVertically
            ) {
                 Box(modifier = Modifier.size(32.dp).background(Color(0xFFF5F5F5), CircleShape), contentAlignment = Alignment.Center) {
                     Text("${chapter.sequenceNumber}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextMuted)
                 }
                 Spacer(modifier = Modifier.width(16.dp))
                 Column(modifier = Modifier.weight(1f)) {
                     Text(chapter.title, fontWeight = FontWeight.Medium)
                     Text(statusText, fontSize = 11.sp, color = if(!userCanAccessChapters) TextMuted else PrimaryOrange)
                 }
                 Icon(
                     Icons.Default.PlayArrow,
                     contentDescription = null, 
                     tint = if(!userCanAccessChapters) Color.LightGray else PrimaryOrange,
                     modifier = Modifier.size(20.dp)
                 )
            }
            Divider(color = Color(0xFFF5F5F5))
        }
    }
}

@Composable
fun MetaRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text(label, modifier = Modifier.width(100.dp), color = TextMuted, fontSize = 14.sp)
        Text(value, color = TextMain, fontWeight = FontWeight.Medium, fontSize = 14.sp)
    }
}

@Composable
fun ReviewsTab(viewModel: com.ujereading.app.ui.viewmodel.BookDetailViewModel, bookId: String) {
    val comments: List<com.ujereading.app.data.model.Comment> by viewModel.comments.collectAsState()
    
    LaunchedEffect(bookId) {
        viewModel.loadComments(bookId)
    }
                             
    Column(modifier = Modifier.padding(bottom = 24.dp)) {
        CommentSection(
            comments = comments,
            isLoading = false,
            onPostComment = { viewModel.postComment(bookId, it) },
            onDeleteComment = { viewModel.deleteComment(it) }
        )
    }
}

@Composable
fun BookDetailBottomBar(
    state: BookDetailUiState.Success, 
    hasProgress: Boolean = false,
    onRead: () -> Unit
) {
    // Queue and price logic removed - always show "Mulai Baca"
    
    Surface(
        shadowElevation = 16.dp,
        color = GlassSurfaceLight,
        modifier = Modifier.background(
            brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                colors = listOf(
                    GlassSurface,
                    GlassSurfaceLight
                )
            )
        )
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onRead,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .shadow(
                        elevation = 6.dp,
                        shape = RoundedCornerShape(14.dp),
                        spotColor = HighlightLatte.copy(alpha = 0.4f)
                    ),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = androidx.compose.ui.graphics.Brush.horizontalGradient(
                                colors = listOf(ProgressGradientStart, ProgressGradientEnd)
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            if (hasProgress) "Lanjutkan Membaca" else "Mulai Membaca", 
                            fontWeight = FontWeight.Bold, 
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }
    }
}





@Composable
fun DialogsSection(
    userCoinBalance: Int,
    showSkipDialog: Boolean,
    onDismissSkip: () -> Unit,
    onConfirmSkip: () -> Unit,
    showInsufficientPoints: Boolean,
    onDismissInsufficient: () -> Unit,
    navController: NavController,
    showJoinQueue: Boolean,
    onDismissJoin: () -> Unit,
    onConfirmJoin: () -> Unit,
    showWaitQueue: Boolean,
    onDismissWait: () -> Unit,
    queuePosition: Int
) {
    if (showSkipDialog) {
        AlertDialog(
            onDismissRequest = onDismissSkip,
            title = { 
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Bolt, contentDescription = null, tint = PrimaryOrange)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Lompat Antrean?", fontWeight = FontWeight.Bold)
                }
            },
            text = { 
                Column {
                    Text("Gunakan 50 Biji Kopi untuk langsung membaca buku ini tanpa menunggu?")
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        color = Color(0xFFFFF7ED),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Coffee, contentDescription = null, tint = PrimaryOrange, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Biji Kopi Anda: $userCoinBalance", fontWeight = FontWeight.Bold, color = PrimaryOrange)
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = onConfirmSkip, colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange)) {
                    Text("Gunakan 50 Biji Kopi")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissSkip) { Text("Batal", color = TextMuted) }
            },
            containerColor = BackgroundPaper
        )
    }
    
    if (showInsufficientPoints) {
        AlertDialog(
            onDismissRequest = onDismissInsufficient,
            title = { 
                 Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Outlined.Warning, contentDescription = null, tint = Color(0xFFEA580C), modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Biji Kopi Tidak Cukup", fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                }
            },
            text = { 
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Anda membutuhkan 50 Biji Kopi.", textAlign = TextAlign.Center)
                    Text("Selesaikan quest atau beli Biji Kopi untuk mendapatkan lebih banyak.", textAlign = TextAlign.Center, color = TextMuted)
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Ke Quest button
                    Button(
                        onClick = { onDismissInsufficient(); navController.navigate("quest") }, 
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange)
                    ) {
                        Icon(Icons.Outlined.EmojiEvents, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Ke Quest")
                    }
                    // Beli Koin button
                    Button(
                        onClick = { onDismissInsufficient(); navController.navigate("shop") }, 
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E40AF))
                    ) {
                        Icon(Icons.Outlined.ShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Beli Biji Kopi")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissInsufficient) { Text("Kembali", color = TextMuted) }
            },
            containerColor = BackgroundPaper
        )
    }
    
    if (showJoinQueue) {
        AlertDialog(
            onDismissRequest = onDismissJoin,
            title = { Text("Mulai Baca?", fontWeight = FontWeight.Bold) },
            text = { Text("Untuk membaca bab ini, Anda perlu bergabung dalam antrean buku.") },
            confirmButton = {
                Button(onClick = onConfirmJoin, colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange)) {
                    Text("Gabung Antrean")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissJoin) { Text("Batal", color = TextMuted) }
            },
            containerColor = BackgroundPaper
        )
    }
    
    if (showWaitQueue) {
         AlertDialog(
            onDismissRequest = onDismissWait,
            title = { 
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.HourglassEmpty, contentDescription = null, tint = Color(0xFFC2410C))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Masih Menunggu", fontWeight = FontWeight.Bold)
                }
            },
            text = { 
                Column {
                    Text("Anda berada di posisi antrean #$queuePosition. Giliran Anda belum tiba.")
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Ingin membaca sekarang? Gunakan poin untuk melompati antrean.", fontSize = 13.sp, color = TextMuted)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDismissWait()
                        onConfirmSkip()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange)
                ) {
                     Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Lompat (50 Poin)")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissWait) { Text("Saya Tunggu", color = TextMuted) }
            },
            containerColor = BackgroundPaper
        )
    }
}

// ========== NEW COMPONENTS ==========

@Composable
fun ReadingProgressSection(
    progress: com.ujereading.app.ui.viewmodel.ReadingProgressInfo,
    onResume: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF7ED)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Progress Icon
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(PrimaryOrange, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.MenuBook, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text("Lanjutkan Membaca", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Bab ${progress.currentChapter} • ${(progress.progress * 100).toInt()}% selesai",
                    fontSize = 12.sp,
                    color = TextMuted
                )
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { progress.progress },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                    color = PrimaryOrange,
                    trackColor = Color(0xFFFFE0B2)
                )
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Button(
                onClick = onResume,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                shape = CircleShape,
                contentPadding = PaddingValues(12.dp),
                modifier = Modifier.size(48.dp)
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = "Resume", modifier = Modifier.size(24.dp))
            }
        }
    }
}

@Composable
fun AuthorProfileCard(
    author: com.ujereading.app.ui.viewmodel.AuthorInfo,
    isFollowing: Boolean,
    onFollow: () -> Unit,
    onViewProfile: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp)
            .clickable { onViewProfile() },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Author Avatar
            AsyncImage(
                model = author.avatarUrl,
                contentDescription = author.name,
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .border(2.dp, PrimaryOrange, CircleShape),
                contentScale = ContentScale.Crop
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(author.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(author.bio ?: "", fontSize = 12.sp, color = TextMuted, maxLines = 1)
                Spacer(modifier = Modifier.height(4.dp))
                Row {
                    Text("${author.followerCount}", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = PrimaryOrange)
                    Text(" pengikut • ", fontSize = 12.sp, color = TextMuted)
                    Text("${author.bookCount}", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = PrimaryOrange)
                    Text(" buku", fontSize = 12.sp, color = TextMuted)
                }
            }
            
            Button(
                onClick = onFollow,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isFollowing) Color(0xFFF5F5F5) else PrimaryOrange,
                    contentColor = if (isFollowing) TextMuted else Color.White
                ),
                shape = RoundedCornerShape(20.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(if (isFollowing) "Mengikuti" else "Ikuti", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun SimilarBooksSection(
    books: List<Book>,
    onBookClick: (String) -> Unit
) {
    if (books.isEmpty()) return
    
    Column(modifier = Modifier.padding(vertical = 16.dp)) {
        Text(
            "Buku Serupa",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.padding(horizontal = 24.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        
        androidx.compose.foundation.lazy.LazyRow(
            contentPadding = PaddingValues(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(books.size) { index ->
                val book = books[index]
                Card(
                    modifier = Modifier
                        .width(100.dp)
                        .clickable { onBookClick(book.id) },
                    shape = RoundedCornerShape(8.dp),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column {
                        AsyncImage(
                            model = book.coverUrl,
                            contentDescription = book.title,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(2f/3f),
                            contentScale = ContentScale.Crop
                        )
                        Column(modifier = Modifier.padding(8.dp)) {
                            Text(
                                book.title,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                book.authorName,
                                fontSize = 10.sp,
                                color = TextMuted,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StarRatingInput(
    currentRating: Int,
    onRatingChange: (Int) -> Unit
) {
    Row(
        modifier = Modifier.padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        (1..5).forEach { star ->
            IconButton(
                onClick = { onRatingChange(star) },
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    if (star <= currentRating) Icons.Default.Star else Icons.Outlined.StarBorder,
                    contentDescription = "Star $star",
                    tint = if (star <= currentRating) Color(0xFFFFC107) else Color.LightGray,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    }
}

