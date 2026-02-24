package com.ujereading.app.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.alpha
import androidx.navigation.NavController
import com.ujereading.app.R
import com.ujereading.app.ui.theme.*
import com.ujereading.app.data.model.Book
import coil.compose.AsyncImage
import coil.request.ImageRequest
import androidx.compose.ui.platform.LocalContext
import com.ujereading.app.utils.ImageHelper

// --- SECTIONS ---

@Composable
fun RuangSerialSection(navController: NavController, serials: List<Book> = emptyList()) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            SerialRow(title = "Trending Sekarang", books = serials.take(5), navController = navController)
        }

        item {
            SerialRow(title = "Sastra & Kopi", books = serials.drop(2).take(3), navController = navController)
        }

        item {
            SerialRow(title = "Komik Edukasi", books = serials.takeLast(3), navController = navController)
        }
    }
}

@Composable
fun SerialRow(title: String, books: List<Book>, navController: NavController) {
    Column(modifier = Modifier.padding(bottom = 24.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextMain))
            Text("Lihat Semua", color = PrimaryOrange, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }

        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(books) { book ->
                SerialCard(book = book, navController = navController)
            }
            // Fallback jika kosong
            if (books.isEmpty()) {
                items(3) {
                    SerialCard(book = null, navController = navController)
                }
            }
        }
    }
}

@Composable
fun SerialCard(book: Book?, navController: NavController) {
    Column(
        modifier = Modifier
            .width(145.dp)
            .clickable {
                if (book != null) navController.navigate("book_detail/${book.id}")
                else navController.navigate("book_detail")
            }
    ) {
        Box(
            modifier = Modifier
                .aspectRatio(2f/3f)
                .shadow(
                    elevation = 8.dp,
                    shape = RoundedCornerShape(16.dp),
                    spotColor = PrimaryCoffee.copy(alpha = 0.3f)
                )
                .clip(RoundedCornerShape(16.dp))
                .background(GlassSurfaceLight)
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(ImageHelper.fixImageUrl(book?.coverUrl) ?: "https://placehold.co/200x300")
                    .crossfade(true)
                    .build(),
                placeholder = painterResource(id = R.drawable.img_book_cover_coffee),
                error = painterResource(id = R.drawable.img_book_cover_coffee),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            
            // Gradient overlay at bottom
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.4f)
                            )
                        )
                    )
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            book?.title ?: "Judul Buku", 
            fontWeight = FontWeight.Bold, 
            fontSize = 14.sp, 
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            book?.authorName ?: "Author Name", 
            fontSize = 11.sp, 
            color = TextSecondary
        )
    }
}


@Composable
fun RakBukuSection(navController: NavController, books: List<Book> = emptyList()) {
    Column(modifier = Modifier.fillMaxSize()) {
        // Filters
        // Filters removed as per user request
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(books) { book ->
                if (book.type == com.ujereading.app.data.model.ContentType.ARTICLE) {
                    ExploreArticleCard(book = book, onClick = { navController.navigate("book_detail/${book.id}") })
                } else {
                    BookListItem(book = book, onClick = { navController.navigate("book_detail/${book.id}") })
                }
            }
            // Fallback jika kosong
            if (books.isEmpty()) {
                items(5) {
                    BookListItem(book = null, onClick = { navController.navigate("book_detail") })
                }
            }
        }
    }
}

@Composable
fun ExploreArticleCard(book: Book?, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(16.dp),
                spotColor = PrimaryCoffee.copy(alpha = 0.1f)
            )
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = GlassSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            HighlightLatte.copy(alpha = 0.05f),
                            GlassSurface
                        )
                    )
                )
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Article icon with gradient background
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .shadow(3.dp, RoundedCornerShape(12.dp), spotColor = HighlightLatte.copy(alpha = 0.3f))
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                HighlightLatte.copy(alpha = 0.2f),
                                ProgressGradientEnd.copy(alpha = 0.1f)
                            )
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ),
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
                    book?.title ?: "No Title",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    ),
                    maxLines = 1
                )
                Text(
                    book?.synopsis ?: "No description available",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 4.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = HighlightLatte,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        "5 min read",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = HighlightLatte,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun FilterChip(label: String, selected: Boolean) {
    Box(
        modifier = Modifier
            .height(32.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) PrimaryOrange else Color.Transparent)
            .border(1.dp, if (selected) Color.Transparent else Color.LightGray, RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = if (selected) Color.White else TextMain, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun BookListItem(book: Book?, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 6.dp,
                shape = RoundedCornerShape(20.dp),
                spotColor = PrimaryCoffee.copy(alpha = 0.15f)
            )
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = GlassSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            GlassSurfaceLight,
                            GlassSurface
                        )
                    )
                )
                .padding(14.dp)
        ) {
            // Book Cover with shadow
            Box(
                modifier = Modifier
                    .width(85.dp)
                    .height(120.dp)
                    .shadow(6.dp, RoundedCornerShape(12.dp), spotColor = PrimaryCoffee.copy(alpha = 0.3f))
                    .clip(RoundedCornerShape(12.dp))
                    .background(GlassSurfaceLight)
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(ImageHelper.fixImageUrl(book?.coverUrl) ?: "https://placehold.co/200x300")
                        .crossfade(true)
                        .build(),
                    placeholder = painterResource(id = R.drawable.img_book_cover_sea),
                    error = painterResource(id = R.drawable.img_book_cover_sea),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Title with enhanced styling
                Text(
                    book?.title ?: "Filosofi Kopi",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                
                // Author in Latte color
                Text(
                    book?.authorName ?: "Dee Lestari",
                    fontSize = 13.sp,
                    color = HighlightLatte,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 4.dp)
                )
                
                // Synopsis
                Text(
                    book?.synopsis?.take(80)?.plus("...") ?: "Sebuah perjalanan mencari makna hidup melalui secangkir kopi...",
                    fontSize = 12.sp,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 16.sp,
                    modifier = Modifier.padding(top = 6.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Rating Row removed as per feedback

            }
        }
    }
}

@Composable
fun KlipArtikelSection(navController: NavController, articles: List<Book> = emptyList()) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(articles.size.coerceAtLeast(6)) { index ->
            val article = articles.getOrNull(index)
            ArticleCard(book = article, onClick = {
                if (article != null) navController.navigate("article_detail/${article.id}")
                else navController.navigate("article_detail")
            })
        }
    }
}

@Composable
fun MimbarKaryaSection(navController: NavController, posts: List<Book> = emptyList(), onLike: (String) -> Unit, onFollow: (String) -> Unit) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(posts.size.coerceAtLeast(3)) { index ->
            val post = posts.getOrNull(index)
            MimbarPost(
                book = post, 
                onClick = { 
                    if (post != null) navController.navigate("post_detail/${post.id}")
                    else navController.navigate("post_detail") 
                },
                onLike = onLike,
                onFollow = onFollow
            )
        }
    }
}

@Composable
fun MimbarPost(book: Book?, onClick: () -> Unit, onLike: (String) -> Unit = {}, onFollow: (String) -> Unit = {}) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(SurfaceHomeLight, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        // Profile Picture
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data("https://ui-avatars.com/api/?name=${book?.authorName ?: "User"}&background=random")
                .crossfade(true)
                .build(),
            placeholder = painterResource(id = R.drawable.img_avatar_placeholder),
            error = painterResource(id = R.drawable.img_avatar_placeholder),
            contentDescription = "Profile Picture",
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Color.Gray)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(book?.authorName ?: "Budi S.", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextMain)
                Spacer(modifier = Modifier.width(4.dp))
                Text("2 hours ago", fontSize = 12.sp, color = TextMuted)
                
                Spacer(modifier = Modifier.weight(1f))
                
                Button(
                    onClick = { book?.authorName?.let(onFollow) }, // Using authorName as ID for simplicity or book.authorId if available
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.1f)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    shape = RoundedCornerShape(50)
                ) {
                    Text("Ikuti", fontSize = 12.sp, color = PrimaryOrange, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                book?.title ?: "Judul Postingan Mimbar",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                book?.synopsis?.take(100)?.plus("...") ?: "Lorem ipsum dolor sit amet, consectetur adipiscing elit. Sed do eiusmod tempor incididunt ut labore et dolore magna aliqua...",
                fontSize = 12.sp,
                color = TextMuted,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Post Image (Optional)
            if (book?.coverUrl != null) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(ImageHelper.fixImageUrl(book.coverUrl))
                        .crossfade(true)
                        .build(),
                    placeholder = painterResource(id = R.drawable.img_book_cover_coffee),
                    error = painterResource(id = R.drawable.img_book_cover_coffee),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Gray.copy(alpha = 0.2f))
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { book?.id?.let(onLike) }) {
                        Icon(Icons.Outlined.FavoriteBorder, contentDescription = null, tint = TextMuted)
                    }
                    Text("1.2k", fontSize = 12.sp, color = TextMuted)
                    Spacer(modifier = Modifier.width(16.dp))
                    Icon(Icons.Filled.ChatBubble, contentDescription = null, tint = TextMuted)
                    Text("24", fontSize = 12.sp, color = TextMuted)
                }
                Icon(Icons.Filled.Send, contentDescription = null, tint = TextMuted)
            }
        }
    }
}

@Composable
fun ArticleCard(book: Book?, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(SurfaceHomeLight, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(8.dp)
            .shadow(1.dp, RoundedCornerShape(16.dp))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(4f/5f)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.Gray.copy(alpha = 0.2f))
        ) {
              AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(ImageHelper.fixImageUrl(book?.coverUrl) ?: "https://placehold.co/400x500")
                    .crossfade(true)
                    .build(),
                placeholder = painterResource(id = R.drawable.img_book_cover_coffee),
                error = painterResource(id = R.drawable.img_book_cover_coffee),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

             Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .background(PrimaryOrange.copy(alpha = 0.9f), CircleShape)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text("+10 Poin", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(book?.title ?: "Filosofi Kopi & Produktivitas Kerja", fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 2, lineHeight = 18.sp)

        Spacer(modifier = Modifier.height(4.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Schedule, contentDescription = null, tint = TextMuted, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("5 min", fontSize = 10.sp, color = TextMuted)
        }
    }
}



