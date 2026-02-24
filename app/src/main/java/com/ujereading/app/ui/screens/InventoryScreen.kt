package com.ujereading.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ujereading.app.data.model.UserPowerUp
import com.ujereading.app.data.model.RedeemedReward
import com.ujereading.app.ui.components.UJETopBar
import com.ujereading.app.ui.theme.*
import com.ujereading.app.ui.viewmodel.InventoryUiState
import com.ujereading.app.ui.viewmodel.InventoryViewModel
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun InventoryScreen(
    navController: NavController,
    viewModel: InventoryViewModel = androidx.hilt.navigation.compose.hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            UJETopBar(
                title = "Inventaris Saya",
                canNavigateBack = true,
                navigateUp = { navController.navigateUp() }
            )
        },
        containerColor = BackgroundPaper
    ) { paddingValues ->
        when (val state = uiState) {
            is InventoryUiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = PrimaryOrange)
                }
            }
            is InventoryUiState.Error -> {
                Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(state.message, color = Color.Red)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { viewModel.loadInventory() }) {
                            Text("Coba Lagi")
                        }
                    }
                }
            }
            is InventoryUiState.Success -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item { Spacer(modifier = Modifier.height(8.dp)) }

                    // Quota Section Removed

                    // Active Items Header
                    item {
                        Text(
                            "Item Aktif",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextMain
                        )
                    }

                    if (state.inventory.powerUps.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Default.Inventory2,
                                message = "Belum ada item aktif"
                            )
                        }
                    } else {
                        items(state.inventory.powerUps) { item ->
                            InventoryItemCard(item)
                        }
                    }

                    // History Header
                    item {
                        Text(
                            "Riwayat Tukar Hadiah",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextMain
                        )
                    }

                    if (state.inventory.redeemedRewards.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Default.History,
                                message = "Belum ada riwayat penukaran"
                            )
                        }
                    } else {
                        items(state.inventory.redeemedRewards) { reward ->
                            RewardHistoryItem(reward)
                        }
                    }

                    item { Spacer(modifier = Modifier.height(32.dp)) }
                }
            }
        }
    }
}

@Composable
fun InventoryItemCard(item: UserPowerUp) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(Color(0xFF3B82F6).copy(alpha = 0.1f), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                // Since icon is a string name, we'll just use a default AC Unit for now if it's 'ac_unit'
                // Ideally mapping string to Icontype
                val iconVector = if (item.icon == "ac_unit") Icons.Default.AcUnit else Icons.Default.Inventory2
                Icon(iconVector, contentDescription = null, tint = Color(0xFF3B82F6))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(item.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextMain)
                Text(item.description, fontSize = 12.sp, color = TextMuted)
                if (item.expiresAt != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Kadaluarsa: ${formatDate(item.expiresAt)}",
                        fontSize = 10.sp,
                        color = Color.Red,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
fun RewardHistoryItem(reward: RedeemedReward) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(reward.name, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = TextMain)
                Text(formatDate(reward.date), fontSize = 11.sp, color = TextMuted)
            }
            Surface(
                color = BijiKopiBrown.copy(alpha = 0.1f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = androidx.compose.ui.res.painterResource(id = com.ujereading.app.R.drawable.ic_coffee_bean),
                        contentDescription = null,
                        tint = BijiKopiBrown,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("${reward.cost}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BijiKopiBrown)
                }
            }
        }
    }
}

@Composable
fun EmptyStateCard(icon: ImageVector, message: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = null, tint = Color.Gray.copy(alpha = 0.3f), modifier = Modifier.size(40.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(message, color = Color.Gray.copy(alpha = 0.5f), fontSize = 14.sp)
        }
    }
}

private fun formatDate(dateString: String): String {
    return try {
        val zdt = ZonedDateTime.parse(dateString)
        zdt.format(DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm", Locale("id", "ID")))
    } catch (e: Exception) {
        dateString
    }
}
