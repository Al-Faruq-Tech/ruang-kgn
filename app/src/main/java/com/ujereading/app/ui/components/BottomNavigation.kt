package com.ujereading.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ujereading.app.ui.theme.*

data class BottomNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

/**
 * Premium floating bottom navigation for the app
 */
@Composable
fun UJEBottomNavigation(
    modifier: Modifier = Modifier,
    onTabSelected: (String) -> Unit,
    currentRoute: String
) {
    val items = listOf(
        BottomNavItem("home",      "Beranda",    Icons.Filled.Home,           Icons.Outlined.Home),
        BottomNavItem("explore",   "Jelajah",    Icons.Filled.Explore,        Icons.Outlined.Explore),
        BottomNavItem("create",    "Klinik",     Icons.Filled.LocalHospital,  Icons.Outlined.LocalHospital),
        BottomNavItem("game",      "Game",       Icons.Filled.SportsEsports,  Icons.Outlined.SportsEsports),
        BottomNavItem("social",    "Sosial",     Icons.Filled.Groups,         Icons.Outlined.Groups)
    )

    // A floating container
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        // Background with Glassmorphism effect simulation
        Row(
            modifier = Modifier
                .shadow(
                    elevation = 20.dp,
                    shape = RoundedCornerShape(28.dp),
                    spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                    ambientColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
                .clip(RoundedCornerShape(28.dp))
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.surface,
                            MaterialTheme.colorScheme.surfaceVariant
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(28.dp)
                )
                .padding(horizontal = 8.dp, vertical = 8.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { item ->
                val isSelected = when (item.route) {
                    "home"    -> currentRoute == "home"
                    "explore" -> currentRoute in listOf("explore", "search")
                    "create"  -> currentRoute in listOf("create", "creator_dashboard", "training", "write_part", "create_story")
                    "game"    -> currentRoute in listOf("game", "quest", "contests", "contest_detail")
                    "social"  -> currentRoute in listOf(
                        "social", "discussions", "discussion_threads", "discussion_detail",
                        "create_thread", "dm_list", "user_profile"
                    ) || currentRoute.startsWith("discussion_threads") ||
                        currentRoute.startsWith("thread_detail") ||
                        currentRoute.startsWith("create_thread") ||
                        currentRoute.startsWith("user_profile") ||
                        currentRoute.startsWith("dm_chat")
                    else -> currentRoute == item.route
                }

                CustomBottomNavigationItem(
                    item = item,
                    isSelected = isSelected,
                    onClick = { onTabSelected(item.route) }
                )
            }
        }
    }
}

@Composable
fun CustomBottomNavigationItem(
    item: BottomNavItem,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    // Animation states
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.05f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "scale"
    )

    Box(
        modifier = Modifier
            .scale(scale)
            .clip(RoundedCornerShape(20.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null, // Custom ripple or none as we handle animation
                onClick = onClick
            )
            .background(
                if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else Color.Transparent
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                contentDescription = item.label,
                modifier = Modifier.size(24.dp),
                tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            AnimatedVisibility(visible = isSelected) {
                Text(
                    text = item.label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.padding(start = 6.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
