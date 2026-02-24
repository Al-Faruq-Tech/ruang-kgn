package com.ujereading.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.shadow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ujereading.app.data.model.Book
import com.ujereading.app.data.model.BookApiItem
import com.ujereading.app.data.network.ApiClient
import com.ujereading.app.ui.components.UJEBottomNavigation
import com.ujereading.app.ui.theme.*
import kotlinx.coroutines.launch
import coil.compose.AsyncImage
import coil.request.ImageRequest
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.draw.clip
import com.ujereading.app.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(navController: NavController) {
    val viewModel: com.ujereading.app.ui.viewmodel.SearchViewModel = androidx.hilt.navigation.compose.hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()
    val recentSearches by viewModel.recentSearches.collectAsState(initial = emptyList())
    
    var query by remember { mutableStateOf("") }
    var active by remember { mutableStateOf(false) }
    
    // Islamic categories for chips
    val categories = listOf("Semua", "Keagamaan", "Pendidikan", "Best Practice Guru", "Antologi", "Kisah Inspiratif")
    var selectedCategory by remember { mutableStateOf("Semua") }

    // Helper to search and save
    fun doSearch(text: String) {
        query = text
        viewModel.performSearch(text)
        viewModel.saveSearch(text)
        active = false
    }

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
                // Search Bar Container with Shadow
                Box(
                    modifier = Modifier
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                        .shadow(
                            elevation = 8.dp,
                            shape = RoundedCornerShape(24.dp),
                            spotColor = PrimaryCoffee.copy(alpha = 0.2f)
                        )
                ) {
                    SearchBar(
                        query = query,
                        onQueryChange = { 
                            query = it
                            if (it.isNotEmpty()) viewModel.performSearch(it)
                        },
                        onSearch = { 
                            active = false
                            if (query.isNotBlank()) {
                                viewModel.saveSearch(query)
                            }
                        },
                        active = false,
                        onActiveChange = { active = it },
                        placeholder = { Text("Cari judul, penulis, atau genre...", color = TextSecondary) },
                        leadingIcon = {
                             IconButton(onClick = { navController.popBackStack() }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = PrimaryCoffee)
                            }
                        },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { 
                                    query = ""
                                    viewModel.performSearch("")
                                }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear", tint = TextMuted)
                                }
                            } else {
                                Icon(Icons.Default.Search, contentDescription = null, tint = HighlightLatte)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = SearchBarDefaults.colors(
                            containerColor = GlassSurface,
                            dividerColor = Color.Transparent,
                            inputFieldColors = TextFieldDefaults.colors(
                                focusedTextColor = TextMain,
                                unfocusedTextColor = TextMain,
                                cursorColor = PrimaryOrange,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent, 
                                disabledIndicatorColor = Color.Transparent,
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent
                            )
                        )
                    ) {}
                }
                
                // Category Chips
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(bottom = 16.dp)
                ) {
                    items(categories) { category ->
                        val isSelected = selectedCategory == category
                        FilterChip(
                            selected = isSelected,
                            onClick = { 
                                selectedCategory = category
                                if (category != "Semua" && query.isEmpty()) {
                                    doSearch(category)
                                }
                            },
                            label = { 
                                Text(
                                    category, 
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                ) 
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryOrange,
                                selectedLabelColor = Color.White,
                                containerColor = GlassSurface,
                                labelColor = TextSecondary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true, 
                                selected = isSelected,
                                borderColor = if(isSelected) Color.Transparent else HighlightLatte.copy(alpha=0.3f),
                                borderWidth = 1.dp
                            ),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.height(36.dp)
                        )
                    }
                }
            }
        },
        bottomBar = {
             UJEBottomNavigation(onTabSelected = { route -> 
               if (route != "search") {
                   navController.navigate(route) {
                       popUpTo("home") { saveState = true }
                       launchSingleTop = true
                       restoreState = true
                   }
               }
            }, currentRoute = "search")
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp)
        ) {
            if (query.isEmpty()) {
                if (recentSearches.isNotEmpty()) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Pencarian Terakhir",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = TextMain
                            )
                            Text(
                                "Hapus Semua",
                                color = PrimaryOrange,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.clickable { viewModel.clearHistory() }
                            )
                        }
                    }
                    items(recentSearches) { recent ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { doSearch(recent.query) }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.History, contentDescription = null, tint = TextMuted, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(recent.query, fontSize = 14.sp, color = TextMain, modifier = Modifier.weight(1f))
                            IconButton(onClick = { viewModel.deleteSearch(recent.query) }, modifier = Modifier.size(20.dp)) {
                                Icon(Icons.Default.Close, contentDescription = "Delete", tint = TextMuted)
                            }
                        }
                        HorizontalDivider(color = Color.LightGray.copy(alpha = 0.2f))
                    }
                    
                    item { Spacer(modifier = Modifier.height(24.dp)) }
                }
                
                // Trending Section (Mock)
                item {
                    Text(
                        "Sedang Trending 🔥",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = TextMain,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                }
                items(listOf("Panduan Shalat Lengkap", "Tafsir Surah Al-Fatihah", "Hadits Arbain Nawawi", "Sirah Nabawiyah")) { trending ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { doSearch(trending) }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(HighlightLatte.copy(alpha = 0.1f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.AutoMirrored.Outlined.TrendingUp, contentDescription = null, tint = PrimaryOrange, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(trending, fontSize = 15.sp, color = TextMain, fontWeight = FontWeight.Medium)
                    }
                }
            } else {
                when (val state = uiState) {
                    is com.ujereading.app.ui.viewmodel.SearchUiState.Loading -> {
                        item {
                            Box(modifier = Modifier.fillMaxWidth().padding(top = 50.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = PrimaryOrange)
                            }
                        }
                    }
                    is com.ujereading.app.ui.viewmodel.SearchUiState.Empty -> {
                        item {
                            Box(modifier = Modifier.fillMaxWidth().padding(top = 50.dp), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Outlined.SearchOff, contentDescription = null, modifier = Modifier.size(64.dp), tint = TextMuted)
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text("Tidak ditemukan hasil untuk \"$query\"", color = TextMuted)
                                }
                            }
                        }
                    }
                    is com.ujereading.app.ui.viewmodel.SearchUiState.Success -> {
                       item {
                           Text(
                               "Hasil Pencarian",
                               fontWeight = FontWeight.Bold,
                               fontSize = 14.sp,
                               color = TextMuted,
                               modifier = Modifier.padding(bottom = 16.dp)
                           )
                       }
                        items(state.books) { book ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 16.dp)
                                    .shadow(
                                        elevation = 6.dp, 
                                        shape = RoundedCornerShape(20.dp),
                                        spotColor = PrimaryCoffee.copy(alpha = 0.15f)
                                    )
                                    .clickable { navController.navigate("book_detail/${book.id}") },
                                colors = CardDefaults.cardColors(containerColor = GlassSurface),
                                shape = RoundedCornerShape(20.dp),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(70.dp)
                                            .aspectRatio(2f/3f)
                                            .shadow(4.dp, RoundedCornerShape(10.dp), spotColor = Color.Black.copy(alpha = 0.2f))
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color.Gray.copy(alpha = 0.1f))
                                    ) {
                                        AsyncImage(
                                            model = ImageRequest.Builder(LocalContext.current)
                                                .data(book.coverUrl ?: "https://placehold.co/200x300")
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
                                        Text(
                                            book.title, 
                                            fontWeight = FontWeight.Bold, 
                                            fontSize = 17.sp, 
                                            maxLines = 2, 
                                            color = TextMain,
                                            lineHeight = 22.sp
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(book.authorName, fontSize = 13.sp, color = TextMuted)
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("${book.rating}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextMain)
                                            
                                            Spacer(modifier = Modifier.width(12.dp))
                                            
                                            Surface(
                                                color = HighlightLatte.copy(alpha = 0.1f),
                                                shape = RoundedCornerShape(6.dp)
                                            ) {
                                                Text(
                                                    book.type.name, 
                                                    fontSize = 11.sp, 
                                                    color = PrimaryCoffee,
                                                    fontWeight = FontWeight.Medium,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                )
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
        }
    }
}
