package com.ujereading.app.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Mail
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.ujereading.app.R
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.foundation.border
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.ui.platform.LocalContext
import android.widget.Toast
import com.ujereading.app.ui.theme.*
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts

@Composable
fun LoginScreen(navController: NavController) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundHomeLight)
    ) {
        // Animated Background Blobs
        BackgroundBlobs()

        // Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .systemBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Header
            LoginHeader()
            
            Spacer(modifier = Modifier.height(32.dp))

            // Form
            LoginForm(navController)
            
            Spacer(modifier = Modifier.height(32.dp))

            // Divider
            OrDivider()
            
            Spacer(modifier = Modifier.height(32.dp))

            // Social Buttons
            SocialButtons()
            
            Spacer(modifier = Modifier.weight(1f))

            // Footer
            FooterLinks(onRegisterClick = { navController.navigate("register") })
        }
    }
}

@Composable
fun BackgroundBlobs() {
    val infiniteTransition = rememberInfiniteTransition(label = "blob")
    
    // Blob 1 Animation (simplified with floats)
    val blob1X by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 30f,
        animationSpec = infiniteRepeatable(
            animation = tween(7000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "blob1X"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // Blob 1 (Top Left) - Coffee themed
        Box(
            modifier = Modifier
                .size(300.dp)
                .align(Alignment.TopStart)
                .offset(x = (-50 + blob1X.toInt()).dp, y = (-50).dp)
                .blur(80.dp)
                .background(HighlightLatte.copy(alpha = 0.25f), CircleShape)
        )

        // Blob 2 (Top Right) - Warm latte
        Box(
            modifier = Modifier
                .size(250.dp)
                .align(Alignment.TopEnd)
                .offset(x = 50.dp, y = (-50).dp)
                .blur(80.dp)
                .background(BijiKopiBackground.copy(alpha = 0.6f), CircleShape)
        )

         // Blob 3 (Bottom Left) - Cream coffee
        Box(
            modifier = Modifier
                .size(250.dp)
                .align(Alignment.BottomStart)
                .offset(x = (-20).dp, y = 100.dp)
                .blur(80.dp)
                .background(ProgressGradientEnd.copy(alpha = 0.2f), CircleShape)
        )
    }
}

@Composable
fun LoginHeader() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        // Logo Container
        Box(contentAlignment = Alignment.Center) {
            // Glow
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .blur(20.dp)
                    .background(Primary.copy(alpha = 0.2f), CircleShape)
            )
            
            // Icon Box - Coffee themed
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .shadow(10.dp, RoundedCornerShape(16.dp), spotColor = HighlightLatte.copy(alpha = 0.3f))
                    .clip(RoundedCornerShape(16.dp))
                    .background(GlassSurfaceLight)
                    .border(2.dp, HighlightLatte.copy(alpha = 0.3f), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                 Text("☕", style = MaterialTheme.typography.displayMedium.copy(fontSize = 40.sp))
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Ruang KGN",
            style = MaterialTheme.typography.displayMedium.copy(
                fontWeight = FontWeight.Bold,
                color = PrimaryCoffee
            )
        )
        
        Text(
            text = stringResource(R.string.app_tagline),
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
            color = TextSecondary
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginForm(navController: NavController) {
    val context = LocalContext.current
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }


    val viewModel: com.ujereading.app.ui.viewmodel.AuthViewModel = androidx.hilt.navigation.compose.hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState) {
        if (uiState is com.ujereading.app.ui.viewmodel.AuthUiState.Success) {
            Toast.makeText(context, context.getString(R.string.login_success), Toast.LENGTH_SHORT).show()
            navController.navigate("home") {
                popUpTo("splash") { inclusive = true }
            }
        } else if (uiState is com.ujereading.app.ui.viewmodel.AuthUiState.Error) {
            Toast.makeText(context, context.getString(R.string.login_failed, (uiState as com.ujereading.app.ui.viewmodel.AuthUiState.Error).message), Toast.LENGTH_SHORT).show()
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        // Email Input
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                stringResource(R.string.email_label), 
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                modifier = Modifier.padding(start = 4.dp)
            )
            
            TextField(
                value = email,
                onValueChange = { email = it },
                placeholder = { Text(stringResource(R.string.email_placeholder), color = TextSecondary) },
                leadingIcon = { 
                    Icon(Icons.Outlined.Mail, contentDescription = null, tint = HighlightLatte) 
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(3.dp, RoundedCornerShape(14.dp), spotColor = HighlightLatte.copy(alpha = 0.15f)),
                shape = RoundedCornerShape(14.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = GlassSurfaceLight,
                    unfocusedContainerColor = GlassSurface,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    disabledIndicatorColor = Color.Transparent,
                    cursorColor = HighlightLatte
                ),
                singleLine = true
            )
        }

        // Password Input
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                "Kata Sandi", 
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                modifier = Modifier.padding(start = 4.dp)
            )
            
            TextField(
                value = password,
                onValueChange = { password = it },
                placeholder = { Text("Masukkan kata sandi", color = TextSecondary) },
                leadingIcon = { 
                    Icon(Icons.Outlined.Lock, contentDescription = null, tint = HighlightLatte) 
                },
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            contentDescription = null,
                            tint = HighlightLatte
                        )
                    }
                },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(3.dp, RoundedCornerShape(14.dp), spotColor = HighlightLatte.copy(alpha = 0.15f)),
                shape = RoundedCornerShape(14.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = GlassSurfaceLight,
                    unfocusedContainerColor = GlassSurface,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    disabledIndicatorColor = Color.Transparent,
                    cursorColor = HighlightLatte
                ),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
            )
        }

        // Forgot Password link
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
            Text(
                "Lupa Kata Sandi?",
                style = MaterialTheme.typography.labelLarge.copy(color = Primary),
                modifier = Modifier
                    .padding(top = 4.dp)
                    .clickable { navController.navigate("forgot_password") }
            )
        }
        
        // Error Message
        if (uiState is com.ujereading.app.ui.viewmodel.AuthUiState.Error) {
             Text(
                text = (uiState as com.ujereading.app.ui.viewmodel.AuthUiState.Error).message,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }

        // Login Button with Gradient and Press Animation
        var isPressed by remember { mutableStateOf(false) }
        val buttonScale by animateFloatAsState(
            targetValue = if (isPressed) 0.97f else 1f,
            animationSpec = spring(dampingRatio = 0.7f, stiffness = 400f),
            label = "buttonScale"
        )
        
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .scale(buttonScale)
                .shadow(
                    elevation = if (isPressed) 4.dp else 12.dp,
                    shape = RoundedCornerShape(14.dp),
                    spotColor = HighlightLatte.copy(alpha = 0.5f)
                )
                .clip(RoundedCornerShape(14.dp))
                .background(
                    brush = androidx.compose.ui.graphics.Brush.horizontalGradient(
                        colors = listOf(ProgressGradientStart, ProgressGradientEnd)
                    )
                )
                .clickable(
                    enabled = uiState !is com.ujereading.app.ui.viewmodel.AuthUiState.Loading,
                    onClick = {
                        isPressed = true
                        viewModel.login(email, password)
                    },
                    indication = null,
                    interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                ),
            contentAlignment = Alignment.Center
        ) {
            if (uiState is com.ujereading.app.ui.viewmodel.AuthUiState.Loading) {
                CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        "MASUK",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            letterSpacing = 1.sp
                        ),
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        painterResource(id = R.drawable.ic_login_arrow),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = Color.White
                    )
                }
            }
        }
        
        // Reset press state
        LaunchedEffect(uiState) {
            if (uiState !is com.ujereading.app.ui.viewmodel.AuthUiState.Loading) {
                isPressed = false
            }
        }
    }
}

@Composable
fun OrDivider() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.1f))
        Text(
            "Atau masuk dengan",
            style = MaterialTheme.typography.labelLarge,
            color = TextMuted,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.1f))
    }
}

@Composable
fun SocialButtons(viewModel: com.ujereading.app.ui.viewmodel.AuthViewModel = androidx.hilt.navigation.compose.hiltViewModel()) {
    val context = LocalContext.current
    
    // Google Sign In Launcher
    val googleSignInLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            val task = com.google.android.gms.auth.api.signin.GoogleSignIn.getSignedInAccountFromIntent(result.data)
            try {
                val account = task.getResult(com.google.android.gms.common.api.ApiException::class.java)
                // Get ID Token from Google
                account.idToken?.let { token ->
                    viewModel.socialLogin("google", token)
                } ?: run {
                    Toast.makeText(context, "Gagal mendapatkan token Google", Toast.LENGTH_SHORT).show()
                }
            } catch (e: com.google.android.gms.common.api.ApiException) {
                Toast.makeText(context, "Google Sign In Failed: ${e.statusCode}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SocialButton(
            text = "Google",
            iconRes = R.drawable.ic_google,
            modifier = Modifier.weight(1f),
            onClick = { 
                // Initiate Google Sign In
                val gso = com.google.android.gms.auth.api.signin.GoogleSignInOptions.Builder(
                    com.google.android.gms.auth.api.signin.GoogleSignInOptions.DEFAULT_SIGN_IN
                )
                .requestIdToken("YOUR_WEB_CLIENT_ID_FROM_FIREBASE_CONSOLE") // Placeholder
                .requestEmail()
                .build()
                
                val googleSignInClient = com.google.android.gms.auth.api.signin.GoogleSignIn.getClient(context, gso)
                googleSignInLauncher.launch(googleSignInClient.signInIntent)
            }
        )
        SocialButton(
            text = "Facebook",
            iconRes = R.drawable.ic_facebook,
            modifier = Modifier.weight(1f),
            onClick = { Toast.makeText(context, "Login dengan Facebook (Segera Hadir)", Toast.LENGTH_SHORT).show() }
        )
    }
}

@Composable
fun SocialButton(text: String, iconRes: Int, modifier: Modifier = Modifier, onClick: () -> Unit = {}) {
    Button(
        onClick = onClick,
        modifier = modifier
            .height(56.dp)
            .shadow(2.dp, RoundedCornerShape(12.dp), spotColor = Color.Black.copy(alpha = 0.05f)),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = SurfaceActive,
            contentColor = MaterialTheme.colorScheme.onBackground
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.onBackground.copy(alpha = 0.1f))
    ) {
        Image(
            painter = painterResource(id = iconRes), 
            contentDescription = null, 
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(text, style = MaterialTheme.typography.titleLarge.copy(fontSize = 16.sp, fontWeight = FontWeight.SemiBold))
    }
}

@Composable
fun FooterLinks(onRegisterClick: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("Belum punya akun? ", style = MaterialTheme.typography.labelLarge.copy(color = TextMuted))
        Text(
            "Daftar", 
            style = MaterialTheme.typography.labelLarge.copy(color = Primary),
            textDecoration = TextDecoration.Underline,
            modifier = Modifier.clickable { onRegisterClick() }
        )
    }
}
