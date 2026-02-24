package com.ujereading.app.ui.screens

import android.text.format.DateUtils
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Update
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.ujereading.app.data.local.DraftEntity
import com.ujereading.app.ui.theme.*
import com.ujereading.app.ui.viewmodel.CreatorViewModel
import com.ujereading.app.ui.viewmodel.PublishedWork

@Composable
fun MyWritingsScreen(navController: NavController) {
    val viewModel: CreatorViewModel = hiltViewModel()
    val drafts by viewModel.drafts.collectAsState()
    val publishedWorks by viewModel.publishedWorks.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }
    
    Scaffold(
        containerColor = BackgroundPaper,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BackgroundPaper)
                    .statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { navController.popBackStack() },
                        modifier = Modifier
                            .size(40.dp)
                            .background(Color.Black.copy(alpha = 0.05f), CircleShape)
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextMain)
                    }
                    
                    Text(
                        "Karya Saya",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextMain)
                    )
                    
                    IconButton(
                        onClick = { navController.navigate("editor") },
                        modifier = Modifier
                            .size(40.dp)
                            .background(PrimaryOrange.copy(alpha = 0.1f), CircleShape)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "New", tint = PrimaryOrange)
                    }
                }
                
                // Tabs
                Row(modifier = Modifier.padding(horizontal = 16.dp)) {
                    TabButton(
                        text = "Draf (${drafts.size})", 
                        isSelected = selectedTab == 0, 
                        onClick = { selectedTab = 0 },
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    TabButton(
                        text = "Terbit (${publishedWorks.size})", 
                        isSelected = selectedTab == 1, 
                        onClick = { selectedTab = 1 },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (selectedTab == 0) {
                // Drafts
                if (drafts.isEmpty()) {
                    item {
                        MyWritingsEmptyStateCard(
                            icon = Icons.Outlined.EditNote,
                            title = "Belum ada draft",
                            subtitle = "Mulai menulis karya pertamamu!"
                        )
                    }
                } else {
                    items(drafts) { draft ->
                        DraftItem(
                            draft = draft,
                            onClick = { navController.navigate("editor?draftId=${draft.id}") },
                            onDelete = { viewModel.deleteDraft(draft.id) }
                        )
                    }
                }
            } else {
                // Published
                if (publishedWorks.isEmpty()) {
                    item {
                        MyWritingsEmptyStateCard(
                            icon = Icons.Outlined.Public,
                            title = "Belum ada karya terbit",
                            subtitle = "Publikasikan draftmu agar muncul di sini!"
                        )
                    }
                } else {
                    items(publishedWorks) { work ->
                        PublishedWorkItem(
                            work = work,
                            onClick = { navController.navigate("editor?workId=${work.id}") }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TabButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(40.dp)
            .clip(RoundedCornerShape(50))
            .background(if (isSelected) PrimaryOrange else Color.Black.copy(alpha = 0.05f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = if (isSelected) Color.White else TextMuted
        )
    }
}

@Composable
private fun MyWritingsEmptyStateCard(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceHomeLight),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = Color.Gray,
                modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(title, fontWeight = FontWeight.Bold, color = TextMuted)
            Text(subtitle, fontSize = 13.sp, color = TextMuted)
        }
    }
}

@Composable
private fun DraftItem(
    draft: DraftEntity,
    onClick: () -> Unit,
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
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(12.dp))
            .border(1.dp, Color.Black.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(Color(0xFFFFF3E0), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.EditNote, contentDescription = null, tint = PrimaryOrange)
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                draft.title.ifBlank { "Tanpa Judul" }, 
                fontWeight = FontWeight.Bold, 
                color = TextMain,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Update, contentDescription = null, tint = TextMuted, modifier = Modifier.size(12.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    DateUtils.getRelativeTimeSpanString(
                        draft.updatedAt,
                        System.currentTimeMillis(),
                        DateUtils.MINUTE_IN_MILLIS
                    ).toString(),
                    fontSize = 12.sp, 
                    color = TextMuted
                )
            }
        }
        IconButton(onClick = { showDeleteConfirm = true }) {
            Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = Color.Gray)
        }
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextMuted)
    }
}

@Composable
private fun PublishedWorkItem(
    work: PublishedWork,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(12.dp))
            .border(1.dp, Color.Black.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(12.dp)
    ) {
        Box(
            modifier = Modifier
                .width(60.dp)
                .height(80.dp)
                .background(Color.Gray.copy(alpha = 0.1f), RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Book, contentDescription = null, tint = Color.Gray)
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        work.title, 
                        fontWeight = FontWeight.Bold, 
                        color = TextMain, 
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text("${work.totalChapters} chapter", fontSize = 12.sp, color = TextMuted)
                }
                Surface(
                    color = if (work.totalChapters > 0) Color(0xFF22C55E).copy(alpha = 0.1f) else Color.Gray.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        if (work.totalChapters > 0) "ONGOING" else "NEW",
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (work.totalChapters > 0) Color(0xFF22C55E) else Color.Gray
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text("${work.totalReaders} views", fontSize = 11.sp, color = TextMuted)
        }
    }
}
