package com.ujereading.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.MonetizationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ujereading.app.data.model.CurrencyType
import com.ujereading.app.data.model.Transaction
import com.ujereading.app.data.model.TransactionType
import com.ujereading.app.ui.theme.*
import com.ujereading.app.ui.viewmodel.ShopUiState
import com.ujereading.app.ui.viewmodel.ShopViewModel

import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionHistoryScreen(navController: NavController) {
    val viewModel: ShopViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()
    
    // Ensure data is loaded
    LaunchedEffect(Unit) {
        viewModel.loadShopData()
    }

    Scaffold(
        containerColor = BackgroundPaper,
        topBar = {
            TopAppBar(
                title = { Text("Riwayat Transaksi", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BackgroundPaper)
            )
        }
    ) { paddingValues ->
        when (uiState) {
            is ShopUiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = PrimaryOrange)
                }
            }
            is ShopUiState.Error -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Gagal memuat data transaksi", color = Color.Gray)
                }
            }
            is ShopUiState.Success -> {
                val transactions = (uiState as ShopUiState.Success).transactions
                
                if (transactions.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.History, 
                                contentDescription = null, 
                                modifier = Modifier.size(64.dp),
                                tint = Color.Gray.copy(alpha = 0.5f)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("Belum ada transaksi", color = Color.Gray)
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(transactions) { transaction ->
                            TransactionItem(transaction)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TransactionItem(transaction: Transaction) {
    val isPositive = transaction.type == TransactionType.EARN || transaction.type == TransactionType.TOPUP
    val amountColor = if (isPositive) Color(0xFF10B981) else Color(0xFFEF4444) // Green or Red
    val icon = when (transaction.currency) {
        CurrencyType.COIN -> Icons.Outlined.MonetizationOn
        CurrencyType.POINT -> Icons.Outlined.AccountBalanceWallet
    }
    
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .background(Color(0xFFF3F4F6), androidx.compose.foundation.shape.CircleShape)
                    .padding(10.dp)
            ) {
                Icon(icon, contentDescription = null, tint = PrimaryOrange)
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = transaction.description,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color.Black
                )
                Text(
                    text = transaction.createdAt, // Simplified, maybe format date
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
            
            Text(
                text = "${if (isPositive) "+" else "-"}${transaction.amount}",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = amountColor
            )
        }
    }
}
