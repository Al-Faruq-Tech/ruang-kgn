package com.ujereading.app.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.ujereading.app.R
import com.ujereading.app.ui.theme.*
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Animated dialog for successful coin rewards
 */
@Composable
fun CoinRewardAnimation(
    coinAmount: Int,
    message: String = "Selamat!",
    subtitle: String = "Anda mendapatkan",
    onDismiss: () -> Unit
) {
    var showDialog by remember { mutableStateOf(true) }
    
    // Auto dismiss after 3 seconds
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(3000)
        showDialog = false
        onDismiss()
    }
    
    if (showDialog) {
        Dialog(
            onDismissRequest = { showDialog = false; onDismiss() },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.6f)),
                contentAlignment = Alignment.Center
            ) {
                // Particle effects
                ParticleEffect()
                
                // Main content card
                CoinRewardCard(
                    coinAmount = coinAmount,
                    message = message,
                    subtitle = subtitle,
                    onDismiss = { showDialog = false; onDismiss() }
                )
            }
        }
    }
}

@Composable
private fun CoinRewardCard(
    coinAmount: Int,
    message: String,
    subtitle: String,
    onDismiss: () -> Unit
) {
    // Animations
    val scaleAnim = remember { Animatable(0f) }
    val alphaAnim = remember { Animatable(0f) }
    val coinScaleAnim = remember { Animatable(0f) }
    
    LaunchedEffect(Unit) {
        // Card entrance
        scaleAnim.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
    }
    
    LaunchedEffect(Unit) {
        alphaAnim.animateTo(1f, animationSpec = tween(300))
    }
    
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(200)
        coinScaleAnim.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium
            )
        )
    }
    
    Card(
        modifier = Modifier
            .width(300.dp)
            .scale(scaleAnim.value)
            .alpha(alphaAnim.value),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Success icon with glow effect
            Box(
                modifier = Modifier.size(80.dp),
                contentAlignment = Alignment.Center
            ) {
                // Glow
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .scale(coinScaleAnim.value * 1.2f)
                        .alpha(0.3f)
                        .background(PrimaryOrange, CircleShape)
                )
                // Icon
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .scale(coinScaleAnim.value)
                        .background(PrimaryOrange, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_coffee_bean),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
            // Message
            Text(
                message,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = TextMain
                ),
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                subtitle,
                style = MaterialTheme.typography.bodyMedium.copy(color = TextMuted),
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Animated coin amount
            AnimatedCoinCounter(targetAmount = coinAmount)
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Close button
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Lanjutkan", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun AnimatedCoinCounter(targetAmount: Int) {
    var displayAmount by remember { mutableIntStateOf(0) }
    
    LaunchedEffect(targetAmount) {
        val steps = 30
        val stepDelay = 50L
        for (i in 1..steps) {
            displayAmount = (targetAmount * i) / steps
            kotlinx.coroutines.delay(stepDelay)
        }
        displayAmount = targetAmount
    }
    
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_coffee_bean),
            contentDescription = null,
            tint = BijiKopiBrown,
            modifier = Modifier.size(32.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            "+$displayAmount",
            style = MaterialTheme.typography.displaySmall.copy(
                fontWeight = FontWeight.ExtraBold,
                color = BijiKopiBrown
            )
        )
    }
}

@Composable
private fun ParticleEffect() {
    val particles = remember {
        List(20) {
            Particle(
                x = Random.nextFloat() * 400f - 200f,
                y = Random.nextFloat() * 600f - 300f,
                size = Random.nextFloat() * 20f + 10f,
                color = listOf(
                    PrimaryOrange,
                    Color(0xFFFFD700), // Gold
                    BijiKopiBrown,
                    Color(0xFFFFE4B5)  // Moccasin
                ).random()
            )
        }
    }
    
    val infiniteTransition = rememberInfiniteTransition(label = "particles")
    val animProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "particle_anim"
    )
    
    Canvas(modifier = Modifier.fillMaxSize()) {
        particles.forEach { particle ->
            val yOffset = (animProgress * 300f).coerceAtMost(200f)
            val alpha = (1f - animProgress * 0.8f).coerceIn(0f, 1f)
            
            drawCircle(
                color = particle.color.copy(alpha = alpha),
                radius = particle.size,
                center = center.copy(
                    x = center.x + particle.x,
                    y = center.y + particle.y - yOffset
                )
            )
        }
    }
}

private data class Particle(
    val x: Float,
    val y: Float,
    val size: Float,
    val color: Color
)

/**
 * Animated dialog for successful purchase
 */
@Composable
fun PurchaseSuccessAnimation(
    title: String,
    description: String,
    onDismiss: () -> Unit
) {
    var showDialog by remember { mutableStateOf(true) }
    
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(3000)
        showDialog = false
        onDismiss()
    }
    
    if (showDialog) {
        Dialog(
            onDismissRequest = { showDialog = false; onDismiss() },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.6f)),
                contentAlignment = Alignment.Center
            ) {
                val scaleAnim = remember { Animatable(0f) }
                
                LaunchedEffect(Unit) {
                    scaleAnim.animateTo(
                        targetValue = 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow
                        )
                    )
                }
                
                Card(
                    modifier = Modifier
                        .width(300.dp)
                        .scale(scaleAnim.value),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Success checkmark with animation
                        val checkScale = remember { Animatable(0f) }
                        LaunchedEffect(Unit) {
                            kotlinx.coroutines.delay(200)
                            checkScale.animateTo(
                                1f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMedium
                                )
                            )
                        }
                        
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .scale(checkScale.value)
                                .background(Color(0xFF22C55E), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(48.dp)
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(20.dp))
                        
                        Text(
                            title,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextMain
                            ),
                            textAlign = TextAlign.Center
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Text(
                            description,
                            style = MaterialTheme.typography.bodyMedium.copy(color = TextMuted),
                            textAlign = TextAlign.Center
                        )
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        Button(
                            onClick = { showDialog = false; onDismiss() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF22C55E)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Lanjutkan", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
