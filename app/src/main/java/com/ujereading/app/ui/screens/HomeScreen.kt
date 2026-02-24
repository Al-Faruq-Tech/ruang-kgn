package com.ujereading.app.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.ui.draw.scale
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material3.*
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.ui.res.stringResource
import com.ujereading.app.R
import com.ujereading.app.ui.components.UJEBottomNavigation
import android.text.format.DateUtils
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import com.ujereading.app.ui.theme.*

import com.ujereading.app.ui.viewmodel.HomeViewModel
import com.ujereading.app.ui.viewmodel.HomeUiState
import com.ujereading.app.data.model.Book
import com.ujereading.app.data.model.UserLibraryItem
import com.ujereading.app.ui.viewmodel.ArticleItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController) {
    val viewModel: HomeViewModel = androidx.hilt.navigation.compose.hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()
    val unreadCount by viewModel.unreadCount.collectAsState()

    val pullRefreshState = rememberPullToRefreshState()
    
    // Article dialog state
    var selectedArticle by remember { mutableStateOf<ArticleItem?>(null) }
    
    // Auto-refresh on resume
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                // Silent refresh
                viewModel.loadHomeData(isRefresh = true)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    


    
    // Root Box with Premium Gradient Background
    val darkTheme = LocalAppThemeIsDark.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                    colors = if (darkTheme) {
                        listOf(WarmBgGradientStartDark, WarmBgGradientEndDark)
                    } else {
                        listOf(WarmBgGradientStart, WarmBgGradientEnd)
                    }
                )
            )
    ) {
        Scaffold(
            bottomBar = {
                UJEBottomNavigation(onTabSelected = { route -> 
                   if (route != "home") {
                       navController.navigate(route) {
                           popUpTo("home") { saveState = true }
                           launchSingleTop = true
                           restoreState = true
                       }
                   }
                }, currentRoute = "home")
            },
            containerColor = Color.Transparent
        ) {
        // Use paddingValues here
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = { viewModel.loadHomeData(isRefresh = true) },
            state = pullRefreshState,
            modifier = Modifier.padding(it) // Use paddingValues provided by Scaffold
        ) {
            when (val state = uiState) {
                is HomeUiState.Loading -> {
                     if (!isRefreshing) {
                         HomeSkeleton()
                    }
                }
                is HomeUiState.Error -> {
                    if (!isRefreshing) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                           Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(state.message, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Button(onClick = { viewModel.loadHomeData() }) {
                                    Text("Coba Lagi")
                                }
                            }
                        }
                   }
                }
                is HomeUiState.Success -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = it // Use paddingValues here
                    ) {
                        // Header Section
                        item {
                           HomeHeader(
                               navController, 
                               state.coinBalance,
                               unreadCount,
                               state.userAvatarUrl
                           )
                        }
                        
                        item {
                            GreetingSection(userName = state.userName)
                        }
                        
                        // Continue Reading - only show if there's a book being read
                        if (state.currentlyReading != null) {
                            item {
                                Spacer(modifier = Modifier.height(8.dp))
                                SectionHeader(title = stringResource(R.string.section_continue_reading), action = "Lihat Pustaka", onAction = { navController.navigate("library") })
                                ContinueReadingCard(navController, state.currentlyReading)
                                Spacer(modifier = Modifier.height(16.dp))
                            }
                        }
                        
                        // Trending Books - always show section
                        item {
                            SectionHeader(title = stringResource(R.string.section_trending), action = stringResource(R.string.action_view_all), onAction = { navController.navigate("explore") })
                            if (state.trending.isNotEmpty()) {
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    items(state.trending, key = { it.id }) { book ->
                                        TrendingBookCard(navController, book, rank = state.trending.indexOf(book) + 1)
                                    }
                                }
                            } else {
                                // Empty state for trending
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp)
                                        .height(180.dp)
                                        .background(SurfaceHomeLight, RoundedCornerShape(12.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                            Icons.Outlined.MenuBook,
                                            contentDescription = null,
                                            tint = Color.Gray,
                                            modifier = Modifier.size(48.dp)
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            "Belum ada buku trending",
                                            style = MaterialTheme.typography.bodyMedium.copy(color = Color.Gray)
                                        )
                                        Text(
                                            "Jelajahi koleksi kami!",
                                            style = MaterialTheme.typography.labelSmall.copy(color = HighlightLatte),
                                            modifier = Modifier.clickable { navController.navigate("explore") }
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                        
                        // Latest Articles Section
                        item {
                            SectionHeader(title = "Artikel Terbaru", action = "Lihat Semua", onAction = { navController.navigate("explore") })
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(horizontal = 16.dp)) {
                                state.articles.forEach { article ->
                                    ArticleCard(
                                        title = article.title,
                                        excerpt = article.excerpt,
                                        readTime = article.readTime,
                                        onClick = { selectedArticle = article }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
            }
        }
        }
    }
    
    // Article Dialog
    selectedArticle?.let { article ->
        ArticleDialog(
            article = article,
            onDismiss = { selectedArticle = null }
        )
    }
}

@Composable
fun HomeHeader(
    navController: NavController, 
    coinBalance: Int = 100,
    unreadCount: Int = 0,
    userAvatarUrl: String? = null
) {
    var showMenu by remember { mutableStateOf(false) }
    val authViewModel: com.ujereading.app.ui.viewmodel.AuthViewModel = androidx.hilt.navigation.compose.hiltViewModel()
    
    // Modern Glassmorphism Header
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
            .padding(horizontal = 16.dp)
    ) {
        // Glass Backdrop
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .shadow(
                    elevation = 10.dp, 
                    shape = RoundedCornerShape(24.dp),
                    spotColor = ShadowColor.copy(alpha = 0.2f),
                    ambientColor = ShadowAmbient.copy(alpha = 0.1f)
                )
                .clip(RoundedCornerShape(24.dp))
                .background(GlassSurface.copy(alpha = 0.85f))
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Logo Branding Left
            Row(
                verticalAlignment = Alignment.CenterVertically, 
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Animated or simple logo container
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(
                            brush = androidx.compose.ui.graphics.Brush.linearGradient(
                                colors = listOf(GoldGradientStart, GoldGradientEnd)
                            )
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.5f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.foundation.Image(
                        painter = painterResource(id = R.drawable.ic_brand_icon),
                        contentDescription = "Brand Logo",
                        modifier = Modifier.padding(10.dp).fillMaxSize()
                    )
                }
                
                Column(verticalArrangement = Arrangement.Center) {
                    Text(
                        "RUANG KGN.", 
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = PrimaryCoffee, 
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.5.sp
                        )
                    )
                    Text(
                        "Writing, Training, Sharing, Giving",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = CoffeeGradientEnd,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp,
                            fontSize = 9.sp
                        )
                    )
                }
            }

            // Actions Right
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp), 
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Currency Pill
                Box(
                    modifier = Modifier
                        .shadow(4.dp, RoundedCornerShape(20.dp), spotColor = ShadowAmbient.copy(alpha = 0.2f))
                        .clip(RoundedCornerShape(20.dp))
                        .background(GlassSurfaceLight)
                        .clickable { navController.navigate("shop") }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_coffee_bean),
                            contentDescription = null,
                            tint = BijiKopiBrown,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            "$coinBalance",
                            fontWeight = FontWeight.ExtraBold,
                            color = BijiKopiBrown,
                            fontSize = 14.sp
                        )
                    }
                }

                // Profile Avatar with Ring
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clickable { showMenu = true }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .border(
                                width = 2.dp, 
                                brush = androidx.compose.ui.graphics.Brush.sweepGradient(
                                    colors = listOf(GoldGradientStart, PrimaryCoffee, GoldGradientStart)
                                ), 
                                shape = CircleShape
                            )
                            .padding(3.dp) // Spacing between border and image
                            .clip(CircleShape)
                    ) {
                         AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(userAvatarUrl ?: "https://ui-avatars.com/api/?name=User&background=random")
                                .crossfade(true)
                                .build(),
                            placeholder = painterResource(id = R.drawable.img_avatar_placeholder),
                            error = painterResource(id = R.drawable.img_avatar_placeholder),
                            contentDescription = "Profile",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    
                    // Dropdown menu code kept same but with cleaner background
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false },
                        modifier = Modifier
                            .background(GlassSurface.copy(alpha = 0.95f), RoundedCornerShape(16.dp))
                            .border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
                    ) {
                        DropdownMenuItem(
                            text = { Text("Profil Saya", fontWeight = FontWeight.SemiBold) },
                            onClick = { 
                                showMenu = false
                                navController.navigate("profile")
                            },
                            leadingIcon = { Icon(Icons.Outlined.Person, null, tint = PrimaryCoffee) }
                        )
                        Divider(modifier = Modifier.padding(horizontal = 16.dp), color = GlassBorder)
                        DropdownMenuItem(
                            text = { Text("Keluar", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.SemiBold) },
                            onClick = {
                                showMenu = false
                                authViewModel.logout {
                                    navController.navigate("login") { popUpTo(0) { inclusive = true } }
                                }
                            },
                            leadingIcon = { Icon(Icons.Outlined.ExitToApp, null, tint = MaterialTheme.colorScheme.error) }
                        )
                    }
                }
            }
        }
    }
}

/**
 * Low quota warning banner - shows when user has 2 or less borrow quota
 */
// LowQuotaWarningBanner removed



@Composable
fun GreetingSection(userName: String = "Umar") {
    val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
    val greeting = when {
        hour < 11 -> "Selamat Pagi"
        hour < 15 -> "Selamat Siang"
        hour < 18 -> "Selamat Sore"
        else -> "Selamat Malam"
    }
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 20.dp)
    ) {
        // Main Greeting with big typography
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = greeting,
                style = MaterialTheme.typography.titleMedium.copy(
                    color = TextSecondary,
                    fontWeight = FontWeight.Medium
                )
            )
            Text(
                text = userName,
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = 36.sp,
                    color = PrimaryCoffee,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-1).sp
                )
            )
        }
    }
}

@Composable
fun SectionHeader(title: String, action: String? = null, onAction: (() -> Unit)? = null, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            title.uppercase(),
            style = MaterialTheme.typography.labelLarge.copy(color = Color.DarkGray, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        )
        if (action != null && action.isNotEmpty()) {
            Text(
                action,
                style = MaterialTheme.typography.labelSmall.copy(color = HighlightLatte, fontWeight = FontWeight.Bold),
                modifier = Modifier.clickable { onAction?.invoke() }
            )
        }
    }
}

@Composable
fun TrendingBookCard(navController: NavController, book: Book, rank: Int = 1) {
    // Premium Rank Badge Colors
    val (badgeGradientStart, badgeGradientEnd) = when (rank) {
        1 -> RankGoldLight to RankGold
        2 -> RankSilverLight to RankSilver
        3 -> RankBronzeLight to RankBronze
        else -> HighlightLatte to ProgressGradientEnd
    }
    
    Column(modifier = Modifier.width(140.dp)) {
        Box(
            modifier = Modifier
                .aspectRatio(2f/3f)
                .shadow(
                    elevation = 12.dp, 
                    shape = RoundedCornerShape(16.dp),
                    spotColor = ShadowColor.copy(alpha = 0.4f),
                    ambientColor = ShadowAmbient.copy(alpha = 0.1f)
                )
                .clip(RoundedCornerShape(16.dp))
                .clickable { navController.navigate("book_detail/${book.id}") }
        ) {
            // Book Image
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(book.coverUrl ?: "https://placehold.co/400x600/png")
                    .crossfade(true)
                    .build(),
                placeholder = painterResource(id = R.drawable.img_book_cover_coffee),
                error = painterResource(id = R.drawable.img_book_cover_coffee),
                contentDescription = book.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            
            // Gradient Overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.8f)
                            )
                        )
                    )
            )
            
            // Rank Badge - Floating style
            Box(
                modifier = Modifier
                    .offset(x = 10.dp, y = 10.dp)
                    .shadow(6.dp, RoundedCornerShape(8.dp), spotColor = badgeGradientEnd)
                    .background(
                        brush = androidx.compose.ui.graphics.Brush.linearGradient(
                            colors = listOf(badgeGradientStart, badgeGradientEnd)
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    "#$rank", 
                    color = Color.White, 
                    fontSize = 12.sp, 
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.labelSmall
                )
            }
            
            // Stats overlay at bottom
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    Icons.Filled.Star,
                    contentDescription = null,
                    tint = RankGold,
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    "${book.rating ?: 4.8}",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        
        // Book title with better styling
        Text(
            book.title.orEmpty().ifEmpty { "Untitled" },
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                lineHeight = 18.sp
            ),
            maxLines = 2,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        
        // Author name
        Text(
            book.authorName.orEmpty().ifEmpty { "Unknown" },
            style = MaterialTheme.typography.labelSmall.copy(
                color = TextSecondary,
                fontWeight = FontWeight.Medium
            ),
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun ContinueReadingCard(navController: NavController, currentlyReading: UserLibraryItem?) {
    // Don't show section if no book is currently being read
    if (currentlyReading == null) return
    
    val title = currentlyReading.title.orEmpty().ifEmpty { "Untitled" }
    val author = currentlyReading.authorName
    val progress = currentlyReading.progress
    val bookId = currentlyReading.bookId
    val coverUrl = currentlyReading.coverImageUrl
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(22.dp),
                spotColor = ShadowColor.copy(alpha = 0.15f),
                ambientColor = ShadowAmbient.copy(alpha = 0.1f)
            )
            .clip(RoundedCornerShape(22.dp))
            .background(GlassSurface)
            .clickable { navController.navigate("book_detail/$bookId") }
    ) {
        // Decorative background gradient
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = androidx.compose.ui.graphics.Brush.horizontalGradient(
                        colors = listOf(
                            GlassSurfaceLight,
                            GlassSurface,
                            HighlightLatte.copy(alpha = 0.05f)
                        )
                    )
                )
        )
        
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Book cover with shadow
            Box(
                modifier = Modifier
                    .width(70.dp)
                    .height(100.dp)
                    .shadow(8.dp, RoundedCornerShape(12.dp), spotColor = ShadowColor.copy(alpha = 0.3f))
                    .clip(RoundedCornerShape(12.dp))
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(coverUrl ?: "https://placehold.co/120x160/png")
                        .crossfade(true)
                        .build(),
                    placeholder = painterResource(id = R.drawable.img_book_cover_sea),
                    error = painterResource(id = R.drawable.img_book_cover_sea),
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            
            // Book info
            Column(
                modifier = Modifier
                    .weight(1f)
                    .height(100.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .background(HighlightLatte.copy(alpha = 0.1f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        "SEDANG DIBACA", 
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 8.sp,
                            color = HighlightLatte,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    title, 
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    ), 
                    maxLines = 1
                )
                Text(
                    author.orEmpty().ifEmpty { "Unknown" }, 
                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary), 
                    maxLines = 1,
                    modifier = Modifier.padding(top = 2.dp)
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // Progress bar with gradient
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "${(progress * 100).toInt()}% Selesai",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = TextSecondary,
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color.LightGray.copy(alpha = 0.2f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progress)
                                .fillMaxHeight()
                                .background(
                                    brush = androidx.compose.ui.graphics.Brush.horizontalGradient(
                                        colors = listOf(ProgressGradientStart, ProgressGradientEnd)
                                    ),
                                    shape = RoundedCornerShape(4.dp)
                                )
                        )
                    }
                }
            }
            
            // Play button with gradient
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .shadow(
                        elevation = 6.dp, 
                        shape = CircleShape, 
                        spotColor = ProgressGradientEnd.copy(alpha = 0.4f)
                    )
                    .background(
                        brush = androidx.compose.ui.graphics.Brush.linearGradient(
                            colors = listOf(ProgressGradientStart, ProgressGradientEnd)
                        ),
                        shape = CircleShape
                    )
                    .border(2.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                    .clickable { navController.navigate("reader/$bookId?type=book") },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.PlayArrow, 
                    contentDescription = "Continue", 
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun FeedItem(navController: NavController, post: Book) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { navController.navigate("post_detail/${post.id}") }
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .background(SurfaceHomeLight, RoundedCornerShape(16.dp))
            .border(1.dp, Color.Black.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        // Feed Header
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
                Text(post.authorName.orEmpty().ifEmpty { "Unknown" }, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                
                val relativeTime = remember(post.createdAt) {
                    try {
                        if (post.createdAt != null) {
                            // Try parsing ISO format
                            val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
                            sdf.timeZone = TimeZone.getTimeZone("UTC")
                            // Handle cases with or without fractional seconds by being lenient or checking pattern
                            // Simplest usually is try/catch or just checking length
                             val date = sdf.parse(post.createdAt.substring(0, 19)) 
                             if (date != null) {
                                 DateUtils.getRelativeTimeSpanString(date.time, System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS).toString()
                             } else "Baru saja"
                        } else "Baru saja"
                    } catch (e: Exception) {
                        "Baru saja"
                    }
                }
                Text(relativeTime, fontSize = 12.sp, color = Color.Gray)
            }
            Spacer(modifier = Modifier.weight(1f))
            Box {
                var showMenu by remember { mutableStateOf(false) }
                IconButton(onClick = { showMenu = true }, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Outlined.MoreHoriz, contentDescription = null, tint = Color.Gray)
                }
                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false },
                    modifier = Modifier.background(BackgroundPaper)
                ) {
                    DropdownMenuItem(
                        text = { Text("Laporkan") },
                        onClick = { showMenu = false },
                        leadingIcon = { Icon(Icons.Outlined.Flag, contentDescription = null) }
                    )
                    DropdownMenuItem(
                        text = { Text("Tidak tertarik") },
                        onClick = { showMenu = false },
                        leadingIcon = { Icon(Icons.Outlined.VisibilityOff, contentDescription = null) }
                    )
                }
            }
        }

        // Corrected the Text composable and string interpolation
        val synopsisText = (post.synopsis.orEmpty().takeIf { it.isNotEmpty() } ?: "No description").take(100)
        val tagText = post.title.orEmpty().replace(" ", "").ifEmpty { "NoTag" }
        Text(
            text = "\"$synopsisText...\" #$tagText",
            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
            modifier = Modifier.padding(vertical = 12.dp)
        )

        // Book Snippet
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(BackgroundHomeLight, RoundedCornerShape(12.dp))
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(modifier = Modifier.width(40.dp).height(60.dp).clip(RoundedCornerShape(4.dp)).background(Color.Gray)) {
                 Image(
                    painter = painterResource(id = R.drawable.img_book_cover_coffee),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Column(verticalArrangement = Arrangement.Center, modifier = Modifier.height(60.dp)) {
                Text(post.title.orEmpty().ifEmpty { "Untitled" }, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(post.authorName.orEmpty().ifEmpty { "Unknown" }, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        HorizontalDivider(modifier = Modifier.padding(top = 16.dp, bottom = 12.dp).alpha(0.1f))

        // Actions
        Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            FeedAction(Icons.Default.Favorite, "${post.reviewCount}", MaterialTheme.colorScheme.onSurfaceVariant)
            FeedAction(Icons.Outlined.ChatBubbleOutline, "${(post.reviewCount / 2)}", MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.weight(1f))
            FeedAction(Icons.Outlined.BookmarkBorder, null, MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

// Moved FeedAction definition outside of HomeScreen
@Composable
fun FeedAction(icon: ImageVector, count: String?, color: Color, onClick: (() -> Unit)? = null) {
    Row(
        verticalAlignment = Alignment.CenterVertically, 
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.clickable(enabled = onClick != null) { onClick?.invoke() }
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
        if (count != null) {
            Text(count, fontSize = 12.sp, color = color, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun HomeSkeleton() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Header
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            com.ujereading.app.ui.components.SkeletonBox(modifier = Modifier.width(100.dp).height(32.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                com.ujereading.app.ui.components.SkeletonBox(modifier = Modifier.width(80.dp).height(32.dp).clip(CircleShape))
                com.ujereading.app.ui.components.SkeletonBox(modifier = Modifier.size(36.dp).clip(CircleShape))
            }
        }
        
        // Greeting
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            com.ujereading.app.ui.components.SkeletonBox(modifier = Modifier.width(200.dp).height(36.dp))
            com.ujereading.app.ui.components.SkeletonBox(modifier = Modifier.width(250.dp).height(20.dp))
        }
        
        // Continue Reading
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
             Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                 com.ujereading.app.ui.components.SkeletonBox(modifier = Modifier.width(150.dp).height(20.dp))
                 com.ujereading.app.ui.components.SkeletonBox(modifier = Modifier.width(80.dp).height(20.dp))
             }
             com.ujereading.app.ui.components.SkeletonBox(modifier = Modifier.fillMaxWidth().height(100.dp).clip(RoundedCornerShape(16.dp)))
        }
        
        // Trending
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
             Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                 com.ujereading.app.ui.components.SkeletonBox(modifier = Modifier.width(120.dp).height(20.dp))
                 com.ujereading.app.ui.components.SkeletonBox(modifier = Modifier.width(80.dp).height(20.dp))
             }
             Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                 repeat(3) {
                     Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                         com.ujereading.app.ui.components.SkeletonBox(modifier = Modifier.width(100.dp).height(150.dp).clip(RoundedCornerShape(12.dp)))
                         com.ujereading.app.ui.components.SkeletonBox(modifier = Modifier.width(80.dp).height(16.dp))
                     }
                 }
             }
        }
    }
}

@Composable
fun WeeklyReadingProgressCard(
    currentStreak: Int = 0,
    streakStatus: String = "new",
    chaptersRead: Int = 0,
    minutesRead: Int = 0,
    hoursRead: Float = 0f,
    progressPercent: Int = 0,
    targetChapters: Int = 5
) {
    val isFrozen = streakStatus == "frozen"
    val streakGradientStart = if (isFrozen) StreakFrozen else StreakFire
    val streakGradientEnd = if (isFrozen) StreakFrozenDark else StreakFireDark
    val streakIcon = if (isFrozen) Icons.Default.AcUnit else Icons.Default.LocalFireDepartment

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .shadow(
                elevation = 12.dp,
                shape = RoundedCornerShape(26.dp),
                spotColor = ShadowColor.copy(alpha = 0.2f),
                ambientColor = ShadowAmbient.copy(alpha = 0.1f)
            )
            .clip(RoundedCornerShape(26.dp))
            .background(GlassSurface.copy(alpha = 0.9f))
            .border(1.dp, Color.White.copy(alpha = 0.6f), RoundedCornerShape(26.dp))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "Minggu Ini",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = PrimaryCoffee
                        )
                    )
                    Text(
                        "Progress Baca",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = TextSecondary,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
                
                // Streak Pill
                Box(
                    modifier = Modifier
                        .shadow(6.dp, RoundedCornerShape(20.dp), spotColor = streakGradientEnd.copy(alpha = 0.4f))
                        .background(
                            brush = androidx.compose.ui.graphics.Brush.horizontalGradient(
                                colors = listOf(streakGradientStart, streakGradientEnd)
                            ),
                            shape = RoundedCornerShape(20.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (isFrozen) {
                            Icon(
                                streakIcon,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        } else {
                            PulsingFireIcon(
                                icon = streakIcon,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            "$currentStreak Hari",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Dashboard Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Main Circular Progress
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(100.dp)
                ) {
                    // Background Circle
                    CircularProgressIndicator(
                        progress = { 1f },
                        modifier = Modifier.fillMaxSize(),
                        color = Color.LightGray.copy(alpha = 0.2f),
                        strokeWidth = 8.dp,
                    )
                    // Progress Circle
                    CircularProgressIndicator(
                        progress = { progressPercent / 100f },
                        modifier = Modifier.fillMaxSize(),
                        color = ProgressGradientStart,
                        strokeWidth = 8.dp,
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "$progressPercent%",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = TextPrimary
                            )
                        )
                        Text(
                            "Target",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = TextSecondary,
                                fontSize = 8.sp
                            )
                        )
                        Text(
                            "$targetChapters Buku",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            )
                        )
                    }
                }
                
                Spacer(modifier = Modifier.width(24.dp))
                
                // Stats Grid
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Books Read Row
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier.size(32.dp).background(ChipTafsir.copy(alpha = 0.1f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.AutoStories, null, tint = ChipTafsir, modifier = Modifier.size(16.dp))
                            }
                            Text("Buku", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium, color = TextSecondary))
                        }
                        Text("$chaptersRead", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextPrimary))
                    }
                    
                    Divider(color = Color.LightGray.copy(alpha = 0.3f))
                    
                    // Time Read Row
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier.size(32.dp).background(ChipFiqih.copy(alpha = 0.1f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.Schedule, null, tint = ChipFiqih, modifier = Modifier.size(16.dp))
                            }
                            Text("Waktu", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium, color = TextSecondary))
                        }
                         Text(
                             if (hoursRead < 0.1f && minutesRead > 0) "$minutesRead Menit" else String.format("%.1f Jam", hoursRead), 
                             style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextPrimary)
                         )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReadingStatItem(
    icon: ImageVector, 
    value: String, 
    label: String,
    color: Color = PrimaryCoffee
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        // Circular icon background
        Box(
            modifier = Modifier
                .size(56.dp)
                .shadow(4.dp, CircleShape, spotColor = color.copy(alpha = 0.3f))
                .background(
                    color = color.copy(alpha = 0.1f),
                    shape = CircleShape
                )
                .border(
                    width = 2.dp,
                    color = color.copy(alpha = 0.3f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(26.dp)
            )
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            value,
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                fontSize = 22.sp
            )
        )
        Text(
            label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = TextSecondary,
                fontWeight = FontWeight.Medium
            )
        )
    }
}

/**
 * Daily Islamic Quote Card - Rotating quotes to inspire readers
 */
/**
 * Daily Islamic Quote Card - Premium Glassmorphism
 */
@Composable
fun DailyQuoteCard() {
    val quotes = listOf(
        Pair("Barangsiapa menempuh jalan untuk mencari ilmu, maka Allah mudahkan baginya jalan menuju surga.", "HR. Muslim"),
        Pair("Sebaik-baik kamu adalah yang mempelajari Al-Quran dan mengajarkannya.", "HR. Bukhari"),
        Pair("Ilmu itu lebih baik daripada harta, karena ilmu menjaga kamu sedangkan harta kamu yang menjaganya.", "Ali bin Abi Thalib"),
        Pair("Bacalah dengan nama Tuhanmu yang menciptakan.", "QS. Al-Alaq: 1"),
        Pair("Tuntutlah ilmu walau sampai ke negeri China.", "Hadits"),
        Pair("Jadilah orang yang berilmu, atau yang menuntut ilmu, atau yang mendengarkan ilmu, atau yang mencintai ilmu.", "HR. Thabrani"),
        Pair("Barangsiapa yang Allah kehendaki kebaikan padanya, maka Allah akan memahamkannya dalam agama.", "HR. Bukhari")
    )
    
    val dayOfYear = java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_YEAR)
    val todayQuote = quotes[dayOfYear % quotes.size]
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .shadow(
                elevation = 16.dp,
                shape = RoundedCornerShape(24.dp),
                spotColor = QuoteGradientEnd.copy(alpha = 0.5f),
                ambientColor = QuoteGradientStart.copy(alpha = 0.2f)
            )
            .clip(RoundedCornerShape(24.dp))
            .background(
                brush = androidx.compose.ui.graphics.Brush.linearGradient(
                    colors = listOf(
                        QuoteGradientStart,
                        QuoteGradientMid,
                        QuoteGradientEnd
                    ),
                    start = androidx.compose.ui.geometry.Offset(0f, 0f),
                    end = androidx.compose.ui.geometry.Offset(800f, 800f)
                )
            )
    ) {
        // Decorative Elements
        Box(
            modifier = Modifier
                .offset(x = (-20).dp, y = (-20).dp)
                .size(100.dp)
                .alpha(0.1f)
                .background(Color.White, CircleShape)
        )
        Text(
            "❝",
            fontSize = 120.sp,
            color = Color.White.copy(alpha = 0.08f),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 20.dp, y = 40.dp)
        )
        
        Column(modifier = Modifier.padding(24.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(Color.White.copy(alpha = 0.15f), CircleShape)
                        .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("☪️", fontSize = 18.sp)
                }
                
                Column {
                    Text(
                        "INSPIRASI HARI INI",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = QuoteTextAccent.copy(alpha = 0.8f),
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp
                        )
                    )
                    Text(
                        "Hikmah & Ilmu",
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
            Text(
                "\"${todayQuote.first}\"",
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = Color.White,
                    fontWeight = FontWeight.Medium,
                    lineHeight = 32.sp,
                    fontSize = 18.sp,
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                )
            )
            
            Spacer(modifier = Modifier.height(20.dp))
            
            // Source Tag
            Box(
                modifier = Modifier
                    .align(Alignment.End)
                    .background(
                        QuoteTextAccent.copy(alpha = 0.15f),
                        RoundedCornerShape(8.dp)
                    )
                    .border(1.dp, QuoteTextAccent.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    todayQuote.second,
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = QuoteTextAccent,
                        fontWeight = FontWeight.ExtraBold
                    )
                )
            }
        }
    }
}

/**
 * Quick Category Chips - Modern Glassmorphism
 */
@Composable
fun QuickCategoryChips(navController: NavController) {
    val categories = listOf(
        Triple("Keagamaan", "🕌", ChipFiqih),
        Triple("Pendidikan", "📚", ChipTafsir),
        Triple("Best Practice", "👨‍🏫", ChipHadits),
        Triple("Antologi", "✍️", ChipAkidah),
        Triple("Inspiratif", "💡", ChipSirah)
    )
    
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(categories) { (name, emoji, color) ->
            Box(
                modifier = Modifier
                    .shadow(
                        elevation = 6.dp, 
                        shape = RoundedCornerShape(18.dp), 
                        spotColor = color.copy(alpha = 0.25f),
                        ambientColor = color.copy(alpha = 0.1f)
                    )
                    .clip(RoundedCornerShape(18.dp))
                    .background(GlassSurfaceLight)
                    .clickable { 
                        navController.navigate("explore?category=$name")
                    }
                    .border(
                        width = 1.dp,
                        brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.8f),
                                Color.White.copy(alpha = 0.2f)
                            )
                        ),
                        shape = RoundedCornerShape(18.dp)
                    )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(
                                brush = androidx.compose.ui.graphics.Brush.linearGradient(
                                    colors = listOf(color.copy(alpha = 0.2f), color.copy(alpha = 0.05f))
                                ),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(emoji, fontSize = 16.sp)
                    }
                    Text(
                        name,
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun ArticleCard(
    title: String,
    excerpt: String,
    readTime: String,
    onClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .background(Color.Transparent) // Transparent to show list items cleanly
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Thumbnail with icon
        Box(
            modifier = Modifier
                .size(70.dp)
                .shadow(4.dp, RoundedCornerShape(14.dp), spotColor = ShadowColor.copy(alpha = 0.15f))
                .clip(RoundedCornerShape(14.dp))
                .background(GlassSurfaceLight)
                .border(1.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Outlined.Article,
                contentDescription = null,
                tint = HighlightLatte,
                modifier = Modifier.size(28.dp)
            )
        }
        
        Column(modifier = Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    fontSize = 15.sp
                ),
                maxLines = 2
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    readTime,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = TextSecondary,
                        fontWeight = FontWeight.Medium
                    )
                )
                Text(
                    " • Baca",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = HighlightLatte,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
        
        Icon(
            Icons.Outlined.ChevronRight,
            contentDescription = null,
            tint = Color.Gray.copy(alpha = 0.5f),
            modifier = Modifier.size(20.dp)
        )
    }
    
    Divider(color = Color.LightGray.copy(alpha = 0.2f), thickness = 0.5.dp)
}

@Composable
fun PulsingFireIcon(
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "fire_pulse")
    
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = androidx.compose.animation.core.FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    val alpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.7f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = androidx.compose.animation.core.LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    Icon(
        imageVector = icon,
        contentDescription = null,
        tint = tint.copy(alpha = alpha),
        modifier = modifier.scale(scale)
    )
}

@Composable
fun ArticleDialog(
    article: ArticleItem,
    onDismiss: () -> Unit
) {
    val scrollState = rememberScrollState()
    
    // Full article content based on article ID
    val fullContent = when (article.id) {
        "article_1" -> """
5 Tips Membaca Lebih Cepat

Membaca cepat adalah keterampilan yang dapat dipelajari dan dikembangkan. Berikut adalah tips untuk meningkatkan kecepatan membaca Anda:

1. Hindari Subvokalisasi
Subvokalisasi adalah kebiasaan 'membaca dalam hati' setiap kata. Cobalah untuk mengurangi kebiasaan ini dengan fokus pada memahami konsep, bukan kata per kata.

2. Gunakan Pointer atau Jari
Menggunakan jari atau pointer membantu mata Anda bergerak lebih cepat dan fokus pada baris yang sedang dibaca.

3. Perluas Jangkauan Mata
Latih mata Anda untuk menangkap lebih banyak kata dalam satu pandangan. Ini membutuhkan latihan tetapi sangat efektif.

4. Jangan Kembali Membaca
Hindari kebiasaan membaca ulang kalimat yang sama. Percayalah pada kemampuan otak Anda untuk memproses informasi.

5. Atur Lingkungan yang Kondusif
Pastikan Anda membaca di tempat yang tenang dengan pencahayaan yang baik untuk meningkatkan fokus.

Dengan latihan konsisten, kecepatan membaca Anda bisa meningkat 2-3 kali lipat!
        """.trimIndent()
        
        "article_2" -> """
Manfaat Membaca Sebelum Tidur

Penelitian menunjukkan bahwa membaca sebelum tidur memberikan banyak manfaat untuk kualitas tidur dan kesehatan mental:

🌙 Mengurangi Stres
Membaca dapat menurunkan tingkat stres hingga 68% dalam waktu 6 menit, lebih efektif dibandingkan mendengarkan musik atau minum teh.

😴 Meningkatkan Kualitas Tidur
Membaca buku fisik (bukan layar) membantu otak bersiap untuk tidur dengan menurunkan aktivitas mental secara perlahan.

🧠 Meningkatkan Fungsi Kognitif
Kebiasaan membaca malam hari dapat meningkatkan daya ingat dan kemampuan berpikir kritis.

📚 Tips Membaca Sebelum Tidur:
• Pilih buku fisik, hindari e-reader dengan cahaya biru
• Baca setidaknya 15-30 menit sebelum tidur
• Pilih kategori yang menenangkan seperti Sirah atau Kisah Inspiratif
• Buat ritual yang konsisten setiap malam

Mulai kebiasaan ini malam ini untuk tidur yang lebih berkualitas!
        """.trimIndent()
        
        "article_3" -> """
Cara Membangun Kebiasaan Membaca

Banyak orang ingin membaca lebih banyak tetapi kesulitan membangun kebiasaan. Berikut strategi efektif untuk menjadikan membaca sebagai rutinitas harian:

📅 Tetapkan Waktu Khusus
Pilih waktu yang sama setiap hari untuk membaca. Pagi hari setelah bangun atau malam sebelum tidur adalah pilihan populer.

🎯 Mulai dengan Target Kecil
Mulai dengan 10 halaman atau 15 menit sehari. Target yang realistis lebih mudah dicapai dan dipertahankan.

📱 Bawa Buku Kemana-mana
Manfaatkan waktu menunggu dengan selalu membawa buku atau ebook di smartphone.

📚 Buat Daftar Bacaan
Memiliki daftar buku yang ingin dibaca membuat Anda lebih termotivasi untuk menyelesaikan satu buku dan melanjutkan ke berikutnya.

🏆 Bergabung dengan Komunitas
Ikut komunitas baca atau challenge membaca bisa memberikan motivasi dan akuntabilitas.

✨ Lacak Progress Anda
Mencatat buku yang sudah dibaca memberikan kepuasan dan motivasi untuk terus membaca.

Ingat: Konsistensi lebih penting daripada kuantitas. Membaca 10 halaman setiap hari lebih baik daripada membaca 100 halaman sekali seminggu!
        """.trimIndent()
        
        else -> article.excerpt
    }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    article.title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = PrimaryCoffee
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Outlined.Timer,
                        contentDescription = null,
                        tint = Color.Gray,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        article.readTime,
                        style = MaterialTheme.typography.labelSmall.copy(color = Color.Gray)
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 400.dp)
                    .verticalScroll(scrollState)
            ) {
                Text(
                    fullContent,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        lineHeight = 24.sp,
                        color = Color.DarkGray
                    )
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup", color = HighlightLatte, fontWeight = FontWeight.Bold)
            }
        },
        containerColor = SurfaceHomeLight,
        shape = RoundedCornerShape(16.dp)
    )
}

@Composable
fun HomeGivingCard(onDonateClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(22.dp),
                spotColor = ShadowColor.copy(alpha = 0.15f),
                ambientColor = ShadowAmbient.copy(alpha = 0.1f)
            )
            .clip(RoundedCornerShape(22.dp))
            .background(Color(0xFF065F46)) // Dark Green
            .clickable { onDonateClick() }
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .background(Color(0xFF10B981).copy(alpha = 0.2f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.VolunteerActivism, 
                    contentDescription = null, 
                    tint = Color(0xFF34D399),
                    modifier = Modifier.size(28.dp)
                )
            }
            
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    "Kotak Amal (Wakaf Literasi)",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Mari bangun peradaban literasi bersama",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 12.sp,
                    maxLines = 1
                )
            }
            
            Icon(
                Icons.Filled.ArrowForwardIos,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.5f),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

