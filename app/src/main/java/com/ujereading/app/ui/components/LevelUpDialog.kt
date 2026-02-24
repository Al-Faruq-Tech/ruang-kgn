package com.ujereading.app.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.ujereading.app.data.model.LevelReward
import com.ujereading.app.ui.theme.PrimaryOrange
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Celebratory dialog shown when user levels up
 */
@Composable
fun LevelUpDialog(
    newLevel: Int,
    rewards: List<LevelReward> = emptyList(),
    xpToNextLevel: Int,
    onDismiss: () -> Unit
) {
    var showContent by remember { mutableStateOf(false) }
    
    // Trigger content animation
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(300)
        showContent = true
    }
    
    // Animation states
    val scale by animateFloatAsState(
        targetValue = if (showContent) 1f else 0.5f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "scale"
    )
    
    val alpha by animateFloatAsState(
        targetValue = if (showContent) 1f else 0f,
        animationSpec = tween(500),
        label = "alpha"
    )
    
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.7f)),
            contentAlignment = Alignment.Center
        ) {
            // Confetti particles
            ConfettiAnimation()
            
            // Main content card
            Card(
                modifier = Modifier
                    .padding(32.dp)
                    .scale(scale)
                    .alpha(alpha),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier
                        .padding(32.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Trophy icon with glow
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .background(
                                Color(0xFF9C27B0).copy(alpha = 0.1f),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.EmojiEvents,
                            contentDescription = null,
                            tint = Color(0xFF9C27B0),
                            modifier = Modifier.size(60.dp)
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Level up text
                    Text(
                        text = "🎉 LEVEL UP! 🎉",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF9C27B0)
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // New level
                    Text(
                        text = "Level $newLevel",
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Rewards section
                    if (rewards.isNotEmpty()) {
                        Text(
                            text = "Hadiah Kamu:",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        rewards.forEach { reward ->
                            RewardItem(reward)
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // XP to next level info
                    Text(
                        text = "$xpToNextLevel XP lagi ke Level ${newLevel + 1}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Continue button
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF9C27B0)
                        ),
                        shape = RoundedCornerShape(25.dp)
                    ) {
                        Text(
                            text = "Lanjutkan!",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RewardItem(reward: LevelReward) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFF5F5F5), RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Icon based on reward type
        val (icon, color) = when (reward.rewardType) {
            "coins" -> Icons.Default.MonetizationOn to Color(0xFFFFC107)
            "xp" -> Icons.Default.MonetizationOn to Color(0xFF06B6D4)
            "power_up" -> Icons.Default.Bolt to Color(0xFF10B981)
            "badge" -> Icons.Default.EmojiEvents to Color(0xFF9C27B0)
            "premium_trial" -> Icons.Default.Diamond to Color(0xFF3B82F6)
            else -> Icons.Default.CardGiftcard to PrimaryOrange
        }
        
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(color.copy(alpha = 0.1f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
        }
        
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = reward.description,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = Color.Black
            )
            if (reward.badgeName != null) {
                Text(
                    text = "Badge: ${reward.badgeName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
        }
    }
}

/**
 * Simple confetti animation
 */
@Composable
private fun ConfettiAnimation() {
    val particles = remember {
        List(50) {
            ConfettiParticle(
                x = Random.nextFloat(),
                y = Random.nextFloat() * 0.3f,
                size = Random.nextFloat() * 10f + 5f,
                color = listOf(
                    Color(0xFF9C27B0),
                    Color(0xFFFFC107),
                    Color(0xFF10B981),
                    Color(0xFF3B82F6),
                    Color(0xFFE040FB),
                    Color(0xFFFF5722)
                ).random(),
                speed = Random.nextFloat() * 2f + 1f,
                angle = Random.nextFloat() * 360f
            )
        }
    }
    
    val infiniteTransition = rememberInfiniteTransition(label = "confetti")
    val animationProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "confetti_progress"
    )
    
    Canvas(modifier = Modifier.fillMaxSize()) {
        particles.forEach { particle ->
            val yOffset = (animationProgress * particle.speed * size.height) % size.height
            val x = particle.x * size.width
            val y = particle.y * size.height + yOffset
            
            rotate(particle.angle + animationProgress * 360f, pivot = Offset(x, y)) {
                drawRect(
                    color = particle.color,
                    topLeft = Offset(x - particle.size / 2, y - particle.size / 2),
                    size = androidx.compose.ui.geometry.Size(particle.size, particle.size * 0.6f)
                )
            }
        }
    }
}

private data class ConfettiParticle(
    val x: Float,
    val y: Float,
    val size: Float,
    val color: Color,
    val speed: Float,
    val angle: Float
)
