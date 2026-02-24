package com.ujereading.app.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.navigation.NavController
import com.ujereading.app.ui.components.UJEBottomNavigation
import com.ujereading.app.ui.theme.*
import com.ujereading.app.ui.theme.*
import com.ujereading.app.ui.viewmodel.ExploreViewModel
import com.ujereading.app.ui.viewmodel.ExploreUiState
import com.ujereading.app.data.model.Book
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ExploreScreen(navController: NavController) {
    val viewModel: ExploreViewModel = androidx.hilt.navigation.compose.hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()
    val pullRefreshState = rememberPullToRefreshState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvent.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }
    
    // Islamic categories for exploring content
    val pagerState = rememberPagerState(pageCount = { 6 })
    val coroutineScope = rememberCoroutineScope()
    val tabs = listOf("Keagamaan", "Pendidikan", "Best Practice Guru", "Antologi", "Kisah Inspiratif", "Sejarah")

    Scaffold(
        bottomBar = {
            UJEBottomNavigation(onTabSelected = { route ->
               navController.navigate(route) {
                   popUpTo("home") { inclusive = false }
                   launchSingleTop = true
               }
            }, currentRoute = "explore")
        },
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            Column(
                modifier = Modifier
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.background,
                                MaterialTheme.colorScheme.background
                            )
                        )
                    )
            ) {
                // Custom Top Bar with enhanced styling
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "Jelajah", 
                            style = MaterialTheme.typography.headlineMedium.copy(
                                color = PrimaryCoffee,
                                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                            )
                        )
                        Text(
                            "Temukan bacaan Islami",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = TextSecondary
                            )
                        )
                    }
                    
                    // Enhanced search button
                    Card(
                        modifier = Modifier
                            .size(44.dp)
                            .clickable { navController.navigate("search") },
                        shape = CircleShape,
                        colors = CardDefaults.cardColors(containerColor = GlassSurface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Outlined.Search, 
                                contentDescription = "Search", 
                                tint = PrimaryCoffee
                            )
                        }
                    }
                }
                
                // Modern Tab Row with pill indicator
                ScrollableTabRow(
                    selectedTabIndex = pagerState.currentPage,
                    containerColor = Color.Transparent,
                    contentColor = HighlightLatte,
                    edgePadding = 16.dp,
                    indicator = { tabPositions ->
                        Box(
                            modifier = Modifier
                                .tabIndicatorOffset(tabPositions[pagerState.currentPage])
                                .height(4.dp)
                                .padding(horizontal = 16.dp)
                                .background(
                                    brush = Brush.horizontalGradient(
                                        colors = listOf(ProgressGradientStart, ProgressGradientEnd)
                                    ),
                                    shape = RoundedCornerShape(2.dp)
                                )
                        )
                    },
                    divider = {
                        HorizontalDivider(
                            color = Color.LightGray.copy(alpha = 0.2f),
                            thickness = 1.dp
                        )
                    }
                ) {
                    tabs.forEachIndexed { index, title ->
                        val selected = pagerState.currentPage == index
                        Tab(
                            selected = selected,
                            onClick = {
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(index)
                                }
                            },
                            text = { 
                                Text(
                                    title, 
                                    fontSize = 14.sp, 
                                    fontWeight = if (selected) 
                                        androidx.compose.ui.text.font.FontWeight.Bold 
                                    else 
                                        androidx.compose.ui.text.font.FontWeight.Normal,
                                    color = if (selected) HighlightLatte else TextSecondary
                                ) 
                            },
                            selectedContentColor = HighlightLatte,
                            unselectedContentColor = TextSecondary
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = { viewModel.loadExploreData(isRefresh = true) },
                state = pullRefreshState,
                modifier = Modifier.fillMaxSize()
            ) {
                when (val state = uiState) {
                    is ExploreUiState.Loading -> {
                        if (!isRefreshing) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = PrimaryOrange)
                            }
                        }
                    }
                    is ExploreUiState.Error -> {
                        if (!isRefreshing) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(state.message, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Button(onClick = { viewModel.loadExploreData() }) {
                                        Text("Coba Lagi")
                                    }
                                }
                            }
                        }
                    }
                    is ExploreUiState.Success -> {
                        HorizontalPager(
                            state = pagerState,
                            modifier = Modifier.fillMaxSize()
                        ) { page ->
                            val allContent = state.books + state.articles + state.serials + state.posts
                            val categoryName = tabs[page]
                            val filteredBooks = allContent.filter { book ->
                                book.tags.any { it.contains(categoryName, ignoreCase = true) }
                            }
                            
                            if (filteredBooks.isEmpty()) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                            Icons.Outlined.Info,
                                            contentDescription = null,
                                            tint = Color.Gray,
                                            modifier = Modifier.size(48.dp)
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            "Belum ada konten di kategori $categoryName", 
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            } else {
                                RakBukuSection(navController, filteredBooks)
                            }
                        }
                    }
                }
            }
        }
    }
}
