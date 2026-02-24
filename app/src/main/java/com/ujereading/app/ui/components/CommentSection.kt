package com.ujereading.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.ujereading.app.R
import com.ujereading.app.data.model.Comment
import com.ujereading.app.data.repository.SocialRepository
import com.ujereading.app.ui.theme.PrimaryOrange
import com.ujereading.app.ui.theme.TextMain
import com.ujereading.app.ui.theme.TextMuted
import kotlinx.coroutines.launch

@Composable
fun CommentSection(
    comments: List<Comment>,
    isLoading: Boolean,
    onPostComment: (String) -> Unit,
    onDeleteComment: (String) -> Unit,
    isPosting: Boolean = false
) {
    var newCommentText by remember { mutableStateOf("") }
    
    Column(modifier = Modifier.fillMaxWidth().padding(24.dp)) {
        Text(
            "Komentar (${comments.size})",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = TextMain)
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Input Area
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = newCommentText,
                onValueChange = { newCommentText = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Tulis komentar...", fontSize = 14.sp) },
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryOrange,
                    unfocusedBorderColor = Color.LightGray
                ),
                maxLines = 3
            )
            
            Spacer(modifier = Modifier.width(8.dp))
            
            IconButton(
                onClick = {
                    if (newCommentText.isNotBlank()) {
                        onPostComment(newCommentText)
                        newCommentText = "" // Clear input on send (optimistic)
                    }
                },
                enabled = newCommentText.isNotBlank() && !isPosting,
                modifier = Modifier
                    .size(48.dp)
                    .background(if (newCommentText.isNotBlank()) PrimaryOrange else Color.LightGray, CircleShape)
            ) {
                 if (isPosting) {
                     CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                 } else {
                     Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White)
                 }
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        if (isLoading) {
            Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PrimaryOrange)
            }
        } else if (comments.isEmpty()) {
             Text("Belum ada komentar. Jadilah yang pertama!", color = TextMuted, fontSize = 14.sp, modifier = Modifier.fillMaxWidth().wrapContentWidth(Alignment.CenterHorizontally))
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                comments.forEach { comment ->
                    CommentItem(comment = comment, onDelete = { onDeleteComment(comment.id) })
                }
            }
        }
    }
}

@Composable
fun CommentItem(comment: Comment, onDelete: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth()) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(comment.userAvatar ?: "https://ui-avatars.com/api/?name=${comment.userName}&background=random")
                .crossfade(true)
                .build(),
            contentDescription = null,
            modifier = Modifier.size(40.dp).clip(CircleShape).background(Color.LightGray),
            contentScale = ContentScale.Crop
        )
        
        Spacer(modifier = Modifier.width(12.dp))
        
        Column(modifier = Modifier.weight(1f)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                 Text(comment.userName, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextMain)
                 Text(comment.createdAt, fontSize = 10.sp, color = TextMuted)
            }
            Text(comment.content, fontSize = 14.sp, color = TextMain.copy(alpha = 0.8f), lineHeight = 20.sp)
        }
    }
}
