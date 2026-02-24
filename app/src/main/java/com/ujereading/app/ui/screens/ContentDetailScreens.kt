package com.ujereading.app.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ujereading.app.R
import com.ujereading.app.ui.theme.*

// Reuse ReaderScreen logic for Article Detail, but maybe with a slightly different setup if needed.
// For now, we will create a wrapper if specific detail page is needed before reading, 
// OR just assume "Article Detail" IS the reader.
// Based on standard apps (Medium etc), clicking an article goes to reader.
// So we will use ReaderScreen with type="article" for the "Article Detail".

@Composable
fun ArticleDetailScreen(navController: NavController) {
    ReaderScreen(navController, type = "article")
}

@Composable
fun SerialDetailScreen(navController: NavController) {
    // Similar to Book Detail but emphasizing Episodes
    BookDetailScreen(navController) 
    // For prototype speed, we reuse BookDetail. In real app, "Daftar Isi" would be "Episodes".
}

@Composable
fun PostDetailScreen(navController: NavController) {
    // Mimbar Karya Detail - Focus on the Image/Quote
    Scaffold(
        containerColor = Color.Black,
        topBar = {
             Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .statusBarsPadding(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                }
                IconButton(onClick = { /* More */ }) {
                    Icon(Icons.Default.MoreVert, contentDescription = "More", tint = Color.White)
                }
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            // Full Screen Image
             Image(
                painter = painterResource(id = R.drawable.img_series_banner),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize().align(Alignment.Center)
            )
            
            // Overlay Info (Bottom)
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.6f))
                    .padding(16.dp)
            ) {
                 Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(Color.LightGray)) {
                        Image(
                            painter = painterResource(id = R.drawable.img_avatar_placeholder),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Column {
                        Text("Budi S.", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
                        Text("Follow", fontSize = 12.sp, color = PrimaryOrange, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                     "\"Coffee is the prose of the morning, tea is the poetry of the evening.\"",
                     color = Color.White,
                     fontSize = 18.sp,
                     fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                )
                 Spacer(modifier = Modifier.height(24.dp))
                 
                  // Actions
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                             Icon(Icons.Default.FavoriteBorder, contentDescription = null, tint = Color.White)
                             Text("124", color = Color.White, fontSize = 10.sp)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                             Icon(Icons.Default.ChatBubbleOutline, contentDescription = null, tint = Color.White)
                             Text("12", color = Color.White, fontSize = 10.sp)
                        }
                        Icon(Icons.Default.Send, contentDescription = null, tint = Color.White)
                    }
                    
                    Icon(Icons.Default.BookmarkBorder, contentDescription = null, tint = Color.White)
                }
            }
        }
    }
}
