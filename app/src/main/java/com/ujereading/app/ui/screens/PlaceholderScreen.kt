package com.ujereading.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Construction
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.ujereading.app.ui.components.UJEBottomNavigation
import com.ujereading.app.ui.theme.BackgroundHomeLight
import com.ujereading.app.ui.theme.PrimaryCoffee

@Composable
fun PlaceholderScreen(navController: NavController, title: String, routeName: String) {
    Scaffold(
        bottomBar = {
            UJEBottomNavigation(onTabSelected = { route -> 
               if (route != routeName) {
                   navController.navigate(route) {
                       popUpTo("home") { saveState = true }
                       launchSingleTop = true
                       restoreState = true
                   }
               }
            }, currentRoute = routeName)
        },
        containerColor = BackgroundHomeLight
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                Icons.Outlined.Construction, 
                contentDescription = null, 
                modifier = Modifier.size(64.dp),
                tint = PrimaryCoffee.copy(alpha = 0.5f)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Halaman $title",
                style = MaterialTheme.typography.headlineMedium,
                color = PrimaryCoffee
            )
            Text(
                text = "Sedang dalam pengembangan",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray
            )
        }
    }
}
