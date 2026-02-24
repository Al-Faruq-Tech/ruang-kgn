package com.ujereading.app.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ujereading.app.R
import com.ujereading.app.data.local.UserPreferences
import com.ujereading.app.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import androidx.compose.foundation.Image

@Composable
fun SplashScreen(
    onNavigateToHome: () -> Unit = {},
    onNavigateToLogin: () -> Unit = {}
) {
    val context = LocalContext.current
    var startAnimation by remember { mutableStateOf(false) }
    val isDark = LocalAppThemeIsDark.current

    // Navigation Logic
    LaunchedEffect(Unit) {
        startAnimation = true
        delay(3000) // Allow animations to play out
        
        val userPreferences = UserPreferences(context)
        val token = userPreferences.accessToken.first()
        
        if (!token.isNullOrEmpty()) {
            onNavigateToHome()
        } else {
            onNavigateToLogin()
        }
    }

    // Animations
    val transition = updateTransition(targetState = startAnimation, label = "splashTransition")

    val logoScale by transition.animateFloat(
        transitionSpec = {
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        },
        label = "logoScale"
    ) { started ->
        if (started) 1f else 0.5f
    }

    val logoAlpha by transition.animateFloat(
        transitionSpec = { tween(1000) },
        label = "logoAlpha"
    ) { started ->
        if (started) 1f else 0f
    }

    val textOffset by transition.animateDp(
        transitionSpec = { tween(1000, delayMillis = 300, easing = EaseOutExpo) },
        label = "textOffset"
    ) { started ->
        if (started) 0.dp else 50.dp
    }

    val textAlpha by transition.animateFloat(
        transitionSpec = { tween(800, delayMillis = 300) },
        label = "textAlpha"
    ) { started ->
        if (started) 1f else 0f
    }

    // Continuous background movement
    val infiniteTransition = rememberInfiniteTransition(label = "background")
    val shapeOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 20f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shapeFloat"
    )

    // Theme-aware colors
    val bgGradient = if (isDark) {
        listOf(
            Color(0xFF1A1410), // Very dark coffee
            Color(0xFF0D0B09), // Near black
            Color(0xFF1C1714)  // Dark brown
        )
    } else {
        listOf(
            Color(0xFFFFF8E1), // Very light cream
            Color(0xFFEFEBE9), // Soft grey-brown
            Color(0xFFD7CCC8)  // Light coffee
        )
    }
    val titleColor = if (isDark) Color(0xFFD7CCC8) else PrimaryCoffee
    val taglineColor = if (isDark) Color(0xFF9E9E9E) else TextSecondary
    val footerColor = if (isDark) Color(0xFF757575) else TextMuted
    val dotColor = if (isDark) Color(0xFFBCAAA4) else PrimaryCoffee
    val logoBgColor = if (isDark) Color(0xFF2C2420) else Color.White
    val canvasAlpha = if (isDark) 0.08f else 0.15f

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(colors = bgGradient)
            )
    ) {
        // --- Ambient Background Shapes ---
        Canvas(modifier = Modifier.fillMaxSize()) {
            val canvasWidth = size.width
            val canvasHeight = size.height

            // Top Left Organic Shape (Coffee Tone)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(PrimaryCoffee.copy(alpha = canvasAlpha), Color.Transparent),
                    center = Offset(0f, 0f),
                    radius = 500f + shapeOffset * 2
                ),
                center = Offset(0f, 0f),
                radius = 600f
            )

            // Bottom Right Organic Shape (Orange Tone)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(PrimaryOrange.copy(alpha = canvasAlpha * 0.7f), Color.Transparent),
                    center = Offset(canvasWidth, canvasHeight),
                    radius = 500f - shapeOffset * 2
                ),
                center = Offset(canvasWidth, canvasHeight),
                radius = 700f
            )
            
            // Middle Floating Blob
            drawCircle(
                color = Latte.copy(alpha = if (isDark) 0.03f else 0.05f),
                center = Offset(canvasWidth * 0.2f, canvasHeight * 0.6f + shapeOffset * 5),
                radius = 150f
            )
        }

        // --- Main Content ---
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Logo Container
            Box(
                modifier = Modifier
                    .size(180.dp)
                    .graphicsLayer {
                        scaleX = logoScale
                        scaleY = logoScale
                        alpha = logoAlpha
                    },
                contentAlignment = Alignment.Center
            ) {
                // Glow effect behind logo
                Box(
                    modifier = Modifier
                        .size(140.dp)
                        .blur(32.dp)
                        .background(PrimaryOrange.copy(alpha = if (isDark) 0.3f else 0.4f), CircleShape)
                )
                
                // Actual Logo
                Image(
                    painter = painterResource(id = R.drawable.ic_brand_icon),
                    contentDescription = "Logo",
                    modifier = Modifier
                        .size(160.dp)
                        .graphicsLayer {
                            shadowElevation = 10.dp.toPx()
                            shape = CircleShape
                            clip = true
                        }
                        .background(logoBgColor, CircleShape)
                        .padding(24.dp),
                    contentScale = ContentScale.Fit
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Text Content
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .offset(y = textOffset)
                    .alpha(textAlpha)
            ) {
                Text(
                    text = "Ruang KGN",
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Serif
                    ),
                    color = titleColor
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = stringResource(R.string.app_tagline),
                    style = MaterialTheme.typography.titleMedium,
                    color = taglineColor,
                    letterSpacing = 2.sp
                )
            }
        }

        // --- Footer ---
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 64.dp)
                .alpha(textAlpha), // Fade in with text
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Animated Loading Dots
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val dots = listOf(0, 150, 300)
                dots.forEach { delayMillis ->
                    val dotScale by infiniteTransition.animateFloat(
                        initialValue = 0.6f,
                        targetValue = 1f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(600, delayMillis = delayMillis, easing = EaseInOut),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "dot"
                    )
                    
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .scale(dotScale)
                            .background(dotColor.copy(alpha = 0.6f), CircleShape)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Komunitas Guru Ngopi",
                style = MaterialTheme.typography.labelSmall,
                color = footerColor,
                letterSpacing = 1.sp
            )
        }
    }
}
