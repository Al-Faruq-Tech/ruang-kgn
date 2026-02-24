package com.ujereading.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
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
import com.ujereading.app.ui.theme.*
import com.ujereading.app.ui.viewmodel.ReaderViewModel
import com.ujereading.app.ui.viewmodel.ReaderUiState
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch

@Composable
fun ReaderScreen(
    navController: NavController, 
    bookId: String = "1",
    startChapter: Int = 1,
    type: String = "book"
) {
    val isDark = LocalAppThemeIsDark.current
    val backgroundColor = if (isDark) BackgroundDarkPaper else BackgroundHomeLight
    val textColor = if (isDark) Color.White else TextPrimary
    
    val viewModel: ReaderViewModel = androidx.hilt.navigation.compose.hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()
    

    
    // State
    val textSize by viewModel.fontSize.collectAsState()
    val scrollState = rememberScrollState()
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showMenuDialog by remember { mutableStateOf(false) }
    var showChapterDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = androidx.compose.ui.platform.LocalContext.current

    
    // Load book with specific start chapter
    LaunchedEffect(bookId, startChapter, type) {
        viewModel.loadBook(bookId, startChapter, type)
    }

    // Reset scroll when chapter changes
    LaunchedEffect(uiState) {
        if (uiState is ReaderUiState.Success) {
            // Only reset if it's a new chapter load (simple check)
            // Ideally we'd compare previous chapter, but scrolling to top on new content is generally safe here
             // However, to avoid jumping during recomposition of same content, we should rely on unique key or chapter ID
             // The simplest way without tracking prev state is scrolling to 0 if scroll > 0 and it's a new load
             // But for now, let's just ensure scroll is reset if we loaded a new chapter
        }
    }
    
    // Better approach: Key logic based on currentChapter
    val currentChapterId = (uiState as? ReaderUiState.Success)?.currentChapter ?: 0
    LaunchedEffect(currentChapterId) {
        if (currentChapterId > 0) {
            scrollState.scrollTo(0)
        }
    }
    
    // Snackbar events
    LaunchedEffect(Unit) {
        viewModel.snackbarEvent.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }
    
    // Progress Tracking
    LaunchedEffect(scrollState.value, scrollState.maxValue) {
         if (scrollState.maxValue > 0) {
             val progress = scrollState.value.toFloat() / scrollState.maxValue.toFloat()
             // Only update if significant change or finished (debounce could be added in VM)
             if (progress > 0.9f || scrollState.value % 500 == 0) {
                 viewModel.updateProgress(progress)
             }
         }
    }
    
    // Finish event
    LaunchedEffect(Unit) {
        viewModel.finishSuccess.collect {
            android.widget.Toast.makeText(context, "Selamat! Anda telah menyelesaikan buku ini 🎉", android.widget.Toast.LENGTH_LONG).show()
            navController.popBackStack()
        }
    }
    
    // Reading timer - start when entering, stop when leaving
    DisposableEffect(Unit) {
        viewModel.startReadingTimer()
        onDispose {
            viewModel.stopReadingTimer()
        }
    }
    
    Scaffold(
        containerColor = backgroundColor,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                GlassSurfaceLight,
                                backgroundColor
                            )
                        )
                    )
                    .padding(16.dp)
                    .statusBarsPadding(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Back button with glassmorphism card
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
                
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "RUANG KGN READER", 
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = HighlightLatte, 
                            fontWeight = FontWeight.Bold, 
                            letterSpacing = 1.sp
                        )
                    )
                    when (val state = uiState) {
                        is ReaderUiState.Success -> {
                            Text(
                                "Bab ${state.currentChapter}/${state.totalChapters}",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold, 
                                    color = PrimaryCoffee
                                ),
                                modifier = Modifier.clickable { showChapterDialog = true }
                            )
                        }
                        is ReaderUiState.Error -> Text("Error", color = Color.Red)
                        ReaderUiState.Loading -> Text("Loading...", color = TextSecondary)
                    }
                }
                
                // Menu button with glassmorphism card
                Card(
                    modifier = Modifier
                        .size(44.dp)
                        .clickable { showMenuDialog = true },
                    shape = CircleShape,
                    colors = CardDefaults.cardColors(containerColor = GlassSurface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Menu", tint = PrimaryCoffee)
                    }
                }
            }
        },
        bottomBar = {
            when (val state = uiState) {
                is ReaderUiState.Success -> {
                    // Show bottom controls only if not error/loading
                    Surface(
                        color = GlassSurfaceLight,
                        shadowElevation = 12.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        GlassSurface,
                                        GlassSurfaceLight
                                    )
                                )
                            )
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(horizontal = 20.dp, vertical = 16.dp)
                                .navigationBarsPadding()
                        ) {
                            // Progress bar with gradient
                            if (state.totalChapters > 0) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "Bab ${state.currentChapter}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = TextSecondary,
                                            fontWeight = FontWeight.Medium
                                        )
                                    )
                                    Text(
                                        "${state.currentChapter}/${state.totalChapters}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = HighlightLatte,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(Color.LightGray.copy(alpha = 0.2f))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(state.currentChapter.toFloat() / state.totalChapters)
                                            .fillMaxHeight()
                                            .background(
                                                brush = Brush.horizontalGradient(
                                                    colors = listOf(ProgressGradientStart, ProgressGradientEnd)
                                                ),
                                                shape = RoundedCornerShape(3.dp)
                                            )
                                    )
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                            }
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Previous button with glassmorphism
                                Button(
                                    onClick = { viewModel.previousChapter() },
                                    enabled = state.currentChapter > 1,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(52.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = GlassSurface,
                                        contentColor = PrimaryCoffee,
                                        disabledContainerColor = GlassSurface.copy(alpha = 0.5f),
                                        disabledContentColor = TextSecondary.copy(alpha = 0.5f)
                                    ),
                                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                                ) {
                                    Icon(
                                        Icons.Default.ArrowBack, 
                                        contentDescription = null, 
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Sebelumnya", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }
                                
                                // Next/Finish button with gradient
                                val isLastChapter = state.currentChapter >= state.totalChapters
                                Button(
                                    onClick = { 
                                        if (isLastChapter) {
                                            viewModel.finishReading()
                                        } else {
                                            viewModel.nextChapter()
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(52.dp)
                                        .shadow(
                                            elevation = 4.dp,
                                            shape = RoundedCornerShape(14.dp),
                                            spotColor = HighlightLatte.copy(alpha = 0.4f)
                                        ),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                brush = Brush.horizontalGradient(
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
                                            if (isLastChapter) {
                                                Icon(
                                                    Icons.Default.CheckCircle, 
                                                    contentDescription = null, 
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text("Selesai", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                            } else {
                                                Text("Selanjutnya", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Icon(
                                                    Icons.Default.ArrowForward, 
                                                    contentDescription = null, 
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                else -> {}
            }
        }
    ) { paddingValues ->
        when (val state = uiState) {
            is ReaderUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = PrimaryOrange)
                }
            }
            is ReaderUiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.ErrorOutline,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(state.message, color = textColor)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { viewModel.loadBook(bookId) },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange)
                        ) {
                            Text("Coba Lagi")
                        }
                    }
                }
            }
            is ReaderUiState.Success -> {
                // Content
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .verticalScroll(scrollState)
                        .padding(horizontal = 24.dp)
                ) {
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Content Header
                    Text(
                        state.contentTitle.uppercase(),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryOrange,
                        letterSpacing = 2.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        state.chapterTitle,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = textColor,
                        lineHeight = 36.sp
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(60.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(PrimaryOrange, Color(0xFFFB8C00))
                                    )
                                )
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(32.dp))
                    
                    // Main Content
                    Text(
                        state.content,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = textSize.sp,
                            lineHeight = (textSize * 1.6f).sp,
                            color = textColor.copy(alpha = 0.9f)
                        )
                    )
                    
                    Spacer(modifier = Modifier.height(48.dp))
                    HorizontalDivider(color = Color.Black.copy(alpha = 0.1f))
                    
                    // Navigation buttons removed as they are duplicates of bottom bar
                    
                    Spacer(modifier = Modifier.height(48.dp))
                }
            }
        }
    }
    
    // Settings Dialog
    if (showSettingsDialog) {
        AlertDialog(
            onDismissRequest = { showSettingsDialog = false },
            title = { Text("Pengaturan Teks", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Ukuran Huruf: ${textSize.toInt()}", fontSize = 14.sp)
                    Slider(
                        value = textSize,
                        onValueChange = { viewModel.saveFontSize(it) },
                        valueRange = 12f..32f,
                        steps = 10,
                        colors = SliderDefaults.colors(
                            thumbColor = PrimaryOrange, 
                            activeTrackColor = PrimaryOrange
                        )
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showSettingsDialog = false }) { 
                    Text("Tutup", color = PrimaryOrange) 
                }
            },
            containerColor = BackgroundPaper
        )
    }
    
    // State for bookmark
    val isBookmarked by viewModel.isBookmarked.collectAsState()

    // Menu Dialog
    if (showMenuDialog) {
        AlertDialog(
            onDismissRequest = { showMenuDialog = false },
            title = { Text("Menu Pembaca", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(
                        modifier = Modifier.clickable { 
                            showMenuDialog = false
                            showSettingsDialog = true
                        }
                    ) {
                        Icon(Icons.Default.Settings, contentDescription = null, tint = PrimaryOrange)
                        Spacer(modifier = Modifier.width(16.dp))
                        Text("Pengaturan Teks")
                    }
                    Row(
                        modifier = Modifier.clickable { 
                            showMenuDialog = false
                            navController.navigate("home")
                        }
                    ) {
                        Icon(Icons.Default.Home, contentDescription = null, tint = PrimaryOrange)
                        Spacer(modifier = Modifier.width(16.dp))
                        Text("Kembali ke Beranda")
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showMenuDialog = false }) { 
                    Text("Tutup", color = TextMuted) 
                }
            },
            containerColor = BackgroundPaper
        )
    }
    
    // Chapter Selection Dialog
    if (showChapterDialog) {
        val chapters by viewModel.chapters.collectAsState()
        AlertDialog(
            onDismissRequest = { showChapterDialog = false },
            title = { Text("Pilih Bab", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 400.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    chapters.forEachIndexed { index, chapter ->
                        val isCurrentChapter = when (val state = uiState) {
                            is ReaderUiState.Success -> state.currentChapter == index + 1
                            else -> false
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { 
                                    viewModel.goToChapter(index)
                                    showChapterDialog = false 
                                }
                                .background(
                                    if (isCurrentChapter) PrimaryOrange.copy(alpha = 0.1f) 
                                    else Color.Transparent,
                                    RoundedCornerShape(8.dp)
                                )
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "Bab ${index + 1}",
                                    fontWeight = if (isCurrentChapter) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isCurrentChapter) PrimaryOrange else textColor,
                                    fontSize = 12.sp
                                )
                                Text(
                                    chapter.title,
                                    fontWeight = FontWeight.Medium,
                                    color = textColor,
                                    maxLines = 1
                                )
                            }
                            if (isCurrentChapter) {
                                Icon(
                                    Icons.Default.PlayArrow,
                                    contentDescription = "Sedang dibaca",
                                    tint = PrimaryOrange,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showChapterDialog = false }) { 
                    Text("Tutup", color = TextMuted) 
                }
            },
            containerColor = BackgroundPaper
        )
    }
}
