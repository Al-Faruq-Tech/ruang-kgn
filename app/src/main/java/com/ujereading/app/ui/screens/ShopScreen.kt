package com.ujereading.app.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.BorderStroke
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ujereading.app.ui.components.UJEBottomNavigation
import com.ujereading.app.ui.components.CoinRewardAnimation
import com.ujereading.app.ui.components.PurchaseSuccessAnimation
import com.ujereading.app.ui.theme.*
import com.ujereading.app.ui.theme.TextMain
import com.ujereading.app.ui.theme.TextMuted
import com.ujereading.app.ui.theme.GlassSurface
import com.ujereading.app.ui.theme.BijiKopiBrown
import com.ujereading.app.data.model.CoinPackage
import com.ujereading.app.data.model.Reward
import com.ujereading.app.data.model.PowerUpType

import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import kotlinx.coroutines.launch

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun ShopScreen(navController: NavController) {
    val viewModel: com.ujereading.app.ui.viewmodel.ShopViewModel = androidx.hilt.navigation.compose.hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()
    
    var showRedeemDialog by remember { mutableStateOf<Reward?>(null) }
    var showPurchaseDialog by remember { mutableStateOf<CoinPackage?>(null) }
    var snackbarMessage by remember { mutableStateOf<String?>(null) }
    var isProcessing by remember { mutableStateOf(false) }
    
    // Success animation states
    var showSuccessAnimation by remember { mutableStateOf<com.ujereading.app.ui.viewmodel.ShopSuccessEvent?>(null) }
    
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    
    // Tab state removed, only displaying Tukar Hadiah
    // val tabs = listOf("Kuota Pinjam Buku", "Tukar Hadiah")
    // val pagerState = rememberPagerState(pageCount = { tabs.size })
    
    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let {
            snackbarHostState.showSnackbar(it)
            snackbarMessage = null
        }
    }

    // Listen for ViewModel events
    LaunchedEffect(Unit) {
        launch {
            viewModel.snackbarEvent.collect {
                snackbarHostState.showSnackbar(it)
            }
        }
        launch {
            viewModel.successEvent.collect { event ->
                showSuccessAnimation = event
            }
        }
    }

    Scaffold(
        containerColor = BackgroundPaper,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            UJEBottomNavigation(onTabSelected = { route ->
                if (route != "profile") {
                    navController.navigate(route) {
                        popUpTo("home")
                        launchSingleTop = true
                    }
                } else {
                    navController.popBackStack()
                }
            }, currentRoute = "profile")
        }
    ) { paddingValues ->
        when (val state = uiState) {
            is com.ujereading.app.ui.viewmodel.ShopUiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = PrimaryOrange)
                }
            }
            is com.ujereading.app.ui.viewmodel.ShopUiState.Error -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(state.message, color = Color.Red)
                }
            }
            is com.ujereading.app.ui.viewmodel.ShopUiState.Success -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    // Header with coin balance only
                    WarkopHeader(coins = state.coinBalance)
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    




                    Text(
                        "Tukar Hadiah",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextMain,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                    
                    // Display Rewards content directly
                    TukarHadiahTab(
                        rewards = state.rewards,
                        userCoins = state.coinBalance,
                        onRewardClick = { showRedeemDialog = it },
                        onCantAfford = { reward ->
                            snackbarMessage = "Biji Kopi tidak cukup! Butuh ${reward.pointCost} Biji Kopi"
                        }
                    )
                }
            }
        }
    }
    
    // Success Animations Overlay
    showSuccessAnimation?.let { event ->
        when (event) {
            is com.ujereading.app.ui.viewmodel.ShopSuccessEvent.RewardRedeemed -> {
                PurchaseSuccessAnimation(
                    title = "Penukaran Berhasil",
                    description = "Selamat! Anda telah menukarkan Biji Kopi untuk ${event.rewardTitle}",
                    onDismiss = { showSuccessAnimation = null }
                )
            }
            is com.ujereading.app.ui.viewmodel.ShopSuccessEvent.CoinsPurchased -> {
                CoinRewardAnimation(
                    coinAmount = event.amount,
                    message = "Pembelian Berhasil!",
                    subtitle = "Biji Kopi berhasil ditambahkan",
                    onDismiss = { showSuccessAnimation = null }
                )
            }
        }
    }
    
    // Processing Dialog
    if (isProcessing) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text("Memproses Transaksi") },
            text = { 
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    CircularProgressIndicator(color = PrimaryOrange)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Mohon tunggu sebentar...", color = TextMuted)
                }
            },
            confirmButton = {},
            containerColor = BackgroundPaper
        )
    }

    // Dialogs
    showRedeemDialog?.let { reward ->
        AlertDialog(
            onDismissRequest = { showRedeemDialog = null },
            title = { Text("Tukar Biji Kopi?", fontWeight = FontWeight.Bold) },
            text = { Text("Tukarkan ${reward.pointCost} Biji Kopi untuk ${reward.title}?") },
            confirmButton = {
                Button(
                    onClick = { 
                        viewModel.redeemReward(reward)
                        showRedeemDialog = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange)
                ) {
                    Text("Tukar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRedeemDialog = null }) {
                    Text("Batal", color = TextMuted)
                }
            },
            containerColor = BackgroundPaper
        )
    }
    
    showPurchaseDialog?.let { pkg ->
        AlertDialog(
            onDismissRequest = { showPurchaseDialog = null },
            title = { Text("Beli Biji Kopi?", fontWeight = FontWeight.Bold) },
            text = { Text("Beli ${pkg.coinAmount} Biji Kopi seharga Rp ${(pkg.priceIdr / 1000).toInt()}.000?") },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch {
                            isProcessing = true
                            showPurchaseDialog = null
                            kotlinx.coroutines.delay(2000)
                            isProcessing = false
                            snackbarMessage = "Pembelian ${pkg.coinAmount} Biji Kopi berhasil!"
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange)
                ) {
                    Text("Beli")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPurchaseDialog = null }) {
                    Text("Batal", color = TextMuted)
                }
            },
            containerColor = BackgroundPaper
        )
    }


    
    // showKuotaDialog removed
}

@Composable
private fun WarkopHeader(coins: Int) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .statusBarsPadding()
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 8.dp,
                    shape = RoundedCornerShape(24.dp),
                    spotColor = PrimaryCoffee.copy(alpha = 0.25f)
                ),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = GlassSurface),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0xFFD7CCC8).copy(alpha = 0.1f), 
                                Color(0xFF8D6E63).copy(alpha = 0.05f)
                            )
                        )
                    )
            ) {
                // Decorative Patterns
                Box(modifier = Modifier.size(100.dp).offset(x = (-30).dp, y = (-30).dp).background(PrimaryOrange.copy(alpha = 0.05f), CircleShape))
                Box(modifier = Modifier.size(80.dp).align(Alignment.BottomEnd).offset(x = 20.dp, y = 30.dp).background(PrimaryCoffee.copy(alpha = 0.05f), CircleShape))
                
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            "Total Biji Kopi",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextSecondary,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "$coins",
                            style = MaterialTheme.typography.displayMedium,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryCoffee
                        )
                    }
                    
                    // Large 3D-style Icon
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .shadow(12.dp, CircleShape, spotColor = PrimaryCoffee.copy(alpha = 0.3f))
                            .background(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        Color(0xFF8D6E63),
                                        Color(0xFF5D4037)
                                    ),
                                    radius = 80f,
                                    center = androidx.compose.ui.geometry.Offset(30f, 30f)
                                ), 
                                CircleShape
                            )
                            .border(2.dp, Color.White.copy(alpha = 0.2f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = androidx.compose.ui.res.painterResource(id = com.ujereading.app.R.drawable.ic_coffee_bean),
                            contentDescription = null,
                            tint = Color(0xFFFFCC80), // Warm gold-ish tint for the bean
                            modifier = Modifier.size(48.dp)
                        )
                    }
                }
            }
        }
    }
}

// KuotaPinjamTab removed

// KuotaItemCard removed

@Composable
private fun TukarHadiahTab(
    rewards: List<Reward>,
    userCoins: Int,
    onRewardClick: (Reward) -> Unit,
    onCantAfford: (Reward) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 100.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            "Tukarkan Biji Kopi dengan hadiah menarik",
            style = MaterialTheme.typography.bodyMedium.copy(color = TextMuted)
        )
        
        Spacer(modifier = Modifier.height(20.dp))
        
        if (rewards.isEmpty()) {
            // Empty state
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceHomeLight),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Outlined.CardGiftcard,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "Belum ada hadiah tersedia",
                        color = TextMuted,
                        fontWeight = FontWeight.Medium,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Nantikan hadiah menarik segera",
                        color = TextMuted.copy(alpha = 0.7f),
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            rewards.forEach { reward ->
                RewardItemCard(
                    reward = reward,
                    userCoins = userCoins,
                    onClick = { onRewardClick(reward) },
                    onCantAfford = { onCantAfford(reward) }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun RewardItemCard(
    reward: Reward,
    userCoins: Int,
    onClick: () -> Unit,
    onCantAfford: () -> Unit = {}
) {
    val canAfford = userCoins >= reward.pointCost
    
    // Determine icon and color based on reward title
    val (rewardIcon, iconColor) = when {
        reward.title.contains("Diskon", ignoreCase = true) -> Icons.Default.LocalOffer to Color(0xFFE91E63)
        reward.title.contains("Avatar", ignoreCase = true) -> Icons.Default.Face to Color(0xFF9C27B0)
        reward.title.contains("Buku", ignoreCase = true) -> Icons.Default.MenuBook to Color(0xFF2196F3)
        reward.title.contains("Badge", ignoreCase = true) -> Icons.Default.Shield to Color(0xFFFF9800)
        reward.title.contains("Tema", ignoreCase = true) -> Icons.Default.DarkMode to Color(0xFF607D8B)
        else -> Icons.Default.CardGiftcard to HighlightLatte
    }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(20.dp),
                spotColor = PrimaryCoffee.copy(alpha = 0.15f)
            )
            .clickable { 
                if (canAfford) onClick() else onCantAfford()
            },
        colors = CardDefaults.cardColors(containerColor = GlassSurface),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = if (!canAfford) BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f)) else null
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon with gradient background
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .shadow(4.dp, RoundedCornerShape(18.dp), spotColor = iconColor.copy(alpha = 0.3f))
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                iconColor.copy(alpha = 0.2f),
                                iconColor.copy(alpha = 0.1f)
                            ),
                            start = androidx.compose.ui.geometry.Offset(0f, 0f),
                            end = androidx.compose.ui.geometry.Offset(100f, 100f)
                        ),
                        RoundedCornerShape(18.dp)
                    )
                    .border(1.dp, iconColor.copy(alpha = 0.2f), RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (reward.imageUrl != null) {
                    AsyncImage(
                        model = reward.imageUrl,
                        contentDescription = reward.title,
                        modifier = Modifier.size(44.dp).clip(RoundedCornerShape(10.dp)),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = rewardIcon,
                        contentDescription = null,
                        tint = if (canAfford) iconColor else Color.Gray,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    reward.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = if (canAfford) TextMain else Color.Gray
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    reward.subtitle ?: "Hadiah spesial",
                    fontSize = 13.sp,
                    color = if (canAfford) TextMuted else Color.Gray.copy(alpha = 0.7f),
                    maxLines = 2
                )
            }
            
            Spacer(modifier = Modifier.width(8.dp))
            
            // Enhanced price badge / button
            Surface(
                shape = RoundedCornerShape(50),
                color = if (canAfford) BijiKopiBrown else Color.Gray.copy(alpha = 0.3f),
                shadowElevation = if (canAfford) 4.dp else 0.dp,
                modifier = Modifier.height(36.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp)
                ) {
                    Icon(
                        painter = androidx.compose.ui.res.painterResource(id = com.ujereading.app.R.drawable.ic_coffee_bean),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        "${reward.pointCost}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

// Keep legacy components for backward compatibility
@Composable
fun CurrencyBar(streak: Int, coins: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .statusBarsPadding(),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = androidx.compose.ui.res.painterResource(id = com.ujereading.app.R.drawable.ic_coffee_bean),
                contentDescription = null,
                tint = BijiKopiBrown,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text("$coins", fontWeight = FontWeight.Bold, color = BijiKopiBrown, fontSize = 16.sp)
        }
    }
}

sealed class ShopActionType {
    data class Badge(val text: String) : ShopActionType()
    data class Button(val text: String, val color: Color) : ShopActionType()
    data class Price(val amount: Int, val currency: String) : ShopActionType()
    data class PricedEquipment(
        val equipped: Int,
        val maxEquip: Int,
        val price: Int,
        val currency: String
    ) : ShopActionType()
}

@Composable
fun ShopItemCard(
    icon: ImageVector,
    iconColor: Color,
    iconBackground: Any,
    title: String,
    description: String,
    actionType: ShopActionType,
    badge: String? = null,
    onClick: () -> Unit = {}
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f)),
        modifier = Modifier.clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .then(
                        when (iconBackground) {
                            is Brush -> Modifier.background(iconBackground, RoundedCornerShape(16.dp))
                            is Color -> Modifier.background(iconBackground, RoundedCornerShape(16.dp))
                            else -> Modifier.background(Color.Gray, RoundedCornerShape(16.dp))
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(28.dp))
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextMain)
                    if (badge != null) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(color = Color(0xFFFEE2E2), shape = RoundedCornerShape(4.dp)) {
                            Text(
                                badge,
                                color = Color(0xFFEF4444),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(description, fontSize = 13.sp, color = TextMuted, lineHeight = 18.sp)
            }
        }
    }
}


