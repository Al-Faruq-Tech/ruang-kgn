package com.ujereading.app.ui.screens

import android.text.format.DateUtils
import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.ui.window.Dialog
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import android.widget.Toast
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.ujereading.app.R
import com.ujereading.app.ui.theme.*
import com.ujereading.app.ui.viewmodel.EditorViewModel
import com.ujereading.app.ui.viewmodel.DraftStatus
import com.ujereading.app.ui.viewmodel.EditorNavEvent
import kotlinx.coroutines.flow.collectLatest

enum class EditorMode {
    MANAGER,
    WRITING
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(navController: NavController) {
    val viewModel: EditorViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    
    // Image Picker for Cover
    val coverPickerLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.uploadCover(uri, context)
        }
    }
    
    var descriptorMode by remember { mutableStateOf(EditorMode.MANAGER) }
    
    // Dialog States
    var showDiscardDialog by remember { mutableStateOf(false) }
    var showPublishDialog by remember { mutableStateOf(false) }
    var showImageDialog by remember { mutableStateOf(false) }
    var showLinkDialog by remember { mutableStateOf(false) }
    var showReaderPreview by remember { mutableStateOf(false) }
    
    // Back Handler
    BackHandler {
        if (descriptorMode == EditorMode.WRITING) {
            descriptorMode = EditorMode.MANAGER
        } else {
            navController.popBackStack()
        }
    }

    // Collect snackbar events
    LaunchedEffect(Unit) {
        viewModel.snackbarEvent.collectLatest { message ->
            snackbarHostState.showSnackbar(message)
        }
    }
    
    // Collect navigation events
    LaunchedEffect(Unit) {
        viewModel.navigationEvent.collectLatest { event ->
            when (event) {
                is EditorNavEvent.DraftCreated -> {
                    // Handled by CreateStoryScreen, no-op here
                }
                is EditorNavEvent.PublishSuccess -> {
                    navController.popBackStack()
                }
                is EditorNavEvent.NavigateBack -> {
                    if (descriptorMode == EditorMode.WRITING) {
                        descriptorMode = EditorMode.MANAGER
                    } else {
                        navController.popBackStack()
                    }
                }
            }
        }
    }
    
    // Dialogs (Discard, Publish, Image, Link) - Reusing logic
    if (showDiscardDialog) {
        DuplicateDiscardDialog(
            title = uiState.title,
            onConfirm = {
                viewModel.discardDraft()
                showDiscardDialog = false
                navController.popBackStack()
            },
            onDismiss = { showDiscardDialog = false }
        )
    }
    
    if (showPublishDialog) {
        DuplicatePublishDialog(
            uiState = uiState,
            viewModel = viewModel,
            onDismiss = { showPublishDialog = false }
        )
    }
    
    if (showImageDialog) {
        DuplicateImageDialog(
            onInsert = { markdown -> viewModel.updateContent(uiState.content + markdown) },
            onDismiss = { showImageDialog = false }
        )
    }
    
    if (showLinkDialog) {
        DuplicateLinkDialog(
            onInsert = { markdown -> viewModel.updateContent(uiState.content + markdown) },
            onDismiss = { showLinkDialog = false }
        )
    }
    
    if (showReaderPreview) {
        StoryPreviewDialog(
            uiState = uiState,
            onDismiss = { showReaderPreview = false }
        )
    }

    // Main Content
    if (descriptorMode == EditorMode.MANAGER) {
        StoryManagerLayout(
            uiState = uiState, // Pass full state
            viewModel = viewModel,
            onBack = { navController.popBackStack() },
            onOpenEditor = { descriptorMode = EditorMode.WRITING },
            onPublish = { showPublishDialog = true },
            snackbarHostState = snackbarHostState,
            onPickCover = { coverPickerLauncher.launch(androidx.activity.result.PickVisualMediaRequest(androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia.ImageOnly)) },
            onPreviewReader = { showReaderPreview = true }
        )

    } else {
        ChapterEditorLayout(
            uiState = uiState,
            viewModel = viewModel,
            snackbarHostState = snackbarHostState,
            onBack = { descriptorMode = EditorMode.MANAGER },
            onSave = { viewModel.saveDraft() },
            onDiscard = { showDiscardDialog = true },
            onPublish = { showPublishDialog = true },
            onShowImageDialog = { showImageDialog = true },
            onShowLinkDialog = { showLinkDialog = true }
        )
    }
}

// --- Story Manager Layout (New) ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoryManagerLayout(
    uiState: com.ujereading.app.ui.viewmodel.EditorUiState,
    viewModel: EditorViewModel,
    onBack: () -> Unit,
    onOpenEditor: () -> Unit,
    onPublish: () -> Unit,
    snackbarHostState: SnackbarHostState,
    onPickCover: () -> Unit,
    onPreviewReader: () -> Unit
) {
    val context = LocalContext.current // Context for Toasts
    var selectedTabIndex by remember { mutableIntStateOf(1) } // Default to Table of Contents
    val tabs = listOf("Story Details", "Table of Contents")

    Scaffold(
        containerColor = BackgroundPaper,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        uiState.title.ifBlank { "Untitled Story" }, 
                        fontWeight = FontWeight.Bold,
                        maxLines = 1, 
                        overflow = TextOverflow.Ellipsis
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(onClick = onPublish) {
                        Text("Publish", color = PrimaryOrange, fontWeight = FontWeight.Bold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BackgroundPaper)
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            // Tabs
            TabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = BackgroundPaper,
                contentColor = PrimaryOrange,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                        color = PrimaryOrange
                    )
                }
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        text = { 
                            Text(
                                title, 
                                color = if (selectedTabIndex == index) PrimaryOrange else TextMuted,
                                fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Normal
                            ) 
                        }
                    )
                }
            }

            // Tab Content
            when (selectedTabIndex) {
                0 -> StoryDetailsTab(uiState, viewModel, context, onPickCover, onPreviewReader)
                1 -> TableOfContentsTab(
                    uiState = uiState, 
                    onOpenEditor = onOpenEditor, 
                    onDelete = { viewModel.deleteChapter() },
                    onNewChapter = { viewModel.createNewChapter(); onOpenEditor() },
                    onSelectChapter = { id -> viewModel.selectChapter(id); onOpenEditor() },
                    context = context
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoryDetailsTab(
    uiState: com.ujereading.app.ui.viewmodel.EditorUiState,
    viewModel: EditorViewModel,
    context: android.content.Context,
    onPickCover: () -> Unit,
    onPreviewReader: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Cover Image Upload - 16:9 Aspect Ratio
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .shadow(4.dp, RoundedCornerShape(12.dp))
                .clip(RoundedCornerShape(12.dp))
                .background(SurfaceHomeLight)
                .clickable { onPickCover() },
            contentAlignment = Alignment.Center
        ) {
            if (uiState.coverUrl.isNotEmpty()) {
                coil.compose.SubcomposeAsyncImage(
                    model = coil.request.ImageRequest.Builder(LocalContext.current)
                        .data(uiState.coverUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = "Cover Image",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    loading = {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = PrimaryOrange, modifier = Modifier.size(40.dp))
                        }
                    },
                    error = {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Icon(Icons.Outlined.BrokenImage, null, tint = Color.Red, modifier = Modifier.size(32.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Gagal memuat gambar", color = Color.Red, fontSize = 12.sp)
                        }
                    }
                )
            } else {
                 // Placeholder
                 Image(
                     painter = painterResource(id = R.drawable.img_book_cover_coffee),
                     contentDescription = null,
                     contentScale = ContentScale.Crop,
                     modifier = Modifier.fillMaxSize().alpha(0.3f)
                 )
            }
            
            // "Ganti Cover" Overlay
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
               Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        if (uiState.coverUrl.isEmpty()) Icons.Default.AddPhotoAlternate else Icons.Default.Edit, 
                        contentDescription = null, 
                        tint = Color.White, 
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        if (uiState.coverUrl.isEmpty()) "Upload Cover" else "Ganti Cover",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
               }
            }
        }

        // Story Title
        OutlinedTextField(
            value = uiState.title,
            onValueChange = { viewModel.updateTitle(it) },
            label = { Text("Story Title", color = TextMuted) },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PrimaryOrange,
                unfocusedBorderColor = Color.LightGray.copy(alpha = 0.5f),
                cursorColor = PrimaryOrange,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White
            ),
            shape = RoundedCornerShape(8.dp),
            textStyle = TextStyle(fontWeight = FontWeight.Bold, fontSize = 16.sp)
        )

        // Synopsis
        OutlinedTextField(
            value = uiState.synopsis,
            onValueChange = { viewModel.updateSynopsis(it) },
            label = { Text("Synopsis", color = TextMuted) },
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PrimaryOrange,
                unfocusedBorderColor = Color.LightGray.copy(alpha = 0.5f),
                cursorColor = PrimaryOrange,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White
            ),
            shape = RoundedCornerShape(8.dp),
            maxLines = 10,
            textStyle = TextStyle(fontSize = 14.sp, lineHeight = 22.sp)
        )
        
        Spacer(modifier = Modifier.weight(1f))
        
        // Preview Button
        Button(
            onClick = onPreviewReader,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.White, 
                contentColor = TextMain
            ),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f)),
            shape = RoundedCornerShape(25.dp),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
        ) {
            Icon(Icons.Outlined.Visibility, null, tint = TextMain)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Preview as Reader", fontWeight = FontWeight.SemiBold)
        }
        
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun TableOfContentsTab(
    uiState: com.ujereading.app.ui.viewmodel.EditorUiState,
    onOpenEditor: () -> Unit,
    onDelete: () -> Unit,
    onNewChapter: () -> Unit,
    onSelectChapter: (String) -> Unit,
    context: android.content.Context
) {
    val hasDraft = uiState.title.isNotBlank() || uiState.content.isNotBlank() || uiState.coverUrl.isNotBlank() || uiState.chapters.isNotEmpty()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 80.dp) // Bottom padding for FAB
    ) {
        item {
            // New Part Button
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { 
                        // Always allow new part (Unlimited)
                        onNewChapter()
                    },
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(8.dp)
            ) {
                 Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(SurfaceHomeLight, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Add, null, tint = PrimaryOrange)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Text("New Part", fontWeight = FontWeight.Bold, color = TextMain)
                    Spacer(modifier = Modifier.weight(1f))
                    // Tag for drafts limitation
                    // Removed limit text
                    /* if (hasDraft) {
                        Text("(Limit: 1)", fontSize = 12.sp, color = TextMuted)
                    } */
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // List of Chapters
        items(uiState.chapters.size) { index ->
            val chapter = uiState.chapters[index]
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .clickable { onSelectChapter(chapter.id) },
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Part ${chapter.chapterNumber}: ${chapter.title.ifBlank { "Untitled" }}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                           // Status logic can be refined for chapters if they have individual status
                            val statusText = when (uiState.draftStatus) {
                                is DraftStatus.New -> "New"
                                is DraftStatus.Unsaved -> "Unsaved"
                                is DraftStatus.Saving -> "Saving..."
                                is DraftStatus.Saved -> "Saved"
                            }
                            Text(statusText, fontSize = 12.sp, color = PrimaryOrange)
                            Spacer(modifier = Modifier.width(8.dp))
                             Text(
                                DateUtils.getRelativeTimeSpanString(chapter.updatedAt).toString(),
                                fontSize = 12.sp,
                                color = TextMuted
                            )
                        }
                    }
                    IconButton(onClick = { 
                        onSelectChapter(chapter.id) // Ensure selected
                        onDelete()
                    }) {
                         Icon(Icons.Default.Delete, contentDescription = "Hapus Part", tint = Color.Red)
                    }
                }
            }
        }
    }
}

// --- Chapter Editor Layout (Original + Adapted) ---

@Composable
fun ChapterEditorLayout(
    uiState: com.ujereading.app.ui.viewmodel.EditorUiState,
    viewModel: EditorViewModel,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onSave: () -> Unit,
    onDiscard: () -> Unit,
    onPublish: () -> Unit,
    onShowImageDialog: () -> Unit,
    onShowLinkDialog: () -> Unit
) {
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = BackgroundPaper,
        topBar = {
            EditorTopBar(
                onBack = {
                    if (uiState.title.isNotBlank() || uiState.content.isNotBlank()) {
                        viewModel.saveDraft()
                    }
                    onBack()
                },
                onSave = onSave,
                onPublish = onPublish,
                onDiscard = onDiscard,
                onPreview = { viewModel.togglePreviewMode() },
                isPreviewMode = uiState.isPreviewMode,
                draftStatus = uiState.draftStatus,
                isPublishing = uiState.isPublishing
            )
        },
        bottomBar = {
            AnimatedVisibility(
                visible = !uiState.isPreviewMode,
                enter = fadeIn() + slideInVertically { it },
                exit = fadeOut() + slideOutVertically { it }
            ) {
                WordCountBar(
                    wordCount = viewModel.getWordCount(),
                    charCount = viewModel.getCharacterCount()
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
        ) {
            // Sticky Format Bar
            AnimatedVisibility(
                visible = !uiState.isPreviewMode,
                enter = fadeIn() + slideInVertically(),
                exit = fadeOut() + slideOutVertically()
            ) {
                FormatBar(
                    isBold = uiState.isBold,
                    isItalic = uiState.isItalic,
                    isUnderline = uiState.isUnderline,
                    onBoldClick = { 
                        viewModel.toggleBold()
                        viewModel.updateContent(uiState.content + "**teks tebal**")
                    },
                    onItalicClick = { 
                        viewModel.toggleItalic()
                        viewModel.updateContent(uiState.content + "*teks miring*")
                    },
                    onUnderlineClick = { 
                        viewModel.toggleUnderline()
                        viewModel.updateContent(uiState.content + "<u>teks bergaris bawah</u>")
                    },
                    onImageClick = onShowImageDialog,
                    onLinkClick = onShowLinkDialog,
                    onHeading1Click = { viewModel.updateContent(uiState.content + "\n# ") },
                    onHeading2Click = { viewModel.updateContent(uiState.content + "\n## ") },
                    onHeading3Click = { viewModel.updateContent(uiState.content + "\n### ") },
                    onListClick = { viewModel.updateContent(uiState.content + "\n- ") },
                    onQuoteClick = { viewModel.updateContent(uiState.content + "\n> ") }
                )
            }
            
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 24.dp)
            ) {
                Spacer(modifier = Modifier.height(16.dp))
                
                DraftStatusIndicator(
                    status = uiState.draftStatus,
                    lastSavedAt = uiState.lastSavedAt
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                if (uiState.isPreviewMode) {
                    PreviewContent(uiState.title, uiState.content)
                } else {
                    // Edit Mode
                    BasicTextField(
                        value = uiState.currentChapterTitle,
                        onValueChange = { viewModel.updateChapterTitle(it) },
                        textStyle = TextStyle(
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextMain
                        ),
                        cursorBrush = SolidColor(PrimaryOrange),
                        modifier = Modifier.fillMaxWidth(),
                        decorationBox = { innerTextField ->
                            Box {
                                if (uiState.currentChapterTitle.isEmpty()) {
                                    Text(
                                        "Judul Bagian...",
                                        style = TextStyle(
                                            fontSize = 28.sp, 
                                            fontWeight = FontWeight.Bold, 
                                            color = PrimaryOrange.copy(alpha = 0.4f)
                                        )
                                    )
                                }
                                innerTextField()
                            }
                        }
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .width(60.dp)
                            .height(4.dp)
                            .shadow(2.dp, RoundedCornerShape(2.dp))
                            .background(
                                brush = Brush.horizontalGradient(
                                    listOf(PrimaryOrange, Color(0xFFFF9800))
                                ),
                                shape = RoundedCornerShape(2.dp)
                            )
                    )
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    BasicTextField(
                        value = uiState.content,
                        onValueChange = { viewModel.updateContent(it) },
                        textStyle = TextStyle(
                            fontSize = 18.sp,
                            color = TextMain,
                            lineHeight = 28.sp
                        ),
                        cursorBrush = SolidColor(PrimaryOrange),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 300.dp),
                        decorationBox = { innerTextField ->
                            Box {
                                if (uiState.content.isEmpty()) {
                                    Text(
                                        "Mulai menulis cerita Anda di sini...",
                                        style = TextStyle(
                                            fontSize = 18.sp, 
                                            color = Color.Gray.copy(alpha = 0.5f), 
                                            lineHeight = 28.sp
                                        )
                                    )
                                }
                                innerTextField()
                            }
                        }
                    )
                }
            }
        }
    }
}

// Reuse existing helpers (Dialogs, Bars)

@Composable
fun DuplicateDiscardDialog(title: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFEF4444)) },
        title = { Text("Hapus Draft?", fontWeight = FontWeight.Bold) },
        text = { 
            Text(
                "Draft \"${title.ifBlank { "Tanpa Judul" }}\" akan dihapus permanen.",
                color = TextMuted
            ) 
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
            ) { Text("Hapus", fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal", color = TextMain) } },
        containerColor = BackgroundPaper
    )
}

@Composable
fun DuplicatePublishDialog(uiState: com.ujereading.app.ui.viewmodel.EditorUiState, viewModel: EditorViewModel, onDismiss: () -> Unit) {
     AlertDialog(
            onDismissRequest = onDismiss,
            title = { 
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Publish, contentDescription = null, tint = PrimaryOrange)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Publikasikan Karya", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SurfaceHomeLight),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Article, contentDescription = null, tint = PrimaryOrange)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Judul", fontSize = 11.sp, color = TextMuted)
                                Text(
                                    uiState.title.ifBlank { "Tanpa Judul" }, 
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    Text(
                        "Karya Anda akan direview sebelum dipublikasikan.",
                        fontSize = 12.sp,
                        color = TextMuted,
                        textAlign = TextAlign.Center
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.publish(); onDismiss() },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                    enabled = !uiState.isPublishing && uiState.title.isNotBlank() && uiState.content.isNotBlank()
                ) {
                    Text("Publikasikan", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = { TextButton(onClick = onDismiss) { Text("Batal", color = TextMain) } },
            containerColor = BackgroundPaper
        )
}

@Composable
fun DuplicateImageDialog(onInsert: (String) -> Unit, onDismiss: () -> Unit) {
    var imageUrl by remember { mutableStateOf("") }
    var altText by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Sisipkan Gambar") },
        text = {
             Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = imageUrl, onValueChange = { imageUrl = it }, label = { Text("URL Gambar") })
                OutlinedTextField(value = altText, onValueChange = { altText = it }, label = { Text("Deskripsi") })
            }
        },
        confirmButton = {
            Button(onClick = { onInsert("\n![${altText}](${imageUrl})\n"); onDismiss() }) { Text("Sisipkan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@Composable
fun DuplicateLinkDialog(onInsert: (String) -> Unit, onDismiss: () -> Unit) {
    var linkUrl by remember { mutableStateOf("") }
    var linkText by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Sisipkan Link") },
        text = {
             Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = linkText, onValueChange = { linkText = it }, label = { Text("Teks Link") })
                OutlinedTextField(value = linkUrl, onValueChange = { linkUrl = it }, label = { Text("URL Link") })
            }
        },
        confirmButton = {
            Button(onClick = { onInsert(" [${linkText}](${linkUrl}) "); onDismiss() }) { Text("Sisipkan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@Composable
private fun EditorTopBar(
    onBack: () -> Unit,
    onSave: () -> Unit,
    onPublish: () -> Unit,
    onDiscard: () -> Unit,
    onPreview: () -> Unit,
    isPreviewMode: Boolean,
    draftStatus: DraftStatus,
    isPublishing: Boolean
) {
    var showMenu by remember { mutableStateOf(false) }
    
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .statusBarsPadding(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Kembali", tint = TextMain)
            }
            
            Text(
                if (isPreviewMode) "Preview" else "Part Editor", // Renamed to Part Editor
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = TextMain
            )
            
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(onClick = onPreview) {
                    Icon(
                        if (isPreviewMode) Icons.Default.Edit else Icons.Default.Visibility,
                        contentDescription = if (isPreviewMode) "Edit" else "Preview",
                        tint = if (isPreviewMode) PrimaryOrange else TextMain
                    )
                }
                
                Button(
                    onClick = onSave, // Changed from Publish to Save here as generic action
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                    modifier = Modifier.height(36.dp),
                    enabled = true
                ) {
                    Text("Save", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                
                Box {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Lainnya", tint = TextMain)
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Publish Part") }, // Publish is now in menu for part
                            onClick = { showMenu = false; onPublish() },
                            leadingIcon = { Icon(Icons.Default.Publish, null) }
                        )
                        DropdownMenuItem(
                            text = { Text("Hapus Draft", color = Color.Red) },
                            onClick = { showMenu = false; onDiscard() },
                            leadingIcon = { Icon(Icons.Default.Delete, null, tint = Color.Red) }
                        )
                    }
                }
            }
        }
        HorizontalDivider(color = Color.Black.copy(alpha = 0.05f))
    }
}

// Copy-paste of other helper components (DraftStatusIndicator, FormatBar, WordCountBar, etc.)
// ... (I will include them for completeness in the task execution)

@Composable
private fun DraftStatusIndicator(status: DraftStatus, lastSavedAt: Long?) {
    // ... logic same as before ...
    val infiniteTransition = rememberInfiniteTransition(label = "saving")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(animation = tween(1000, easing = LinearEasing), repeatMode = RepeatMode.Restart), label = "rotation"
    )
    val savedCheckScale = remember { Animatable(0f) }
    LaunchedEffect(status) {
        if (status is DraftStatus.Saved) savedCheckScale.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = 400f)) else savedCheckScale.snapTo(0f)
    }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(modifier = Modifier.background(
            when (status) {
                is DraftStatus.New -> Color(0xFFE3F2FD)
                is DraftStatus.Unsaved -> Color(0xFFFFF3E0)
                is DraftStatus.Saving -> Color(0xFFF5F5F5)
                is DraftStatus.Saved -> Color(0xFFE8F5E9)
            }, RoundedCornerShape(6.dp)).padding(horizontal = 8.dp, vertical = 4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val (icon, text, color) = when (status) {
                    is DraftStatus.New -> Triple(Icons.Outlined.FiberNew, "Draft baru", Color(0xFF1976D2))
                    is DraftStatus.Unsaved -> Triple(Icons.Outlined.EditNote, "Belum disimpan", Color(0xFFFF9800))
                    is DraftStatus.Saving -> Triple(Icons.Outlined.Sync, "Menyimpan...", Color.Gray)
                    is DraftStatus.Saved -> Triple(Icons.Outlined.CheckCircle, "Tersimpan", Color(0xFF22C55E))
                }
                Icon(icon, null, tint = color, modifier = Modifier.size(14.dp).then(if (status is DraftStatus.Saving) Modifier.rotate(rotation) else Modifier).then(
                    if (status is DraftStatus.Saved) Modifier.graphicsLayer { scaleX = savedCheckScale.value; scaleY = savedCheckScale.value } else Modifier
                ))
                Text(text, fontSize = 11.sp, color = color, fontWeight = FontWeight.Medium)
            }
        }
        if (status is DraftStatus.Saved && lastSavedAt != null) {
            Text(DateUtils.getRelativeTimeSpanString(lastSavedAt, System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS).toString(), fontSize = 11.sp, color = Color.Gray)
        }
    }
}

@Composable
private fun FormatBar(
    isBold: Boolean, isItalic: Boolean, isUnderline: Boolean,
    onBoldClick: () -> Unit, onItalicClick: () -> Unit, onUnderlineClick: () -> Unit,
    onImageClick: () -> Unit, onLinkClick: () -> Unit,
    onHeading1Click: () -> Unit, onHeading2Click: () -> Unit, onHeading3Click: () -> Unit,
    onListClick: () -> Unit, onQuoteClick: () -> Unit
) {
    Surface(modifier = Modifier.fillMaxWidth(), color = BackgroundPaper, shadowElevation = 2.dp) {
        Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            FormatButton(Icons.Default.FormatBold, "Tebal", isBold, onBoldClick)
            FormatButton(Icons.Default.FormatItalic, "Miring", isItalic, onItalicClick)
            FormatButton(Icons.Default.FormatUnderlined, "Garis Bawah", isUnderline, onUnderlineClick)
            Box(modifier = Modifier.width(1.dp).height(24.dp).background(Color.Gray.copy(alpha = 0.2f)))
            FormatButtonText("H1", "Heading 1", false, onHeading1Click)
            FormatButtonText("H2", "Heading 2", false, onHeading2Click)
            FormatButtonText("H3", "Heading 3", false, onHeading3Click)
            Box(modifier = Modifier.width(1.dp).height(24.dp).background(Color.Gray.copy(alpha = 0.2f)))
            FormatButton(Icons.Default.AddPhotoAlternate, "Tambah Gambar", false, onImageClick)
            FormatButton(Icons.Default.Link, "Sisipkan Link", false, onLinkClick)
            Box(modifier = Modifier.width(1.dp).height(24.dp).background(Color.Gray.copy(alpha = 0.2f)))
            FormatButton(Icons.Default.FormatListBulleted, "Daftar", false, onListClick)
            FormatButton(Icons.Default.FormatQuote, "Kutipan", false, onQuoteClick)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FormatButton(icon: ImageVector, tooltip: String, selected: Boolean, onClick: () -> Unit) {
    TooltipBox(positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(), tooltip = { PlainTooltip { Text(tooltip) } }, state = rememberTooltipState()) {
        Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(if (selected) PrimaryOrange else SurfaceHomeLight).border(1.dp, if (selected) Color.Transparent else Color.LightGray.copy(alpha = 0.3f), RoundedCornerShape(10.dp)).clickable { onClick() }, contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = tooltip, tint = if (selected) Color.White else TextMuted, modifier = Modifier.size(20.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FormatButtonText(text: String, tooltip: String, selected: Boolean, onClick: () -> Unit) {
    TooltipBox(positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(), tooltip = { PlainTooltip { Text(tooltip) } }, state = rememberTooltipState()) {
        Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(if (selected) PrimaryOrange else SurfaceHomeLight).border(1.dp, if (selected) Color.Transparent else Color.LightGray.copy(alpha = 0.3f), RoundedCornerShape(10.dp)).clickable { onClick() }, contentAlignment = Alignment.Center) {
            Text(text, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = if (selected) Color.White else TextMuted)
        }
    }
}

@Composable
private fun WordCountBar(wordCount: Int, charCount: Int) {
    Row(modifier = Modifier.fillMaxWidth().background(SurfaceHomeLight, RoundedCornerShape(16.dp)).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Outlined.Info, null, tint = PrimaryOrange, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text("$wordCount kata • $charCount karakter", fontSize = 12.sp, color = TextMuted)
    }
}

@Composable
fun PreviewContent(title: String, content: String) {
    // Placeholder for Markdown preview (Using Text for now)
    Column {
        Text(title, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextMain)
        Spacer(modifier = Modifier.height(16.dp))
        Text(content, fontSize = 16.sp, color = TextMain)
    }
}

@Composable
fun PartMenu(onEdit: () -> Unit, onPreview: () -> Unit, onDelete: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        IconButton(onClick = { expanded = true }) {
            Icon(Icons.Default.MoreVert, contentDescription = "More Options", tint = TextMuted)
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuItem(
                text = { Text("Edit Part") },
                onClick = { expanded = false; onEdit() },
                leadingIcon = { Icon(Icons.Default.Edit, null) }
            )
            DropdownMenuItem(
                text = { Text("Preview") },
                onClick = { expanded = false; onPreview() },
                leadingIcon = { Icon(Icons.Outlined.Visibility, null) }
            )
            HorizontalDivider()
            DropdownMenuItem(
                text = { Text("Delete Part", color = Color.Red) },
                onClick = { expanded = false; onDelete() },
                leadingIcon = { Icon(Icons.Default.Delete, null, tint = Color.Red) }
            )
        }
    }
}

@Composable
fun StoryPreviewDialog(uiState: com.ujereading.app.ui.viewmodel.EditorUiState, onDismiss: () -> Unit) {
    val scrollState = rememberScrollState()
    
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = BackgroundPaper,
            modifier = Modifier.fillMaxSize().padding(vertical = 24.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Reader Preview", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, null)
                    }
                }
                HorizontalDivider()
                
                // Content
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(scrollState)
                        .padding(24.dp)
                ) {
                    if (uiState.coverUrl.isNotEmpty()) {
                        coil.compose.AsyncImage(
                            model = uiState.coverUrl,
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                    
                    Text(
                        uiState.title.ifBlank { "Untitled Story" },
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        "by You",
                        fontSize = 14.sp,
                        color = TextMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                     Text(
                        uiState.content.ifBlank { "No content yet." },
                        fontSize = 16.sp,
                        lineHeight = 26.sp,
                        color = TextMain
                    )
                }
            }
        }
    }
}
