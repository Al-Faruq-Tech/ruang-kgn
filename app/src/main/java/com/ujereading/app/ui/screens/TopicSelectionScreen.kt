package com.ujereading.app.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ujereading.app.R
import com.ujereading.app.ui.theme.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TopicSelectionScreen(navController: NavController) {
    val viewModel: com.ujereading.app.ui.viewmodel.TopicSelectionViewModel = androidx.hilt.navigation.compose.hiltViewModel()
    val selectedTopics by viewModel.selectedTopics.collectAsState()
    
    val topics = listOf(
        "Self-improvement", "Horor", "Sejarah", "Teknologi", "Sastra",
        "Bisnis", "Kesehatan", "Fiksi Ilmiah", "Biografi", "Seni"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundCream) // Use Onboarding Cream
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 48.dp, start = 24.dp, end = 24.dp, bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier
                        .size(40.dp)
                        .background(Color.Transparent, CircleShape)
                        .border(1.dp, Color.Transparent, CircleShape)
                ) {
                    Icon(
                        Icons.Outlined.ArrowBack,
                        contentDescription = "Back",
                        tint = TextCoffee
                    )
                }

                // Step Indicator
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(modifier = Modifier.size(8.dp).background(TagInactive, CircleShape))
                    Box(modifier = Modifier.size(8.dp).background(TagInactive, CircleShape))
                    Box(modifier = Modifier.size(width = 24.dp, height = 8.dp).background(PrimaryOrange, CircleShape))
                }
                
                Spacer(modifier = Modifier.size(40.dp)) // Contrast balance
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Illustration
                Box(
                    modifier = Modifier
                        .padding(horizontal = 24.dp, vertical = 16.dp)
                        .aspectRatio(4f/3f)
                        .clip(RoundedCornerShape(16.dp))
                        .shadow(10.dp, RoundedCornerShape(16.dp), spotColor = Color.Black.copy(alpha = 0.05f))
                ) {
                    // Placeholder for now, replace with generated image resource
                     androidx.compose.foundation.Image(
                        painter = painterResource(id = R.drawable.onboarding_illustration),
                        contentDescription = "Illustration",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }

                // Titles
                Text(
                    text = "Hai, selamat datang!",
                    style = MaterialTheme.typography.headlineLarge, // Newsreader Bold 32
                    color = TextCoffee,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 8.dp)
                )

                Text(
                    text = "Mari sesuaikan berandamu. Pilih 3-5 topik favoritmu.",
                    style = MaterialTheme.typography.bodyMedium, // Newsreader Regular 18
                    color = TextCoffee.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 12.dp, start = 32.dp, end = 32.dp)
                )

                // Topics Grid
                FlowRow(
                    modifier = Modifier
                        .padding(horizontal = 20.dp, vertical = 32.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    topics.forEach { topic ->
                        val isSelected = selectedTopics.contains(topic)
                        TopicTag(
                            text = topic, 
                            isSelected = isSelected,
                            onClick = {
                                viewModel.toggleTopic(topic)
                            }
                        )
                        Spacer(modifier = Modifier.width(12.dp)) // Horizontal spacing manually or via FlowRow
                    }
                }
                
                Spacer(modifier = Modifier.height(100.dp)) // Space for footer
            }
        }

        // Fixed Footer Button
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            BackgroundCream.copy(alpha = 0f),
                            BackgroundCream.copy(alpha = 0.95f),
                            BackgroundCream
                        )
                    )
                )
                .padding(24.dp)
                .navigationBarsPadding() // Handled by systemBarsPadding on root usually, but for fixed footer explicit 
        ) {
             PulsingButton(onClick = { 
                 viewModel.saveTopics {
                     navController.navigate("home")
                 }
             })
        }
    }
}

@Composable
fun TopicTag(text: String, isSelected: Boolean, onClick: () -> Unit) {
    val backgroundColor = if (isSelected) PrimaryOrange else TagInactive
    val contentColor = if (isSelected) Color.White else TextCoffee
    
    Box(
        modifier = Modifier
            .height(40.dp)
            .clip(CircleShape)
            .background(backgroundColor)
            .clickable { onClick() }
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 16.sp, fontWeight = FontWeight.Medium), // Reusing JakartaSans for tags for readability
                color = contentColor
            )
            if (isSelected) {
                Icon(
                    Icons.Outlined.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun PulsingButton(onClick: () -> Unit) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulseButton")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .scale(scale)
            .shadow(
                elevation = 20.dp, 
                shape = CircleShape, 
                spotColor = PrimaryOrange.copy(alpha = 0.5f)
            ),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = PrimaryOrange,
            contentColor = Color.White
        )
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                "Mulai Membaca",
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold)
            )
            Icon(
                Icons.Outlined.ArrowForward,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
