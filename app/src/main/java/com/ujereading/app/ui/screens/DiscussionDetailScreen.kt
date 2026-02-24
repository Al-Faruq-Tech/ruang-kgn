package com.ujereading.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Reply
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.ujereading.app.ui.theme.*
import com.ujereading.app.ui.viewmodel.DiscussionViewModel
import com.ujereading.app.data.network.ThreadUser
// import com.ujereading.app.ui.viewmodel.DiscussionDetailUiState // Removed

/**
 * DiscussionDetailScreen - Thread detail with reactions and replies
 * Based on design mockup /tmp/designs/4/screen.png
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscussionDetailScreen(
    navController: NavController,
    threadId: Int
) {
    val viewModel: DiscussionViewModel = hiltViewModel()
    val threadState by viewModel.threadState.collectAsState()
    var replyText by remember { mutableStateOf("") }
    var showReportDialog by remember { mutableStateOf<Int?>(null) }
    
    LaunchedEffect(threadId) {
        viewModel.loadThread(threadId)
    }
    
    Scaffold(
        containerColor = Color(0xFF2C1F17),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Detail Diskusi",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                },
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
                    IconButton(onClick = { /* Bookmark */ }) {
                        Icon(
                            Icons.Outlined.BookmarkBorder,
                            contentDescription = "Simpan",
                            tint = Color.White
                        )
                    }
                    IconButton(onClick = { showReportDialog = threadId }) {
                        Icon(
                            Icons.Outlined.MoreVert,
                            contentDescription = "Menu",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF2C1F17)
                )
            )
        },
        bottomBar = {
            // Reply input
            Surface(
                color = Color(0xFF3D2E24),
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                        .navigationBarsPadding(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { /* Attach */ }) {
                        Icon(
                            Icons.Outlined.AttachFile,
                            contentDescription = "Lampiran",
                            tint = HighlightLatte
                        )
                    }
                    
                    OutlinedTextField(
                        value = replyText,
                        onValueChange = { replyText = it },
                        placeholder = {
                            Text(
                                "Tulis balasan...",
                                color = Color.White.copy(alpha = 0.4f)
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp, max = 120.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = HighlightLatte,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                            cursorColor = HighlightLatte
                        ),
                        shape = RoundedCornerShape(24.dp),
                        maxLines = 4
                    )
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    IconButton(
                        onClick = {
                            if (replyText.isNotBlank()) {
                                viewModel.reply(threadId, replyText)
                                replyText = ""
                            }
                        },
                        enabled = replyText.isNotBlank()
                    ) {
                        Icon(
                            Icons.Filled.Send,
                            contentDescription = "Kirim",
                            tint = if (replyText.isNotBlank()) HighlightLatte else Color.White.copy(alpha = 0.3f)
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        if (threadState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = HighlightLatte)
            }
        } else if (threadState.error != null) {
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
                    Text(threadState.error ?: "Unknown Error", color = Color.White)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { viewModel.loadThread(threadId) },
                        colors = ButtonDefaults.buttonColors(containerColor = HighlightLatte)
                    ) {
                        Text("Coba Lagi")
                    }
                }
            }
        } else {
            val thread = threadState.thread
            if (thread != null) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .verticalScroll(rememberScrollState())
                ) {
                    // Main Thread Card
                    ThreadCard(
                        authorId = thread.user.id,
                        authorName = thread.user.name,
                        authorRole = "", // data not in ThreadDetail yet
                        authorAvatar = thread.user.avatarUrl,
                        createdAt = thread.createdAt,
                        title = thread.title,
                        content = thread.content,
                        reactions = emptyList(), // TODO: Adapt reactions from Map<String, String> if needed,
                        onReaction = { emoji -> viewModel.react("thread", threadId, emoji) },
                        onAuthorClick = { id -> navController.navigate("user_profile/$id") }
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Replies Section
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "BALASAN",
                            color = Color.White.copy(alpha = 0.5f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            color = Color.White.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                "${threadState.replies.size}",
                                color = Color.White.copy(alpha = 0.6f),
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Reply Cards
                    threadState.replies.forEach { reply ->
                        ReplyCard(
                            authorName = reply.user.name,
                            authorAvatar = reply.user.avatarUrl,
                            createdAt = reply.createdAt,
                            content = reply.content,
                            isBestAnswer = reply.isSolution,
                            nestedReplies = reply.children?.map { child ->
                                NestedReply(
                                    child.id, 
                                    child.user.name, 
                                    child.user.avatarUrl, 
                                    child.createdAt, 
                                    child.content
                                )
                            } ?: emptyList(),
                            onReply = { viewModel.reply(threadId, "@${reply.user.name} ", reply.id) },
                            onReport = { showReportDialog = reply.id },
                            authorId = reply.user.id,
                            onAuthorClick = { id -> navController.navigate("user_profile/$id") }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    
                    if (threadState.replies.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    Icons.Outlined.Forum,
                                    contentDescription = null,
                                    tint = Color.White.copy(alpha = 0.3f),
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    "Belum ada balasan",
                                    color = Color.White.copy(alpha = 0.5f)
                                )
                                Text(
                                    "Jadilah yang pertama menjawab!",
                                    color = Color.White.copy(alpha = 0.3f),
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(100.dp))
                }
            }
        }
    }
    
    // Report Dialog (same as before)
    if (showReportDialog != null) {
        ReportDialog(
            onDismiss = { showReportDialog = null },
            onReport = { reason ->
                // viewModel.reportContent(showReportDialog!!, reason) // TODO: Implement in VM
                showReportDialog = null
            }
        )
    }
}

@Composable
private fun ThreadCard(
    authorName: String,
    authorRole: String,
    authorAvatar: String?,
    createdAt: String,
    title: String,
    content: String,
    reactions: List<ReactionCount>,
    onReaction: (String) -> Unit,
    authorId: Int,
    onAuthorClick: (Int) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF3D2E24)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Author info
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(HighlightLatte.copy(alpha = 0.2f), CircleShape)
                        .clickable { onAuthorClick(authorId) },
                    contentAlignment = Alignment.Center
                ) {
                    if (authorAvatar != null) {
                        AsyncImage(
                            model = authorAvatar,
                            contentDescription = authorName,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = null,
                            tint = HighlightLatte,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.width(12.dp))
                
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        authorName,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    if (authorRole.isNotEmpty()) {
                        Text(
                            authorRole,
                            color = HighlightLatte,
                            fontSize = 12.sp
                        )
                    }
                }
                
                Text(
                    createdAt,
                    color = Color.White.copy(alpha = 0.4f),
                    fontSize = 12.sp
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Title
            Text(
                title,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                lineHeight = 24.sp
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Content
            Text(
                content,
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 15.sp,
                lineHeight = 24.sp
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Reactions bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                reactions.forEach { reaction ->
                    ReactionChip(
                        emoji = reaction.emoji,
                        count = reaction.count,
                        isSelected = reaction.isUserReacted,
                        onClick = { onReaction(reaction.emoji) }
                    )
                }
                
                // Add reaction button
                Surface(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { /* Show emoji picker */ },
                    color = Color.White.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Outlined.AddReaction,
                            contentDescription = "Tambah reaksi",
                            tint = Color.White.copy(alpha = 0.5f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

data class ReactionCount(
    val emoji: String,
    val count: Int,
    val isUserReacted: Boolean = false
)

@Composable
private fun ReactionChip(
    emoji: String,
    count: Int,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() },
        color = if (isSelected) HighlightLatte.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.1f),
        shape = RoundedCornerShape(12.dp),
        border = if (isSelected) androidx.compose.foundation.BorderStroke(1.dp, HighlightLatte) else null
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(emoji, fontSize = 16.sp)
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                count.toString(),
                color = if (isSelected) HighlightLatte else Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun ReplyCard(
    authorName: String,
    authorAvatar: String?,
    createdAt: String,
    content: String,
    isBestAnswer: Boolean = false,
    nestedReplies: List<NestedReply> = emptyList(),
    onReply: () -> Unit,
    onReport: () -> Unit,
    authorId: Int,
    onAuthorClick: (Int) -> Unit
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF3D2E24)
            )
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                // Best answer badge
                if (isBestAnswer) {
                    Surface(
                        color = Color(0xFF4CAF50).copy(alpha = 0.2f),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = Color(0xFF4CAF50),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                "JAWABAN TERBAIK",
                                color = Color(0xFF4CAF50),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
                
                // Author row
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(HighlightLatte.copy(alpha = 0.2f), CircleShape)
                            .clickable { onAuthorClick(authorId) },
                        contentAlignment = Alignment.Center
                    ) {
                        if (authorAvatar != null) {
                            AsyncImage(
                                model = authorAvatar,
                                contentDescription = authorName,
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Icon(
                                Icons.Default.Person,
                                contentDescription = null,
                                tint = HighlightLatte,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.width(10.dp))
                    
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            authorName,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            createdAt,
                            color = Color.White.copy(alpha = 0.4f),
                            fontSize = 11.sp
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(10.dp))
                
                // Content
                Text(
                    content,
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 14.sp,
                    lineHeight = 22.sp
                )
                
                Spacer(modifier = Modifier.height(10.dp))
                
                // Actions
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.clickable { onReply() },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.Reply,
                            contentDescription = "Balas",
                            tint = Color.White.copy(alpha = 0.5f),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            "Balas",
                            color = Color.White.copy(alpha = 0.5f),
                            fontSize = 12.sp
                        )
                    }
                    
                    Row(
                        modifier = Modifier.clickable { onReport() },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Outlined.Flag,
                            contentDescription = "Laporkan",
                            tint = Color.White.copy(alpha = 0.5f),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            "Laporkan",
                            color = Color.White.copy(alpha = 0.5f),
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
        
        // Nested replies
        if (nestedReplies.isNotEmpty()) {
            Column(modifier = Modifier.padding(start = 24.dp, top = 8.dp)) {
                nestedReplies.forEach { nested ->
                    NestedReplyCard(
                        authorName = nested.authorName,
                        authorAvatar = nested.authorAvatar,
                        createdAt = nested.createdAt,
                        content = nested.content
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }
    }
}

data class NestedReply(
    val id: Int,
    val authorName: String,
    val authorAvatar: String?,
    val createdAt: String,
    val content: String
)

@Composable
private fun NestedReplyCard(
    authorName: String,
    authorAvatar: String?,
    createdAt: String,
    content: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF352A22), RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .background(HighlightLatte.copy(alpha = 0.15f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (authorAvatar != null) {
                AsyncImage(
                    model = authorAvatar,
                    contentDescription = authorName,
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                Icon(
                    Icons.Default.Person,
                    contentDescription = null,
                    tint = HighlightLatte,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        
        Spacer(modifier = Modifier.width(10.dp))
        
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    authorName,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    createdAt,
                    color = Color.White.copy(alpha = 0.4f),
                    fontSize = 11.sp
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                content,
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 13.sp,
                lineHeight = 19.sp
            )
        }
    }
}

@Composable
private fun ReportDialog(
    onDismiss: () -> Unit,
    onReport: (String) -> Unit
) {
    var selectedReason by remember { mutableStateOf<String?>(null) }
    
    val reasons = listOf(
        "Spam atau Iklan",
        "Konten Tidak Pantas",
        "Pelanggaran Hak Cipta",
        "Pelecehan atau Bullying",
        "Informasi Palsu",
        "Lainnya"
    )
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Laporkan Konten",
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        },
        text = {
            Column {
                Text(
                    "Pilih alasan laporan:",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                
                reasons.forEach { reason ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { selectedReason = reason }
                            .background(
                                if (selectedReason == reason) HighlightLatte.copy(alpha = 0.2f) 
                                else Color.Transparent
                            )
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedReason == reason,
                            onClick = { selectedReason = reason },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = HighlightLatte,
                                unselectedColor = Color.White.copy(alpha = 0.5f)
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            reason,
                            color = Color.White,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { selectedReason?.let { onReport(it) } },
                enabled = selectedReason != null,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Red,
                    disabledContainerColor = Color.Gray
                )
            ) {
                Text("Laporkan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = Color.White.copy(alpha = 0.7f))
            }
        },
        containerColor = Color(0xFF3D2E24),
        shape = RoundedCornerShape(20.dp)
    )
}
